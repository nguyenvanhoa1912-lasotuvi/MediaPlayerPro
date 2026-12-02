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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import com.mediaplayerpro.app.ui.util.formatTime
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** Các mẫu máy hát đĩa than – thiết kế nguyên bản, không mô phỏng sản phẩm/nhãn hiệu cụ thể. */

private fun armLength(pivot: Offset, c: Offset) = hypot(pivot.x - c.x, pivot.y - c.y) * 0.985f

/** Bảng nhỏ "33 · 45 · 78" có đèn báo tốc độ đang chọn. */
private fun DrawScope.speedPlate(tm: TextMeasurer, disc: DiscType, center: Offset, w: Float, ink: Color, led: Color) {
    DiscType.entries.forEachIndexed { i, d ->
        val x = center.x + (i - 1) * w * 0.075f
        val on = d == disc
        drawCircle(if (on) led else led.copy(alpha = 0.18f), w * 0.009f, Offset(x, center.y - w * 0.022f))
        label(tm, d.label, Offset(x, center.y + w * 0.008f), w * 0.026f, ink, FontWeight.Bold)
    }
}

// ============================ 1. Mâm gỗ cổ điển ============================

@Composable
fun WoodFace(ui: DeckUi, anim: DeckAnim, disc: DiscType) {
    val tm = rememberTextMeasurer()
    Canvas(Modifier.fillMaxWidth().aspectRatio(1.05f)) {
        val w = size.width
        val h = size.height
        drawWoodGrain(Rect(0f, 0f, w, h), Color(0xFF2A1408), 42)
        // bản lề nắp chống bụi
        for (x in listOf(0.18f, 0.82f)) {
            drawRoundRect(Color(0xFFB8BEC6), Offset(w * x - w * 0.05f, 0f), Size(w * 0.1f, h * 0.02f), CornerRadius(h * 0.006f))
        }
        val c = Offset(w * 0.42f, h * 0.52f)
        val pr = w * 0.36f
        drawPlatter(c, pr, anim.platterAngle, Color(0xFF1C1C1C))
        drawRecord(
            c, pr, disc, anim.platterAngle,
            RecordLook(label = Color(0xFFB71C1C), labelInk = Color(0xFFFFF3E0)),
            Color(0xFF1C1C1C), ui.title, ui.artist, tm
        )
        val pivot = Offset(w * 0.865f, h * 0.17f)
        drawTonearm(
            pivot, c, armLength(pivot, c), recordGeo(pr, disc), ui.progress, anim.armSwing, anim.armLift,
            ArmStyle(Color(0xFFDADDE1), Color(0xFFBFC4CA), Color(0xFF4E5257), Color(0xFF2B2B2B), Color(0xFFC62828))
        )
        // Bảng tên, tốc độ, đèn nguồn
        label(tm, "STEREO TURNTABLE", Offset(w * 0.04f, h * 0.955f), w * 0.027f, Color(0xFFEBD3AC), FontWeight.Bold, align = -1, spacing = w * 0.004f)
        speedPlate(tm, disc, Offset(w * 0.82f, h * 0.93f), w, Color(0xFFEBD3AC), Color(0xFFFF5722))
        drawCircle(if (ui.playing) Color(0xFFFF7043) else Color(0xFF4E1F12), w * 0.012f, Offset(w * 0.955f, h * 0.06f))
        label(tm, "POWER", Offset(w * 0.935f, h * 0.06f), w * 0.02f, Color(0xFFEBD3AC), align = 1)
    }
}

// ============================ 2. Mâm DJ ============================

