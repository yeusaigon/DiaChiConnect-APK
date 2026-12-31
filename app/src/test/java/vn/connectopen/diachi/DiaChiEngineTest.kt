package vn.connectopen.diachi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.connectopen.diachi.data.ContextCopyTemplate
import vn.connectopen.diachi.data.CopyFormatMode
import vn.connectopen.diachi.data.GitHubUpdateChecker
import vn.connectopen.diachi.domain.SpatialGeometry
import vn.connectopen.diachi.domain.VnTextNormalizer
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.Deflater

class DiaChiEngineTest {

    @Test
    fun normalizeStripsVietnameseDiacriticsAndHandlesD() {
        assertEquals("phuong hanh thong", VnTextNormalizer.normalize("Phường Hạnh Thông"))
        assertEquals("dac khu dao phu quy", VnTextNormalizer.normalize("Đặc khu Đảo Phú Quý"))
        assertEquals("thanh pho ho chi minh", VnTextNormalizer.normalize("Thành phố Hồ Chí Minh"))
    }

    @Test
    fun expandSegmentHandlesCommonAbbreviations() {
        assertEquals("ho chi minh", VnTextNormalizer.expandSegment("TP.HCM"))
        assertEquals("ho chi minh", VnTextNormalizer.expandSegment("TPHCM"))
        assertEquals("ha noi", VnTextNormalizer.expandSegment("HN"))
        assertEquals("quan 1", VnTextNormalizer.expandSegment("Q.1"))
        assertEquals("quan 10", VnTextNormalizer.expandSegment("Q10"))
        assertEquals("phuong 4", VnTextNormalizer.expandSegment("P.4"))
        assertEquals("phuong ben nghe", VnTextNormalizer.expandSegment("P. Bến Nghé"))
        assertEquals("quan go vap", VnTextNormalizer.expandSegment("Q. Gò Vấp"))
    }

    @Test
    fun formatWardAddressSupportsAllModes() {
        val full = VnTextNormalizer.formatWardAddress(
            streetPrefix = "12 Nguyễn Văn Bảo",
            wardName = "Phường Hạnh Thông",
            provinceName = "Thành phố Hồ Chí Minh",
            postalCode = "71423",
            mode = CopyFormatMode.FULL
        )
        assertEquals("12 Nguyễn Văn Bảo, Phường Hạnh Thông, Thành phố Hồ Chí Minh", full)

        val short = VnTextNormalizer.formatWardAddress(
            streetPrefix = "12 Nguyễn Văn Bảo",
            wardName = "Phường Hạnh Thông",
            provinceName = "Thành phố Hồ Chí Minh",
            postalCode = "71423",
            mode = CopyFormatMode.SHORT
        )
        assertEquals("12 Nguyễn Văn Bảo, Hạnh Thông, Hồ Chí Minh", short)

        val postal = VnTextNormalizer.formatWardAddress(
            streetPrefix = "",
            wardName = "Phường Ba Đình",
            provinceName = "Thành phố Hà Nội",
            postalCode = "11120",
            mode = CopyFormatMode.WITH_POSTAL
        )
        assertEquals("Phường Ba Đình, Thành phố Hà Nội (11120)", postal)
    }

    @Test
    fun spatialGeometryPointInCompressedPolygonWorksAccurately() {
        // Build a square polygon around IUH Go Vap: lon [106.680..106.695], lat [10.815..10.830]
        val pts = listOf(
            106.680 to 10.815,
            106.695 to 10.815,
            106.695 to 10.830,
            106.680 to 10.830
        )
        val rawBuf = ByteBuffer.allocate(2 + 4 + pts.size * 8).order(ByteOrder.LITTLE_ENDIAN)
        rawBuf.putShort(1) // 1 ring
        rawBuf.putInt(pts.size)
        for ((lon, lat) in pts) {
            rawBuf.putInt((lon * 100_000).toInt())
            rawBuf.putInt((lat * 100_000).toInt())
        }
        val deflater = Deflater()
        deflater.setInput(rawBuf.array())
        deflater.finish()
        val out = ByteArrayOutputStream()
        val tmp = ByteArray(256)
        while (!deflater.finished()) {
            val n = deflater.deflate(tmp)
            out.write(tmp, 0, n)
        }
        deflater.end()
        val blob = out.toByteArray()

        assertTrue(SpatialGeometry.pointInPolygonBlob(10.8222, 106.6875, blob))
        assertFalse(SpatialGeometry.pointInPolygonBlob(10.7798, 106.6990, blob))
    }

    @Test
    fun haversineDistanceMatchesKnownSeparation() {
        // HCMC center to Hanoi center ~1130-1160 km
        val km = SpatialGeometry.haversineDistanceKm(10.7769, 106.7009, 21.0285, 105.8542)
        assertTrue("Expected ~1140 km, got $km", km in 1100.0..1180.0)
    }

