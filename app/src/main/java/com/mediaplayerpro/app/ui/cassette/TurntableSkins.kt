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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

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
    Canvas(Modifier.fillMaxWidth().aspectRatio(0.8f)) {
        val w = size.width
        val h = size.height
        val brass = listOf(Color(0xFF8C6A1F), Color(0xFFF3D27A), Color(0xFFB8892E), Color(0xFFFFE9A6), Color(0xFF8C6A1F))
        val woodDark = Color(0xFF3E1F0E)
        val woodLight = Color(0xFF7A4122)

        // Hộp gỗ: mặt trên (phối cảnh) + mặt trước
        val topFace = Path().apply {
            moveTo(w * 0.13f, h * 0.59f); lineTo(w * 0.87f, h * 0.59f)
            lineTo(w * 0.94f, h * 0.79f); lineTo(w * 0.06f, h * 0.79f); close()
        }
        drawPath(topFace, Brush.verticalGradient(listOf(woodLight, Color(0xFF5A2E16)), h * 0.59f, h * 0.79f))
        val front = Rect(w * 0.06f, h * 0.79f, w * 0.94f, h * 0.975f)
        drawRect(Brush.verticalGradient(listOf(Color(0xFF5A2E16), woodDark), front.top, front.bottom), front.topLeft, front.size)
        drawWoodGrain(front, Color(0xFF1A0C05), 12, 5)
        drawRect(Color(0xFFD4AF37), Offset(front.left, front.top), Size(front.width, h * 0.006f))
        drawRect(Color(0xFFD4AF37).copy(alpha = 0.6f), Offset(front.left + w * 0.03f, front.top + h * 0.025f), Size(front.width - w * 0.06f, front.height - h * 0.05f), style = Stroke(w * 0.003f))
        label(tm, "GRAMOPHONE", Offset(w * 0.5f, front.center.y), w * 0.045f, Color(0xFFF3D27A), FontWeight.Bold, family = FontFamily.Serif, spacing = w * 0.008f)
        // tay quay lên dây cót
        drawLine(Color(0xFFC0C4C9), Offset(w * 0.94f, h * 0.86f), Offset(w * 0.99f, h * 0.86f), w * 0.012f, cap = StrokeCap.Round)
        drawLine(Color(0xFFC0C4C9), Offset(w * 0.99f, h * 0.86f), Offset(w * 0.99f, h * 0.93f), w * 0.012f, cap = StrokeCap.Round)
        drawCircle(woodDark, w * 0.014f, Offset(w * 0.99f, h * 0.935f))

        // Mâm + đĩa trong phối cảnh nghiêng
        val c = Offset(w * 0.47f, h * 0.69f)
        val pr = w * 0.32f
        val squash = 0.32f
        tilted(c, squash) {
            drawCircle(Color.Black.copy(alpha = 0.35f), pr * 1.04f, c + Offset(0f, pr * 0.09f))
            drawPlatter(
                c, pr, anim.platterAngle, Color(0xFF1B5E20),
                rim = listOf(Color(0xFFB8892E), Color(0xFF6E4F12), Color(0xFFE6C36A), Color(0xFF6E4F12), Color(0xFFB8892E))
            )
            drawRecord(
                c, pr, disc, anim.platterAngle,
                RecordLook(label = Color(0xFF0D2A5C), labelInk = Color(0xFFF3D27A)),
                Color(0xFF1B5E20), ui.title, ui.artist, tm
            )
        }

        // Ống dẫn và loa kèn
        val base = Offset(w * 0.82f, h * 0.64f)
        val neck = Offset(w * 0.75f, h * 0.43f)
        drawCircle(Brush.radialGradient(brass, base, w * 0.04f), w * 0.04f, base)
        drawLine(Brush.horizontalGradient(brass, base.x - w * 0.02f, base.x + w * 0.02f), base, neck, w * 0.035f, cap = StrokeCap.Round)

        val bell = Offset(w * 0.37f, h * 0.2f)
        val rx = w * 0.33f
        val ry = w * 0.21f
        fun rim(deg: Float): Offset {
            val t = Math.toRadians(deg.toDouble())
            return Offset(bell.x + rx * cos(t).toFloat(), bell.y + ry * sin(t).toFloat())
        }
        // Hai điểm tiếp tuyến từ cổ loa tới miệng loa
        var t1 = 0f
        var t2 = 180f
        var prevSign = 0f
        var found = 0
        for (i in 0 until 360) {
            val a = i.toFloat()
            val p = rim(a)
            val tr = Math.toRadians(a.toDouble())
            val tan = Offset(-rx * sin(tr).toFloat(), ry * cos(tr).toFloat())
            val v = p - neck
            val cross = v.x * tan.y - v.y * tan.x
            val sign = if (cross >= 0f) 1f else -1f
            if (prevSign != 0f && sign != prevSign) {
                if (found == 0) t1 = a else t2 = a
                found++
            }
            prevSign = sign
        }
        val hornBody = Path().apply {
            moveTo(neck.x, neck.y)
            lineTo(rim(t1).x, rim(t1).y)
            lineTo(rim(t2).x, rim(t2).y)
            close()
        }
        drawPath(hornBody, Brush.linearGradient(brass, start = rim(t1), end = rim(t2)))
        for (k in 0 until 10) {
            val a = t1 + (t2 - t1) * k / 9f
            drawLine(Color(0xFF6E4F12).copy(alpha = 0.6f), neck, rim(a), w * 0.003f)
        }
        // Miệng loa
        drawOval(Brush.linearGradient(brass, start = Offset(bell.x - rx, bell.y), end = Offset(bell.x + rx, bell.y)), Offset(bell.x - rx, bell.y - ry), Size(rx * 2, ry * 2))
        val throat = bell + (neck - bell) * 0.12f
        drawOval(
            Brush.radialGradient(listOf(Color(0xFF2B1A05), Color(0xFF7A5A18), Color(0xFFE6C36A)), throat, rx * 0.95f),
            Offset(bell.x - rx * 0.93f, bell.y - ry * 0.93f), Size(rx * 1.86f, ry * 1.86f)
        )
        for (k in 0 until 12) {
            val p = rim(k * 30f)
            drawLine(Color(0xFF5A3F0C).copy(alpha = 0.5f), throat, bell + (p - bell) * 0.93f, w * 0.0025f)
        }
        drawOval(Color(0xFFFFE9A6), Offset(bell.x - rx, bell.y - ry), Size(rx * 2, ry * 2), style = Stroke(w * 0.008f))
        // Loa kèn rung nhẹ theo tiếng bass
        if (anim.bass > 0.05f) {
            drawOval(
                Color(0xFFFFE9A6).copy(alpha = (anim.bass * 0.35f).coerceAtMost(0.4f)),
                Offset(bell.x - rx * 1.04f, bell.y - ry * 1.04f), Size(rx * 2.08f, ry * 2.08f), style = Stroke(w * 0.006f)
            )
        }

        // Hộp âm (soundbox) trên đĩa
        val geo = recordGeo(pr, disc)
        val rr = geo.grooveOuter - (geo.grooveOuter - geo.grooveInner) * ui.progress
        val ang = Math.toRadians(20.0)
        val onRecord = Offset(c.x + rr * cos(ang).toFloat(), c.y + rr * sin(ang).toFloat() * squash)
        val rest = Offset(w * 0.9f, h * 0.7f)
        val tip = rest + (onRecord - rest) * anim.armSwing - Offset(0f, h * 0.015f * anim.armLift)
        val box = tip - Offset(0f, w * 0.07f)
        drawLine(Brush.horizontalGradient(brass, base.x - w * 0.1f, base.x + w * 0.05f), base, box + Offset(w * 0.02f, -w * 0.03f), w * 0.026f, cap = StrokeCap.Round)
        drawLine(Brush.horizontalGradient(brass), box + Offset(w * 0.02f, -w * 0.03f), box, w * 0.022f, cap = StrokeCap.Round)
        drawCircle(Color.Black.copy(alpha = 0.3f), w * 0.052f, box + Offset(w * 0.006f, w * 0.008f))
        drawCircle(Brush.radialGradient(listOf(Color(0xFFF2F2F2), Color(0xFF8E949B)), box, w * 0.052f), w * 0.05f, box)
        drawCircle(Color(0xFFE6B866).copy(alpha = 0.75f), w * 0.034f, box)
        drawCircle(Color(0xFF8E949B), w * 0.008f, box)
        drawLine(Color(0xFF8E949B), box + Offset(0f, w * 0.05f), tip, w * 0.006f)
        speedPlate(tm, disc, Offset(w * 0.2f, h * 0.555f), w, Color(0xFFF3D27A), Color(0xFFFFB300))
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