@Composable
fun DjFace(ui: DeckUi, anim: DeckAnim, disc: DiscType) {
    val tm = rememberTextMeasurer()
    Canvas(Modifier.fillMaxWidth().aspectRatio(1.05f)) {
        val w = size.width
        val h = size.height
        val silver = Color(0xFFC7CCD2)
        drawBrushed(Rect(0f, 0f, w, h), 0.025f)
        val c = Offset(w * 0.42f, h * 0.52f)
        val pr = w * 0.36f
        drawPlatter(
            c, pr, anim.platterAngle, Color(0xFF111111), strobe = true,
            rim = listOf(Color(0xFFBFC4CA), Color(0xFF6E737A), Color(0xFFDDE0E4), Color(0xFF61666D), Color(0xFFBFC4CA))
        )
        drawRecord(
            c, pr, disc, anim.platterAngle,
            RecordLook(label = Color(0xFFFF6D00), labelInk = Color(0xFF111111)),
            Color(0xFF111111), ui.title, ui.artist, tm
        )
        // Đèn chiếu kim (target light)
        val lamp = Offset(w * 0.07f, h * 0.08f)
        drawCircle(Color(0xFF2B2E33), w * 0.03f, lamp)
        drawCircle(
            Brush.radialGradient(listOf(Color.White.copy(alpha = if (ui.playing) 0.9f else 0.3f), Color.Transparent), lamp, w * 0.05f),
            w * 0.05f, lamp
        )
        // Cần kim màu đen
        val pivot = Offset(w * 0.865f, h * 0.17f)
        drawTonearm(
            pivot, c, armLength(pivot, c), recordGeo(pr, disc), ui.progress, anim.armSwing, anim.armLift,
            ArmStyle(Color(0xFF1E1F22), Color(0xFF8E949B), Color(0xFF2F3135), Color(0xFF111111), Color(0xFF00B8D4), tubeWidth = 0.032f)
        )
        // Cần chỉnh pitch
        val track = Rect(w * 0.925f, h * 0.55f, w * 0.955f, h * 0.94f)
        drawRoundRect(Color(0xFF0A0B0C), track.topLeft, track.size, CornerRadius(w * 0.01f))
        for (i in 0..16) {
            val y = track.top + track.height * i / 16f
            drawLine(silver.copy(alpha = 0.5f), Offset(track.left - w * 0.02f, y), Offset(track.left - w * (if (i % 4 == 0) 0.035f else 0.027f), y), w * 0.002f)
        }
        val ky = track.center.y
        drawRoundRect(
            Brush.verticalGradient(listOf(Color(0xFFE8EAED), Color(0xFF8B9097)), ky - h * 0.025f, ky + h * 0.025f),
            Offset(track.left - w * 0.012f, ky - h * 0.022f), Size(track.width + w * 0.024f, h * 0.044f), CornerRadius(w * 0.006f)
        )
        drawLine(Color(0xFFFF3D00), Offset(track.left - w * 0.012f, ky), Offset(track.right + w * 0.012f, ky), w * 0.003f)
        label(tm, "PITCH", Offset(track.center.x - w * 0.012f, track.top - h * 0.03f), w * 0.022f, silver, FontWeight.Bold)
        label(tm, "0", Offset(track.left - w * 0.05f, ky), w * 0.022f, Color(0xFF4CE07A), FontWeight.Bold)
        // Nút START/STOP + đèn tốc độ
        val btn = Rect(w * 0.03f, h * 0.83f, w * 0.15f, h * 0.95f)
        drawRoundRect(Color(0xFF2A2C30), btn.topLeft, btn.size, CornerRadius(w * 0.01f))
        drawRoundRect(Color(0xFF45484E), btn.topLeft, btn.size, CornerRadius(w * 0.01f), style = Stroke(w * 0.003f))
        label(tm, "START", Offset(btn.center.x, btn.center.y - h * 0.015f), w * 0.022f, silver, FontWeight.Bold)
        label(tm, "STOP", Offset(btn.center.x, btn.center.y + h * 0.018f), w * 0.022f, silver, FontWeight.Bold)
        drawCircle(if (ui.playing) Color(0xFF4CE07A) else Color(0xFF1E3D27), w * 0.008f, Offset(btn.right - w * 0.015f, btn.top + w * 0.015f))
        speedPlate(tm, disc, Offset(w * 0.255f, h * 0.915f), w, silver, Color(0xFF00E5FF))
    }
}

// ============================ 3. Máy hát va-li ============================

