package com.mediaplayerpro.app.ui.cassette

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Máy băng cối (reel-to-reel) – thiết kế nguyên bản, không mô phỏng sản phẩm/nhãn hiệu cụ thể.
 * Màu cuộn và màu thân máy phối tương phản để cuộn nổi bật khi quay;
 * núm, công tắc, phím, khung đồng hồ… vẽ nổi khối 3D (bóng đổ, cạnh vát, điểm sáng).
 */

enum class ReelWindows { THREE, SIX_HOLES, NARROW }
enum class ReelHub { SILVER, NAB }
enum class ReelLower { CLASSIC, WINDOW_VU, STUDIO }

data class ReelDeckStyle(
    val panel: List<Color>,
    val brushed: Boolean,
    val ink: Color,
    val flange: List<Color>,
    val flangeEdge: Color,
    val marker: Color,
    val windows: ReelWindows,
    val hub: ReelHub,
    val reelText: Pair<String, String>?,
    val reelTextColor: Color,
    val head: List<Color>,
    val headAccent: Color,
    val knob: List<Color>,
    val button: Color,
    val bezel: List<Color>,
    val lower: ReelLower,
    val vuFace: List<Color> = listOf(Color(0xFFFFE6A6), Color(0xFFF0C15A)),
)

private val CHROME = listOf(Color(0xFFF7F8FA), Color(0xFF8E949B), Color(0xFFE4E7EB), Color(0xFF6E747C), Color(0xFFF7F8FA))
private val GOLD = listOf(Color(0xFFFFF0B8), Color(0xFFB8892E), Color(0xFFF2D37E), Color(0xFF8C6A1F), Color(0xFFFFF0B8))
private val BLACK_METAL = listOf(Color(0xFF4A4A4A), Color(0xFF0E0E0E), Color(0xFF3A3A3A), Color(0xFF0A0A0A), Color(0xFF4A4A4A))

fun reelStyleOf(skin: PlayerSkin): ReelDeckStyle = when (skin) {
    // 1. Cuộn xanh dương – thân cam nghệ (cặp màu bổ túc)
    PlayerSkin.REEL_BLUE -> ReelDeckStyle(
        panel = listOf(Color(0xFFF6AE45), Color(0xFFE5821A), Color(0xFFF19A2C)), brushed = false,
        ink = Color(0xFF2A1600),
        flange = listOf(Color(0xFF1B5BE0), Color(0xFF4C8DFF), Color(0xFF113C9C), Color(0xFF4C8DFF), Color(0xFF1B5BE0)),
        flangeEdge = Color(0xFFFFFFFF), marker = Color(0xFFFFFFFF),
        windows = ReelWindows.THREE, hub = ReelHub.SILVER, reelText = null, reelTextColor = Color.White,
        head = listOf(Color(0xFF3A3C41), Color(0xFF16181B), Color(0xFF050607)), headAccent = Color(0xFFFFC37A),
        knob = CHROME, button = Color(0xFF15161A), bezel = CHROME, lower = ReelLower.CLASSIC,
    )
    // 2. Cuộn vàng – thân đen bóng
    PlayerSkin.REEL_GOLD -> ReelDeckStyle(
        panel = listOf(Color(0xFF26272B), Color(0xFF0C0D0F), Color(0xFF1B1C1F)), brushed = true,
        ink = Color(0xFFE8C877),
        flange = listOf(Color(0xFFC9972F), Color(0xFFFFDB7A), Color(0xFF9C7322), Color(0xFFFFE594), Color(0xFFC9972F)),
        flangeEdge = Color(0xFFFFF4CC), marker = Color(0xFF2A1E05),
        windows = ReelWindows.SIX_HOLES, hub = ReelHub.NAB, reelText = null, reelTextColor = Color(0xFF3A2A08),
        head = listOf(Color(0xFFF2F3F5), Color(0xFFB9BEC5), Color(0xFF7D838B)), headAccent = Color(0xFF15161A),
        knob = GOLD, button = Color(0xFF2A2B2F), bezel = GOLD, lower = ReelLower.CLASSIC,
    )
    // 3. Cuộn đỏ – thân bạc sáng
    PlayerSkin.REEL_RED -> ReelDeckStyle(
        panel = listOf(Color(0xFFF4F5F7), Color(0xFFD3D6DB), Color(0xFFECEEF1)), brushed = true,
        ink = Color(0xFF22262B),
        flange = listOf(Color(0xFFD0141F), Color(0xFFFF4A52), Color(0xFF9C0E17), Color(0xFFFF4A52), Color(0xFFD0141F)),
        flangeEdge = Color(0xFF5A050B), marker = Color(0xFFFFFFFF),
        windows = ReelWindows.NARROW, hub = ReelHub.NAB, reelText = "LIMITED" to "EDITION", reelTextColor = Color.White,
        head = listOf(Color(0xFFE8343E), Color(0xFFB0141D), Color(0xFF6E0A10)), headAccent = Color(0xFFFFFFFF),
        knob = BLACK_METAL, button = Color(0xFF1A1A1A), bezel = BLACK_METAL, lower = ReelLower.WINDOW_VU,
    )
    // 4. Cuộn bạc trắng – thân xanh navy đậm
    PlayerSkin.REEL_STUDIO -> ReelDeckStyle(
        panel = listOf(Color(0xFF22355C), Color(0xFF0E1A34), Color(0xFF1A2B4C)), brushed = false,
        ink = Color(0xFFDCE6F7),
        flange = listOf(Color(0xFFF4F5F7), Color(0xFFBFC4CA), Color(0xFFFFFFFF), Color(0xFFAFB5BD), Color(0xFFF4F5F7)),
        flangeEdge = Color(0xFF8E949B), marker = Color(0xFF1A2B4C),
        windows = ReelWindows.NARROW, hub = ReelHub.NAB, reelText = "1" to "2", reelTextColor = Color(0xFF0E1A34),
        head = listOf(Color(0xFFF2F3F5), Color(0xFFC3C8CE), Color(0xFF858B93)), headAccent = Color(0xFF0E1A34),
        knob = CHROME, button = Color(0xFF2B3A5C), bezel = CHROME, lower = ReelLower.WINDOW_VU,
    )
    // 5. Cuộn xanh lục bảo – thân kem ngà
    else -> ReelDeckStyle(
        panel = listOf(Color(0xFFF7F0DF), Color(0xFFE3D6B9), Color(0xFFF0E6CF)), brushed = false,
        ink = Color(0xFF3A2E1E),
        flange = listOf(Color(0xFF0C8A69), Color(0xFF2FD1A2), Color(0xFF065E48), Color(0xFF39DBAD), Color(0xFF0C8A69)),
        flangeEdge = Color(0xFF033A2C), marker = Color(0xFFF2D37E),
        windows = ReelWindows.THREE, hub = ReelHub.NAB, reelText = null, reelTextColor = Color(0xFF033A2C),
        head = listOf(Color(0xFF3B4A42), Color(0xFF1F2A24), Color(0xFF0D1410)), headAccent = Color(0xFFF2E6C8),
        knob = CHROME, button = Color(0xFF3A3C40), bezel = CHROME, lower = ReelLower.STUDIO,
        vuFace = listOf(Color(0xFFFFF4DC), Color(0xFFF5CF9E)),
    )
}

