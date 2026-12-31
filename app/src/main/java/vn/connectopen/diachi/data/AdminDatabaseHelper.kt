package vn.connectopen.diachi.data

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import vn.connectopen.diachi.domain.SpatialGeometry
import vn.connectopen.diachi.domain.VnTextNormalizer
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest

/**
 * Read-only local SQLite engine backed by pre-packaged `assets/diachi_vn.db`.
 * Handles zero-network two-way lookups, multi-segment old-to-new address parsing,
 * 34-province / 63-legacy tree browsing, and offline GPS point-in-polygon matching.
 */
class AdminDatabaseHelper(context: Context) {

    private val appContext = context.applicationContext
    private val dbFile: File = appContext.getDatabasePath(DB_NAME)
    private val otaDbFile: File = appContext.getDatabasePath(OTA_DB_NAME)

    @Volatile
    private var dbInstance: SQLiteDatabase? = null

    @Volatile
    private var knownProvinceNorms: Set<String>? = null

    @Volatile
    private var knownDistrictNorms: Set<String>? = null

    private fun ensureCopiedAndOpen(): SQLiteDatabase {
        dbInstance?.let { if (it.isOpen) return it }
        synchronized(this) {
            dbInstance?.let { if (it.isOpen) return it }
            val otaVersionFile = File(otaDbFile.parentFile, "$OTA_DB_NAME.version")
            val otaVer = if (otaVersionFile.exists()) otaVersionFile.readText().trim() else ""
            if (otaDbFile.exists() && otaDbFile.length() >= 100_000L && compareVersions(otaVer, EXPECTED_DB_VERSION) >= 0) {
                val openedOta = runCatching {
                    SQLiteDatabase.openDatabase(
                        otaDbFile.absolutePath,
                        null,
                        SQLiteDatabase.OPEN_READONLY
                    )
                }.getOrNull()
                if (openedOta != null) {
                    dbInstance = openedOta
                    return openedOta
                }
            }
            val stampFile = File(dbFile.parentFile, "$DB_NAME.version")
            val currentStamp = if (stampFile.exists()) stampFile.readText().trim() else ""
            if (!dbFile.exists() || currentStamp != EXPECTED_DB_VERSION || dbFile.length() < 100_000L) {
                dbFile.parentFile?.mkdirs()
                val tmpFile = File(dbFile.parentFile, "$DB_NAME.tmp")
                appContext.assets.open(DB_NAME).use { input ->
                    FileOutputStream(tmpFile).use { output ->
                        input.copyTo(output, bufferSize = 32_768)
                    }
                }
                if (dbFile.exists()) dbFile.delete()
                tmpFile.renameTo(dbFile)
                stampFile.writeText(EXPECTED_DB_VERSION)
            }
            val opened = SQLiteDatabase.openDatabase(
                dbFile.absolutePath,
                null,
                SQLiteDatabase.OPEN_READONLY
            )
            dbInstance = opened
            return opened
        }
    }

