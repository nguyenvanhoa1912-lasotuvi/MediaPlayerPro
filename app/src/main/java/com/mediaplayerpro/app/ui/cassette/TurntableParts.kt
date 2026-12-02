package com.mediaplayerpro.app.ui.cassette

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.view.SoundEffectConstants
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

// ======================= Đĩa than =======================

data class RecordLook(
    val label: Color,
    val labelInk: Color,
    val labelRing: Color = labelInk.copy(alpha = 0.35f),
    val vinyl: Color = Color(0xFF0E0E10),
)

/** Bán kính đĩa và vùng có rãnh (để tính đường đi của kim). */
data class RecordGeo(val radius: Float, val labelR: Float, val grooveOuter: Float, val grooveInner: Float)

fun recordGeo(platterR: Float, disc: DiscType): RecordGeo {
    val r = platterR * when (disc) {
        DiscType.LP -> 0.98f
        DiscType.SINGLE -> 0.6f
        DiscType.SHELLAC -> 0.84f
    }
    val lr = r * when (disc) {
        DiscType.LP -> 0.335f
        DiscType.SINGLE -> 0.5f
        DiscType.SHELLAC -> 0.38f
    }
    return RecordGeo(r, lr, r * 0.955f, lr * 1.12f)
}

/**
 * Vẽ đĩa nhìn từ trên xuống. Nhãn đĩa và chi tiết trên mặt đĩa quay theo [angle];
 * vệt phản quang đứng yên như ánh đèn thật.
 */
internal fun DrawScope.drawRecord(
    c: Offset,
    platterR: Float,
    disc: DiscType,
    angle: Float,
    look: RecordLook,
    holeColor: Color,
    title: String,
    artist: String,
    tm: TextMeasurer,
) {
    val g = recordGeo(platterR, disc)
    val r = g.radius
    val lr = g.labelR
    val vinyl = if (disc == DiscType.SHELLAC) Color(0xFF17120F) else look.vinyl

    drawCircle(Color.Black.copy(alpha = 0.45f), r * 1.01f, c + Offset(r * 0.012f, r * 0.02f))
    drawCircle(vinyl, r, c)

    // Rãnh đĩa
    val rings = if (disc == DiscType.SHELLAC) 26 else 46
    for (i in 0..rings) {
        val rr = g.grooveInner + (g.grooveOuter - g.grooveInner) * i / rings
        drawCircle(
            Color.White.copy(alpha = if (i % 2 == 0) 0.045f else 0.02f),
            rr, c, style = Stroke(r * 0.0035f)
        )
    }
    // Khoảng trống giữa các bài (vòng sáng hơn)
    for (f in listOf(0.22f, 0.45f, 0.66f, 0.84f)) {
        val rr = g.grooveInner + (g.grooveOuter - g.grooveInner) * f
        drawCircle(Color.White.copy(alpha = 0.08f), rr, c, style = Stroke(r * 0.012f))
    }
    // Rãnh dẫn ngoài + rãnh kết thúc
    drawCircle(Color.Black.copy(alpha = 0.6f), g.grooveOuter + r * 0.02f, c, style = Stroke(r * 0.02f))
    drawCircle(Color.White.copy(alpha = 0.12f), r, c, style = Stroke(r * 0.008f))

    rotate(angle, pivot = c) {
        // Vệt không đều trên mặt đĩa giúp thấy đĩa quay
        drawArc(
            Color.White.copy(alpha = 0.07f), 200f, 25f, false,
            Offset(c.x - r * 0.78f, c.y - r * 0.78f), Size(r * 1.56f, r * 1.56f),
            style = Stroke(r * 0.03f)
        )
        drawArc(
            Color.White.copy(alpha = 0.05f), 20f, 15f, false,
            Offset(c.x - r * 0.62f, c.y - r * 0.62f), Size(r * 1.24f, r * 1.24f),
            style = Stroke(r * 0.02f)
        )

        // Nhãn đĩa
        drawCircle(look.label, lr, c)
        drawCircle(look.labelRing, lr * 0.93f, c, style = Stroke(lr * 0.02f))
        drawCircle(look.labelRing, lr * 0.55f, c, style = Stroke(lr * 0.012f))
        val txt = lr * 1.45f
        label(tm, title, Offset(c.x, c.y - lr * 0.42f), lr * 0.17f, look.labelInk, FontWeight.Bold, maxWidth = txt, family = FontFamily.Serif)
        label(tm, artist, Offset(c.x, c.y - lr * 0.22f), lr * 0.12f, look.labelInk.copy(alpha = 0.8f), maxWidth = txt)
        label(tm, "${disc.label} RPM", Offset(c.x, c.y + lr * 0.62f), lr * 0.12f, look.labelInk, FontWeight.Bold)
        label(tm, "A", Offset(c.x - lr * 0.62f, c.y + lr * 0.05f), lr * 0.2f, look.labelInk, FontWeight.Black)
        label(tm, "STEREO", Offset(c.x + lr * 0.6f, c.y + lr * 0.05f), lr * 0.09f, look.labelInk, FontWeight.Bold)

        if (disc == DiscType.SINGLE) {
            // Lỗ lớn đĩa 45 + miếng chêm tâm
            val hole = lr * 0.42f
            drawCircle(holeColor, hole, c)
            drawCircle(Color(0xFFFFC107), hole * 0.98f, c, style = Stroke(hole * 0.16f))
            for (k in 0 until 3) {
                rotate(k * 120f, pivot = c) {
                    drawLine(Color(0xFFFFC107), c, Offset(c.x, c.y - hole * 0.95f), hole * 0.22f, cap = StrokeCap.Round)
                }
            }
            drawCircle(Color(0xFFFFB300), hole * 0.3f, c)
        }
    }

    // Phản quang đứng yên (2 vệt đối xứng)
    val sheen = Brush.sweepGradient(
        0.00f to Color.Transparent,
        0.08f to Color.White.copy(alpha = 0.13f),
        0.16f to Color.Transparent,
        0.50f to Color.Transparent,
        0.58f to Color.White.copy(alpha = 0.09f),
        0.66f to Color.Transparent,
        1.00f to Color.Transparent,
        center = c
    )
    val sw = r - lr * 1.04f
    drawCircle(sheen, lr * 1.04f + sw / 2, c, style = Stroke(sw))

    // Trục giữa
    drawCircle(Brush.radialGradient(listOf(Color(0xFFF2F2F2), Color(0xFF8C8C8C)), c, r * 0.022f), r * 0.02f, c)
}