@Composable
fun SuitcaseFace(ui: DeckUi, anim: DeckAnim, disc: DiscType) {
    val tm = rememberTextMeasurer()
    Canvas(Modifier.fillMaxWidth().aspectRatio(0.78f)) {
        val w = size.width
        val h = size.height
        val cream = Color(0xFFEDE3CC)
        val ink = Color(0xFF5D4037)

        // Nắp va-li mở: loa vải
        val lid = Rect(w * 0.03f, h * 0.015f, w * 0.97f, h * 0.36f)
        drawRoundRect(cream, lid.topLeft, lid.size, CornerRadius(w * 0.03f))
        val sc = Offset(w * 0.5f, h * 0.185f)
        val sr = w * 0.17f
        drawCircle(Color(0xFFB9A98A), sr * 1.08f, sc)
        drawCircle(Color(0xFF4A3A33), sr, sc)
        // vân vải lưới
        var k = -sr
        while (k <= sr) {
            val half = kotlin.math.sqrt((sr * sr - k * k).coerceAtLeast(0f))
            drawLine(Color.White.copy(alpha = 0.07f), Offset(sc.x - half, sc.y + k), Offset(sc.x + half, sc.y + k), w * 0.002f)
            drawLine(Color.Black.copy(alpha = 0.12f), Offset(sc.x + k, sc.y - half), Offset(sc.x + k, sc.y + half), w * 0.002f)
            k += sr / 18f
        }
        val pulse = 1f + 0.05f * anim.bass
        drawCircle(Color.Black.copy(alpha = 0.18f), sr * 0.55f * pulse, sc)
        drawCircle(Color(0xFFD4AF37), sr * 1.08f, sc, style = Stroke(w * 0.006f))
        label(tm, "PORTABLE STEREO", Offset(sc.x, lid.bottom - h * 0.025f), w * 0.03f, ink, FontWeight.Bold, spacing = w * 0.004f)

        // Bản lề
        drawRoundRect(Color(0xFFB0B4BA), Offset(w * 0.06f, h * 0.365f), Size(w * 0.88f, h * 0.018f), CornerRadius(h * 0.009f))

        // Mặt máy
        val plate = Rect(w * 0.03f, h * 0.395f, w * 0.97f, h * 0.985f)
        drawRoundRect(Color(0xFFDCD3C0), plate.topLeft, plate.size, CornerRadius(w * 0.03f))
        val c = Offset(w * 0.42f, h * 0.69f)
        val pr = w * 0.32f
        drawPlatter(
            c, pr, anim.platterAngle, Color(0xFF242424),
            rim = listOf(Color(0xFFCFC6B2), Color(0xFF9A907C), Color(0xFFE6DEC9), Color(0xFF8E846F), Color(0xFFCFC6B2))
        )
        drawRecord(
            c, pr, disc, anim.platterAngle,
            RecordLook(label = Color(0xFF00897B), labelInk = Color(0xFFFFF8E1)),
            Color(0xFF242424), ui.title, ui.artist, tm
        )
        val pivot = Offset(w * 0.86f, h * 0.47f)
        drawTonearm(
            pivot, c, armLength(pivot, c), recordGeo(pr, disc), ui.progress, anim.armSwing, anim.armLift,
            ArmStyle(Color(0xFFF3EBD8), Color(0xFFC9BFA8), Color(0xFFA1957C), Color(0xFFC9A227), Color(0xFF3E2723), tubeWidth = 0.04f)
        )
        speedPlate(tm, disc, Offset(w * 0.17f, h * 0.43f), w, ink, Color(0xFFE53935))
        // Núm vặn
        for ((i, name) in listOf("VOLUME", "TONE").withIndex()) {
            val kc = Offset(w * (0.79f + i * 0.11f), h * 0.925f)
            drawCircle(Color(0xFF3E2723), w * 0.038f, kc)
            drawCircle(Brush.radialGradient(listOf(Color(0xFFF5E6C8), Color(0xFFB8A37E)), kc, w * 0.03f), w * 0.03f, kc)
            drawLine(Color(0xFF3E2723), kc, kc + Offset(w * 0.012f, -w * 0.022f), w * 0.005f, cap = StrokeCap.Round)
            label(tm, name, Offset(kc.x, kc.y + w * 0.055f), w * 0.02f, ink, FontWeight.Bold)
        }
    }
}

// ============================ 4. Máy hát loa kèn ============================

