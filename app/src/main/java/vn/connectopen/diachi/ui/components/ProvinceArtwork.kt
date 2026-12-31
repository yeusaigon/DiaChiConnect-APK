package vn.connectopen.diachi.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class LandmarkMotif {
    TOWER_LAKE,
    SKYLINE_CITY,
    ARCH_BRIDGE,
    KARST_BAY,
    HIGHLAND_PEAK,
    WATERFALL_TERRACE,
    HIGHLAND_RONG,
    DELTA_HORIZON
}

data class ProvinceVisualSpec(
    val skyStart: Color,
    val skyEnd: Color,
    val accent: Color,
    val motif: LandmarkMotif,
    val landmarkLabel: String
)

private val DEFAULT_VISUAL = ProvinceVisualSpec(
    skyStart = Color(0xFF38BDF8),
    skyEnd = Color(0xFF0284C7),
    accent = Color(0xFFFDE047),
    motif = LandmarkMotif.KARST_BAY,
    landmarkLabel = "Việt Nam"
)

private val PROVINCE_VISUAL_MAP: Map<String, ProvinceVisualSpec> = mapOf(
    "01" to ProvinceVisualSpec(Color(0xFFFB923C), Color(0xFFE11D48), Color(0xFFFEF08A), LandmarkMotif.TOWER_LAKE, "Tháp Rùa"),
    "04" to ProvinceVisualSpec(Color(0xFF2DD4BF), Color(0xFF0E7490), Color(0xFFCCFBF1), LandmarkMotif.WATERFALL_TERRACE, "Bản Giốc"),
    "08" to ProvinceVisualSpec(Color(0xFF34D399), Color(0xFF047857), Color(0xFFFDE68A), LandmarkMotif.HIGHLAND_PEAK, "Lũng Cú"),
    "11" to ProvinceVisualSpec(Color(0xFFF59E0B), Color(0xFFB45309), Color(0xFFFEF3C7), LandmarkMotif.HIGHLAND_PEAK, "Đồi A1"),
    "12" to ProvinceVisualSpec(Color(0xFF38BDF8), Color(0xFF1D4ED8), Color(0xFFE0F2FE), LandmarkMotif.HIGHLAND_PEAK, "Pu Si Lung"),
    "14" to ProvinceVisualSpec(Color(0xFF4ADE80), Color(0xFF15803D), Color(0xFFDCFCE7), LandmarkMotif.WATERFALL_TERRACE, "Mộc Châu"),
    "15" to ProvinceVisualSpec(Color(0xFF60A5FA), Color(0xFF4338CA), Color(0xFFFDE047), LandmarkMotif.HIGHLAND_PEAK, "Fansipan"),
    "19" to ProvinceVisualSpec(Color(0xFF10B981), Color(0xFF0F766E), Color(0xFFD1FAE5), LandmarkMotif.WATERFALL_TERRACE, "Tân Cương"),
    "20" to ProvinceVisualSpec(Color(0xFFF97316), Color(0xFFC2410C), Color(0xFFFFEDD5), LandmarkMotif.HIGHLAND_PEAK, "Chi Lăng"),
    "22" to ProvinceVisualSpec(Color(0xFF0EA5E9), Color(0xFF0369A1), Color(0xFFBAE6FD), LandmarkMotif.KARST_BAY, "Hạ Long"),
    "24" to ProvinceVisualSpec(Color(0xFFA855F7), Color(0xFF6D28D9), Color(0xFFFDE68A), LandmarkMotif.TOWER_LAKE, "Quan họ"),
    "25" to ProvinceVisualSpec(Color(0xFF14B8A6), Color(0xFF065F46), Color(0xFFFCD34D), LandmarkMotif.WATERFALL_TERRACE, "Đền Hùng"),
    "31" to ProvinceVisualSpec(Color(0xFFEF4444), Color(0xFFB91C1C), Color(0xFFFEE2E2), LandmarkMotif.ARCH_BRIDGE, "Hoa phượng"),
    "33" to ProvinceVisualSpec(Color(0xFFF59E0B), Color(0xFFD97706), Color(0xFFFEF3C7), LandmarkMotif.DELTA_HORIZON, "Phố Hiến"),
    "37" to ProvinceVisualSpec(Color(0xFF10B981), Color(0xFF0E7490), Color(0xFFFEF08A), LandmarkMotif.KARST_BAY, "Tràng An"),
    "38" to ProvinceVisualSpec(Color(0xFF06B6D4), Color(0xFF1D4ED8), Color(0xFFE0F2FE), LandmarkMotif.ARCH_BRIDGE, "Hàm Rồng"),
    "40" to ProvinceVisualSpec(Color(0xFFFB7185), Color(0xFFBE123C), Color(0xFFFDE68A), LandmarkMotif.DELTA_HORIZON, "Làng Sen"),
    "42" to ProvinceVisualSpec(Color(0xFF22C55E), Color(0xFF0F766E), Color(0xFFECFDF5), LandmarkMotif.DELTA_HORIZON, "Hồng Lĩnh"),
    "44" to ProvinceVisualSpec(Color(0xFF0284C7), Color(0xFF1E3A8A), Color(0xFFBAE6FD), LandmarkMotif.ARCH_BRIDGE, "Phong Nha"),
    "46" to ProvinceVisualSpec(Color(0xFFA855F7), Color(0xFF4338CA), Color(0xFFF59E0B), LandmarkMotif.TOWER_LAKE, "Ngọ Môn"),
    "48" to ProvinceVisualSpec(Color(0xFF06B6D4), Color(0xFF7C3AED), Color(0xFFFBBF24), LandmarkMotif.ARCH_BRIDGE, "Cầu Rồng"),
    "51" to ProvinceVisualSpec(Color(0xFF0EA5E9), Color(0xFF0E7490), Color(0xFFFDE047), LandmarkMotif.KARST_BAY, "Lý Sơn"),
    "52" to ProvinceVisualSpec(Color(0xFFD97706), Color(0xFF9A3412), Color(0xFFFDE68A), LandmarkMotif.HIGHLAND_RONG, "Nhà Rông"),
    "56" to ProvinceVisualSpec(Color(0xFF06B6D4), Color(0xFF0284C7), Color(0xFFFF8A1E), LandmarkMotif.TOWER_LAKE, "Trầm Hương"),
    "66" to ProvinceVisualSpec(Color(0xFFEA580C), Color(0xFF7C2D12), Color(0xFFFED7AA), LandmarkMotif.HIGHLAND_RONG, "Buôn Ma Thuột"),
    "68" to ProvinceVisualSpec(Color(0xFF8B5CF6), Color(0xFF0E7490), Color(0xFFFDE68A), LandmarkMotif.HIGHLAND_RONG, "Đà Lạt"),
    "75" to ProvinceVisualSpec(Color(0xFF2563EB), Color(0xFF0E7490), Color(0xFF34D399), LandmarkMotif.SKYLINE_CITY, "Đồng Nai"),
    "79" to ProvinceVisualSpec(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFFFF7A18), LandmarkMotif.SKYLINE_CITY, "Bến Thành"),
    "80" to ProvinceVisualSpec(Color(0xFF14B8A6), Color(0xFF0369A1), Color(0xFFFBBF24), LandmarkMotif.HIGHLAND_PEAK, "Núi Bà Đen"),
    "82" to ProvinceVisualSpec(Color(0xFFEC4899), Color(0xFF9D174D), Color(0xFFFCE7F3), LandmarkMotif.DELTA_HORIZON, "Sen Tháp Mười"),
    "86" to ProvinceVisualSpec(Color(0xFF10B981), Color(0xFF0284C7), Color(0xFFFDE047), LandmarkMotif.ARCH_BRIDGE, "Mỹ Thuận"),
    "91" to ProvinceVisualSpec(Color(0xFF0EA5E9), Color(0xFF0F766E), Color(0xFFFBBF24), LandmarkMotif.KARST_BAY, "Phú Quốc"),
    "92" to ProvinceVisualSpec(Color(0xFF22D3EE), Color(0xFF2563EB), Color(0xFFFDE047), LandmarkMotif.ARCH_BRIDGE, "Cầu Cần Thơ"),
    "96" to ProvinceVisualSpec(Color(0xFF059669), Color(0xFF064E3B), Color(0xFFFB923C), LandmarkMotif.DELTA_HORIZON, "Mũi Cà Mau")
)

