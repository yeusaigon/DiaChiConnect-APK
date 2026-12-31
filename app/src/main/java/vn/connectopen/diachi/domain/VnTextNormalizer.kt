package vn.connectopen.diachi.domain

import vn.connectopen.diachi.data.ContextCopyTemplate
import vn.connectopen.diachi.data.CopyFormatMode
import java.text.Normalizer
import java.util.Locale

/**
 * Pure Kotlin Vietnamese address normalization, abbreviation expansion,
 * batch line splitting, and contextual copy formatting (100% unit-testable).
 */
object VnTextNormalizer {

    private val NON_ALNUM_REGEX = Regex("[^a-z0-9\\s]")
    private val MULTI_SPACE_REGEX = Regex("\\s+")
    private val DIACRITICS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val ADMIN_PREFIX_REGEX = Regex(
        "^(phuong|xa|thi tran|dac khu|quan|huyen|thi xa|thanh pho|tinh)\\s+"
    )
    private val DISPLAY_WARD_PREFIX_REGEX = Regex("^(Phường|Xã|Thị trấn|Đặc khu)\\s+")
    private val DISPLAY_PROV_PREFIX_REGEX = Regex("^(Thành phố|Tỉnh)\\s+")
    private val BATCH_BULLET_PREFIX_REGEX = Regex("^(\\d+[.)]|[-•*+])\\s*")

    private val PROVINCE_ALIASES = mapOf(
        "hcm" to "ho chi minh",
        "tphcm" to "ho chi minh",
        "tp hcm" to "ho chi minh",
        "sai gon" to "ho chi minh",
        "saigon" to "ho chi minh",
        "sg" to "ho chi minh",
        "hn" to "ha noi",
        "tphn" to "ha noi",
        "dn" to "da nang",
        "hp" to "hai phong",
        "ct" to "can tho",
        "brvt" to "ba ria vung tau",
        "br vt" to "ba ria vung tau",
        "vung tau" to "ba ria vung tau",
        "tth" to "thua thien hue",
        "hue" to "hue",
        "daklak" to "dak lak",
        "dac lac" to "dak lak",
        "dac nong" to "dak nong",
        "daknong" to "dak nong",
        "binh duong" to "binh duong",
        "dong nai" to "dong nai",
        "phu quoc" to "phu quoc",
        "nha trang" to "nha trang",
        "da lat" to "da lat",
        "dalat" to "da lat"
    )

    fun normalize(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val replacedD = raw.replace('đ', 'd').replace('Đ', 'd')
        val decomposed = Normalizer.normalize(replacedD, Normalizer.Form.NFD)
        val noMarks = DIACRITICS_REGEX.replace(decomposed, "")
        val clean = NON_ALNUM_REGEX.replace(noMarks.lowercase(Locale.ROOT), " ")
        return MULTI_SPACE_REGEX.replace(clean, " ").trim()
    }

    /**
     * Expands common Vietnamese shorthand (P.4, Q.1, Q1, TP.HCM, TX., TT.) into normalized tokens.
     */
    fun expandSegment(rawSegment: String): String {
        var norm = normalize(rawSegment)
        if (norm.isEmpty()) return ""

        // Handle glued prefixes like q1 -> quan 1, p4 -> phuong 4, x2 -> xa 2
        norm = norm
            .replace(Regex("\\bq\\s*(\\d+)\\b"), "quan $1")
            .replace(Regex("\\bp\\s*(\\d+)\\b"), "phuong $1")
            .replace(Regex("\\bp\\s+([a-z])"), "phuong $1")
            .replace(Regex("\\bx\\s+([a-z])"), "xa $1")
            .replace(Regex("\\bq\\s+([a-z])"), "quan $1")
            .replace(Regex("\\bh\\s+([a-z])"), "huyen $1")
            .replace(Regex("\\btx\\s+([a-z])"), "thi xa $1")
            .replace(Regex("\\btt\\s+([a-z])"), "thi tran $1")
            .replace(Regex("\\btp\\s+hcm\\b"), "ho chi minh")
            .replace(Regex("\\btp\\s+([a-z])"), "thanh pho $1")

        val alias = PROVINCE_ALIASES[norm]
        if (alias != null) return alias

        // Replace trailing or standalone abbreviations inside mixed text
        return norm
            .replace(Regex("\\btphcm\\b"), "ho chi minh")
            .replace(Regex("\\btp hcm\\b"), "ho chi minh")
            .replace(Regex("\\bhcm\\b"), "ho chi minh")
            .replace(Regex("\\bbrvt\\b"), "ba ria vung tau")
            .replace(Regex("\\btth\\b"), "thua thien hue")
            .replace(Regex("\\bsai gon\\b"), "ho chi minh")
            .replace(Regex("\\bdalat\\b"), "da lat")
            .replace(Regex("\\bdaklak\\b"), "dak lak")
    }