@Composable
fun GramophoneFace(ui: DeckUi, anim: DeckAnim, disc: DiscType) {
    val tm = rememberTextMeasurer()
    Canvas(
        Modifier
            .fillMaxWidth()
            .aspectRatio(0.8f)
            .drawWithCache {
                // Loa kèn 3D tĩnh: tính lưới và tô bóng một lần, lưu thành ảnh
                val bmp = ImageBitmap(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1))
                CanvasDrawScope().draw(this, layoutDirection, androidx.compose.ui.graphics.Canvas(bmp), size) {
                    drawHorn3D(size.width)
                }
                onDrawBehind { drawImage(bmp) }
            }
    ) {
        val w = size.width
        fun u(x: Float, y: Float) = Offset(w * x, w * y)   // toạ độ theo bề rộng
        val gold = listOf(Color(0xFF8A6A2A), Color(0xFFF2DFA6), Color(0xFFC9A75A), Color(0xFFFFF3CF), Color(0xFF8A6A2A))
        val woodTop = Color(0xFF8A4B2A)
        val woodFront = Color(0xFF6B3519)
        val woodDark = Color(0xFF3E1C0B)

        // ---------- Hộp gỗ ----------
        // mặt trên
        val top = Path().apply {
            moveTo(w * 0.15f, w * 0.745f); lineTo(w * 0.85f, w * 0.745f)
            lineTo(w * 0.93f, w * 0.915f); lineTo(w * 0.07f, w * 0.915f); close()
        }
        drawPath(top, Brush.verticalGradient(listOf(Color(0xFF9C5A33), woodTop, Color(0xFF6F3A1D)), w * 0.745f, w * 0.915f))
        // gờ viền trước
        drawRoundRect(
            Brush.verticalGradient(listOf(Color(0xFFA9653C), woodFront, woodDark), w * 0.912f, w * 0.95f),
            u(0.05f, 0.912f), Size(w * 0.9f, w * 0.038f), CornerRadius(w * 0.012f)
        )
        drawLine(Color(0xFFE8C877), u(0.06f, 0.95f), u(0.94f, 0.95f), w * 0.003f)
        // mặt trước
        val front = Rect(w * 0.08f, w * 0.95f, w * 0.92f, w * 1.165f)
        drawRect(Brush.verticalGradient(listOf(woodFront, Color(0xFF552711)), front.top, front.bottom), front.topLeft, front.size)
        drawWoodGrain(front, Color(0xFF240E04), 14, 3)
        // chân đế
        drawRoundRect(
            Brush.verticalGradient(listOf(Color(0xFF8A4B2A), woodDark), w * 1.165f, w * 1.21f),
            u(0.04f, 1.165f), Size(w * 0.92f, w * 0.045f), CornerRadius(w * 0.02f)
        )
        drawLine(Color(0xFFE8C877).copy(alpha = 0.7f), u(0.06f, 1.168f), u(0.94f, 1.168f), w * 0.0025f)
        for (fx in listOf(0.09f, 0.91f)) {
            drawRoundRect(woodDark, u(fx - 0.035f, 1.205f), Size(w * 0.07f, w * 0.03f), CornerRadius(w * 0.01f))
        }
        // cột trụ vàng
        for (cx in listOf(0.125f, 0.875f)) {
            val l = w * (cx - 0.024f)
            val r = w * (cx + 0.024f)
            drawRect(Brush.horizontalGradient(gold, l, r), Offset(l, w * 0.965f), Size(r - l, w * 0.185f))
            for (k in 1..3) {
                val x = l + (r - l) * k / 4f
                drawLine(Color(0xFF6E5420).copy(alpha = 0.6f), Offset(x, w * 0.975f), Offset(x, w * 1.14f), w * 0.002f)
            }
            for (y in listOf(0.955f, 1.148f)) {
                drawRoundRect(Brush.horizontalGradient(gold, l - w * 0.01f, r + w * 0.01f), Offset(l - w * 0.01f, w * y), Size(r - l + w * 0.02f, w * 0.016f), CornerRadius(w * 0.004f))
            }
        }
        // hoa văn đen cuộn (cắt lộng)
        for (side in listOf(-1f, 1f)) {
            val cx = 0.5f + side * 0.22f
            val scroll = Color(0xFF120804)
            for ((dx, start) in listOf(-0.045f to 200f, 0.045f to 20f)) {
                val c = u(cx + dx * side, 0.99f)
                drawArc(scroll, start, 250f, false, c - Offset(w * 0.028f, w * 0.022f), Size(w * 0.056f, w * 0.044f), style = Stroke(w * 0.009f, cap = StrokeCap.Round))
                drawCircle(scroll, w * 0.008f, c)
            }
            drawLine(scroll, u(cx - 0.02f, 1.018f), u(cx + 0.02f, 1.018f), w * 0.008f, cap = StrokeCap.Round)
        }
        // loa tròn nan quạt (rung theo nhạc)
        for (cx in listOf(0.245f, 0.755f)) {
            val c = u(cx, 1.085f)
            val rr = w * 0.058f
            drawCircle(Brush.radialGradient(gold, c, rr * 1.1f), rr * 1.08f, c)
            drawCircle(Color(0xFF14100C), rr * 0.92f, c)
            val k = 1f + 0.06f * anim.bass.coerceIn(0f, 1.2f)
            for (i in 0 until 16) {
                val t = Math.toRadians(i * 22.5 + 8)
                drawLine(
                    Color(0xFFB8955A).copy(alpha = 0.8f),
                    c + Offset(cos(t).toFloat(), sin(t).toFloat()) * (rr * 0.22f * k),
                    c + Offset(cos(t + 0.5).toFloat(), sin(t + 0.5).toFloat()) * (rr * 0.86f),
                    w * 0.0035f
                )
            }
            drawCircle(Brush.radialGradient(gold, c, rr * 0.22f * k), rr * 0.2f * k, c)
        }
        // bảng điều khiển vàng hình vòm + màn hình số
        val panel = Path().apply {
            moveTo(w * 0.37f, w * 1.15f); lineTo(w * 0.37f, w * 1.02f)
            quadraticTo(w * 0.5f, w * 0.955f, w * 0.63f, w * 1.02f)
            lineTo(w * 0.63f, w * 1.15f); close()
        }
        drawPath(panel, Brush.horizontalGradient(listOf(Color(0xFFC9A75A), Color(0xFFF7E7B8), Color(0xFFD8B86E)), w * 0.37f, w * 0.63f))
        drawPath(panel, Color(0xFF6E5420), style = Stroke(w * 0.003f))
        val disp = Rect(w * 0.42f, w * 1.03f, w * 0.58f, w * 1.075f)
        drawRoundRect(Color(0xFF0B0B0B), disp.topLeft, disp.size, CornerRadius(w * 0.006f))
        label(tm, formatTime(ui.positionMs), disp.center, disp.height * 0.62f, Color(0xFFFF8A3D), FontWeight.Bold, family = FontFamily.Monospace)
        label(tm, "PLAYING", Offset(w * 0.5f, w * 1.017f), w * 0.016f, Color(0xFF5A4214), FontWeight.Bold)
        for (i in 0 until 5) {
            val c = u(0.4f + i * 0.05f, 1.115f)
            drawRoundRect(Color(0xFF8A6A2A), c - Offset(w * 0.017f, w * 0.011f), Size(w * 0.034f, w * 0.022f), CornerRadius(w * 0.005f))
            drawRoundRect(Color(0xFFF2DFA6), c - Offset(w * 0.015f, w * 0.010f), Size(w * 0.03f, w * 0.017f), CornerRadius(w * 0.004f))
        }

        // ---------- Mâm + đĩa (phối cảnh nghiêng) ----------
        val c = u(0.5f, 0.83f)
        val pr = w * 0.29f
        val squash = 0.28f
        tilted(c, squash) {
            drawCircle(Color.Black.copy(alpha = 0.35f), pr * 1.05f, c + Offset(0f, pr * 0.1f))
            drawPlatter(
                c, pr, anim.platterAngle, Color(0xFF2A2018),
                rim = listOf(Color(0xFFC9A75A), Color(0xFF7A5C24), Color(0xFFF2DFA6), Color(0xFF7A5C24), Color(0xFFC9A75A))
            )
            drawRecord(
                c, pr, disc, anim.platterAngle,
                RecordLook(label = Color(0xFF7A1F1F), labelInk = Color(0xFFF2DFA6)),
                Color(0xFF2A2018), ui.title, ui.artist, tm
            )
        }

        // ---------- Cổ loa cong chữ S ----------
        val base = u(0.81f, 0.775f)
        val c1 = u(0.85f, 0.68f)
        val c2 = u(0.73f, 0.69f)
        val throat = Offset(w * HORN_THROAT_X, w * HORN_THROAT_Y)
        for (i in 0..72) {
            val t = i / 72f
            val m = 1 - t
            val p = base * (m * m * m) + c1 * (3 * m * m * t) + c2 * (3 * m * t * t) + throat * (t * t * t)
            val rr = w * (0.021f - 0.004f * t)
            drawCircle(
                Brush.radialGradient(listOf(Color(0xFFFFF6D8), Color(0xFFD9B871), Color(0xFF6E5420)), p - Offset(rr * 0.35f, rr * 0.35f), rr * 1.3f),
                rr, p
            )
        }
        for (t in listOf(0.1f, 0.93f)) {
            val m = 1 - t
            val p = base * (m * m * m) + c1 * (3 * m * m * t) + c2 * (3 * m * t * t) + throat * (t * t * t)
            drawCircle(Brush.radialGradient(gold, p, w * 0.03f), w * 0.026f, p)
        }
        drawOval(Brush.radialGradient(gold, base, w * 0.05f), base - Offset(w * 0.045f, w * 0.016f), Size(w * 0.09f, w * 0.032f))

        // ---------- Cần + hộp âm ----------
        val geo = recordGeo(pr, disc)
        val rr = geo.grooveOuter - (geo.grooveOuter - geo.grooveInner) * ui.progress
        val ang = Math.toRadians(25.0)
        val onRecord = Offset(c.x + rr * cos(ang).toFloat(), c.y + rr * sin(ang).toFloat() * squash)
        val rest = u(0.92f, 0.86f)
        val tip = rest + (onRecord - rest) * anim.armSwing - Offset(0f, w * 0.02f * anim.armLift)
        val box = tip - Offset(0f, w * 0.06f)
        val joint = base + Offset(-w * 0.02f, -w * 0.035f)
        drawLine(Brush.linearGradient(gold, joint, box), joint, box + Offset(w * 0.035f, -w * 0.01f), w * 0.02f, cap = StrokeCap.Round)
        drawLine(Brush.linearGradient(gold, box, joint), box + Offset(w * 0.035f, -w * 0.01f), box, w * 0.017f, cap = StrokeCap.Round)
        drawCircle(Color.Black.copy(alpha = 0.3f), w * 0.045f, box + Offset(w * 0.006f, w * 0.008f))
        drawCircle(Brush.radialGradient(gold, box, w * 0.05f), w * 0.043f, box)
        drawCircle(Color(0xFFEBD9A8).copy(alpha = 0.8f), w * 0.028f, box)
        drawCircle(Color(0xFF8A6A2A), w * 0.007f, box)
        drawLine(Color(0xFF8A6A2A), box + Offset(0f, w * 0.043f), tip, w * 0.006f)

        speedPlate(tm, disc, u(0.17f, 0.69f), w, Color(0xFFF2DFA6), Color(0xFFFFB300))
    }
}