fun getProvinceVisualSpec(provinceCode: String): ProvinceVisualSpec =
    PROVINCE_VISUAL_MAP[provinceCode] ?: DEFAULT_VISUAL

/**
 * Open CC0 bespoke landscape illustration per province code (`01`..`96`)
 * so all 34 provinces work 100% offline with zero external copyright risk.
 */
@Composable
fun ProvinceSceneBanner(
    provinceCode: String,
    modifier: Modifier = Modifier,
    showOpenBadge: Boolean = true
) {
    val spec = remember(provinceCode) { getProvinceVisualSpec(provinceCode) }
    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(spec.skyStart, spec.skyEnd)))
        ) {
            drawProvinceMotif(spec)
        }
        if (showOpenBadge) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp),
                shape = RoundedCornerShape(999.dp),
                color = Color(0xB3072A3E)
            ) {
                Text(
                    text = "CC0",
                    color = Color.White,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawProvinceMotif(spec: ProvinceVisualSpec) {
    val w = size.width
    val h = size.height
    drawCircle(
        color = spec.accent.copy(alpha = 0.88f),
        radius = h * 0.16f,
        center = Offset(w * 0.80f, h * 0.28f)
    )

    when (spec.motif) {
        LandmarkMotif.SKYLINE_CITY -> {
            val buildings = listOf(0.08f to 0.48f, 0.22f to 0.62f, 0.38f to 0.35f, 0.56f to 0.56f, 0.74f to 0.40f)
            buildings.forEach { (xr, hr) ->
                drawRect(
                    color = Color.White.copy(alpha = 0.26f),
                    topLeft = Offset(w * xr, h * hr),
                    size = Size(w * 0.11f, h * (1f - hr))
                )
            }
            // Iconic central tower spire
            drawRect(
                color = Color.White.copy(alpha = 0.92f),
                topLeft = Offset(w * 0.41f, h * 0.46f),
                size = Size(w * 0.18f, h * 0.38f)
            )
            drawRect(
                color = spec.accent,
                topLeft = Offset(w * 0.475f, h * 0.20f),
                size = Size(w * 0.05f, h * 0.28f)
            )
            drawRect(
                color = Color(0x6606283D),
                topLeft = Offset(0f, h * 0.80f),
                size = Size(w, h * 0.20f)
            )
        }
        LandmarkMotif.TOWER_LAKE -> {
            val mound = Path().apply {
                moveTo(w * 0.28f, h * 0.80f)
                quadraticTo(w * 0.50f, h * 0.64f, w * 0.72f, h * 0.80f)
                close()
            }
            drawPath(mound, Color.White.copy(alpha = 0.90f))
            drawRect(
                color = Color.White.copy(alpha = 0.95f),
                topLeft = Offset(w * 0.38f, h * 0.46f),
                size = Size(w * 0.24f, h * 0.26f)
            )
            val roof1 = Path().apply {
                moveTo(w * 0.33f, h * 0.48f)
                lineTo(w * 0.50f, h * 0.30f)
                lineTo(w * 0.67f, h * 0.48f)
                close()
            }
            drawPath(roof1, spec.accent)
            drawRect(
                color = Color.White.copy(alpha = 0.95f),
                topLeft = Offset(w * 0.43f, h * 0.26f),
                size = Size(w * 0.14f, h * 0.14f)
            )
            drawRect(
                color = Color(0x550F172A),
                topLeft = Offset(0f, h * 0.80f),
                size = Size(w, h * 0.20f)
            )
        }
        LandmarkMotif.ARCH_BRIDGE -> {
            val arch = Path().apply {
                moveTo(w * 0.08f, h * 0.74f)
                quadraticTo(w * 0.30f, h * 0.26f, w * 0.50f, h * 0.74f)
                quadraticTo(w * 0.70f, h * 0.32f, w * 0.92f, h * 0.74f)
            }
            drawPath(arch, color = spec.accent, style = Stroke(width = 7f, cap = StrokeCap.Round))
            drawLine(
                color = Color.White.copy(alpha = 0.92f),
                start = Offset(0f, h * 0.74f),
                end = Offset(w, h * 0.74f),
                strokeWidth = 5f
            )
            drawRect(
                color = Color(0x55072A3E),
                topLeft = Offset(0f, h * 0.76f),
                size = Size(w, h * 0.24f)
            )
        }
        LandmarkMotif.KARST_BAY -> {
            val peaks = Path().apply {
                moveTo(0f, h * 0.82f)
                lineTo(w * 0.18f, h * 0.34f)
                lineTo(w * 0.34f, h * 0.82f)
                lineTo(w * 0.52f, h * 0.24f)
                lineTo(w * 0.69f, h * 0.82f)
                lineTo(w * 0.84f, h * 0.42f)
                lineTo(w, h * 0.82f)
                close()
            }
            drawPath(peaks, Color(0x99063E35))
            drawRect(
                color = Color.White.copy(alpha = 0.28f),
                topLeft = Offset(0f, h * 0.78f),
                size = Size(w, h * 0.22f)
            )
        }
        LandmarkMotif.HIGHLAND_PEAK -> {
            val ridgeBack = Path().apply {
                moveTo(0f, h)
                lineTo(w * 0.24f, h * 0.40f)
                lineTo(w * 0.50f, h * 0.68f)
                lineTo(w * 0.74f, h * 0.28f)
                lineTo(w, h)
                close()
            }
            drawPath(ridgeBack, Color(0x660F172A))
            val ridgeFront = Path().apply {
                moveTo(0f, h)
                lineTo(w * 0.36f, h * 0.46f)
                lineTo(w * 0.66f, h * 0.82f)
                lineTo(w * 0.90f, h * 0.52f)
                lineTo(w, h)
                close()
            }
            drawPath(ridgeFront, Color(0x99082F49))
        }
        LandmarkMotif.WATERFALL_TERRACE -> {
            val terrace = Path().apply {
                moveTo(0f, h * 0.56f)
                quadraticTo(w * 0.42f, h * 0.36f, w, h * 0.64f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(terrace, Color(0x77064E3B))
            drawRoundRect(
                color = Color.White.copy(alpha = 0.82f),
                topLeft = Offset(w * 0.34f, h * 0.46f),
                size = Size(w * 0.14f, h * 0.54f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.72f),
                topLeft = Offset(w * 0.52f, h * 0.52f),
                size = Size(w * 0.10f, h * 0.48f),
                cornerRadius = CornerRadius(10f, 10f)
            )
        }
        LandmarkMotif.HIGHLAND_RONG -> {
            val hill = Path().apply {
                moveTo(0f, h)
                quadraticTo(w * 0.5f, h * 0.58f, w, h)
                close()
            }
            drawPath(hill, Color(0x771E1B4B))
            val roof = Path().apply {
                moveTo(w * 0.34f, h * 0.74f)
                lineTo(w * 0.50f, h * 0.18f)
                lineTo(w * 0.66f, h * 0.74f)
                close()
            }
            drawPath(roof, Color.White.copy(alpha = 0.92f))
            drawRect(
                color = Color(0xAA451A03),
                topLeft = Offset(w * 0.39f, h * 0.72f),
                size = Size(w * 0.22f, h * 0.22f)
            )
        }
        LandmarkMotif.DELTA_HORIZON -> {
            val wave = Path().apply {
                moveTo(0f, h * 0.68f)
                quadraticTo(w * 0.28f, h * 0.54f, w * 0.56f, h * 0.68f)
                quadraticTo(w * 0.80f, h * 0.80f, w, h * 0.64f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(wave, Color(0x66064E3B))
            // Lotus / coastal beacon accents
            drawCircle(color = Color.White.copy(alpha = 0.88f), radius = h * 0.11f, center = Offset(w * 0.34f, h * 0.70f))
            drawCircle(color = spec.accent, radius = h * 0.08f, center = Offset(w * 0.45f, h * 0.66f))
        }
    }
}