    fun stripNormalizedAdminPrefix(norm: String): String =
        norm.replace(ADMIN_PREFIX_REGEX, "").trim()

    fun stripDisplayWardPrefix(wardName: String): String =
        wardName.replace(DISPLAY_WARD_PREFIX_REGEX, "").trim()

    fun stripDisplayProvincePrefix(provinceName: String): String =
        provinceName.replace(DISPLAY_PROV_PREFIX_REGEX, "").trim()

    fun formatWardAddress(
        streetPrefix: String,
        wardName: String,
        provinceName: String,
        postalCode: String,
        mode: CopyFormatMode
    ): String {
        val cleanStreet = streetPrefix.trim().trimEnd(',')
        val core = when (mode) {
            CopyFormatMode.FULL -> "$wardName, $provinceName"
            CopyFormatMode.SHORT ->
                "${stripDisplayWardPrefix(wardName)}, ${stripDisplayProvincePrefix(provinceName)}"
            CopyFormatMode.WITH_POSTAL ->
                if (postalCode.isNotBlank()) "$wardName, $provinceName ($postalCode)"
                else "$wardName, $provinceName"
        }
        return if (cleanStreet.isNotEmpty()) "$cleanStreet, $core" else core
    }

    /**
     * Produces structured copy output tailored to everyday contexts (Standard, VNeID/Form, Ship Compare).
     */
    fun formatContextualCopy(
        streetPrefix: String,
        wardName: String,
        provinceName: String,
        postalCode: String,
        oldHint: String,
        template: ContextCopyTemplate,
        baseMode: CopyFormatMode
    ): String {
        val standard = formatWardAddress(streetPrefix, wardName, provinceName, postalCode, baseMode)
        return when (template) {
            ContextCopyTemplate.STANDARD -> standard
            ContextCopyTemplate.FORM_VNEID -> buildString {
                if (streetPrefix.isNotBlank()) {
                    append("Địa chỉ chi tiết: ").append(streetPrefix.trim().trimEnd(',')).append('\n')
                }
                append("Tỉnh/Thành phố: ").append(provinceName).append('\n')
                append("Phường/Xã/Đặc khu: ").append(wardName)
                if (postalCode.isNotBlank()) {
                    append("\nMã bưu chính: ").append(postalCode)
                }
            }
            ContextCopyTemplate.SHIP_COMPARE -> buildString {
                append(standard)
                if (oldHint.isNotBlank()) {
                    append(" (trước sáp nhập: ").append(oldHint.trim()).append(")")
                }
                if (postalCode.isNotBlank() && !standard.contains(postalCode)) {
                    append(" · Mã BC: ").append(postalCode)
                }
            }
        }
    }

    fun splitAddressSegments(rawInput: String): List<String> =
        rawInput.split(',', ';', '\n')
            .map { it.trim() }
            .filter { it.isNotEmpty() }

    /**
     * Splits pasted chat messages or Excel/text lists into clean address lines for batch conversion.
     */
    fun extractBatchLines(rawInput: String, maxLines: Int = 25): List<String> =
        rawInput.lineSequence()
            .map { BATCH_BULLET_PREFIX_REGEX.replace(it.trim(), "").trim() }
            .filter { it.length >= 2 }
            .take(maxLines)
            .toList()
}