// ============================ 5. Mâm acrylic ============================

@Composable
fun AcrylicFace(ui: DeckUi, anim: DeckAnim, disc: DiscType) {
    val tm = rememberTextMeasurer()
    Canvas(Modifier.fillMaxWidth().aspectRatio(1.05f)) {
        val w = size.width
        val h = size.height
        val orange = Color(0xFFFF8A00)
        // Đế acrylic trong: các cạnh phản quang
        drawRoundRect(Color.White.copy(alpha = 0.05f), Offset(w * 0.015f, h * 0.015f), Size(w * 0.97f, h * 0.97f), CornerRadius(w * 0.03f))
        drawRoundRect(Color.White.copy(alpha = 0.18f), Offset(w * 0.015f, h * 0.015f), Size(w * 0.97f, h * 0.97f), CornerRadius(w * 0.03f), style = Stroke(w * 0.004f))
        drawLine(Color.White.copy(alpha = 0.12f), Offset(w * 0.05f, h * 0.03f), Offset(w * 0.5f, h * 0.03f), w * 0.004f)

        val c = Offset(w * 0.43f, h * 0.52f)
        val pr = w * 0.36f
        // Mô-tơ, puly và dây curoa (thấy qua mâm trong suốt)
        val pulley = Offset(w * 0.08f, h * 0.1f)
        val sub = pr * 0.55f
        drawLine(Color(0xFF111111), pulley + Offset(0f, -w * 0.022f), c + Offset(0f, -sub), w * 0.006f)
        drawLine(Color(0xFF111111), pulley + Offset(-w * 0.02f, w * 0.01f), c + Offset(-sub, 0f), w * 0.006f)
        drawCircle(Color(0xFF111111), sub, c, style = Stroke(w * 0.006f))
        drawCircle(Brush.radialGradient(listOf(Color(0xFFF2F2F2), Color(0xFF7D838B)), pulley, w * 0.035f), w * 0.03f, pulley)
        drawCircle(Color(0xFF111111), w * 0.03f, pulley, style = Stroke(w * 0.005f))
        drawCircle(Color(0xFF9EA4AB), sub * 0.98f, c)

        // Vòng LED dưới mâm sáng theo nhạc
        val glow = 0.25f + 0.6f * anim.bass.coerceIn(0f, 1f)
        drawCircle(
            Brush.radialGradient(listOf(Color.Transparent, orange.copy(alpha = glow), Color.Transparent), c, pr * 1.12f),
            pr * 1.12f, c
        )
        // Mâm acrylic trong suốt
        drawCircle(Color.White.copy(alpha = 0.10f), pr, c)
        drawCircle(Color.White.copy(alpha = 0.55f), pr, c, style = Stroke(w * 0.006f))
        drawCircle(Color.White.copy(alpha = 0.18f), pr * 0.96f, c, style = Stroke(w * 0.003f))
        drawRecord(
            c, pr, disc, anim.platterAngle,
            RecordLook(label = Color(0xFFF5F5F5), labelInk = Color(0xFF111111), labelRing = orange.copy(alpha = 0.6f)),
            Color(0xFF9EA4AB), ui.title, ui.artist, tm
        )
        val pivot = Offset(w * 0.87f, h * 0.17f)
        drawTonearm(
            pivot, c, armLength(pivot, c), recordGeo(pr, disc), ui.progress, anim.armSwing, anim.armLift,
            ArmStyle(Color(0xFF151515), Color(0xFFD5D9DE), Color(0xFFB5BBC2), Color(0xFF1E1E1E), orange, tubeWidth = 0.022f)
        )
        // Màn hình số tốc độ
        val disp = Rect(w * 0.04f, h * 0.86f, w * 0.27f, h * 0.96f)
        drawRoundRect(Color(0xFF07080A), disp.topLeft, disp.size, CornerRadius(w * 0.012f))
        val rpmText = when (disc) {
            DiscType.LP -> "33.3"
            DiscType.SINGLE -> "45.0"
            DiscType.SHELLAC -> "78.0"
        }
        label(tm, rpmText, Offset(disp.left + disp.width * 0.42f, disp.center.y), disp.height * 0.6f, orange, FontWeight.Bold, family = FontFamily.Monospace)
        label(tm, "RPM", Offset(disp.right - disp.width * 0.13f, disp.center.y + disp.height * 0.12f), disp.height * 0.22f, orange.copy(alpha = 0.8f), FontWeight.Bold)
        // Chân đế
        for (p in listOf(Offset(0.06f, 0.06f), Offset(0.94f, 0.94f), Offset(0.06f, 0.8f))) {
            drawCircle(Brush.radialGradient(listOf(Color(0xFFF2F2F2), Color(0xFF6D737A)), Offset(w * p.x, h * p.y), w * 0.022f), w * 0.02f, Offset(w * p.x, h * p.y))
        }
    }
}