// ======================= Mâm đĩa =======================

internal fun DrawScope.drawPlatter(
    c: Offset,
    r: Float,
    angle: Float,
    mat: Color,
    strobe: Boolean = false,
    rim: List<Color> = listOf(Color(0xFFE6E8EB), Color(0xFF8D939B), Color(0xFFF4F5F7), Color(0xFF7D838B), Color(0xFFE6E8EB)),
) {
    drawCircle(Color.Black.copy(alpha = 0.4f), r * 1.02f, c + Offset(r * 0.02f, r * 0.03f))
    drawCircle(Brush.sweepGradient(rim, c), r, c)
    if (strobe) {
        rotate(angle, pivot = c) {
            for (row in 0 until 3) {
                val rr = r * (0.985f - row * 0.03f)
                val n = 90 + row * 8
                for (i in 0 until n) {
                    val a = Math.toRadians(i * 360.0 / n)
                    drawCircle(
                        Color(0xFF2A2D31), r * 0.0065f,
                        Offset(c.x + rr * cos(a).toFloat(), c.y + rr * sin(a).toFloat())
                    )
                }
            }
        }
    }
    drawCircle(mat, r * 0.93f, c)
    for (i in 1..6) drawCircle(Color.White.copy(alpha = 0.025f), r * 0.93f * i / 6.5f, c, style = Stroke(r * 0.006f))
}

// ======================= Cần kim =======================

data class ArmStyle(
    val tube: Color,
    val base: Color,
    val weight: Color,
    val shell: Color,
    val cartridge: Color,
    val tubeWidth: Float = 0.03f,
)

/** Góc (độ, tính từ trục x) để đầu kim nằm ở bán kính [r] tính từ tâm đĩa. */
internal fun armPhiFor(pivot: Offset, center: Offset, length: Float, r: Float, restPhi: Float): Float {
    var lo = restPhi
    var hi = Math.toDegrees(atan2((center.y - pivot.y).toDouble(), (center.x - pivot.x).toDouble())).toFloat()
    repeat(32) {
        val mid = (lo + hi) / 2
        val t = Math.toRadians(mid.toDouble())
        val s = Offset(pivot.x + length * cos(t).toFloat(), pivot.y + length * sin(t).toFloat())
        if (hypot(s.x - center.x, s.y - center.y) > r) lo = mid else hi = mid
    }
    return (lo + hi) / 2
}

/**
 * Cần kim nhìn từ trên. Đầu kim chạy từ rãnh ngoài vào trong theo [progress];
 * [swing] đưa cần từ giá nghỉ ra đĩa, [lift] nâng kim (bóng đổ xa hơn).
 */