    /**
     * Atomically verifies an OTA SQLite database (SHA-256 + PRAGMA quick_check + table counts)
     * before hot-swapping the active database handle. Deletes tempFile cleanly on any failure.
     */
    fun installVerifiedOtaDatabase(
        tempDbFile: File,
        expectedSha256: String,
        expectedVersion: String
    ): DatabaseMeta {
        try {
            require(tempDbFile.exists() && tempDbFile.length() >= 100_000L) {
                "File dữ liệu tải về không hợp lệ."
            }
            if (expectedSha256.isNotBlank()) {
                val actual = sha256Hex(tempDbFile)
                require(actual.equals(expectedSha256.trim(), ignoreCase = true)) {
                    "Mã kiểm tra SHA-256 không khớp."
                }
            }
            var verifiedMeta: DatabaseMeta? = null
            SQLiteDatabase.openDatabase(
                tempDbFile.absolutePath,
                null,
                SQLiteDatabase.OPEN_READONLY
            ).use { testDb ->
                val check = testDb.rawQuery("PRAGMA quick_check", null).use { c ->
                    if (c.moveToFirst()) c.getString(0) else ""
                }
                require(check.equals("ok", ignoreCase = true)) {
                    "SQLite quick_check thất bại."
                }
                val provCount = testDb.rawQuery("SELECT COUNT(*) FROM provinces", null).use { c ->
                    if (c.moveToFirst()) c.getInt(0) else 0
                }
                val wardCount = testDb.rawQuery("SELECT COUNT(*) FROM wards", null).use { c ->
                    if (c.moveToFirst()) c.getInt(0) else 0
                }
                require(provCount >= 34 && wardCount >= 3300) {
                    "Thiếu bảng dữ liệu hành chính."
                }
                val map = mutableMapOf<String, String>()
                testDb.rawQuery("SELECT key, value FROM meta", null).use { c ->
                    while (c.moveToNext()) {
                        map[c.getString(0)] = c.getString(1)
                    }
                }
                verifiedMeta = DatabaseMeta(
                    dbVersion = map["db_version"] ?: expectedVersion,
                    lawDate = map["law_date"] ?: "20/09/2026",
                    provinceCount = map["province_count"]?.toIntOrNull() ?: provCount,
                    wardCount = map["ward_count"]?.toIntOrNull() ?: wardCount,
                    mappingCount = map["mapping_count"]?.toIntOrNull() ?: 11036
                )
            }

            synchronized(this) {
                runCatching { dbInstance?.close() }
                dbInstance = null
                knownProvinceNorms = null
                knownDistrictNorms = null

                otaDbFile.parentFile?.mkdirs()
                if (otaDbFile.exists()) otaDbFile.delete()
                if (!tempDbFile.renameTo(otaDbFile)) {
                    FileInputStream(tempDbFile).use { input ->
                        FileOutputStream(otaDbFile).use { output ->
                            input.copyTo(output, bufferSize = 32_768)
                        }
                    }
                }
                val versionToSave = verifiedMeta?.dbVersion ?: expectedVersion
                File(otaDbFile.parentFile, "$OTA_DB_NAME.version").writeText(versionToSave)
                dbInstance = SQLiteDatabase.openDatabase(
                    otaDbFile.absolutePath,
                    null,
                    SQLiteDatabase.OPEN_READONLY
                )
            }
            return verifiedMeta ?: getMeta()
        } finally {
            if (tempDbFile.exists()) {
                runCatching { tempDbFile.delete() }
            }
        }
    }