// ======================= Loa kèn 3D =======================

private const val HORN_THROAT_X = 0.64f
private const val HORN_THROAT_Y = 0.62f

/** Bảng màu đồng thau bóng: tối -> vàng -> ánh sáng. */
private val BRASS_RAMP = listOf(
    0f to Color(0xFF463719), 0.35f to Color(0xFF967D46), 0.62f to Color(0xFFCDB778),
    0.82f to Color(0xFFEBDAA5), 1f to Color(0xFFFCF4D7),
)

private fun brassColor(v: Float): Color {
    val x = v.coerceIn(0f, 1f)
    for (i in 0 until BRASS_RAMP.size - 1) {
        val (a, ca) = BRASS_RAMP[i]
        val (b, cb) = BRASS_RAMP[i + 1]
        if (x <= b) {
            val t = (x - a) / (b - a)
            return Color(
                ca.red + (cb.red - ca.red) * t,
                ca.green + (cb.green - ca.green) * t,
                ca.blue + (cb.blue - ca.blue) * t,
            )
        }
    }
    return BRASS_RAMP.last().second
}

private class HornQuad(val z: Float, val path: Path, val color: Color)

/**
 * Loa kèn dạng "hoa bìm bìm": mặt tròn xoay loe theo hàm mũ, 10 cánh phồng nhẹ,
 * chiếu trực giao, tô bóng Lambert + phản xạ môi trường + điểm sáng, vẽ từ xa tới gần.
 * Toạ độ tính theo bề rộng [w].
 */
