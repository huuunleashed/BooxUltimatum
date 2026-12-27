package app.booxultimatum.launcher

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Boox Notes marks folders and notebooks separately. Unknown or incomplete ancestry is private. */
internal data class NoteAccess(val type: Int?, val status: Int?, val encryption: Int?, val parent: String?)

internal data class RecentNote(val id: String, val name: String?, val place: BookPlace?, val preview: Bitmap?)

/** Only the newest access record can supply a notebook. Never search past a protected note. */
internal object BooxNotes {
    private const val PACKAGE = "com.onyx.android.note"
    private const val AUTHORITY = "com.onyx.android.sdk.note.ContentProvider"
    private val validId = Regex("[A-Za-z0-9_-]{1,128}")

    fun libraryIntent(): Intent = Intent("com.onyx.intent.action.MAIN_ACTIVITY")
        .setPackage("com.onyx").putExtra("json", """{"action":"OPEN_NOTE"}""")

    fun openIntent(note: RecentNote): Intent = Intent()
        .setClassName(PACKAGE, "$PACKAGE.note.ui.OpenNoteByDocIdActivity")
        .putExtra("note_document_id", note.id)

    fun canShow(documentId: String, lookup: (String) -> NoteAccess?): Boolean {
        var id = documentId
        val seen = mutableSetOf<String>()
        repeat(32) { depth ->
            if (!validId.matches(id) || !seen.add(id)) return false
            val access = lookup(id) ?: return false
            val expectedType = if (depth == 0) 1 else 0
            if (access.type != expectedType || access.status != 1 || access.encryption != 0) return false
            id = access.parent?.takeIf { it.isNotEmpty() } ?: return true
        }
        return false
    }

    fun place(scene: Int?, position: Int?, count: Int?): BookPlace? {
        if (scene != 0 || position == null || count == null || position !in 0 until count) return null
        return BookPlace(position + 1, count)
    }

    private fun Cursor.field(name: String): String? = getString(getColumnIndexOrThrow(name))

    private fun <T> ContentResolver.model(id: String, vararg fields: String, read: Cursor.() -> T): T? =
        query("content://$AUTHORITY/NoteModel".toUri(), arrayOf("uniqueId", *fields),
            "uniqueId = ?", arrayOf(id), null)?.use { row ->
            if (row.count == 1 && row.moveToFirst() && row.field("uniqueId") == id) row.read() else null
        }

    private fun ContentResolver.access(id: String): NoteAccess? =
        model(id, "type", "status", "encryptionType", "parentUniqueId") {
            NoteAccess(field("type")?.toIntOrNull(), field("status")?.toIntOrNull(),
                field("encryptionType")?.toIntOrNull(), field("parentUniqueId"))
        }

    /** The exported thumbnail is a local PNG. Decode a bounded copy without saving it or reading note strokes. */
    private fun ContentResolver.preview(id: String): Bitmap? = try {
        openFileDescriptor("content://$AUTHORITY/NoteThumbnail/$id".toUri(), "r")?.use { file ->
            if (file.statSize !in 1..4_194_304L) return@use null
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFileDescriptor(file.fileDescriptor, null, opts)
            val longest = maxOf(opts.outWidth, opts.outHeight)
            if (opts.outMimeType != "image/png" || longest !in 1..4096) return@use null
            opts.inJustDecodeBounds = false
            opts.inSampleSize = 1
            while (longest / opts.inSampleSize > 512) opts.inSampleSize *= 2
            BitmapFactory.decodeFileDescriptor(file.fileDescriptor, null, opts)
        }
    } catch (_: Exception) {
        null // A missing preview must not make a saved notebook disappear.
    }

    fun latest(context: Context, showName: Boolean, showPreview: Boolean): RecentNote? {
        try {
            val owner = context.packageManager.resolveContentProvider(AUTHORITY, 0) ?: return null
            if (owner.packageName != PACKAGE || !owner.exported) return null
            val resolver = context.contentResolver
            val id = resolver.query("content://$AUTHORITY/NoteAccessHistory".toUri(), arrayOf("documentId"),
                null, null, "updatedAt DESC, id DESC LIMIT 1")?.use { row ->
                if (row.moveToFirst()) row.field("documentId") else null
            } ?: return null
            if (!canShow(id) { resolver.access(it) }) return null
            val fields = if (showName) arrayOf("title") else emptyArray()
            val info = resolver.model(id, "activeScene", "position", "pageCount", *fields) {
                val name = if (showName) field("title")?.trim()?.take(256) else null
                val page = place(field("activeScene")?.toIntOrNull(), field("position")?.toIntOrNull(),
                    field("pageCount")?.toIntOrNull())
                name to page
            } ?: return null
            val image = if (showPreview) resolver.preview(id) else null
            return RecentNote(id, info.first, info.second, image)
        } catch (_: Exception) {
            // A provider error can include an ID. Keep it out of the log and show the library shortcut.
            return null
        }
    }
}

/** Discard private content on pause, including when Notes opens beside home in split screen. */
@Composable
internal fun lastBooxNote(data: CardData, visibleKey: Int): RecentNote? {
    val state by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    if (state != Lifecycle.State.RESUMED) return null
    val context = LocalContext.current.applicationContext
    return key(visibleKey, data.showNoteName, data.showCover) {
        produceState<RecentNote?>(null) {
            value = withContext(Dispatchers.IO) { BooxNotes.latest(context, data.showNoteName, data.showCover) }
        }.value
    }
}
