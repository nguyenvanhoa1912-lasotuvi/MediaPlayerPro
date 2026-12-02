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
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** Máy băng cối (reel-to-reel) – thiết kế nguyên bản, không mô phỏng sản phẩm/nhãn hiệu cụ thể. */

enum class ReelWindows { THREE, SIX_HOLES, NARROW }
enum class ReelHub { SILVER, NAB }
enum class ReelLower { CLASSIC, WINDOW_VU, STUDIO }

data class ReelDeckStyle(
    val panel: List<Color>,
    val brushed: Boolean,
    val ink: Color,
    val flange: List<Color>,
    val flangeEdge: Color,
    val windows: ReelWindows,
    val hub: ReelHub,
    val reelText: Pair<String, String>?,
    val reelTextColor: Color,
    val head: Color,
    val headAccent: Color,
    val knob: List<Color>,
    val button: Color,
    val lower: ReelLower,
    val vuFace: List<Color> = listOf(Color(0xFFFFE6A6), Color(0xFFF0C15A)),
)

fun reelStyleOf(skin: PlayerSkin): ReelDeckStyle {
    val chrome = listOf(Color(0xFFF4F5F7), Color(0xFF8E949B), Color(0xFFE2E5E9), Color(0xFF6E747C), Color(0xFFF4F5F7))
    val silverPanel = listOf(Color(0xFFE9EBEE), Color(0xFFCDD1D6), Color(0xFFE2E5E8))
    return when (skin) {
        PlayerSkin.REEL_BLUE -> ReelDeckStyle(
            panel = silverPanel, brushed = true, ink = Color(0xFF22262B),
            flange = listOf(Color(0xFF1F5FD6), Color(0xFF2E78F0), Color(0xFF1546A8), Color(0xFF2E78F0), Color(0xFF1F5FD6)),
            flangeEdge = Color(0xFF103A8C), windows = ReelWindows.THREE, hub = ReelHub.SILVER,
            reelText = null, reelTextColor = Color.White,
            head = Color(0xFF16181B), headAccent = Color(0xFFE4E7EA), knob = chrome,
            button = Color(0xFF101114), lower = ReelLower.CLASSIC,
        )
        PlayerSkin.REEL_GOLD -> ReelDeckStyle(
            panel = silverPanel, brushed = true, ink = Color(0xFF22262B),
            flange = listOf(Color(0xFFB8892E), Color(0xFFEBC66A), Color(0xFF9C7322), Color(0xFFF2D37E), Color(0xFFB8892E)),
            flangeEdge = Color(0xFF7A5A18), windows = ReelWindows.SIX_HOLES, hub = ReelHub.NAB,
            reelText = null, reelTextColor = Color(0xFF5A3F0C),
            head = Color(0xFF16181B), headAccent = Color(0xFFE4E7EA), knob = chrome,
            button = Color(0xFF101114), lower = ReelLower.CLASSIC,
        )
        PlayerSkin.REEL_RED -> ReelDeckStyle(
            panel = listOf(Color(0xFFD3202A), Color(0xFFA5121B), Color(0xFFC81B25)), brushed = false, ink = Color(0xFFFFE9E9),
            flange = listOf(Color(0xFFC0161F), Color(0xFFE8343E), Color(0xFF94101A), Color(0xFFE8343E), Color(0xFFC0161F)),
            flangeEdge = Color(0xFF7A0A12), windows = ReelWindows.NARROW, hub = ReelHub.NAB,
            reelText = "LIMITED" to "EDITION", reelTextColor = Color.White,
            head = Color(0xFFB0141D), headAccent = Color(0xFFFFD7D7), knob = listOf(Color(0xFF3A3A3A), Color(0xFF0E0E0E), Color(0xFF2A2A2A), Color(0xFF0E0E0E), Color(0xFF3A3A3A)),
            button = Color(0xFF1A1A1A), lower = ReelLower.WINDOW_VU,
        )
        PlayerSkin.REEL_STUDIO -> ReelDeckStyle(
            panel = silverPanel, brushed = true, ink = Color(0xFF22262B),
            flange = listOf(Color(0xFFF2F3F5), Color(0xFFB9BEC5), Color(0xFFFFFFFF), Color(0xFFA9AFB7), Color(0xFFF2F3F5)),
            flangeEdge = Color(0xFF8E949B), windows = ReelWindows.NARROW, hub = ReelHub.NAB,
            reelText = "1" to "2", reelTextColor = Color(0xFF22262B),
            head = Color(0xFFD9DCE0), headAccent = Color(0xFF22262B), knob = chrome,
            button = Color(0xFFE9EBEE), lower = ReelLower.WINDOW_VU,
        )
        else -> ReelDeckStyle( // REEL_GREY – studio xám, cuộn xanh lục bảo
            panel = listOf(Color(0xFF4A4D52), Color(0xFF3A3C40), Color(0xFF45484C)), brushed = false, ink = Color(0xFFE6E8EB),
            flange = listOf(Color(0xFF0E8F6E), Color(0xFF2CC79B), Color(0xFF07654D), Color(0xFF34D3A5), Color(0xFF0E8F6E)),
            flangeEdge = Color(0xFF054534), windows = ReelWindows.THREE, hub = ReelHub.NAB,
            reelText = null, reelTextColor = Color(0xFF22262B),
            head = Color(0xFFBFC4CA), headAccent = Color(0xFF2A2C30), knob = chrome,
            button = Color(0xFF2A2C30), lower = ReelLower.STUDIO,
            vuFace = listOf(Color(0xFFFFF1DA), Color(0xFFF7C99A)),
        )
    }
}