private fun DrawScope.drawHorn3D(w: Float) {
    val nr = 60
    val ns = 160
    val petals = 8
    val r0 = 0.026f
    val rBell = 0.31f
    val k = 4.8f
    val tx = HORN_THROAT_X
    val ty = HORN_THROAT_Y
    var ax = -0.24f; var ay = -0.29f; var az = 0.27f
    val lh = sqrt(ax * ax + ay * ay + az * az)
    ax /= lh; ay /= lh; az /= lh
    // U = A × (0,0,1), V = A × U
    var ux = ay; var uy = -ax; val uz = 0f
    val ul = sqrt(ux * ux + uy * uy); ux /= ul; uy /= ul
    val vx = ay * uz - az * uy
    val vy = az * ux - ax * uz
    val vz = ax * uy - ay * ux
    val ek = kotlin.math.exp(k) - 1f

    val px = FloatArray((nr + 1) * (ns + 1))
    val py = FloatArray(px.size)
    val pz = FloatArray(px.size)
    for (i in 0..nr) {
        val s = i.toFloat() / nr
        val r = r0 + (rBell - r0) * (kotlin.math.exp(k * s) - 1f) / ek
        val cx = tx + ax * lh * s
        val cy = ty + ay * lh * s
        val cz = az * lh * s
        for (j in 0..ns) {
            val th = 2.0 * Math.PI * j / ns + 0.2
            val f = (j.toFloat() / ns * petals) % 1f
            // cánh phồng tròn, rãnh giữa các cánh hõm vào
            val lobe = sin(Math.PI * f).toFloat().coerceAtLeast(0f).pow(0.7f)
            val bul = 1f + 0.13f * lobe * s.pow(1.6f) - 0.05f * s * s * s * (1f - lobe)
            val c = cos(th).toFloat()
            val sn = sin(th).toFloat()
            val idx = i * (ns + 1) + j
            px[idx] = cx + (ux * c + vx * sn) * r * bul
            py[idx] = cy + (uy * c + vy * sn) * r * bul
            pz[idx] = cz + (uz * c + vz * sn) * r * bul
        }
    }
    // Đèn chiếu từ trên-trái-trước
    var lx = -0.5f; var ly = -0.7f; var lz = 0.5f
    val ll = sqrt(lx * lx + ly * ly + lz * lz); lx /= ll; ly /= ll; lz /= ll
    var hx = lx; var hy = ly; var hz = lz + 1f
    val hl = sqrt(hx * hx + hy * hy + hz * hz); hx /= hl; hy /= hl; hz /= hl

    val quads = ArrayList<HornQuad>(nr * ns)
    for (i in 0 until nr) {
        for (j in 0 until ns) {
            val a = i * (ns + 1) + j
            val b = (i + 1) * (ns + 1) + j
            val c = (i + 1) * (ns + 1) + j + 1
            val d = i * (ns + 1) + j + 1
            val e1x = px[b] - px[a]; val e1y = py[b] - py[a]; val e1z = pz[b] - pz[a]
            val e2x = px[d] - px[a]; val e2y = py[d] - py[a]; val e2z = pz[d] - pz[a]
            var nx = e1y * e2z - e1z * e2y
            var ny = e1z * e2x - e1x * e2z
            var nz = e1x * e2y - e1y * e2x
            val nl = sqrt(nx * nx + ny * ny + nz * nz)
            if (nl == 0f) continue
            nx /= nl; ny /= nl; nz /= nl
            val mx = (px[a] + px[b] + px[c] + px[d]) / 4f
            val my = (py[a] + py[b] + py[c] + py[d]) / 4f
            val mz = (pz[a] + pz[b] + pz[c] + pz[d]) / 4f
            // hướng pháp tuyến ra phía ngoài thân loa
            val proj = (mx - tx) * ax + (my - ty) * ay + mz * az
            val ox = mx - (tx + ax * proj); val oy = my - (ty + ay * proj); val oz = mz - az * proj
            if (nx * ox + ny * oy + nz * oz < 0f) { nx = -nx; ny = -ny; nz = -nz }
            val facing = nz > 0f
            if (!facing) { nx = -nx; ny = -ny; nz = -nz }
            val dif = max(0f, nx * lx + ny * ly + nz * lz)
            val spec = max(0f, nx * hx + ny * hy + nz * hz).pow(18)
            val env = 0.5f - 0.5f * ny
            var v = (0.04f + 0.62f * dif + 0.2f * env) * 0.9f
            if (!facing) v *= 0.3f + 0.7f * (i.toFloat() / nr).pow(1.4f)
            val base = brassColor(v)
            val sp = 0.35f * spec
            val col = Color(
                min(1f, base.red + sp),
                min(1f, base.green + sp * 0.96f),
                min(1f, base.blue + sp * 0.82f),
            )
            val path = Path().apply {
                moveTo(px[a] * w, py[a] * w)
                lineTo(px[b] * w, py[b] * w)
                lineTo(px[c] * w, py[c] * w)
                lineTo(px[d] * w, py[d] * w)
                close()
            }
            quads.add(HornQuad(mz, path, col))
        }
    }
    quads.sortBy { it.z }
    val seam = Stroke(w * 0.0015f)
    for (q in quads) {
        drawPath(q.path, q.color)
        drawPath(q.path, q.color, style = seam)
    }
    // Gân nối giữa các cánh
    for (pj in 0 until petals) {
        val j = pj * ns / petals
        val rib = Path()
        for (i in 0..nr) {
            val idx = i * (ns + 1) + j
            if (i == 0) rib.moveTo(px[idx] * w, py[idx] * w) else rib.lineTo(px[idx] * w, py[idx] * w)
        }
        drawPath(rib, Color(0xFF5F4B1E), style = Stroke(w * 0.0045f))
    }
    // Mép loa cuộn viền sáng
    val rim = Path()
    for (j in 0..ns) {
        val idx = nr * (ns + 1) + j
        if (j == 0) rim.moveTo(px[idx] * w, py[idx] * w) else rim.lineTo(px[idx] * w, py[idx] * w)
    }
    drawPath(rim, Color(0xFF78602D), style = Stroke(w * 0.0055f))
    drawPath(rim, Color(0xFFFCF6DC), style = Stroke(w * 0.0022f))
}
