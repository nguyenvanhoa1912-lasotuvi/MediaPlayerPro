package com.mediaplayerpro.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mediaplayerpro.app.ui.MainViewModel
import com.mediaplayerpro.app.ui.cassette.AcrylicFace
import com.mediaplayerpro.app.ui.cassette.BoomboxFace
import com.mediaplayerpro.app.ui.cassette.DjFace
import com.mediaplayerpro.app.ui.cassette.GramophoneFace
import com.mediaplayerpro.app.ui.cassette.ReelDeckFace
import com.mediaplayerpro.app.ui.cassette.RpmSelector
import com.mediaplayerpro.app.ui.cassette.reelStyleOf
import com.mediaplayerpro.app.ui.cassette.RpmStyle
import com.mediaplayerpro.app.ui.cassette.SuitcaseFace
import com.mediaplayerpro.app.ui.cassette.WoodFace
import com.mediaplayerpro.app.ui.cassette.DeckFace
import com.mediaplayerpro.app.ui.cassette.DeckUi
import com.mediaplayerpro.app.ui.cassette.KeyStyle
import com.mediaplayerpro.app.ui.cassette.MechKeyRow
import com.mediaplayerpro.app.ui.cassette.PlayerSkin
import com.mediaplayerpro.app.ui.cassette.PocketFace
import com.mediaplayerpro.app.ui.cassette.TapeFace
import com.mediaplayerpro.app.ui.cassette.rememberDeckAnim
import com.mediaplayerpro.app.ui.components.PlayerExtras
import com.mediaplayerpro.app.ui.components.PlayerTopBar
import com.mediaplayerpro.app.ui.components.SeekBar
import com.mediaplayerpro.app.ui.components.SkinPicker
import com.mediaplayerpro.app.ui.theme.AppColors

private class SkinSpec(
    val body: Brush,
    val shape: Shape,
    val rim: Color,
    val keys: KeyStyle,
    val widthFraction: Float,
    val maxWidth: Dp,
    val padding: PaddingValues,
    val elevation: Dp,
    val rpm: RpmStyle = RpmStyle(Color(0x33000000), Color(0xFFFF8A00), Color(0xFF1A0E00), Color(0xFFE5E7EB), Color(0x22FFFFFF)),
)