    private fun sha256Hex(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buf = ByteArray(32_768)
        FileInputStream(file).use { input ->
            while (true) {
                val n = input.read(buf)
                if (n <= 0) break
                digest.update(buf, 0, n)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun getMeta(): DatabaseMeta {
        val db = ensureCopiedAndOpen()
        val map = mutableMapOf<String, String>()
        db.rawQuery("SELECT key, value FROM meta", null).use { c ->
            while (c.moveToNext()) {
                map[c.getString(0)] = c.getString(1)
            }
        }
        return DatabaseMeta(
            dbVersion = map["db_version"] ?: EXPECTED_DB_VERSION,
            lawDate = map["law_date"] ?: "20/09/2026",
            provinceCount = map["province_count"]?.toIntOrNull() ?: 34,
            wardCount = map["ward_count"]?.toIntOrNull() ?: 3321,
            mappingCount = map["mapping_count"]?.toIntOrNull() ?: 10613
        )
    }

    fun getAllProvinces(): List<ProvinceUnit> {
        val db = ensureCopiedAndOpen()
        val out = mutableListOf<ProvinceUnit>()
        db.rawQuery(
            """
            SELECT code, name, full_name, type, ward_count, postal_prefix,
                   legacy_provinces, is_merged, center_lat, center_lon
            FROM provinces ORDER BY CAST(code AS INTEGER)
            """.trimIndent(),
            null
        ).use { c ->
            while (c.moveToNext()) {
                out.add(readProvince(c))
            }
        }
        return out
    }

    fun getWardsByProvince(provinceCode: String): List<WardUnit> {
        val db = ensureCopiedAndOpen()
        val out = mutableListOf<WardUnit>()
        db.rawQuery(
            """
            SELECT code, province_code, province_name, name, short_name, type,
                   postal_code, area_km2, population, resolution, legacy_summary,
                   legacy_count, center_lat, center_lon
            FROM wards WHERE province_code = ?
            ORDER BY type DESC, short_name ASC
            """.trimIndent(),
            arrayOf(provinceCode)
        ).use { c ->
            while (c.moveToNext()) {
                out.add(readWard(c))
            }
        }
        return out
    }

    fun getWardByCode(wardCode: String): WardUnit? {
        val db = ensureCopiedAndOpen()
        db.rawQuery(
            """
            SELECT code, province_code, province_name, name, short_name, type,
                   postal_code, area_km2, population, resolution, legacy_summary,
                   legacy_count, center_lat, center_lon
            FROM wards WHERE code = ? LIMIT 1
            """.trimIndent(),
            arrayOf(wardCode)
        ).use { c ->
            return if (c.moveToFirst()) readWard(c) else null
        }
    }

    fun getMappingsForNewWard(newWardCode: String): List<MappingEntry> {
        val db = ensureCopiedAndOpen()
        val out = mutableListOf<MappingEntry>()
        db.rawQuery(
            """
            SELECT id, old_ward_code, old_ward_name, old_alt_name, old_district_name,
                   old_province_name, new_ward_code, new_ward_name, new_province_code,
                   new_province_name, scope, is_recent_2026
            FROM mappings WHERE new_ward_code = ?
            ORDER BY is_recent_2026 DESC, old_province_name ASC, old_district_name ASC, old_ward_name ASC
            """.trimIndent(),
            arrayOf(newWardCode)
        ).use { c ->
            while (c.moveToNext()) {
                out.add(readMapping(c))
            }
        }
        return out
    }

    fun getLegacyProvinces(): List<LegacyProvinceSummary> {
        val db = ensureCopiedAndOpen()
        val out = mutableListOf<LegacyProvinceSummary>()
        db.rawQuery(
            """
            SELECT old_province_name,
                   COUNT(DISTINCT CASE WHEN old_district_name != '' THEN old_district_name END) AS dist_cnt,
                   COUNT(DISTINCT old_ward_name || '|' || old_district_name) AS ward_cnt,
                   GROUP_CONCAT(DISTINCT new_province_name) AS new_provs
            FROM mappings
            WHERE old_province_name != ''
            GROUP BY old_province_name
            ORDER BY old_province_name ASC
            """.trimIndent(),
            null
        ).use { c ->
            while (c.moveToNext()) {
                val targets = (c.getString(3) ?: "")
                    .split(',')
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()
                out.add(
                    LegacyProvinceSummary(
                        name = c.getString(0),
                        districtCount = c.getInt(1),
                        wardCount = c.getInt(2),
                        targetProvinces = targets
                    )
                )
            }
        }
        return out
    }

    fun getLegacyDistricts(oldProvinceName: String): List<LegacyDistrictSummary> {
        val db = ensureCopiedAndOpen()
        val out = mutableListOf<LegacyDistrictSummary>()
        db.rawQuery(
            """
            SELECT old_district_name, COUNT(*) AS cnt
            FROM mappings
            WHERE old_province_name = ?
            GROUP BY old_district_name
            ORDER BY old_district_name ASC
            """.trimIndent(),
            arrayOf(oldProvinceName)
        ).use { c ->
            while (c.moveToNext()) {
                val dist = c.getString(0).ifBlank { oldProvinceName }
                out.add(
                    LegacyDistrictSummary(
                        oldProvinceName = oldProvinceName,
                        districtName = dist,
                        wardCount = c.getInt(1)
                    )
                )
            }
        }
        return out
    }

    fun getMappingsByLegacyDistrict(oldProvinceName: String, districtName: String): List<MappingEntry> {
        val db = ensureCopiedAndOpen()
        val out = mutableListOf<MappingEntry>()
        val isIslandNoDistrict = districtName == oldProvinceName
        val sql = if (isIslandNoDistrict) {
            """
            SELECT id, old_ward_code, old_ward_name, old_alt_name, old_district_name,
                   old_province_name, new_ward_code, new_ward_name, new_province_code,
                   new_province_name, scope, is_recent_2026
            FROM mappings
            WHERE old_province_name = ? AND (old_district_name = '' OR old_district_name = ?)
            ORDER BY old_ward_name ASC
            """.trimIndent()
        } else {
            """
            SELECT id, old_ward_code, old_ward_name, old_alt_name, old_district_name,
                   old_province_name, new_ward_code, new_ward_name, new_province_code,
                   new_province_name, scope, is_recent_2026
            FROM mappings
            WHERE old_province_name = ? AND old_district_name = ?
            ORDER BY old_ward_name ASC
            """.trimIndent()
        }
        db.rawQuery(sql, arrayOf(oldProvinceName, districtName)).use { c ->
            while (c.moveToNext()) {
                out.add(readMapping(c))
            }
        }
        return out
    }

    fun searchWards(rawQuery: String, limit: Int = 30): List<WardUnit> {
        val expanded = VnTextNormalizer.expandSegment(rawQuery)
        val tokens = expanded.split(' ').filter { it.isNotBlank() }.take(6)
        if (tokens.isEmpty()) return emptyList()

        val db = ensureCopiedAndOpen()
        val whereParts = mutableListOf<String>()
        val args = mutableListOf<String>()
        for (t in tokens) {
            if (t.all { it.isDigit() }) {
                whereParts.add("(' ' || search_norm || ' ') LIKE ?")
                args.add("% $t %")
            } else {
                whereParts.add("search_norm LIKE ?")
                args.add("%$t%")
            }
        }
        args.add(expanded)
        val whereClauses = whereParts.joinToString(" AND ")
        val sql = """
            SELECT code, province_code, province_name, name, short_name, type,
                   postal_code, area_km2, population, resolution, legacy_summary,
                   legacy_count, center_lat, center_lon
            FROM wards
            WHERE $whereClauses
            ORDER BY
                CASE WHEN search_norm LIKE ? || '%' THEN 0 ELSE 1 END,
                legacy_count DESC,
                short_name ASC
            LIMIT $limit
        """.trimIndent()
        val out = mutableListOf<WardUnit>()
        db.rawQuery(sql, args.toTypedArray()).use { c ->
            while (c.moveToNext()) {
                out.add(readWard(c))
            }
        }
        return out
    }

    fun searchMappings(rawQuery: String, splitOnly: Boolean = false, limit: Int = 40): List<MappingEntry> {
        val expanded = VnTextNormalizer.expandSegment(rawQuery)
        val tokens = expanded.split(' ').filter { it.isNotBlank() }.take(6)
        if (tokens.isEmpty()) return emptyList()

        val db = ensureCopiedAndOpen()
        val tokenParts = mutableListOf<String>()
        val args = mutableListOf<String>()
        for (t in tokens) {
            if (t.all { it.isDigit() }) {
                tokenParts.add("((' ' || old_norm || ' ') LIKE ? OR (' ' || new_norm || ' ') LIKE ?)")
                args.add("% $t %")
                args.add("% $t %")
            } else {
                tokenParts.add("(old_norm LIKE ? OR new_norm LIKE ?)")
                args.add("%$t%")
                args.add("%$t%")
            }
        }
        val tokenWhere = tokenParts.joinToString(" AND ")
        val splitFilter = if (splitOnly) "AND scope != 'toàn bộ'" else ""
        args.add("$expanded%")

        val sql = """
            SELECT id, old_ward_code, old_ward_name, old_alt_name, old_district_name,
                   old_province_name, new_ward_code, new_ward_name, new_province_code,
                   new_province_name, scope, is_recent_2026
            FROM mappings
            WHERE ($tokenWhere) $splitFilter
            ORDER BY
                CASE WHEN old_norm LIKE ? THEN 0 ELSE 1 END,
                is_recent_2026 DESC,
                old_ward_name ASC
            LIMIT $limit
        """.trimIndent()
        val out = mutableListOf<MappingEntry>()
        db.rawQuery(sql, args.toTypedArray()).use { c ->
            while (c.moveToNext()) {
                out.add(readMapping(c))
            }
        }
        return out
    }

    /**
     * Lists legacy wards that were split across multiple new wards (`scope != 'toàn bộ'`).
     */
    fun getSplitMappings(rawQuery: String = "", limit: Int = 50): List<MappingEntry> {
        val db = ensureCopiedAndOpen()
        val expanded = VnTextNormalizer.expandSegment(rawQuery)
        val tokens = expanded.split(' ').filter { it.isNotBlank() }.take(6)
        val args = mutableListOf<String>()
        val tokenClause = if (tokens.isEmpty()) {
            ""
        } else {
            val parts = tokens.map { t ->
                args.add("%$t%")
                args.add("%$t%")
                "(old_norm LIKE ? OR new_norm LIKE ?)"
            }
            "AND (${parts.joinToString(" AND ")})"
        }
        val sql = """
            SELECT id, old_ward_code, old_ward_name, old_alt_name, old_district_name,
                   old_province_name, new_ward_code, new_ward_name, new_province_code,
                   new_province_name, scope, is_recent_2026
            FROM mappings
            WHERE scope != 'toàn bộ' $tokenClause
            ORDER BY old_province_name ASC, old_district_name ASC, old_ward_name ASC
            LIMIT $limit
        """.trimIndent()
        val out = mutableListOf<MappingEntry>()
        db.rawQuery(sql, args.toTypedArray()).use { c ->
            while (c.moveToNext()) {
                out.add(readMapping(c))
            }
        }
        return out
    }

    /**
     * Converts a pasted multi-line chat list or batch table into new addresses line by line.
     */
    fun convertBatchAddresses(
        rawInput: String,
        copyMode: CopyFormatMode
    ): List<BatchConversionItem> {
        val lines = VnTextNormalizer.extractBatchLines(rawInput)
        return lines.mapIndexed { idx, line ->
            val parsed = parseAndConvertAddress(line)
            if (parsed != null && parsed.wards.isNotEmpty()) {
                val leadWard = parsed.wards.first()
                val formatted = VnTextNormalizer.formatWardAddress(
                    streetPrefix = parsed.streetPrefix,
                    wardName = leadWard.name,
                    provinceName = leadWard.provinceName,
                    postalCode = leadWard.postalCode,
                    mode = copyMode
                )
                val oldHint = parsed.mappings.firstOrNull()?.formatOldFull()
                    ?: leadWard.legacySummary
                val hasSplit = parsed.isMultiSplit || parsed.mappings.any { it.isSplitScope() }
                BatchConversionItem(
                    lineIndex = idx + 1,
                    rawLine = line,
                    convertedLine = formatted,
                    wardCode = leadWard.code,
                    provinceName = leadWard.provinceName,
                    postalCode = leadWard.postalCode,
                    oldHint = oldHint,
                    isSplitWarning = hasSplit,
                    matched = true
                )
            } else {
                val mapHit = searchMappings(line, splitOnly = false, limit = 1).firstOrNull()
                val wardHit = mapHit?.let { getWardByCode(it.newWardCode) }
                    ?: searchWards(line, limit = 1).firstOrNull()
                if (wardHit != null) {
                    val formatted = VnTextNormalizer.formatWardAddress(
                        streetPrefix = "",
                        wardName = wardHit.name,
                        provinceName = wardHit.provinceName,
                        postalCode = wardHit.postalCode,
                        mode = copyMode
                    )
                    BatchConversionItem(
                        lineIndex = idx + 1,
                        rawLine = line,
                        convertedLine = formatted,
                        wardCode = wardHit.code,
                        provinceName = wardHit.provinceName,
                        postalCode = wardHit.postalCode,
                        oldHint = mapHit?.formatOldFull() ?: wardHit.legacySummary,
                        isSplitWarning = mapHit?.isSplitScope() == true,
                        matched = true
                    )
                } else {
                    BatchConversionItem(
                        lineIndex = idx + 1,
                        rawLine = line,
                        convertedLine = line,
                        wardCode = null,
                        provinceName = "",
                        postalCode = "",
                        oldHint = "",
                        isSplitWarning = false,
                        matched = false
                    )
                }
            }
        }
    }

    /**
     * Parses a pasted multi-segment Vietnamese address (e.g. "Số 12 Nguyễn Văn Bảo, P.4, Q.Gò Vấp, TP.HCM")
     * keeping the leading street/house portion intact while matching the old/new administrative unit.
     */
    fun parseAndConvertAddress(rawInput: String): ParsedAddressResult? {
        val segments = VnTextNormalizer.splitAddressSegments(rawInput)
        if (segments.size < 2) return null

        val db = ensureCopiedAndOpen()
        val expandedSegs = segments.map { VnTextNormalizer.expandSegment(it) }

        var idx = expandedSegs.lastIndex
        var provinceFilter: String? = null
        var districtFilter: String? = null

        // 1. Check rightmost segment for legacy or new province
        val lastExpanded = expandedSegs[idx]
        if (lastExpanded.isNotEmpty() && matchesKnownProvince(db, lastExpanded)) {
            provinceFilter = VnTextNormalizer.stripNormalizedAdminPrefix(lastExpanded)
            idx--
        }

        // 2. Check next right segment for legacy district
        if (idx >= 0) {
            val candDist = expandedSegs[idx]
            if (candDist.isNotEmpty() && matchesKnownDistrict(db, candDist, provinceFilter)) {
                districtFilter = candDist
                idx--
            }
        }

        if (idx < 0) return null

        // 3. Try matching ward segment (or combining with previous if extra comma inside ward/street)
        val wardRawNorm = expandedSegs[idx]
        val wardStripped = VnTextNormalizer.stripNormalizedAdminPrefix(wardRawNorm)
        if (wardStripped.isEmpty()) return null

        val mappings = queryExactOrFuzzyMappings(db, wardRawNorm, wardStripped, districtFilter, provinceFilter)
        val wards = if (mappings.isEmpty()) {
            queryWardsBySegment(db, wardRawNorm, wardStripped, provinceFilter)
        } else {
            mappings.mapNotNull { getWardByCode(it.newWardCode) }.distinctBy { it.code }
        }

        if (mappings.isEmpty() && wards.isEmpty()) return null

        val keptStreet = if (idx > 0) segments.subList(0, idx).joinToString(", ") else ""
        val distinctTargets = (mappings.map { it.newWardCode } + wards.map { it.code }).distinct()

        return ParsedAddressResult(
            streetPrefix = keptStreet,
            mappings = mappings,
            wards = wards,
            isMultiSplit = distinctTargets.size > 1
        )
    }

    private fun getKnownProvinces(db: SQLiteDatabase): Set<String> {
        knownProvinceNorms?.let { return it }
        val set = HashSet<String>()
        db.rawQuery("SELECT name, full_name, legacy_provinces FROM provinces", null).use { c ->
            while (c.moveToNext()) {
                val n1 = VnTextNormalizer.normalize(c.getString(0))
                val n2 = VnTextNormalizer.normalize(c.getString(1))
                if (n1.isNotEmpty()) set.add(n1)
                if (n2.isNotEmpty()) {
                    set.add(n2)
                    set.add(VnTextNormalizer.stripNormalizedAdminPrefix(n2))
                }
                c.getString(2).split(',').forEach { leg ->
                    val nl = VnTextNormalizer.expandSegment(leg)
                    if (nl.isNotEmpty()) {
                        set.add(nl)
                        set.add(VnTextNormalizer.stripNormalizedAdminPrefix(nl))
                    }
                }
            }
        }
        db.rawQuery("SELECT DISTINCT old_province_name FROM mappings WHERE old_province_name != ''", null).use { c ->
            while (c.moveToNext()) {
                val np = VnTextNormalizer.expandSegment(c.getString(0))
                if (np.isNotEmpty()) {
                    set.add(np)
                    set.add(VnTextNormalizer.stripNormalizedAdminPrefix(np))
                }
            }
        }
        knownProvinceNorms = set
        return set
    }

    private fun getKnownDistricts(db: SQLiteDatabase): Set<String> {
        knownDistrictNorms?.let { return it }
        val set = HashSet<String>()
        db.rawQuery("SELECT DISTINCT old_district_name FROM mappings WHERE old_district_name != ''", null).use { c ->
            while (c.moveToNext()) {
                val nd = VnTextNormalizer.normalize(c.getString(0))
                if (nd.isNotEmpty()) {
                    set.add(nd)
                    val stripped = VnTextNormalizer.stripNormalizedAdminPrefix(nd)
                    if (stripped.length >= 2 || stripped.all { it.isDigit() }) {
                        set.add(stripped)
                    }
                }
            }
        }
        knownDistrictNorms = set
        return set
    }

    private fun matchesKnownProvince(db: SQLiteDatabase, rawExpanded: String): Boolean {
        val provinces = getKnownProvinces(db)
        val stripped = VnTextNormalizer.stripNormalizedAdminPrefix(rawExpanded)
        return rawExpanded in provinces || (stripped.isNotEmpty() && stripped in provinces)
    }

    private fun matchesKnownDistrict(
        db: SQLiteDatabase,
        rawExpanded: String,
        @Suppress("UNUSED_PARAMETER") provinceFilter: String?
    ): Boolean {
        val districts = getKnownDistricts(db)
        val stripped = VnTextNormalizer.stripNormalizedAdminPrefix(rawExpanded)
        return rawExpanded in districts || (stripped.isNotEmpty() && stripped in districts)
    }

    private fun queryExactOrFuzzyMappings(
        db: SQLiteDatabase,
        wardNorm: String,
        wardStripped: String,
        districtNorm: String?,
        provinceNorm: String?
    ): List<MappingEntry> {
        val clauses = mutableListOf("(' ' || old_norm || ' ') LIKE ?")
        val args = mutableListOf("% $wardNorm %")
        if (districtNorm != null) {
            val dStrip = VnTextNormalizer.stripNormalizedAdminPrefix(districtNorm)
            clauses.add("(' ' || old_norm || ' ') LIKE ?")
            args.add("% $dStrip %")
        }
        if (provinceNorm != null) {
            clauses.add("old_norm LIKE ?")
            args.add("%$provinceNorm%")
        }

        val sql = """
            SELECT id, old_ward_code, old_ward_name, old_alt_name, old_district_name,
                   old_province_name, new_ward_code, new_ward_name, new_province_code,
                   new_province_name, scope, is_recent_2026
            FROM mappings
            WHERE ${clauses.joinToString(" AND ")}
            ORDER BY is_recent_2026 DESC, LENGTH(old_ward_name) ASC
            LIMIT 12
        """.trimIndent()
        val exactHits = mutableListOf<MappingEntry>()
        db.rawQuery(sql, args.toTypedArray()).use { c ->
            while (c.moveToNext()) {
                val m = readMapping(c)
                val normOldWard = VnTextNormalizer.normalize(m.oldWardName)
                val normOldStripped = VnTextNormalizer.stripNormalizedAdminPrefix(normOldWard)
                if (normOldWard == wardNorm || normOldStripped == wardStripped) {
                    exactHits.add(m)
                }
            }
        }
        if (exactHits.isNotEmpty()) return exactHits

        // Fallback to word-boundary stripped ward token when prefix differs (e.g. "Phuong" vs "Xa")
        val fallbackClauses = mutableListOf("(' ' || old_norm || ' ') LIKE ?")
        val fallbackArgs = mutableListOf("% $wardStripped %")
        if (districtNorm != null) {
            fallbackClauses.add("(' ' || old_norm || ' ') LIKE ?")
            fallbackArgs.add("% ${VnTextNormalizer.stripNormalizedAdminPrefix(districtNorm)} %")
        }
        if (provinceNorm != null) {
            fallbackClauses.add("old_norm LIKE ?")
            fallbackArgs.add("%$provinceNorm%")
        }
        val fbSql = """
            SELECT id, old_ward_code, old_ward_name, old_alt_name, old_district_name,
                   old_province_name, new_ward_code, new_ward_name, new_province_code,
                   new_province_name, scope, is_recent_2026
            FROM mappings
            WHERE ${fallbackClauses.joinToString(" AND ")}
            ORDER BY is_recent_2026 DESC, LENGTH(old_ward_name) ASC
            LIMIT 10
        """.trimIndent()
        val boundaryRegex = Regex("\\b${Regex.escape(wardStripped)}\\b")
        val out = mutableListOf<MappingEntry>()
        db.rawQuery(fbSql, fallbackArgs.toTypedArray()).use { c ->
            while (c.moveToNext()) {
                val m = readMapping(c)
                val normOld = VnTextNormalizer.normalize(m.oldWardName)
                if (boundaryRegex.containsMatchIn(normOld)) {
                    out.add(m)
                }
            }
        }
        return out
    }

    private fun queryWardsBySegment(
        db: SQLiteDatabase,
        wardNorm: String,
        wardStripped: String,
        provinceNorm: String?
    ): List<WardUnit> {
        val clauses = mutableListOf("search_norm LIKE ?")
        val args = mutableListOf("%$wardStripped%")
        if (provinceNorm != null) {
            clauses.add("search_norm LIKE ?")
            args.add("%$provinceNorm%")
        }
        val sql = """
            SELECT code, province_code, province_name, name, short_name, type,
                   postal_code, area_km2, population, resolution, legacy_summary,
                   legacy_count, center_lat, center_lon
            FROM wards
            WHERE ${clauses.joinToString(" AND ")}
            ORDER BY CASE WHEN search_norm LIKE ? || '%' THEN 0 ELSE 1 END, short_name ASC
            LIMIT 8
        """.trimIndent()
        args.add(wardNorm)
        val out = mutableListOf<WardUnit>()
        db.rawQuery(sql, args.toTypedArray()).use { c ->
            while (c.moveToNext()) {
                out.add(readWard(c))
            }
        }
        return out
    }

    /**
     * 100% Offline GPS -> Ward match using B-Tree bounding box index + compressed polygon ray-casting.
     * Falls back to nearest centroid within 15km if coordinates sit on a river/border/coastline.
     */
    fun findWardByGps(lat: Double, lon: Double): GpsLookupResult? {
        val db = ensureCopiedAndOpen()
        val latStr = lat.toString()
        val lonStr = lon.toString()
        db.rawQuery(
            """
            SELECT w.code, w.province_code, w.province_name, w.name, w.short_name, w.type,
                   w.postal_code, w.area_km2, w.population, w.resolution, w.legacy_summary,
                   w.legacy_count, w.center_lat, w.center_lon, p.geom_zlib
            FROM wards w
            JOIN ward_polygons p ON w.code = p.ward_code
            WHERE w.min_lat <= ? AND w.max_lat >= ? AND w.min_lon <= ? AND w.max_lon >= ?
            """.trimIndent(),
            arrayOf(latStr, latStr, lonStr, lonStr)
        ).use { c ->
            while (c.moveToNext()) {
                val ward = readWard(c)
                val blob = c.getBlob(14)
                if (SpatialGeometry.pointInPolygonBlob(lat, lon, blob)) {
                    return GpsLookupResult(
                        ward = ward,
                        isExactPolygonHit = true,
                        distanceKm = 0.0,
                        latitude = lat,
                        longitude = lon
                    )
                }
            }
        }

        // Nearest centroid fallback within ~25 km bounding window
        val delta = 0.25
        var bestWard: WardUnit? = null
        var bestDist = Double.MAX_VALUE
        db.rawQuery(
            """
            SELECT code, province_code, province_name, name, short_name, type,
                   postal_code, area_km2, population, resolution, legacy_summary,
                   legacy_count, center_lat, center_lon
            FROM wards
            WHERE center_lat BETWEEN ? AND ? AND center_lon BETWEEN ? AND ?
            """.trimIndent(),
            arrayOf(
                (lat - delta).toString(),
                (lat + delta).toString(),
                (lon - delta).toString(),
                (lon + delta).toString()
            )
        ).use { c ->
            while (c.moveToNext()) {
                val ward = readWard(c)
                val dist = SpatialGeometry.haversineDistanceKm(lat, lon, ward.centerLat, ward.centerLon)
                if (dist < bestDist) {
                    bestDist = dist
                    bestWard = ward
                }
            }
        }
        val winner = bestWard
        return if (winner != null && bestDist <= 15.0) {
            GpsLookupResult(
                ward = winner,
                isExactPolygonHit = false,
                distanceKm = bestDist,
                latitude = lat,
                longitude = lon
            )
        } else {
            null
        }
    }

    private fun readProvince(c: Cursor) = ProvinceUnit(
        code = c.getString(0),
        name = c.getString(1),
        fullName = c.getString(2),
        type = c.getString(3),
        wardCount = c.getInt(4),
        postalPrefix = c.getString(5),
        legacyProvinces = c.getString(6),
        isMerged = c.getInt(7) == 1,
        centerLat = c.getDouble(8),
        centerLon = c.getDouble(9)
    )

    private fun readWard(c: Cursor) = WardUnit(
        code = c.getString(0),
        provinceCode = c.getString(1),
        provinceName = c.getString(2),
        name = c.getString(3),
        shortName = c.getString(4),
        type = c.getString(5),
        postalCode = c.getString(6),
        areaKm2 = c.getDouble(7),
        population = c.getLong(8),
        resolution = c.getString(9),
        legacySummary = c.getString(10),
        legacyCount = c.getInt(11),
        centerLat = c.getDouble(12),
        centerLon = c.getDouble(13)
    )

    private fun readMapping(c: Cursor) = MappingEntry(
        id = c.getLong(0),
        oldWardCode = c.getString(1),
        oldWardName = c.getString(2),
        oldAltName = c.getString(3),
        oldDistrictName = c.getString(4),
        oldProvinceName = c.getString(5),
        newWardCode = c.getString(6),
        newWardName = c.getString(7),
        newProvinceCode = c.getString(8),
        newProvinceName = c.getString(9),
        scope = c.getString(10),
        isRecent2026 = c.getInt(11) == 1
    )

    companion object {
        private const val DB_NAME = "diachi_vn.db"
        private const val OTA_DB_NAME = "diachi_vn_ota.db"
        private const val EXPECTED_DB_VERSION = "2026.09.20-v2"

        internal fun compareVersions(a: String, b: String): Int {
            if (a == b) return 0
            if (a.isBlank()) return -1
            if (b.isBlank()) return 1
            return a.compareTo(b)
        }
    }
}
