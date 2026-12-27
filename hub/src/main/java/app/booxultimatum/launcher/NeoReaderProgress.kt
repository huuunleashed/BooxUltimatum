package app.booxultimatum.launcher

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.storage.StorageManager
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** NeoReader's library writes a one-based page pair when it saves a local document. */
internal data class BookPlace(val page: Int, val total: Int) {
    val percent get() = (page * 100L / total).toInt()

    companion object {
        fun parse(raw: String?): BookPlace? {
            val pair = raw?.trim()?.split('/', limit = 2) ?: return null
            if (pair.size != 2 || pair.any { it.isEmpty() || !it.all(Char::isDigit) }) return null
            val page = pair[0].toIntOrNull() ?: return null
            val total = pair[1].toIntOrNull() ?: return null
            return if (page in 1..total) BookPlace(page, total) else null
        }
    }
}

/** A reference to an existing local book. It is never saved to disk by the launcher. */
internal data class RecentBook(val relativePath: String, val title: String, val place: BookPlace)

/** A file can have a cover before it has a reading position, or while its marker is manual. */
internal data class PinnedBook(val relativePath: String, val place: BookPlace?)

/** Read one selected document or the most recently opened local book. Never enumerate the library. */
internal object NeoReaderProgress {
    const val AUTHORITY = "com.onyx.content.database.ContentProvider"
    private const val READER = "com.onyx.kreader"
    private const val EXTERNAL = "com.android.externalstorage.documents"
    private const val DOWNLOADS = "com.android.providers.downloads.documents"

    internal fun available(context: Context): Boolean {
        val owner = context.packageManager.resolveContentProvider(AUTHORITY, 0) ?: return false
        return owner.packageName == READER && owner.exported
    }

    internal fun recentBook(root: String, path: String?, title: String?, progress: String?): RecentBook? {
        val prefix = "$root/"
        if (root.isBlank() || path == null || !path.startsWith(prefix)) return null
        val relative = path.removePrefix(prefix)
        if (relative.startsWith("Android/", ignoreCase = true) || relative.any { it.isISOControl() }) return null
        if (pathFor(EXTERNAL, "primary:$relative", root) != path) return null
        val place = BookPlace.parse(progress) ?: return null
        return RecentBook(relative, title?.trim().orEmpty().ifBlank { relative.substringAfterLast('/') }, place)
    }

    /** NeoReader 39264 treats status 1 as removed, readingStatus 0 as unread and fetchSource 0 as local.
     * Limit on the provider side. Never retry with an unbounded query on firmware that rejects the ordering. */
    fun lastOpened(context: Context): RecentBook? {
        return try {
            if (!available(context)) return null
            val root = context.getSystemService(StorageManager::class.java).primaryStorageVolume.directory?.absolutePath ?: return null
            context.contentResolver.query(
                Uri.parse("content://$AUTHORITY/Metadata"), arrayOf("nocasePath", "title", "progress"),
                "status = 0 AND fetchSource = 0 AND readingStatus IN (1,2) AND lastAccess > 0 " +
                    "AND progress IS NOT NULL AND progress <> '' AND nocasePath LIKE ? AND nocasePath NOT LIKE ?",
                arrayOf("$root/%", "$root/Android/%"), "lastAccess DESC, id DESC LIMIT 1",
            )?.use { cursor ->
                if (!cursor.moveToFirst()) return null
                recentBook(root, cursor.getString(cursor.getColumnIndexOrThrow("nocasePath")),
                    cursor.getString(cursor.getColumnIndexOrThrow("title")), cursor.getString(cursor.getColumnIndexOrThrow("progress")))
            }
        } catch (_: Exception) {
            null
        }
    }

