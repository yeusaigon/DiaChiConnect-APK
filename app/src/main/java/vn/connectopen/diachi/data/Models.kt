package vn.connectopen.diachi.data

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class CopyFormatMode { FULL, SHORT, WITH_POSTAL }

enum class ContextCopyTemplate { STANDARD, FORM_VNEID, SHIP_COMPARE }

enum class SearchFilterMode { ALL, OLD_TO_NEW, NEW_UNITS, SPLIT_ONLY }

data class DatabaseMeta(
    val dbVersion: String,
    val lawDate: String,
    val provinceCount: Int,
    val wardCount: Int,
    val mappingCount: Int
)

data class ProvinceUnit(
    val code: String,
    val name: String,
    val fullName: String,
    val type: String,
    val wardCount: Int,
    val postalPrefix: String,
    val legacyProvinces: String,
    val isMerged: Boolean,
    val centerLat: Double,
    val centerLon: Double
)

data class WardUnit(
    val code: String,
    val provinceCode: String,
    val provinceName: String,
    val name: String,
    val shortName: String,
    val type: String,
    val postalCode: String,
    val areaKm2: Double,
    val population: Long,
    val resolution: String,
    val legacySummary: String,
    val legacyCount: Int,
    val centerLat: Double,
    val centerLon: Double
)

data class MappingEntry(
    val id: Long,
    val oldWardCode: String,
    val oldWardName: String,
    val oldAltName: String,
    val oldDistrictName: String,
    val oldProvinceName: String,
    val newWardCode: String,
    val newWardName: String,
    val newProvinceCode: String,
    val newProvinceName: String,
    val scope: String,
    val isRecent2026: Boolean
) {
    fun formatOldFull(): String {
        val parts = listOf(oldWardName, oldDistrictName, oldProvinceName).filter { it.isNotBlank() }
        return parts.joinToString(", ")
    }

    fun isSplitScope(): Boolean =
        scope.isNotBlank() && !scope.equals("toàn bộ", ignoreCase = true)
}

data class LegacyProvinceSummary(
    val name: String,
    val districtCount: Int,
    val wardCount: Int,
    val targetProvinces: List<String>
)

data class LegacyDistrictSummary(
    val oldProvinceName: String,
    val districtName: String,
    val wardCount: Int
)

data class PinnedAddress(
    val id: String,
    val label: String,
    val streetNote: String,
    val wardCode: String,
    val wardName: String,
    val provinceName: String,
    val postalCode: String,
    val oldAddressHint: String,
    val centerLat: Double,
    val centerLon: Double,
    val createdAtMillis: Long
)

data class ParsedAddressResult(
    val streetPrefix: String,
    val mappings: List<MappingEntry>,
    val wards: List<WardUnit>,
    val isMultiSplit: Boolean
)

data class BatchConversionItem(
    val lineIndex: Int,
    val rawLine: String,
    val convertedLine: String,
    val wardCode: String?,
    val provinceName: String,
    val postalCode: String,
    val oldHint: String,
    val isSplitWarning: Boolean,
    val matched: Boolean
)

data class QrAddressPayload(
    val title: String,
    val wardCode: String,
    val wardName: String,
    val provinceName: String,
    val postalCode: String,
    val streetNote: String,
    val oldHint: String
)

data class GpsLookupResult(
    val ward: WardUnit,
    val isExactPolygonHit: Boolean,
    val distanceKm: Double,
    val latitude: Double,
    val longitude: Double
)

data class DataManifestInfo(
    val dbVersion: String,
    val lawDate: String,
    val dbDownloadUrl: String,
    val sha256: String,
    val sizeBytes: Long,
    val notes: String
)

sealed class DataSyncOutcome {
    data class UpToDate(val currentDbVersion: String) : DataSyncOutcome()
    data class Updated(val newMeta: DatabaseMeta, val notes: String) : DataSyncOutcome()
    data class Error(val reason: String) : DataSyncOutcome()
}
