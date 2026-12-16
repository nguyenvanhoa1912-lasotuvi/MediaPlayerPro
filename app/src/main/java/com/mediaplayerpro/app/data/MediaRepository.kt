package com.mediaplayerpro.app.data

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Immutable
data class MediaFile(
    val id: Long,
    val uri: Uri,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val sizeBytes: Long,
    val dateAddedSec: Long,
    val isVideo: Boolean,
    val width: Int = 0,
    val height: Int = 0,
    /** Thư mục chứa tệp (vd. Download, Voice Recorder, Call). */
    val folder: String = "",
    /** Loại âm thanh: bài hát / ghi âm / cuộc gọi / khác. */
    val kind: AudioKind = AudioKind.MUSIC,
) {
    val artworkUri: Uri?
        get() = if (!isVideo && albumId > 0) ContentUris.withAppendedId(ALBUM_ART_URI, albumId) else null

    companion object {
        private val ALBUM_ART_URI: Uri = Uri.parse("content://media/external/audio/albumart")
    }
}

/** Phân loại tệp âm thanh để lọc danh sách phát. */
enum class AudioKind(val label: String) {
    MUSIC("Bài hát"),
    RECORDING("Ghi âm"),
    CALL("Cuộc gọi"),
    OTHER("Âm báo & khác"),
}

/** Tên cột MediaStore dạng chuỗi – tránh xung đột hằng số giữa các API level (lint NewApi). */
private object Col {
    const val ID = "_id"
    const val TITLE = "title"
    const val DISPLAY_NAME = "_display_name"
    const val ARTIST = "artist"
    const val ALBUM = "album"
    const val ALBUM_ID = "album_id"
    const val DURATION = "duration"
    const val SIZE = "_size"
    const val DATE_ADDED = "date_added"
    const val WIDTH = "width"
    const val HEIGHT = "height"
}

class MediaRepository(private val context: Context) {

    private val audioCollection: Uri =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        else MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

    private val videoCollection: Uri =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        else MediaStore.Video.Media.EXTERNAL_CONTENT_URI

    suspend fun loadAudio(): List<MediaFile> = withContext(Dispatchers.IO) {
        val cols = mutableListOf(
            Col.ID, Col.TITLE, Col.DISPLAY_NAME, Col.ARTIST, Col.ALBUM,
            Col.ALBUM_ID, Col.DURATION, Col.SIZE, Col.DATE_ADDED,
            "is_music", "is_ringtone", "is_alarm", "is_notification", "is_podcast",
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) cols += listOf("relative_path", "bucket_display_name")
        else cols += "_data"
        if (Build.VERSION.SDK_INT >= 31) cols += "is_recording"
        val out = ArrayList<MediaFile>()
        runCatching {
            context.contentResolver.query(
                audioCollection, cols.toTypedArray(), "${Col.DURATION} > 0", null, "${Col.DATE_ADDED} DESC"
            )?.use { c ->
                val iId = c.getColumnIndexOrThrow(Col.ID)
                val iTitle = c.getColumnIndexOrThrow(Col.TITLE)
                val iName = c.getColumnIndexOrThrow(Col.DISPLAY_NAME)
                val iArtist = c.getColumnIndexOrThrow(Col.ARTIST)
                val iAlbum = c.getColumnIndexOrThrow(Col.ALBUM)
                val iAlbumId = c.getColumnIndexOrThrow(Col.ALBUM_ID)
                val iDur = c.getColumnIndexOrThrow(Col.DURATION)
                val iSize = c.getColumnIndexOrThrow(Col.SIZE)
                val iDate = c.getColumnIndexOrThrow(Col.DATE_ADDED)
                val iRel = c.getColumnIndex("relative_path")
                val iBucket = c.getColumnIndex("bucket_display_name")
                val iData = c.getColumnIndex("_data")
                val iMusic = c.getColumnIndex("is_music")
                val iRing = c.getColumnIndex("is_ringtone")
                val iAlarm = c.getColumnIndex("is_alarm")
                val iNotif = c.getColumnIndex("is_notification")
                val iRec = c.getColumnIndex("is_recording")
                fun flag(i: Int) = i >= 0 && !c.isNull(i) && c.getInt(i) != 0
                while (c.moveToNext()) {
                    val id = c.getLong(iId)
                    val name = c.getString(iName).orEmpty()
                    val title = c.getString(iTitle).clean() ?: name.substringBeforeLast('.')
                    val dur = c.getLong(iDur)
                    val dir = when {
                        iRel >= 0 -> c.getString(iRel).orEmpty()
                        iData >= 0 -> c.getString(iData).orEmpty().substringBeforeLast('/', "")
                        else -> ""
                    }.trimEnd('/')
                    val folder = (if (iBucket >= 0) c.getString(iBucket).clean() else null)
                        ?: dir.substringAfterLast('/').ifBlank { "Bộ nhớ máy" }
                    val kind = classify(
                        path = "$dir/$folder", title = title, durationMs = dur,
                        isMusic = flag(iMusic), isRecording = flag(iRec),
                        isTone = flag(iRing) || flag(iAlarm) || flag(iNotif),
                    )
                    out += MediaFile(
                        id = id,
                        uri = ContentUris.withAppendedId(audioCollection, id),
                        title = title,
                        artist = c.getString(iArtist).clean() ?: "Không rõ nghệ sĩ",
                        album = c.getString(iAlbum).clean().orEmpty(),
                        albumId = c.getLong(iAlbumId),
                        durationMs = dur,
                        sizeBytes = c.getLong(iSize),
                        dateAddedSec = c.getLong(iDate),
                        isVideo = false,
                        folder = folder,
                        kind = kind,
                    )
                }
            }
        }
        out
    }