// ======================= Cuộn băng =======================

private fun DrawScope.drawReel(
    c: Offset, r: Float, angle: Float, packNorm: Float, style: ReelDeckStyle, text: String?, tm: TextMeasurer,
) {
    val hubR = r * 0.3f
    // bóng đổ
    drawCircle(Color.Black.copy(alpha = 0.35f), r * 1.01f, c + Offset(r * 0.03f, r * 0.05f))
    // lớp băng từ (thấy qua cửa sổ)
    val pack = hubR + (r * 0.93f - hubR) * ((packNorm - 0.36f) / 0.64f).coerceIn(0f, 1f)
    drawCircle(Color(0xFF151210), r * 0.97f, c)          // mặt sau tối
    drawCircle(Color(0xFF3A2A1E), pack, c)
    for (i in 1..6) drawCircle(Color.White.copy(alpha = 0.05f), hubR + (pack - hubR) * i / 6.5f, c, style = Stroke(r * 0.006f))
    drawCircle(
        Brush.sweepGradient(
            0f to Color.Transparent, 0.12f to Color.White.copy(alpha = 0.18f), 0.22f to Color.Transparent,
            0.6f to Color.Transparent, 0.7f to Color.White.copy(alpha = 0.1f), 0.8f to Color.Transparent, 1f to Color.Transparent,
            center = c
        ), pack, c
    )

    rotate(angle, pivot = c) {
        // mặt bích có khoét cửa sổ
        val flange = Path().apply {
            addOval(Rect(c.x - r, c.y - r, c.x + r, c.y + r))
            when (style.windows) {
                ReelWindows.SIX_HOLES -> for (k in 0 until 6) {
                    val t = Math.toRadians(k * 60.0 + 30)
                    val hc = Offset(c.x + r * 0.6f * cos(t).toFloat(), c.y + r * 0.6f * sin(t).toFloat())
                    addOval(Rect(hc.x - r * 0.2f, hc.y - r * 0.2f, hc.x + r * 0.2f, hc.y + r * 0.2f))
                }
                else -> {
                    val sweep = if (style.windows == ReelWindows.THREE) 72f else 46f
                    for (k in 0 until 3) {
                        val start = k * 120f - 90f - sweep / 2
                        val ro = r * 0.88f
                        val ri = r * (if (style.windows == ReelWindows.THREE) 0.38f else 0.5f)
                        val win = Path().apply {
                            arcTo(Rect(c.x - ro, c.y - ro, c.x + ro, c.y + ro), start, sweep, true)
                            arcTo(Rect(c.x - ri, c.y - ri, c.x + ri, c.y + ri), start + sweep, -sweep, false)
                            close()
                        }
                        addPath(win)
                    }
                }
            }
            fillType = PathFillType.EvenOdd
        }
        drawPath(flange, Brush.sweepGradient(style.flange, c))
        drawPath(flange, style.flangeEdge.copy(alpha = 0.6f), style = Stroke(r * 0.008f))
        drawCircle(style.flangeEdge, r, c, style = Stroke(r * 0.02f))
        // chữ trên mặt bích
        text?.let {
            label(tm, it, Offset(c.x, c.y - r * 0.68f), r * (if (it.length <= 2) 0.16f else 0.08f), style.reelTextColor, FontWeight.Bold, family = FontFamily.Serif, spacing = r * 0.01f)
        }
        // trục giữa
        when (style.hub) {
            ReelHub.SILVER -> {
                drawCircle(Brush.radialGradient(listOf(Color(0xFFF7F8FA), Color(0xFFB9BEC5)), c, hubR), hubR, c)
                for (k in 0 until 3) {
                    val t = Math.toRadians(k * 120.0 + 30)
                    drawCircle(Color(0xFF111111), hubR * 0.16f, Offset(c.x + hubR * 0.55f * cos(t).toFloat(), c.y + hubR * 0.55f * sin(t).toFloat()))
                }
                drawCircle(Color(0xFF111111), hubR * 0.3f, c)
            }
            ReelHub.NAB -> {
                drawCircle(Color(0xFF151515), hubR * 0.95f, c)
                drawCircle(Color(0xFF2A2A2A), hubR * 0.72f, c, style = Stroke(hubR * 0.08f))
                for (k in 0 until 6) {
                    rotate(k * 60f, pivot = c) {
                        drawRoundRect(Color(0xFF2E2E2E), Offset(c.x - hubR * 0.1f, c.y - hubR * 1.02f), Size(hubR * 0.2f, hubR * 0.18f), CornerRadius(hubR * 0.04f))
                    }
                }
                drawCircle(Color(0xFF0A0A0A), hubR * 0.45f, c)
            }
        }
        // khoá trục 3 tai
        for (k in 0 until 3) {
            rotate(k * 120f, pivot = c) {
                drawLine(Color(0xFFBFC4CA), c, Offset(c.x, c.y - hubR * 0.3f), hubR * 0.1f, cap = StrokeCap.Round)
            }
        }
        drawCircle(Color(0xFF8E949B), hubR * 0.1f, c)
    }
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

private fun DrawScope.knob(c: Offset, r: Float, colors: List<Color>, ink: Color, tm: TextMeasurer, name: String?) {
    drawCircle(Color.Black.copy(alpha = 0.35f), r * 1.05f, c + Offset(r * 0.08f, r * 0.12f))
    for (i in 0..10) {
        val t = Math.toRadians(135.0 + i * 27.0)
        drawLine(ink.copy(alpha = 0.6f), c + Offset(cos(t).toFloat(), sin(t).toFloat()) * (r * 1.2f), c + Offset(cos(t).toFloat(), sin(t).toFloat()) * (r * 1.35f), r * 0.06f)
    }
    drawCircle(Brush.sweepGradient(colors, c), r, c)
    drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.5f), Color.Transparent), c - Offset(r * 0.3f, r * 0.3f), r), r * 0.78f, c)
    drawCircle(Color.Black.copy(alpha = 0.3f), r, c, style = Stroke(r * 0.05f))
    drawLine(Color(0xFF222222), c, c + Offset(-r * 0.45f, -r * 0.6f), r * 0.1f, cap = StrokeCap.Round)
    name?.let { label(tm, it, Offset(c.x, c.y + r * 1.7f), r * 0.42f, ink, FontWeight.Bold) }
}