// ======================= Hiệu ứng 3D dùng chung =======================

private fun Color.lighten(f: Float) = Color(red + (1 - red) * f, green + (1 - green) * f, blue + (1 - blue) * f, alpha)
private fun Color.darken(f: Float) = Color(red * (1 - f), green * (1 - f), blue * (1 - f), alpha)

/** Bóng đổ mềm cho hình tròn (nhiều lớp mờ dần). */
private fun DrawScope.softShadow(c: Offset, r: Float, off: Offset, alpha: Float = 0.35f) {
    // bóng gọn sát vật thể (không loang thành vòng xám)
    for (i in 3 downTo 1) drawCircle(Color.Black.copy(alpha = alpha / 7f), r + r * 0.018f * i, c + off)
    drawCircle(Color.Black.copy(alpha = alpha * 0.5f), r, c + off)
}

/** Bóng đổ mềm cho hình chữ nhật bo góc. */
private fun DrawScope.softShadowRect(rect: Rect, corner: Float, off: Offset, alpha: Float = 0.35f) {
    for (i in 4 downTo 1) {
        val g = (corner * 0.4f + 1f) * i
        drawRoundRect(
            Color.Black.copy(alpha = alpha / 5f),
            Offset(rect.left - g + off.x, rect.top - g + off.y), Size(rect.width + 2 * g, rect.height + 2 * g),
            CornerRadius(corner + g)
        )
    }
    drawRoundRect(Color.Black.copy(alpha = alpha * 0.6f), rect.topLeft + off, rect.size, CornerRadius(corner))
}

/** Cạnh vát: sáng trên-trái, tối dưới-phải (nổi) hoặc ngược lại (lõm). */
private fun DrawScope.bevel(rect: Rect, corner: Float, width: Float, raised: Boolean) {
    val light = Color.White.copy(alpha = 0.55f)
    val dark = Color.Black.copy(alpha = 0.45f)
    val r = corner
    val top = Path().apply {
        moveTo(rect.left, rect.bottom - r)
        lineTo(rect.left, rect.top + r)
        quadraticTo(rect.left, rect.top, rect.left + r, rect.top)
        lineTo(rect.right - r, rect.top)
    }
    val bottom = Path().apply {
        moveTo(rect.right - r, rect.top)
        quadraticTo(rect.right, rect.top, rect.right, rect.top + r)
        lineTo(rect.right, rect.bottom - r)
        quadraticTo(rect.right, rect.bottom, rect.right - r, rect.bottom)
        lineTo(rect.left + r, rect.bottom)
        quadraticTo(rect.left, rect.bottom, rect.left, rect.bottom - r)
    }
    drawPath(top, if (raised) light else dark, style = Stroke(width, cap = StrokeCap.Round))
    drawPath(bottom, if (raised) dark else light, style = Stroke(width, cap = StrokeCap.Round))
}

/** Khung viền nổi (crôm / vàng / đen) với lòng khung lõm – dùng cho VU, bộ đếm. */
private fun DrawScope.bezelFrame(rect: Rect, corner: Float, metal: List<Color>, w: Float) {
    softShadowRect(rect, corner, Offset(w * 0.004f, w * 0.008f), 0.4f)
    drawRoundRect(Brush.verticalGradient(listOf(metal[0], metal[1], metal[3]), rect.top, rect.bottom), rect.topLeft, rect.size, CornerRadius(corner))
    bevel(rect, corner, w * 0.003f, raised = true)
    val inner = rect.deflate(w * 0.008f)
    drawRoundRect(Color(0xFF0A0A0A), inner.topLeft, inner.size, CornerRadius(corner * 0.6f))
    bevel(inner, corner * 0.6f, w * 0.0025f, raised = false)
}