    /**
     * Nhận diện loại tệp theo thư mục & cờ của MediaStore:
     * - Cuộc gọi: thư mục chứa "call", "cuộc gọi" (Samsung: Recordings/Call, Xiaomi: call_rec)
     * - Ghi âm: cờ is_recording, thư mục ghi âm/voice/recorder, tên "Thoại …" (Samsung), voice note
     * - Âm báo & khác: nhạc chuông, báo thức, thông báo, tệp ngắn < 30 giây không phải nhạc
     */
    private fun classify(path: String, title: String, durationMs: Long, isMusic: Boolean, isRecording: Boolean, isTone: Boolean): AudioKind {
        val p = path.lowercase()
        val t = title.lowercase()
        return when {
            listOf("call", "cuộc gọi", "cuoc goi", "phonerecord").any { p.contains(it) } -> AudioKind.CALL
            isRecording ||
                listOf("record", "recorder", "ghi âm", "ghi am", "voice", "sound_recorder", "soundrecorder").any { p.contains(it) } ||
                t.startsWith("thoại") || t.startsWith("voice") || t.startsWith("ghi âm") || t.startsWith("rec_") -> AudioKind.RECORDING
            isTone || listOf("ringtone", "notification", "alarm", "nhạc chuông").any { p.contains(it) } -> AudioKind.OTHER
            !isMusic && durationMs < 30_000 -> AudioKind.OTHER
            else -> AudioKind.MUSIC
        }
    }

    suspend fun loadVideos(): List<MediaFile> = withContext(Dispatchers.IO) {
        val projection = arrayOf(
            Col.ID, Col.TITLE, Col.DISPLAY_NAME, Col.DURATION, Col.SIZE,
            Col.DATE_ADDED, Col.WIDTH, Col.HEIGHT
        )
        val out = ArrayList<MediaFile>()
        runCatching {
            context.contentResolver.query(
                videoCollection, projection, "${Col.DURATION} > 0", null, "${Col.DATE_ADDED} DESC"
            )?.use { c ->
                val iId = c.getColumnIndexOrThrow(Col.ID)
                val iTitle = c.getColumnIndexOrThrow(Col.TITLE)
                val iName = c.getColumnIndexOrThrow(Col.DISPLAY_NAME)
                val iDur = c.getColumnIndexOrThrow(Col.DURATION)
                val iSize = c.getColumnIndexOrThrow(Col.SIZE)
                val iDate = c.getColumnIndexOrThrow(Col.DATE_ADDED)
                val iW = c.getColumnIndexOrThrow(Col.WIDTH)
                val iH = c.getColumnIndexOrThrow(Col.HEIGHT)
                while (c.moveToNext()) {
                    val id = c.getLong(iId)
                    val name = c.getString(iName).orEmpty()
                    out += MediaFile(
                        id = id,
                        uri = ContentUris.withAppendedId(videoCollection, id),
                        title = name.substringBeforeLast('.').ifBlank { c.getString(iTitle).clean() ?: "Video" },
                        artist = "",
                        album = "",
                        albumId = -1,
                        durationMs = c.getLong(iDur),
                        sizeBytes = c.getLong(iSize),
                        dateAddedSec = c.getLong(iDate),
                        isVideo = true,
                        width = c.getInt(iW),
                        height = c.getInt(iH)
                    )
                }
            }
        }
        out
    }

    private fun String?.clean(): String? =
        this?.trim()?.takeIf { it.isNotEmpty() && it != MediaStore.UNKNOWN_STRING }
}