private fun DrawScope.toggle(c: Offset, w: Float, up: Boolean, ink: Color, tm: TextMeasurer, name: String) {
    label(tm, name, Offset(c.x, c.y - w * 0.04f), w * 0.016f, ink, FontWeight.Bold)
    drawRoundRect(Color(0xFF111111), c - Offset(w * 0.012f, w * 0.02f), Size(w * 0.024f, w * 0.04f), CornerRadius(w * 0.006f))
    val tip = c + Offset(0f, if (up) -w * 0.022f else w * 0.022f)
    drawLine(Brush.horizontalGradient(listOf(Color(0xFFE6E8EB), Color(0xFF7D838B)), c.x - w * 0.006f, c.x + w * 0.006f), c, tip, w * 0.011f, cap = StrokeCap.Round)
}

// ======================= Máy băng cối =======================

@Composable
fun ReelDeckFace(ui: DeckUi, anim: DeckAnim, style: ReelDeckStyle) {
    val tm = rememberTextMeasurer()
    Canvas(Modifier.fillMaxWidth().aspectRatio(0.86f)) {
        val w = size.width
        val h = size.height
        fun u(x: Float, y: Float) = Offset(w * x, w * y)
        val ink = style.ink

        // Mặt máy
        drawRoundRect(Brush.verticalGradient(style.panel), Offset.Zero, size, CornerRadius(w * 0.015f))
        if (style.brushed) drawBrushed(Rect(0f, 0f, w, h), 0.09f)
        for (p in listOf(u(0.025f, 0.025f), u(0.975f, 0.025f), u(0.025f, 0.7f), u(0.975f, 0.7f), Offset(w * 0.025f, h - w * 0.025f), Offset(w * 0.975f, h - w * 0.025f))) {
            drawScrew(p, w * 0.009f, Color(0xFFBFC4CA))
        }

        // Hai cuộn băng
        val (pl, pr) = packRadii(ui.progress)
        val reelR = w * 0.222f
        val cl = u(0.265f, 0.255f)
        val cr = u(0.735f, 0.255f)
        val packL = reelR * 0.3f + (reelR * 0.93f - reelR * 0.3f) * ((pl - 0.36f) / 0.64f).coerceIn(0f, 1f)
        val packR = reelR * 0.3f + (reelR * 0.93f - reelR * 0.3f) * ((pr - 0.36f) / 0.64f).coerceIn(0f, 1f)

        // Đường băng: cuộn trái -> tay căng -> đầu từ -> tay căng -> cuộn phải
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
        // tay căng băng
        for ((pivot, roll) in listOf(u(0.075f, 0.64f) to rollL, u(0.925f, 0.64f) to rollR)) {
            drawLine(Brush.linearGradient(listOf(Color(0xFFE6E8EB), Color(0xFF7D838B)), pivot, roll), pivot, roll, w * 0.02f, cap = StrokeCap.Round)
            drawCircle(Brush.radialGradient(listOf(Color(0xFFF7F8FA), Color(0xFF8E949B)), roll, w * 0.02f), w * 0.017f, roll)
            drawCircle(Color(0xFF333333), w * 0.006f, roll)
            drawCircle(Color(0xFF8E949B), w * 0.012f, pivot)
        }

        drawReel(cl, reelR, anim.leftAngle, pl, style, style.reelText?.first, tm)
        drawReel(cr, reelR, anim.rightAngle, pr, style, style.reelText?.second, tm)

        // Bộ đếm giữa hai cuộn
        drawCounter(Rect(w * 0.43f, w * 0.04f, w * 0.57f, w * 0.085f), ((ui.positionMs / 1000.0) * 1.6).toInt(), tm)

        // Cụm đầu từ có nắp che
        val cover = Path().apply {
            moveTo(w * 0.3f, w * 0.5f); lineTo(w * 0.7f, w * 0.5f)
            lineTo(w * 0.7f, w * 0.6f)
            quadraticTo(w * 0.7f, w * 0.645f, w * 0.64f, w * 0.645f)
            lineTo(w * 0.36f, w * 0.645f)
            quadraticTo(w * 0.3f, w * 0.645f, w * 0.3f, w * 0.6f)
            close()
        }
        drawPath(cover, Color.Black.copy(alpha = 0.3f), style = Stroke(w * 0.01f))
        drawPath(cover, Brush.verticalGradient(listOf(style.head, style.head.copy(alpha = 0.85f)), w * 0.5f, w * 0.645f))
        drawRect(Brush.verticalGradient(listOf(Color(0xFFF4F5F7), Color(0xFFA9AFB7)), w * 0.555f, w * 0.635f), u(0.33f, 0.555f), Size(w * 0.34f, w * 0.07f))
        label(tm, "3 HEAD · DIRECT DRIVE", u(0.5f, 0.518f), w * 0.02f, style.headAccent, FontWeight.Bold, spacing = w * 0.002f)
        label(tm, "AUTO REVERSE · STEREO", u(0.5f, 0.538f), w * 0.015f, style.headAccent.copy(alpha = 0.8f))
        label(tm, "TAPE DECK", u(0.5f, 0.59f), w * 0.024f, Color(0xFF22262B), FontWeight.Black, family = FontFamily.Serif, spacing = w * 0.004f)
        // trục capstan + núm
        drawCircle(Color(0xFF111111), w * 0.042f, u(0.5f, 0.685f))
        drawCircle(Brush.sweepGradient(style.knob, u(0.5f, 0.685f)), w * 0.03f, u(0.5f, 0.685f))
        // đèn hướng chạy
        drawLine(if (ui.playing) Color(0xFF00E676) else Color(0xFF1E3D27), u(0.62f, 0.69f), u(0.65f, 0.69f), w * 0.012f, cap = StrokeCap.Round)

        // ---------- Phần điều khiển dưới ----------
        val vuFace = Brush.verticalGradient(style.vuFace)
        when (style.lower) {
            ReelLower.CLASSIC -> {
                toggle(u(0.08f, 0.79f), w, true, ink, tm, "POWER")
                toggle(u(0.17f, 0.79f), w, false, ink, tm, "SPEED")
                toggle(u(0.08f, 0.9f), w, true, ink, tm, "MONITOR")
                toggle(u(0.17f, 0.9f), w, false, ink, tm, "SOURCE")
                knob(u(0.27f, 0.915f), w * 0.032f, style.knob, ink, tm, "OUTPUT")
                // 2 đồng hồ VU có viền crôm
                for ((i, ch) in listOf("L", "R").withIndex()) {
                    val l = w * (0.34f + i * 0.17f)
                    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFF4F5F7), Color(0xFF9EA4AB))), Offset(l - w * 0.01f, w * 0.76f), Size(w * 0.17f, w * 0.15f), CornerRadius(w * 0.008f))
                    drawVuMeter(Rect(l, w * 0.77f, l + w * 0.15f, w * 0.865f), if (i == 0) anim.needleL else anim.needleR, tm, vuFace, Color(0xFF2A1E0A), Color(0xFF111111), ch)
                }
                // phím chạy tròn đen + 2 núm lớn
                for (i in 0 until 5) {
                    val c = u(0.71f + i * 0.055f, 0.775f)
                    drawCircle(Color.Black.copy(alpha = 0.3f), w * 0.021f, c + Offset(w * 0.002f, w * 0.004f))
                    drawCircle(Brush.radialGradient(listOf(Color(0xFF3A3A3A), style.button), c, w * 0.02f), w * 0.019f, c)
                    if (i == 3 && ui.playing) drawCircle(Color(0xFF00E676), w * 0.004f, c)
                }
                knob(u(0.76f, 0.9f), w * 0.042f, style.knob, ink, tm, "LEFT")
                knob(u(0.9f, 0.9f), w * 0.042f, style.knob, ink, tm, "RIGHT")
                label(tm, "MIC · LINE", u(0.83f, 0.83f), w * 0.016f, ink, FontWeight.Bold)
                drawCircle(Color(0xFF111111), w * 0.014f, u(0.08f, 1.0f))
                drawCircle(Color(0xFF8E949B), w * 0.014f, u(0.08f, 1.0f), style = Stroke(w * 0.004f))
                label(tm, "PHONES", u(0.08f, 1.03f), w * 0.015f, ink, FontWeight.Bold)
                for ((i, n) in listOf("MIC L", "MIC R").withIndex()) {
                    val c = u(0.47f + i * 0.06f, 1.0f)
                    drawCircle(Color(0xFF111111), w * 0.012f, c)
                    label(tm, n, Offset(c.x, c.y + w * 0.028f), w * 0.013f, ink)
                }
            }
            ReelLower.WINDOW_VU -> {
                // cửa sổ VU đôi đèn nền
                val win = Rect(w * 0.06f, w * 0.83f, w * 0.52f, w * 0.97f)
                drawRoundRect(Color(0xFF0B0B0B), win.topLeft, win.size, CornerRadius(w * 0.01f))
                val face = Brush.verticalGradient(listOf(Color(0xFFFFD98A), Color(0xFFE9A43A)))
                drawVuMeter(Rect(win.left + w * 0.015f, win.top + w * 0.012f, win.center.x - w * 0.006f, win.bottom - w * 0.012f), anim.needleL, tm, face, Color(0xFF2A1A05), Color(0xFF050505), "L")
                drawVuMeter(Rect(win.center.x + w * 0.006f, win.top + w * 0.012f, win.right - w * 0.015f, win.bottom - w * 0.012f), anim.needleR, tm, face, Color(0xFF2A1A05), Color(0xFF050505), "R")
                label(tm, "4-TRACK STEREO TAPE DECK", Offset(win.left, w * 0.8f), w * 0.02f, ink, FontWeight.Bold, align = -1, spacing = w * 0.002f)
                // phím mềm vuông
                val pad = Rect(w * 0.6f, w * 0.74f, w * 0.94f, w * 0.84f)
                drawRoundRect(Color(0xFF151515), pad.topLeft, pad.size, CornerRadius(w * 0.008f))
                for (row in 0 until 2) for (col in 0 until 4) {
                    val l = pad.left + w * 0.008f + col * w * 0.083f
                    val t = pad.top + w * 0.008f + row * w * 0.047f
                    drawRoundRect(style.button.copy(alpha = 0.9f), Offset(l, t), Size(w * 0.075f, w * 0.04f), CornerRadius(w * 0.004f))
                    if (row == 0 && col == 0) drawCircle(Color(0xFFFF1744), w * 0.006f, Offset(l + w * 0.0375f, t + w * 0.02f))
                    if (row == 1 && col == 1 && ui.playing) drawCircle(Color(0xFF00E676), w * 0.006f, Offset(l + w * 0.0375f, t + w * 0.02f))
                }
                knob(u(0.68f, 0.92f), w * 0.045f, style.knob, ink, tm, "REC L")
                knob(u(0.85f, 0.92f), w * 0.045f, style.knob, ink, tm, "REC R")
                for (i in 0 until 6) {
                    toggle(u(0.1f + i * 0.075f, 1.06f), w, i % 2 == 0, ink, tm, listOf("POWER", "SPEED", "REEL", "MONITOR", "EQ", "MODE")[i])
                }
                drawCircle(Color(0xFF111111), w * 0.014f, u(0.62f, 1.06f))
                label(tm, "PHONES", u(0.62f, 1.09f), w * 0.015f, ink, FontWeight.Bold)
            }
            ReelLower.STUDIO -> {
                // hàng phím vuông, phím sáng cam
                val row = w * 0.76f
                val names = listOf("POWER", "SEL", "SYNC", "LEFT", "RIGHT", "PAUSE", "◀", "▶", "PLAY", "STOP", "REC")
                names.forEachIndexed { i, n ->
                    val l = w * (0.05f + i * 0.082f)
                    val lit = (n == "LEFT" || n == "RIGHT") || (n == "PLAY" && ui.playing) || (n == "STOP" && !ui.playing)
                    drawRoundRect(Color(0xFF1C1D20), Offset(l, row), Size(w * 0.066f, w * 0.045f), CornerRadius(w * 0.004f))
                    drawRoundRect(if (lit) Color(0xFFFF8A3D) else Color(0xFF3A3C40), Offset(l + w * 0.004f, row + w * 0.004f), Size(w * 0.058f, w * 0.037f), CornerRadius(w * 0.003f))
                    label(tm, n, Offset(l + w * 0.033f, row - w * 0.014f), w * 0.013f, ink, FontWeight.Bold)
                }
                // VU đơn + thanh trượt
                val vu = Rect(w * 0.1f, w * 0.85f, w * 0.3f, w * 0.99f)
                drawVuMeter(vu, (anim.needleL + anim.needleR) / 2f, tm, Brush.verticalGradient(style.vuFace), Color(0xFF3A1A05), Color(0xFF2A2C30), "L+R")
                for (i in 0 until 8) {
                    val x = w * (0.38f + i * 0.075f)
                    if (i == 3 || i == 6) continue
                    drawRoundRect(Color(0xFF151618), Offset(x - w * 0.005f, w * 0.86f), Size(w * 0.01f, w * 0.13f), CornerRadius(w * 0.005f))
                    val ky = w * (0.88f + ((i * 37) % 7) / 7f * 0.08f)
                    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFF4F5F7), Color(0xFF8E949B)), ky - w * 0.012f, ky + w * 0.012f), Offset(x - w * 0.02f, ky - w * 0.012f), Size(w * 0.04f, w * 0.024f), CornerRadius(w * 0.003f))
                }
                knob(u(0.6f, 0.92f), w * 0.028f, style.knob, ink, tm, "INPUT")
                knob(u(0.83f, 0.92f), w * 0.028f, style.knob, ink, tm, "TREBLE")
            }
        }
    }
}