/** Núm vặn kim loại 3D: vạch chia, bóng đổ, viền khía, thân trụ, mặt tiện vòng, điểm sáng. */
private fun DrawScope.knob3D(c: Offset, r: Float, metal: List<Color>, ink: Color, tm: TextMeasurer, name: String?, angleDeg: Float = -40f) {
    for (i in 0..10) {
        val t = Math.toRadians(135.0 + i * 27.0)
        val d = Offset(cos(t).toFloat(), sin(t).toFloat())
        drawLine(ink.copy(alpha = 0.7f), c + d * (r * 1.22f), c + d * (r * (if (i % 5 == 0) 1.42f else 1.34f)), r * 0.06f, cap = StrokeCap.Round)
    }
    softShadow(c, r, Offset(r * 0.12f, r * 0.22f), 0.45f)
    drawCircle(Brush.sweepGradient(metal, c), r, c)
    for (i in 0 until 48) {
        val t = Math.toRadians(i * 7.5)
        val d = Offset(cos(t).toFloat(), sin(t).toFloat())
        drawLine(
            if (i % 2 == 0) Color.Black.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.25f),
            c + d * (r * 0.86f), c + d * r, r * 0.05f
        )
    }
    drawCircle(
        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.55f), Color.Transparent, Color.Black.copy(alpha = 0.45f)), c - Offset(r, r), c + Offset(r, r)),
        r * 0.84f, c
    )
    drawCircle(Brush.sweepGradient(metal, c), r * 0.7f, c)
    for (i in 1..6) drawCircle(Color.White.copy(alpha = 0.06f), r * 0.7f * i / 6.5f, c, style = Stroke(r * 0.015f))
    drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.7f), Color.Transparent), c - Offset(r * 0.32f, r * 0.36f), r * 0.45f), r * 0.7f, c)
    drawCircle(Color.Black.copy(alpha = 0.35f), r * 0.7f, c, style = Stroke(r * 0.03f))
    val t = Math.toRadians(angleDeg - 90.0)
    val d = Offset(cos(t).toFloat(), sin(t).toFloat())
    drawLine(Color(0xFF151515), c + d * (r * 0.2f), c + d * (r * 0.66f), r * 0.1f, cap = StrokeCap.Round)
    name?.let { label(tm, it, Offset(c.x, c.y + r * 1.75f), r * 0.42f, ink, FontWeight.Bold) }
}

/** Công tắc gạt 3D: đế lõm, đai ốc crôm, cần gạt tròn có bóng. */
private fun DrawScope.toggle3D(c: Offset, w: Float, up: Boolean, ink: Color, tm: TextMeasurer, name: String) {
    label(tm, name, Offset(c.x, c.y - w * 0.045f), w * 0.016f, ink, FontWeight.Bold)
    val plate = Rect(c.x - w * 0.016f, c.y - w * 0.028f, c.x + w * 0.016f, c.y + w * 0.028f)
    drawRoundRect(Color.Black.copy(alpha = 0.25f), plate.topLeft, plate.size, CornerRadius(w * 0.006f))
    bevel(plate, w * 0.006f, w * 0.002f, raised = false)
    val nutR = w * 0.013f
    softShadow(c, nutR, Offset(w * 0.002f, w * 0.004f), 0.35f)
    drawCircle(Brush.sweepGradient(CHROME, c), nutR, c)
    drawCircle(Color.Black.copy(alpha = 0.4f), nutR * 0.55f, c)
    val tip = c + Offset(0f, if (up) -w * 0.026f else w * 0.026f)
    drawLine(Color.Black.copy(alpha = 0.3f), c + Offset(w * 0.004f, w * 0.006f), tip + Offset(w * 0.006f, w * 0.01f), w * 0.011f, cap = StrokeCap.Round)
    drawLine(
        Brush.horizontalGradient(listOf(Color(0xFF8E949B), Color(0xFFFFFFFF), Color(0xFF6E747C)), c.x - w * 0.006f, c.x + w * 0.006f),
        c, tip, w * 0.011f, cap = StrokeCap.Round
    )
    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFF9EA4AB)), tip - Offset(w * 0.003f, w * 0.003f), w * 0.01f), w * 0.0085f, tip)
}

/** Phím tròn mặt vồm có vành crôm. */
private fun DrawScope.roundButton3D(c: Offset, r: Float, cap: Color, pressed: Boolean, led: Color?) {
    softShadow(c, r * 1.15f, Offset(r * 0.1f, r * 0.18f), 0.35f)
    drawCircle(Brush.sweepGradient(CHROME, c), r * 1.15f, c)
    drawCircle(Color.Black.copy(alpha = 0.6f), r, c)
    val k = if (pressed) 0.9f else 1f
    drawCircle(Brush.radialGradient(listOf(cap.lighten(0.35f), cap, cap.darken(0.5f)), c - Offset(r * 0.3f, r * 0.35f), r * 1.2f), r * 0.92f * k, c)
    if (!pressed) {
        drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.55f), Color.Transparent), c - Offset(r * 0.35f, r * 0.4f), r * 0.45f), r * 0.45f, c - Offset(r * 0.25f, r * 0.3f))
    }
    led?.let {
        drawCircle(Brush.radialGradient(listOf(it.copy(alpha = 0.6f), Color.Transparent), c, r * 0.9f), r * 0.9f, c)
        drawCircle(it, r * 0.22f, c)
    }
}