private fun specOf(skin: PlayerSkin): SkinSpec = when (skin) {
    PlayerSkin.BOOMBOX -> SkinSpec(
        body = Brush.verticalGradient(listOf(Color(0xFFE4E7EB), Color(0xFFB4BAC2), Color(0xFFCDD2D8))),
        shape = RoundedCornerShape(22.dp),
        rim = Color(0xFF8A9099),
        keys = KeyStyle(Color(0xFFF4F5F7), Color(0xFFB3B8C0), Color(0xFF2B2F36), Color(0xFF6E747D), Color(0xFF2B2F36)),
        widthFraction = 1f, maxWidth = 600.dp,
        padding = PaddingValues(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 12.dp),
        elevation = 18.dp,
    )
    PlayerSkin.DECK -> SkinSpec(
        body = Brush.verticalGradient(listOf(Color(0xFF2E2F33), Color(0xFF141518))),
        shape = RoundedCornerShape(10.dp),
        rim = Color(0xFF4A4C52),
        keys = KeyStyle(Color(0xFFD5D8DD), Color(0xFF8E9298), Color(0xFF16171A), Color(0xFF3A3C40), Color(0xFF16171A)),
        widthFraction = 1f, maxWidth = 520.dp,
        padding = PaddingValues(start = 10.dp, end = 10.dp, top = 12.dp, bottom = 12.dp),
        elevation = 18.dp,
    )
    PlayerSkin.POCKET -> SkinSpec(
        body = Brush.verticalGradient(listOf(Color(0xFF3468B3), Color(0xFF173A6E))),
        shape = RoundedCornerShape(26.dp),
        rim = Color(0xFF8FB3E8),
        keys = KeyStyle(Color(0xFFEDF1F7), Color(0xFFAFB9C7), Color(0xFF173A6E), Color(0xFF0E2547), Color(0xFF173A6E)),
        widthFraction = 0.9f, maxWidth = 420.dp,
        padding = PaddingValues(start = 10.dp, end = 10.dp, top = 12.dp, bottom = 14.dp),
        elevation = 18.dp,
    )
    PlayerSkin.WOOD -> SkinSpec(
        body = Brush.verticalGradient(listOf(Color(0xFF7A3E1D), Color(0xFF5A2A12), Color(0xFF6B3518))),
        shape = RoundedCornerShape(14.dp),
        rim = Color(0xFFB07A4F),
        keys = KeyStyle(Color(0xFFEDE6DA), Color(0xFFB9AE9C), Color(0xFF3E2215), Color(0xFF3B1E0E), Color(0xFF3E2215)),
        widthFraction = 1f, maxWidth = 600.dp,
        padding = PaddingValues(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 12.dp),
        elevation = 18.dp,
        rpm = RpmStyle(Color(0x55200D04), Color(0xFFEBD3AC), Color(0xFF3E2215), Color(0xFFEBD3AC), Color(0x55EBD3AC)),
    )
    PlayerSkin.DJ -> SkinSpec(
        body = Brush.verticalGradient(listOf(Color(0xFF2A2C30), Color(0xFF16171A))),
        shape = RoundedCornerShape(8.dp),
        rim = Color(0xFF4A4D52),
        keys = KeyStyle(Color(0xFF3A3D42), Color(0xFF202226), Color(0xFF00E5FF), Color(0xFF050607), Color(0xFFC7CCD2)),
        widthFraction = 1f, maxWidth = 600.dp,
        padding = PaddingValues(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 12.dp),
        elevation = 18.dp,
        rpm = RpmStyle(Color(0xFF0A0B0C), Color(0xFF00E5FF), Color(0xFF00262B), Color(0xFFC7CCD2), Color(0xFF3A3D42)),
    )
    PlayerSkin.SUITCASE -> SkinSpec(
        body = Brush.verticalGradient(listOf(Color(0xFFA63A32), Color(0xFF7E2620))),
        shape = RoundedCornerShape(22.dp),
        rim = Color(0xFFD4AF37),
        keys = KeyStyle(Color(0xFFF5ECD9), Color(0xFFC9BC9F), Color(0xFF7E2620), Color(0xFF4E1612), Color(0xFF5D4037)),
        widthFraction = 0.94f, maxWidth = 460.dp,
        padding = PaddingValues(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 12.dp),
        elevation = 18.dp,
        rpm = RpmStyle(Color(0x44000000), Color(0xFFF5ECD9), Color(0xFF7E2620), Color(0xFFF5ECD9), Color(0x55F5ECD9)),
    )
    PlayerSkin.GRAMOPHONE -> SkinSpec(
        body = Brush.verticalGradient(listOf(Color(0xFF2B1A10), Color(0xFF140B06))),
        shape = RoundedCornerShape(18.dp),
        rim = Color(0xFF8C6A1F),
        keys = KeyStyle(Color(0xFFF3D27A), Color(0xFFB8892E), Color(0xFF3E1F0E), Color(0xFF5A3F0C), Color(0xFF3E1F0E)),
        widthFraction = 0.96f, maxWidth = 500.dp,
        padding = PaddingValues(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 12.dp),
        elevation = 18.dp,
        rpm = RpmStyle(Color(0x55000000), Color(0xFFF3D27A), Color(0xFF3E1F0E), Color(0xFFF3D27A), Color(0x55F3D27A)),
    )
    PlayerSkin.ACRYLIC -> SkinSpec(
        body = Brush.verticalGradient(listOf(Color(0xFF23262D), Color(0xFF101216))),
        shape = RoundedCornerShape(20.dp),
        rim = Color(0x55FFFFFF),
        keys = KeyStyle(Color(0xFF2C3038), Color(0xFF181B20), Color(0xFFFF8A00), Color(0xFF050607), Color(0xFF94A3B8)),
        widthFraction = 1f, maxWidth = 600.dp,
        padding = PaddingValues(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 12.dp),
        elevation = 18.dp,
    )
    // cuộn xanh dương – thân cam: viền gỗ óc chó, phím đen
    PlayerSkin.REEL_BLUE -> SkinSpec(
        body = Brush.horizontalGradient(listOf(Color(0xFF5A2E16), Color(0xFF8A4B2A), Color(0xFF6B3519), Color(0xFF8A4B2A), Color(0xFF5A2E16))),
        shape = RoundedCornerShape(10.dp),
        rim = Color(0xFF3E1C0B),
        keys = KeyStyle(Color(0xFF3A3C41), Color(0xFF15161A), Color(0xFFFFB04A), Color(0xFF050607), Color(0xFFFFC37A)),
        widthFraction = 1f, maxWidth = 600.dp,
        padding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
        elevation = 18.dp,
    )
    // cuộn vàng – thân đen: viền sơn mài đen, phím vàng
    PlayerSkin.REEL_GOLD -> SkinSpec(
        body = Brush.verticalGradient(listOf(Color(0xFF2A2B2F), Color(0xFF0A0A0B))),
        shape = RoundedCornerShape(10.dp),
        rim = Color(0xFFB8892E),
        keys = KeyStyle(Color(0xFFFFE594), Color(0xFFB8892E), Color(0xFF2A1E05), Color(0xFF5A3F0C), Color(0xFF2A1E05)),
        widthFraction = 1f, maxWidth = 600.dp,
        padding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
        elevation = 18.dp,
    )
    // cuộn đỏ – thân bạc: viền đen bóng, phím bạc chữ đỏ
    PlayerSkin.REEL_RED -> SkinSpec(
        body = Brush.verticalGradient(listOf(Color(0xFF2A2A2C), Color(0xFF0B0B0C))),
        shape = RoundedCornerShape(10.dp),
        rim = Color(0xFF55595F),
        keys = KeyStyle(Color(0xFFF7F8FA), Color(0xFFB9BEC5), Color(0xFFD0141F), Color(0xFF3A3C40), Color(0xFF22262B)),
        widthFraction = 1f, maxWidth = 600.dp,
        padding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
        elevation = 18.dp,
    )
    // cuộn bạc – thân navy: viền nhôm bạc, phím navy
    PlayerSkin.REEL_STUDIO -> SkinSpec(
        body = Brush.verticalGradient(listOf(Color(0xFFE4E7EB), Color(0xFFA9AFB7))),
        shape = RoundedCornerShape(10.dp),
        rim = Color(0xFF6E747C),
        keys = KeyStyle(Color(0xFF34497A), Color(0xFF14203A), Color(0xFFFFFFFF), Color(0xFF0A1226), Color(0xFFDCE6F7)),
        widthFraction = 1f, maxWidth = 600.dp,
        padding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
        elevation = 18.dp,
    )
    // cuộn xanh lục bảo – thân kem: viền gỗ, phím kem chữ xanh
    PlayerSkin.REEL_GREY -> SkinSpec(
        body = Brush.horizontalGradient(listOf(Color(0xFF5A2E16), Color(0xFF8A4B2A), Color(0xFF6B3519), Color(0xFF8A4B2A), Color(0xFF5A2E16))),
        shape = RoundedCornerShape(10.dp),
        rim = Color(0xFF3E1C0B),
        keys = KeyStyle(Color(0xFFFFF8E8), Color(0xFFD9CBA9), Color(0xFF0C6B52), Color(0xFF6B5A3A), Color(0xFF3A2E1E)),
        widthFraction = 1f, maxWidth = 600.dp,
        padding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
        elevation = 18.dp,
    )
    PlayerSkin.TAPE, PlayerSkin.MODERN -> SkinSpec(
        body = Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent)),
        shape = RoundedCornerShape(16.dp),
        rim = Color.Transparent,
        keys = KeyStyle(Color(0xFF3A3E46), Color(0xFF1F2227), Color(0xFFF1F5F9), Color(0xFF050607), Color(0xFF94A3B8)),
        widthFraction = 1f, maxWidth = 600.dp,
        padding = PaddingValues(0.dp),
        elevation = 0.dp,
    )
}