    /** NeoReader handles its own local file. No file:// URI, read grant or broad storage permission. */
    fun viewIntent(book: RecentBook): Intent {
        val doc = DocumentsContract.buildDocumentUri(EXTERNAL, "primary:${book.relativePath}")
        val extension = book.relativePath.substringAfterLast('.', "").lowercase()
        val mime = when (extension) {
            "epub" -> "application/epub+zip"
            "pdf" -> "application/pdf"
            else -> MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension) ?: "application/octet-stream"
        }
        return Intent(Intent.ACTION_VIEW).setPackage(READER).setDataAndType(doc, mime)
    }

    /** Input is a decoded DocumentsContract document id. Opaque Downloads and cloud ids have no reliable mapping. */
    fun pathFor(authority: String?, id: String, primary: String): String? {
        val relative = when (authority) {
            EXTERNAL -> if (id.startsWith("primary:")) id.substringAfter(':') else return null
            DOWNLOADS -> {
                val prefix = "raw:$primary/Download/"
                if (!id.startsWith(prefix)) return null
                "Download/" + id.removePrefix(prefix)
            }
            else -> return null
        }
        if (relative.split('/').any { it.isEmpty() || it == "." || it == ".." } || '\u0000' in relative) return null
        return "$primary/$relative"
    }

    internal fun match(relative: String, raw: String?, storedSize: Long?, documentSize: Long?, duplicate: Boolean): PinnedBook? {
        if (duplicate || documentSize == null || documentSize <= 0L || storedSize != documentSize) return null
        return PinnedBook(relative, BookPlace.parse(raw))
    }

    /** Runs off the main thread. A missing package, expired grant or changed schema leaves the manual marker intact. */
    fun read(context: Context, link: String, readProgress: Boolean): PinnedBook? {
        if (link.isEmpty()) return null
        return try {
            val uri = Uri.parse(link)
            if (uri.scheme != ContentResolver.SCHEME_CONTENT || uri.authority !in setOf(EXTERNAL, DOWNLOADS)) return null
            val cr = context.contentResolver
            if (cr.persistedUriPermissions.none { it.uri == uri && it.isReadPermission }) return null
            val root = context.getSystemService(StorageManager::class.java).primaryStorageVolume.directory?.absolutePath ?: return null
            val path = pathFor(uri.authority, DocumentsContract.getDocumentId(uri), root) ?: return null
            if (!available(context)) return null
            val size = cr.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use {
                if (!it.moveToFirst()) return null
                val column = it.getColumnIndexOrThrow(OpenableColumns.SIZE)
                if (it.isNull(column)) null else it.getLong(column)
            } ?: return null
            if (size <= 0L) return null
            cr.query(
                Uri.parse("content://$AUTHORITY/Metadata"), if (readProgress) arrayOf("progress", "size") else arrayOf("size"),
                "status = 0 AND nocasePath COLLATE BINARY = ?", arrayOf(path), null,
            )?.use {
                if (!it.moveToFirst()) return null
                val raw = if (readProgress) it.getString(it.getColumnIndexOrThrow("progress")) else null
                val column = it.getColumnIndexOrThrow("size")
                val bytes = if (it.isNull(column)) null else it.getLong(column)
                match(path.removePrefix("$root/"), raw, bytes, size, it.moveToNext())
            }
        } catch (_: Exception) {
            // Never log the path or an exception containing a document URI.
            null
        }
    }
}

/** Returning from a reader increments visibleKey. A new document must never inherit the previous result. */
@Composable
internal fun pinnedNeoReaderBook(data: CardData, visibleKey: Int): PinnedBook? {
    if (data.followLast || data.uri.isBlank() || (!data.automatic && !data.showCover)) return null
    val context = LocalContext.current.applicationContext
    return key(data.uri, data.automatic) {
        produceState<PinnedBook?>(null, visibleKey) {
            value = withContext(Dispatchers.IO) { NeoReaderProgress.read(context, data.uri, data.automatic) }
        }.value
    }
}

@Composable
internal fun lastNeoReaderBook(visibleKey: Int): RecentBook? {
    val context = LocalContext.current.applicationContext
    return produceState<RecentBook?>(null, visibleKey) {
        value = withContext(Dispatchers.IO) { NeoReaderProgress.lastOpened(context) }
    }.value
}