/** Phím vuông nổi có cạnh dày; phím đang bật lún xuống và phát sáng. */
private fun DrawScope.squareButton3D(rect: Rect, cap: Color, lit: Color?, pressed: Boolean, w: Float) {
    val depth = if (pressed) w * 0.003f else w * 0.008f
    softShadowRect(rect, w * 0.004f, Offset(w * 0.002f, depth), 0.35f)
    drawRoundRect(cap.darken(0.55f), rect.topLeft + Offset(0f, depth * 0.6f), rect.size, CornerRadius(w * 0.004f))
    val shift = if (pressed) depth else 0f
    val face = Rect(rect.left, rect.top + shift, rect.right, rect.bottom - depth * 0.4f + shift)
    val base = lit ?: cap
    drawRoundRect(Brush.verticalGradient(listOf(base.lighten(0.3f), base, base.darken(0.25f)), face.top, face.bottom), face.topLeft, face.size, CornerRadius(w * 0.004f))
    bevel(face, w * 0.004f, w * 0.0018f, raised = !pressed)
    lit?.let {
        drawRoundRect(
            Brush.radialGradient(listOf(it.copy(alpha = 0.45f), Color.Transparent), face.center, face.width),
            face.topLeft - Offset(w * 0.01f, w * 0.01f), Size(face.width + w * 0.02f, face.height + w * 0.02f), CornerRadius(w * 0.01f)
        )
    }
}

// ======================= Cuộn băng =======================

