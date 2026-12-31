package vn.connectopen.diachi.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import vn.connectopen.diachi.data.QrAddressPayload
import java.io.File
import java.io.FileOutputStream

object QrShareHelper {

    fun buildQrText(payload: QrAddressPayload): String = buildString {
        if (payload.title.isNotBlank()) append("Nhãn: ").append(payload.title).append('\n')
        if (payload.streetNote.isNotBlank()) append(payload.streetNote).append(", ")
        append(payload.wardName).append(", ").append(payload.provinceName)
        if (payload.postalCode.isNotBlank()) append("\nMã BC: ").append(payload.postalCode)
        if (payload.oldHint.isNotBlank()) append("\nTrước sáp nhập: ").append(payload.oldHint)
    }

    fun encodeBitMatrix(content: String): BitMatrix? = runCatching {
        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.MARGIN to 1
        )
        QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 44, 44, hints)
    }.getOrNull()

    /**
     * Generates a clean branded Aqua-Cyan Address Card PNG containing the scannable QR code
     * and launches Android's Share Sheet (Zalo, Messenger, Email, etc.).
     */
    fun shareQrCardPng(context: Context, payload: QrAddressPayload): Boolean {
        return runCatching {
            val width = 960
            val height = 560
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = AndroidCanvas(bmp)

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, width.toFloat(), height.toFloat(),
                    intArrayOf(0xFFA5F3FC.toInt(), 0xFFE6FAFF.toInt(), 0xFFFFFFFF.toInt()),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), 42f, 42f, bgPaint)

            val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() }
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF0891B2.toInt()
                style = Paint.Style.STROKE
                strokeWidth = 4f
            }
            val cardRect = RectF(28f, 28f, width - 28f, height - 28f)
            canvas.drawRoundRect(cardRect, 34f, 34f, cardPaint)
            canvas.drawRoundRect(cardRect, 34f, 34f, strokePaint)

            // Header badge
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE0F7FF.toInt() }
            canvas.drawRoundRect(RectF(62f, 62f, 380f, 112f), 24f, 24f, badgePaint)
            val badgeText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF0E7490.toInt()
                textSize = 24f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val badgeTitle = if (payload.title.isNotBlank()) payload.title else "Thẻ Địa Chỉ Mới"
            canvas.drawText(badgeTitle.take(22), 82f, 96f, badgeText)

            // Title + province
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF072A3E.toInt()
                textSize = 44f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(payload.wardName.take(24), 62f, 190f, titlePaint)

            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF365F73.toInt()
                textSize = 28f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val provLine = buildString {
                append(payload.provinceName)
                if (payload.postalCode.isNotBlank()) append(" · BC ").append(payload.postalCode)
            }
            canvas.drawText(provLine.take(34), 62f, 240f, subPaint)

            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF365F73.toInt()
                textSize = 24f
            }
            var yCursor = 305f
            if (payload.streetNote.isNotBlank()) {
                canvas.drawText("Số nhà: ${payload.streetNote.take(32)}", 62f, yCursor, bodyPaint)
                yCursor += 44f
            }
            if (payload.oldHint.isNotBlank()) {
                canvas.drawText("Cũ: ${payload.oldHint.take(34)}", 62f, yCursor, bodyPaint)
            }

            val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFD9480F.toInt()
                textSize = 22f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText("Địa Chỉ Mới · Tra cứu 34 tỉnh thành offline", 62f, 492f, footPaint)

            // Crisp QR matrix on right
            val matrix = encodeBitMatrix(buildQrText(payload))
            if (matrix != null) {
                val qrBox = RectF(width - 332f, 92f, width - 64f, 360f)
                val qrBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFBAE6FD.toInt()
                    style = Paint.Style.STROKE
                    strokeWidth = 3f
                }
                canvas.drawRoundRect(qrBox, 22f, 22f, qrBorder)
                val dotPaint = Paint().apply { color = 0xFF072A3E.toInt() }
                val pad = 18f
                val qrDrawSize = (qrBox.width() - pad * 2)
                val cellW = qrDrawSize / matrix.width.toFloat()
                val cellH = qrDrawSize / matrix.height.toFloat()
                for (r in 0 until matrix.height) {
                    for (c in 0 until matrix.width) {
                        if (matrix.get(c, r)) {
                            canvas.drawRect(
                                qrBox.left + pad + c * cellW,
                                qrBox.top + pad + r * cellH,
                                qrBox.left + pad + (c + 1) * cellW + 0.5f,
                                qrBox.top + pad + (r + 1) * cellH + 0.5f,
                                dotPaint
                            )
                        }
                    }
                }
            }

            val outDir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
            val outFile = File(outDir, "diachi_moi_qr.png")
            FileOutputStream(outFile).use { fos ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
            bmp.recycle()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, buildQrText(payload))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(sendIntent, "Chia sẻ Thẻ Địa Chỉ Mới"))
            true
        }.getOrDefault(false)
    }
}

@Composable
fun QrCodeCanvas(
    content: String,
    modifier: Modifier = Modifier,
    foreground: Color = Color(0xFF072A3E)
) {
    val matrix = remember(content) { QrShareHelper.encodeBitMatrix(content) }
    Box(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(14.dp))
            .padding(10.dp)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            if (matrix == null) return@Canvas
            val cellW = size.width / matrix.width.toFloat()
            val cellH = size.height / matrix.height.toFloat()
            for (y in 0 until matrix.height) {
                for (x in 0 until matrix.width) {
                    if (matrix.get(x, y)) {
                        drawRect(
                            color = foreground,
                            topLeft = Offset(x * cellW, y * cellH),
                            size = Size(cellW + 0.4f, cellH + 0.4f)
                        )
                    }
                }
            }
        }
    }
}