@Composable
fun CassettePlayerScreen(vm: MainViewModel, skin: PlayerSkin) {
    val s by vm.player.collectAsStateWithLifecycle()
    val position by vm.position.collectAsStateWithLifecycle()
    var wind by remember { mutableIntStateOf(0) }
    val progress = if (s.durationMs > 0) (position.toFloat() / s.durationMs).coerceIn(0f, 1f) else 0f
    val disc by vm.disc.collectAsStateWithLifecycle()
    val engaged = s.current != null && (s.isPlaying || position > 0)
    val anim = rememberDeckAnim(
        playing = s.isPlaying,
        wind = wind,
        progress = progress,
        rpm = if (skin.isTurntable) disc.rpm else 0f,
        engaged = engaged,
    )
    val ui = DeckUi(
        title = s.current?.title ?: "Chưa chọn bài",
        artist = s.current?.artist.orEmpty(),
        progress = progress,
        positionMs = position,
        durationMs = s.durationMs,
        playing = s.isPlaying,
    )
    val spec = specOf(skin)

    BackHandler { vm.backToLibrary() }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1B2232), AppColors.Bg)))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PlayerTopBar(vm, s)
            SkinPicker(skin, vm::setSkin)
            Spacer(Modifier.height(16.dp))

            Column(
                Modifier
                    .widthIn(max = spec.maxWidth)
                    .fillMaxWidth(spec.widthFraction)
                    .shadow(spec.elevation, spec.shape)
                    .background(spec.body, spec.shape)
                    .border(1.dp, spec.rim, spec.shape)
                    .padding(spec.padding)
            ) {
                when (skin) {
                    PlayerSkin.BOOMBOX -> BoomboxFace(ui, anim)
                    PlayerSkin.DECK -> DeckFace(ui, anim)
                    PlayerSkin.POCKET -> PocketFace(ui, anim)
                    PlayerSkin.WOOD -> WoodFace(ui, anim, disc)
                    PlayerSkin.DJ -> DjFace(ui, anim, disc)
                    PlayerSkin.SUITCASE -> SuitcaseFace(ui, anim, disc)
                    PlayerSkin.GRAMOPHONE -> GramophoneFace(ui, anim, disc)
                    PlayerSkin.ACRYLIC -> AcrylicFace(ui, anim, disc)
                    PlayerSkin.REEL_BLUE, PlayerSkin.REEL_GOLD, PlayerSkin.REEL_RED,
                    PlayerSkin.REEL_STUDIO, PlayerSkin.REEL_GREY -> ReelDeckFace(ui, anim, reelStyleOf(skin))
                    else -> TapeFace(ui, anim)
                }
                if (skin.isTurntable) {
                    Spacer(Modifier.height(10.dp))
                    RpmSelector(disc, spec.rpm, vm::setDisc)
                }
                Spacer(Modifier.height(10.dp))
                MechKeyRow(
                    style = spec.keys,
                    playing = s.isPlaying,
                    paused = !s.isPlaying && s.current != null && position > 0,
                    onPrev = vm::previous,
                    onNext = vm::next,
                    onPlay = vm::play,
                    onStop = vm::stop,
                    onPause = vm::togglePlayPause,
                    onSeek = vm::seekBy,
                    onWind = { wind = it },
                )
            }

            Spacer(Modifier.height(14.dp))
            SeekBar(vm, position, s.durationMs)
            PlayerExtras(vm, s, showModes = true)
            Spacer(Modifier.height(16.dp))
        }
    }
}