private fun DrawScope.drawReel(
    c: Offset, r: Float, angle: Float, packNorm: Float, style: ReelDeckStyle, text: String?, tm: TextMeasurer,
) {
    val hubR = r * 0.3f
    val base = style.flange[0]
    // Ánh sáng & bóng CỐ ĐỊNH (đèn chiếu từ trên-trái), cuộn quay bên dưới
    val lightTL = c - Offset(r, r)
    val darkBR = c + Offset(r, r)

    // 1. Bóng đổ gọn lên thân máy
    for (i in 3 downTo 1) drawCircle(Color.Black.copy(alpha = 0.06f), r + r * 0.02f * i, c + Offset(r * 0.03f, r * 0.055f))
    drawCircle(Color.Black.copy(alpha = 0.22f), r, c + Offset(r * 0.03f, r * 0.055f))

    // 2. Băng từ (thấy qua ô cửa)
    val pack = hubR + (r * 0.93f - hubR) * ((packNorm - 0.36f) / 0.64f).coerceIn(0f, 1f)
    drawCircle(Color(0xFF121010), r * 0.97f, c)
    drawCircle(Brush.radialGradient(listOf(Color(0xFF4A3628), Color(0xFF2E2118)), c, pack), pack, c)
    for (i in 1..6) drawCircle(Color.White.copy(alpha = 0.06f), hubR + (pack - hubR) * i / 6.5f, c, style = Stroke(r * 0.006f))

    // 3. Ô cửa khoét – tính sẵn theo góc quay (để ánh sáng không xoay theo)
    val windows = Path()
    when (style.windows) {
        ReelWindows.SIX_HOLES -> for (k in 0 until 6) {
            val t = Math.toRadians(k * 60.0 + 30 + angle)
            val hc = Offset(c.x + r * 0.6f * cos(t).toFloat(), c.y + r * 0.6f * sin(t).toFloat())
            windows.addOval(Rect(hc.x - r * 0.2f, hc.y - r * 0.2f, hc.x + r * 0.2f, hc.y + r * 0.2f))
        }
        else -> {
            val sweep = if (style.windows == ReelWindows.THREE) 72f else 46f
            val ro = r * 0.84f
            val ri = r * (if (style.windows == ReelWindows.THREE) 0.38f else 0.5f)
            for (k in 0 until 3) {
                val start = k * 120f - 90f - sweep / 2 + angle
                windows.addPath(Path().apply {
                    arcTo(Rect(c.x - ro, c.y - ro, c.x + ro, c.y + ro), start, sweep, true)
                    arcTo(Rect(c.x - ri, c.y - ri, c.x + ri, c.y + ri), start + sweep, -sweep, false)
                    close()
                })
            }
        }
    }
    val flange = Path().apply {
        addOval(Rect(c.x - r, c.y - r, c.x + r, c.y + r))
        addPath(windows)
        fillType = PathFillType.EvenOdd
    }
    // mặt bích: một màu phẳng
    drawPath(flange, base)
    // độ cong rất nhẹ cố định để có khối (vẫn giữ cảm giác một màu)
    drawPath(flange, Brush.linearGradient(listOf(Color.White.copy(alpha = 0.10f), Color.Transparent, Color.Black.copy(alpha = 0.12f)), lightTL, darkBR))

    // 4. Thành ô cửa (lỗ cắt có độ dày): mép trên-trái tối, mép dưới-phải sáng
    drawPath(windows, Brush.linearGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Black.copy(alpha = 0.15f), Color.White.copy(alpha = 0.45f)), lightTL, darkBR), style = Stroke(r * 0.03f))
    drawPath(windows, base.copy(alpha = 0.9f).let { Color(it.red * 0.6f, it.green * 0.6f, it.blue * 0.6f) }, style = Stroke(r * 0.008f))

    // 5. Mép cuộn vát nổi + gờ cuộn mép
    drawCircle(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.6f), Color.Transparent, Color.Black.copy(alpha = 0.5f)), lightTL, darkBR), r * 0.985f, c, style = Stroke(r * 0.03f))
    drawCircle(Brush.linearGradient(listOf(Color.Black.copy(alpha = 0.3f), Color.Transparent, Color.White.copy(alpha = 0.3f)), lightTL, darkBR), r * 0.93f, c, style = Stroke(r * 0.012f))

    // 6. Chữ in trên cuộn (quay theo cuộn)
    text?.let {
        rotate(angle, pivot = c) {
            label(tm, it, Offset(c.x, c.y - r * 0.68f), r * (if (it.length <= 2) 0.16f else 0.08f), style.reelTextColor, FontWeight.Bold, family = FontFamily.Serif, spacing = r * 0.01f)
        }
    }

    // 7. Trục giữa khối tròn: bóng & sáng cố định, chi tiết quay theo cuộn
    drawCircle(Color.Black.copy(alpha = 0.3f), hubR * 1.02f, c + Offset(hubR * 0.06f, hubR * 0.12f))
    when (style.hub) {
        ReelHub.SILVER -> {
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFFFFFF), Color(0xFFC3C8CE), Color(0xFF8E949B)), c - Offset(hubR * 0.35f, hubR * 0.35f), hubR * 1.4f), hubR, c)
            drawCircle(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.7f), Color.Black.copy(alpha = 0.4f)), c - Offset(hubR, hubR), c + Offset(hubR, hubR)), hubR, c, style = Stroke(hubR * 0.06f))
            rotate(angle, pivot = c) {
                for (k in 0 until 3) {
                    val t = Math.toRadians(k * 120.0 + 30)
                    val hp = Offset(c.x + hubR * 0.55f * cos(t).toFloat(), c.y + hubR * 0.55f * sin(t).toFloat())
                    drawCircle(Color(0xFF111111), hubR * 0.16f, hp)
                }
            }
            drawCircle(Color(0xFF111111), hubR * 0.3f, c)
        }
        ReelHub.NAB -> {
            drawCircle(Brush.radialGradient(listOf(Color(0xFF4A4A4A), Color(0xFF1A1A1A), Color(0xFF0A0A0A)), c - Offset(hubR * 0.35f, hubR * 0.35f), hubR * 1.4f), hubR * 0.95f, c)
            drawCircle(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.35f), Color.Black.copy(alpha = 0.5f)), c - Offset(hubR, hubR), c + Offset(hubR, hubR)), hubR * 0.95f, c, style = Stroke(hubR * 0.06f))
            rotate(angle, pivot = c) {
                for (k in 0 until 6) {
                    rotate(k * 60f, pivot = c) {
                        drawRoundRect(Color(0xFF3A3A3A), Offset(c.x - hubR * 0.1f, c.y - hubR * 1.02f), Size(hubR * 0.2f, hubR * 0.18f), CornerRadius(hubR * 0.04f))
                    }
                }
            }
            drawCircle(Brush.linearGradient(listOf(Color.Black.copy(alpha = 0.5f), Color.White.copy(alpha = 0.2f)), c - Offset(hubR, hubR), c + Offset(hubR, hubR)), hubR * 0.72f, c, style = Stroke(hubR * 0.08f))
            drawCircle(Color(0xFF0A0A0A), hubR * 0.45f, c)
        }
    }
    // khoá trục 3 tai (quay theo cuộn)
    rotate(angle, pivot = c) {
        for (k in 0 until 3) {
            rotate(k * 120f, pivot = c) {
                drawLine(Color(0xFFD5D9DE), c, Offset(c.x, c.y - hubR * 0.3f), hubR * 0.1f, cap = StrokeCap.Round)
            }
        }
    }
    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFF8E949B)), c - Offset(hubR * 0.04f, hubR * 0.04f), hubR * 0.12f), hubR * 0.1f, c)
}

private fun tangentPoint(p: Offset, c: Offset, r: Float, leftSide: Boolean): Offset {
    val d = hypot(p.x - c.x, p.y - c.y)
    if (d <= r) return c
    val base = atan2(p.y - c.y, p.x - c.x)
    val a = acos(r / d)
    val t1 = Offset(c.x + r * cos(base + a), c.y + r * sin(base + a))
    val t2 = Offset(c.x + r * cos(base - a), c.y + r * sin(base - a))
    return if (leftSide) (if (t1.x < t2.x) t1 else t2) else (if (t1.x > t2.x) t1 else t2)
}

// ======================= Máy băng cối =======================