internal fun DrawScope.drawTonearm(
    pivot: Offset,
    center: Offset,
    length: Float,
    geo: RecordGeo,
    progress: Float,
    swing: Float,
    lift: Float,
    style: ArmStyle,
    restPhi: Float = 90f,
) {
    val rTarget = geo.grooveOuter - (geo.grooveOuter - geo.grooveInner) * progress.coerceIn(0f, 1f)
    val phiOn = armPhiFor(pivot, center, length, rTarget, restPhi)
    val phi = restPhi + (phiOn - restPhi) * swing
    val t = Math.toRadians(phi.toDouble())
    val dir = Offset(cos(t).toFloat(), sin(t).toFloat())
    val L = length
    val stylus = pivot + dir * L

    // Giá đỡ cần khi nghỉ
    val restT = Math.toRadians(restPhi.toDouble())
    val restPt = pivot + Offset(cos(restT).toFloat(), sin(restT).toFloat()) * (L * 0.8f)
    drawCircle(style.base, L * 0.03f, restPt)
    drawCircle(Color.Black.copy(alpha = 0.4f), L * 0.03f, restPt, style = Stroke(L * 0.006f))

    // Đế xoay
    drawCircle(Color.Black.copy(alpha = 0.35f), L * 0.11f, pivot + Offset(L * 0.01f, L * 0.015f))
    drawCircle(style.base, L * 0.1f, pivot)
    drawCircle(Color.Black.copy(alpha = 0.3f), L * 0.1f, pivot, style = Stroke(L * 0.008f))
    // Cần nâng hạ kim (cue lever)
    drawLine(style.base, pivot + Offset(L * 0.13f, L * 0.05f), pivot + Offset(L * 0.13f, L * 0.2f), L * 0.025f, cap = StrokeCap.Round)

    val shadow = Offset(L * (0.015f + 0.035f * lift), L * (0.02f + 0.05f * lift))
    fun armShape(off: Offset, tube: Color, weight: Color, shell: Color, cart: Color, isShadow: Boolean) {
        val p = pivot + off
        val s = stylus + off
        // Đối trọng phía sau
        drawLine(weight, p - dir * (L * 0.1f), p - dir * (L * 0.26f), L * 0.085f)
        if (!isShadow) drawLine(Color.Black.copy(alpha = 0.25f), p - dir * (L * 0.18f), p - dir * (L * 0.19f), L * 0.085f)
        // Ống cần
        drawLine(tube, p, s - dir * (L * 0.1f), L * style.tubeWidth, cap = StrokeCap.Round)
        // Đầu kim (headshell) lệch góc ~20°
        rotate(phi - 90f + 20f, pivot = s) {
            drawRoundRect(shell, Offset(s.x - L * 0.04f, s.y - L * 0.15f), Size(L * 0.08f, L * 0.17f), CornerRadius(L * 0.012f))
            if (!isShadow) {
                drawRoundRect(cart, Offset(s.x - L * 0.03f, s.y - L * 0.07f), Size(L * 0.06f, L * 0.075f), CornerRadius(L * 0.006f))
                // tay nâng
                drawLine(shell, Offset(s.x + L * 0.04f, s.y - L * 0.04f), Offset(s.x + L * 0.085f, s.y - L * 0.02f), L * 0.012f, cap = StrokeCap.Round)
            }
        }
        // Trục xoay trên cần
        if (!isShadow) {
            drawCircle(style.base, L * 0.045f, p)
            drawCircle(Color.Black.copy(alpha = 0.35f), L * 0.045f, p, style = Stroke(L * 0.006f))
        }
    }
    val sh = Color.Black.copy(alpha = 0.3f)
    armShape(shadow, sh, sh, sh, sh, true)
    armShape(Offset.Zero, style.tube, style.weight, style.shell, style.cartridge, false)
}

// ======================= Chọn tốc độ 33 / 45 / 78 =======================

data class RpmStyle(val panel: Color, val on: Color, val onText: Color, val offText: Color, val edge: Color)

@Composable
fun RpmSelector(current: DiscType, style: RpmStyle, onSelect: (DiscType) -> Unit, modifier: Modifier = Modifier) {
    val view = LocalView.current
    Row(
        modifier
            .fillMaxWidth()
            .background(style.panel, RoundedCornerShape(10.dp))
            .border(1.dp, style.edge, RoundedCornerShape(10.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "TỐC ĐỘ", color = style.offText, fontSize = 10.sp, fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp, modifier = Modifier.padding(horizontal = 8.dp)
        )
        DiscType.entries.forEach { d ->
            val on = d == current
            Box(
                Modifier
                    .weight(1f)
                    .height(34.dp)
                    .background(if (on) style.on else Color.Transparent, RoundedCornerShape(8.dp))
                    .clickable {
                        view.playSoundEffect(SoundEffectConstants.CLICK)
                        onSelect(d)
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(6.dp)
                            .background(if (on) style.onText else style.offText.copy(alpha = 0.3f), CircleShape)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "${d.label} v/ph", color = if (on) style.onText else style.offText,
                        fontSize = 13.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ======================= Tiện ích =======================

/** Vân gỗ: các đường cong mảnh song song. */
internal fun DrawScope.drawWoodGrain(rect: Rect, color: Color, lines: Int = 34, seed: Int = 7) {
    for (i in 0 until lines) {
        val y = rect.top + rect.height * (i + 0.5f) / lines
        val amp = rect.height * 0.006f * (1 + (i * seed) % 4)
        val ph = (i * 37 % 100) / 100f * 6.28f
        var prev = Offset(rect.left, y + amp * sin(ph))
        val steps = 24
        for (k in 1..steps) {
            val x = rect.left + rect.width * k / steps
            val cur = Offset(x, y + amp * sin(ph + k * 0.5f))
            drawLine(color.copy(alpha = if (i % 3 == 0) 0.22f else 0.1f), prev, cur, rect.height * 0.0025f)
            prev = cur
        }
    }
}

/** Vẽ nội dung trong phối cảnh nghiêng (dùng cho máy hát loa kèn). */
internal inline fun DrawScope.tilted(pivot: Offset, squash: Float, block: DrawScope.() -> Unit) {
    withTransform({ scale(1f, squash, pivot) }) { block() }
}