    @Test
    fun githubUpdateCheckerParsesAndSanitizesProperly() {
        assertTrue(GitHubUpdateChecker.isNewerVersion("1.1.0", "1.0.0"))
        assertFalse(GitHubUpdateChecker.isNewerVersion("1.0.0", "1.0.0"))
        assertEquals(
            "v1.2.0",
            GitHubUpdateChecker.extractTagFromLocationUrl(
                "https://github.com/yeusaigon/DiaChiConnect-APK/releases/tag/v1.2.0"
            )
        )
        val json = """
            {
              "tag_name": "v1.1.0",
              "draft": false,
              "prerelease": false,
              "html_url": "https://github.com/yeusaigon/DiaChiConnect-APK/releases/tag/v1.1.0",
              "body": "## Release\n- **Cập nhật** dữ liệu 34 tỉnh\n- SHA-256: abc123\n- Sửa `MainActivity.kt` lỗi UI\n- Tối ưu tra cứu offline",
              "assets": [
                {"name": "DiaChi-Connect_2026-12-31_v1.1.0_release.apk", "browser_download_url": "https://github.com/yeusaigon/DiaChiConnect-APK/releases/download/v1.1.0/app.apk"}
              ]
            }
        """.trimIndent()
        val parsed = GitHubUpdateChecker.parseReleaseJson(json, "1.0.0")
        assertNotNull(parsed)
        assertEquals("1.1.0", parsed!!.latestVersion)
        assertFalse(parsed.releaseNotes.contains("SHA-256"))
        assertFalse(parsed.releaseNotes.contains(".kt"))
        assertFalse(parsed.releaseNotes.contains("**"))
        assertNull(GitHubUpdateChecker.parseReleaseJson(json, "1.1.0"))
    }

    @Test
    fun extractBatchLinesCleansPrefixesAndBullets() {
        val raw = """
            1. Phường 4, Quận Gò Vấp, TP.HCM
            - Xã Hòa Khánh Đông, Đức Hòa
            • Cống Vị, Ba Đình, HN
            
        """.trimIndent()
        val lines = VnTextNormalizer.extractBatchLines(raw)
        assertEquals(3, lines.size)
        assertEquals("Phường 4, Quận Gò Vấp, TP.HCM", lines[0])
        assertEquals("Xã Hòa Khánh Đông, Đức Hòa", lines[1])
        assertEquals("Cống Vị, Ba Đình, HN", lines[2])
    }

    @Test
    fun formatContextualCopySupportsFormVneidAndShipping() {
        val form = VnTextNormalizer.formatContextualCopy(
            streetPrefix = "12 Nguyễn Văn Bảo",
            wardName = "Phường Hạnh Thông",
            provinceName = "Thành phố Hồ Chí Minh",
            postalCode = "71423",
            oldHint = "Phường 4, Quận Gò Vấp",
            template = ContextCopyTemplate.FORM_VNEID,
            baseMode = CopyFormatMode.FULL
        )
        assertTrue(form.contains("Tỉnh/Thành phố: Thành phố Hồ Chí Minh"))
        assertTrue(form.contains("Phường/Xã/Đặc khu: Phường Hạnh Thông"))
        assertTrue(form.contains("Mã bưu chính: 71423"))

        val ship = VnTextNormalizer.formatContextualCopy(
            streetPrefix = "",
            wardName = "Phường Hạnh Thông",
            provinceName = "Thành phố Hồ Chí Minh",
            postalCode = "71423",
            oldHint = "Phường 4, Quận Gò Vấp",
            template = ContextCopyTemplate.SHIP_COMPARE,
            baseMode = CopyFormatMode.FULL
        )
        assertEquals("Phường Hạnh Thông, Thành phố Hồ Chí Minh (trước sáp nhập: Phường 4, Quận Gò Vấp) · Mã BC: 71423", ship)
    }

    @Test
    fun dataManifestParserChecksVersionAndFields() {
        val manifestJson = """
            {
              "db_version": "2026.10.01-v3",
              "law_date": "01/10/2026",
              "db_url": "https://github.com/yeusaigon/DiaChiConnect-APK/releases/download/data-latest/diachi_vn.db.gz",
              "sha256": "deadbeef1234",
              "size_bytes": 1200500,
              "notes": "Bổ sung điều chỉnh 3 xã"
            }
        """.trimIndent()
        val newer = GitHubUpdateChecker.parseDataManifestJson(manifestJson, "2026.09.20-v2")
        assertNotNull(newer)
        assertEquals("2026.10.01-v3", newer!!.dbVersion)
        assertEquals("deadbeef1234", newer.sha256)
        assertNull(GitHubUpdateChecker.parseDataManifestJson(manifestJson, "2026.10.01-v3"))
    }
}