@Composable
fun ReelDeckFace(ui: DeckUi, anim: DeckAnim, style: ReelDeckStyle) {
    val tm = rememberTextMeasurer()
    // chiều cao vừa khít phần điều khiển dưới – không để trống mặt máy
    val aspect = when (style.lower) {
        ReelLower.CLASSIC -> 0.925f
        ReelLower.STUDIO -> 0.95f
        ReelLower.WINDOW_VU -> 0.86f
    }
    Canvas(Modifier.fillMaxWidth().aspectRatio(aspect)) {
        val w = size.width
        val h = size.height
        fun u(x: Float, y: Float) = Offset(w * x, w * y)
        val ink = style.ink
        val darkPanel = style.panel[1].luminance() < 0.3f

        // Mặt máy + cạnh vát + rãnh chia khu
        drawRoundRect(Brush.verticalGradient(style.panel), Offset.Zero, size, CornerRadius(w * 0.015f))
        if (style.brushed) drawBrushed(Rect(0f, 0f, w, h), if (darkPanel) 0.04f else 0.09f)
        drawRoundRect(
            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.18f), Color.Transparent, Color.Black.copy(alpha = 0.12f)), Offset.Zero, Offset(w, h)),
            Offset.Zero, size, CornerRadius(w * 0.015f)
        )
        bevel(Rect(w * 0.004f, w * 0.004f, w - w * 0.004f, h - w * 0.004f), w * 0.013f, w * 0.006f, raised = true)
        drawLine(Color.Black.copy(alpha = 0.4f), u(0.03f, 0.722f), u(0.97f, 0.722f), w * 0.003f)
        drawLine(Color.White.copy(alpha = if (darkPanel) 0.15f else 0.6f), u(0.03f, 0.726f), u(0.97f, 0.726f), w * 0.002f)
        for (p in listOf(u(0.025f, 0.025f), u(0.975f, 0.025f), u(0.025f, 0.7f), u(0.975f, 0.7f), Offset(w * 0.025f, h - w * 0.025f), Offset(w * 0.975f, h - w * 0.025f))) {
            softShadow(p, w * 0.009f, Offset(w * 0.001f, w * 0.002f), 0.3f)
            drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFF9EA4AB)), p - Offset(w * 0.003f, w * 0.003f), w * 0.011f), w * 0.009f, p)
            drawLine(Color.Black.copy(alpha = 0.55f), p + Offset(-w * 0.005f, 0f), p + Offset(w * 0.005f, 0f), w * 0.0025f)
        }

        // Hai cuộn băng
        val (pl, pr) = packRadii(ui.progress)
        val reelR = w * 0.222f
        val cl = u(0.265f, 0.255f)
        val cr = u(0.735f, 0.255f)
        val packL = reelR * 0.3f + (reelR * 0.93f - reelR * 0.3f) * ((pl - 0.36f) / 0.64f).coerceIn(0f, 1f)
        val packR = reelR * 0.3f + (reelR * 0.93f - reelR * 0.3f) * ((pr - 0.36f) / 0.64f).coerceIn(0f, 1f)

        // Đường băng
        val sway = anim.bass * 0.006f
        val rollL = u(0.11f, 0.53f + sway)
        val rollR = u(0.89f, 0.53f + sway)
        val headL = u(0.32f, 0.575f)
        val headR = u(0.68f, 0.575f)
        val tape = Color(0xFF4A3426)
        drawLine(tape, tangentPoint(rollL, cl, packL, true), rollL, w * 0.006f)
        drawLine(tape, rollL, headL, w * 0.006f)
        drawLine(tape, headR, rollR, w * 0.006f)
        drawLine(tape, rollR, tangentPoint(rollR, cr, packR, false), w * 0.006f)
        // tay căng băng – trụ kim loại có bóng
        for ((pivot, roll) in listOf(u(0.075f, 0.64f) to rollL, u(0.925f, 0.64f) to rollR)) {
            drawLine(Color.Black.copy(alpha = 0.3f), pivot + Offset(w * 0.005f, w * 0.008f), roll + Offset(w * 0.005f, w * 0.008f), w * 0.02f, cap = StrokeCap.Round)
            drawLine(
                Brush.linearGradient(listOf(Color(0xFFFFFFFF), Color(0xFF8E949B), Color(0xFF5A6068)), pivot - Offset(w * 0.01f, 0f), pivot + Offset(w * 0.01f, 0f)),
                pivot, roll, w * 0.02f, cap = StrokeCap.Round
            )
            softShadow(roll, w * 0.017f, Offset(w * 0.003f, w * 0.005f), 0.35f)
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFFFFFF), Color(0xFF8E949B)), roll - Offset(w * 0.005f, w * 0.005f), w * 0.022f), w * 0.017f, roll)
            drawCircle(Color(0xFF333333), w * 0.006f, roll)
            softShadow(pivot, w * 0.013f, Offset(w * 0.002f, w * 0.004f), 0.3f)
            drawCircle(Brush.sweepGradient(CHROME, pivot), w * 0.013f, pivot)
        }

        drawReel(cl, reelR, anim.leftAngle, pl, style, style.reelText?.first, tm)
        drawReel(cr, reelR, anim.rightAngle, pr, style, style.reelText?.second, tm)

        // Bộ đếm – khung nổi
        val ctr = Rect(w * 0.425f, w * 0.035f, w * 0.575f, w * 0.09f)
        bezelFrame(ctr, w * 0.008f, style.bezel, w)
        drawCounter(ctr.deflate(w * 0.009f), ((ui.positionMs / 1000.0) * 1.6).toInt(), tm)

        // Cụm đầu từ – nắp cong khối có bóng đổ
        val cover = Path().apply {
            moveTo(w * 0.3f, w * 0.5f); lineTo(w * 0.7f, w * 0.5f)
            lineTo(w * 0.7f, w * 0.6f)
            quadraticTo(w * 0.7f, w * 0.645f, w * 0.64f, w * 0.645f)
            lineTo(w * 0.36f, w * 0.645f)
            quadraticTo(w * 0.3f, w * 0.645f, w * 0.3f, w * 0.6f)
            close()
        }
        for (i in 4 downTo 1) {
            translate(w * 0.003f * i, w * 0.006f * i) { drawPath(cover, Color.Black.copy(alpha = 0.07f)) }
        }
        drawPath(cover, Brush.verticalGradient(style.head, w * 0.5f, w * 0.645f))
        drawLine(Color.White.copy(alpha = 0.45f), u(0.305f, 0.503f), u(0.695f, 0.503f), w * 0.003f)
        drawPath(cover, Color.Black.copy(alpha = 0.35f), style = Stroke(w * 0.002f))
        val plate = Rect(w * 0.33f, w * 0.555f, w * 0.67f, w * 0.625f)
        drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFC3C8CE), Color(0xFF8E949B)), plate.top, plate.bottom), plate.topLeft, plate.size)
        bevel(plate, 0f, w * 0.002f, raised = true)
        label(tm, "3 HEAD · DIRECT DRIVE", u(0.5f, 0.518f), w * 0.02f, style.headAccent, FontWeight.Bold, spacing = w * 0.002f)
        label(tm, "AUTO REVERSE · STEREO", u(0.5f, 0.538f), w * 0.015f, style.headAccent.copy(alpha = 0.85f))
        label(tm, "TAPE DECK", u(0.5f, 0.59f), w * 0.024f, Color(0xFF22262B), FontWeight.Black, family = FontFamily.Serif, spacing = w * 0.004f)
        // capstan – núm 3D xoay theo băng
        knob3D(u(0.5f, 0.69f), w * 0.03f, style.knob, ink, tm, null, angleDeg = anim.rightAngle)
        // đèn hướng chạy
        val dirLed = if (ui.playing) Color(0xFF00E676) else Color(0xFF1E3D27)
        drawRoundRect(Color.Black.copy(alpha = 0.5f), u(0.605f, 0.68f), Size(w * 0.05f, w * 0.02f), CornerRadius(w * 0.006f))
        drawRoundRect(dirLed, u(0.61f, 0.684f), Size(w * 0.04f, w * 0.012f), CornerRadius(w * 0.004f))
        if (ui.playing) drawCircle(Brush.radialGradient(listOf(dirLed.copy(alpha = 0.5f), Color.Transparent), u(0.63f, 0.69f), w * 0.04f), w * 0.04f, u(0.63f, 0.69f))

        // ---------- Phần điều khiển dưới ----------
        val vuFace = Brush.verticalGradient(style.vuFace)
        when (style.lower) {
            ReelLower.CLASSIC -> {
                toggle3D(u(0.08f, 0.8f), w, true, ink, tm, "POWER")
                toggle3D(u(0.17f, 0.8f), w, false, ink, tm, "SPEED")
                toggle3D(u(0.08f, 0.92f), w, true, ink, tm, "MONITOR")
                toggle3D(u(0.17f, 0.92f), w, false, ink, tm, "SOURCE")
                knob3D(u(0.27f, 0.92f), w * 0.032f, style.knob, ink, tm, "OUTPUT")
                for ((i, ch) in listOf("L", "R").withIndex()) {
                    val l = w * (0.335f + i * 0.17f)
                    val frame = Rect(l, w * 0.755f, l + w * 0.165f, w * 0.905f)
                    bezelFrame(frame, w * 0.01f, style.bezel, w)
                    drawVuMeter(frame.deflate(w * 0.011f), if (i == 0) anim.needleL else anim.needleR, tm, vuFace, Color(0xFF2A1E0A), Color(0xFF111111), ch)
                }
                for (i in 0 until 5) {
                    val on = i == 3 && ui.playing
                    roundButton3D(u(0.71f + i * 0.055f, 0.78f), w * 0.017f, style.button, pressed = on, led = if (on) Color(0xFF00E676) else null)
                }
                knob3D(u(0.76f, 0.905f), w * 0.042f, style.knob, ink, tm, "LEFT")
                knob3D(u(0.9f, 0.905f), w * 0.042f, style.knob, ink, tm, "RIGHT")
                label(tm, "MIC · LINE", u(0.83f, 0.835f), w * 0.016f, ink, FontWeight.Bold)
                for ((cx, n) in listOf(0.08f to "PHONES", 0.47f to "MIC L", 0.53f to "MIC R")) {
                    val c = u(cx, 1.0f)
                    drawCircle(Brush.sweepGradient(CHROME, c), w * 0.015f, c)
                    drawCircle(Color(0xFF0A0A0A), w * 0.01f, c)
                    drawCircle(Color.White.copy(alpha = 0.25f), w * 0.01f, c, style = Stroke(w * 0.0015f))
                    label(tm, n, Offset(c.x, c.y + w * 0.03f), w * 0.014f, ink, FontWeight.Bold)
                }
            }
            ReelLower.WINDOW_VU -> {
                val win = Rect(w * 0.06f, w * 0.83f, w * 0.52f, w * 0.97f)
                bezelFrame(win, w * 0.012f, style.bezel, w)
                val inner = win.deflate(w * 0.012f)
                val face = Brush.verticalGradient(listOf(Color(0xFFFFD98A), Color(0xFFE9A43A)))
                drawVuMeter(Rect(inner.left + w * 0.006f, inner.top + w * 0.004f, inner.center.x - w * 0.004f, inner.bottom - w * 0.004f), anim.needleL, tm, face, Color(0xFF2A1A05), Color(0xFF050505), "L")
                drawVuMeter(Rect(inner.center.x + w * 0.004f, inner.top + w * 0.004f, inner.right - w * 0.006f, inner.bottom - w * 0.004f), anim.needleR, tm, face, Color(0xFF2A1A05), Color(0xFF050505), "R")
                label(tm, "4-TRACK STEREO TAPE DECK", Offset(win.left, w * 0.795f), w * 0.02f, ink, FontWeight.Bold, align = -1, spacing = w * 0.002f)
                val pad = Rect(w * 0.6f, w * 0.745f, w * 0.94f, w * 0.845f)
                drawRoundRect(Color(0xFF111111), pad.topLeft, pad.size, CornerRadius(w * 0.008f))
                bevel(pad, w * 0.008f, w * 0.0025f, raised = false)
                for (row in 0 until 2) for (col in 0 until 4) {
                    val l = pad.left + w * 0.01f + col * w * 0.082f
                    val t = pad.top + w * 0.009f + row * w * 0.047f
                    val isPlay = row == 1 && col == 1
                    val isRec = row == 0 && col == 0
                    squareButton3D(
                        Rect(l, t, l + w * 0.072f, t + w * 0.036f),
                        style.button,
                        lit = when {
                            isPlay && ui.playing -> Color(0xFF00C853)
                            isRec -> Color(0xFFD50000)
                            else -> null
                        },
                        pressed = isPlay && ui.playing, w = w
                    )
                }
                knob3D(u(0.68f, 0.925f), w * 0.045f, style.knob, ink, tm, "REC L")
                knob3D(u(0.85f, 0.925f), w * 0.045f, style.knob, ink, tm, "REC R")
                listOf("POWER", "SPEED", "REEL", "MONITOR", "EQ", "MODE").forEachIndexed { i, n ->
                    toggle3D(u(0.1f + i * 0.075f, 1.075f), w, i % 2 == 0, ink, tm, n)
                }
                val jack = u(0.62f, 1.075f)
                drawCircle(Brush.sweepGradient(CHROME, jack), w * 0.015f, jack)
                drawCircle(Color(0xFF0A0A0A), w * 0.01f, jack)
                label(tm, "PHONES", Offset(jack.x, jack.y + w * 0.03f), w * 0.014f, ink, FontWeight.Bold)
            }
            ReelLower.STUDIO -> {
                val row = w * 0.765f
                val names = listOf("POWER", "SEL", "SYNC", "LEFT", "RIGHT", "PAUSE", "◀", "▶", "PLAY", "STOP", "REC")
                names.forEachIndexed { i, n ->
                    val l = w * (0.05f + i * 0.082f)
                    val lit = when {
                        n == "LEFT" || n == "RIGHT" -> Color(0xFFFF8A3D)
                        n == "PLAY" && ui.playing -> Color(0xFFFF8A3D)
                        n == "STOP" && !ui.playing -> Color(0xFFFF8A3D)
                        else -> null
                    }
                    squareButton3D(Rect(l, row, l + w * 0.066f, row + w * 0.042f), style.button, lit, pressed = n == "PLAY" && ui.playing, w = w)
                    label(tm, n, Offset(l + w * 0.033f, row - w * 0.016f), w * 0.013f, ink, FontWeight.Bold)
                }
                val vu = Rect(w * 0.08f, w * 0.85f, w * 0.31f, w * 1.0f)
                bezelFrame(vu, w * 0.01f, style.bezel, w)
                drawVuMeter(vu.deflate(w * 0.011f), (anim.needleL + anim.needleR) / 2f, tm, Brush.verticalGradient(style.vuFace), Color(0xFF3A1A05), Color(0xFF2A2C30), "L+R")
                for (i in 0 until 8) {
                    if (i == 3 || i == 6) continue
                    val x = w * (0.38f + i * 0.075f)
                    val slot = Rect(x - w * 0.006f, w * 0.86f, x + w * 0.006f, w * 1.0f)
                    drawRoundRect(Color(0xFF151618), slot.topLeft, slot.size, CornerRadius(w * 0.006f))
                    bevel(slot, w * 0.006f, w * 0.0018f, raised = false)
                    val ky = w * (0.885f + ((i * 37) % 7) / 7f * 0.08f)
                    val capR = Rect(x - w * 0.022f, ky - w * 0.014f, x + w * 0.022f, ky + w * 0.014f)
                    softShadowRect(capR, w * 0.004f, Offset(w * 0.002f, w * 0.006f), 0.35f)
                    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFB9BEC5), Color(0xFF7D838B)), capR.top, capR.bottom), capR.topLeft, capR.size, CornerRadius(w * 0.004f))
                    bevel(capR, w * 0.004f, w * 0.0015f, raised = true)
                    drawLine(Color.Black.copy(alpha = 0.6f), Offset(capR.left + w * 0.004f, ky), Offset(capR.right - w * 0.004f, ky), w * 0.002f)
                }
                knob3D(u(0.6f, 0.925f), w * 0.028f, style.knob, ink, tm, "INPUT")
                knob3D(u(0.83f, 0.925f), w * 0.028f, style.knob, ink, tm, "TREBLE")
            }
        }
    }
}
