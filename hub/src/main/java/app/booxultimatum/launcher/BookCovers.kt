package app.booxultimatum.launcher

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.storage.StorageManager
import android.util.LruCache
import android.util.Size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import app.booxultimatum.core.exec.Privileged
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Base64

/** Allow only NeoReader's generated thumbnail names, never the book path or an arbitrary provider value. */
internal object CoverFiles {
    const val MAX_BYTES = 180_000 // base64 plus overhead must fit both Shizuku routes
    private val rootPattern = Regex("/storage/emulated/[0-9]+")
    private val namePattern = Regex("[0-9a-fA-F]{32}\\.(Middle|Small)\\.png")

    fun accept(root: String, path: String?, kind: String): String? {
        if (!rootPattern.matches(root) || path == null) return null
        val name = path.substringAfterLast('/')
        if (!namePattern.matches(name) || name.substringAfter('.').substringBefore('.') != kind) return null
        return path.takeIf { it == "$root/.thumbnails/com.onyx.kreader/$name" || it == "$root/.thumbnails/com.onyx/$name" }
    }

    fun suitable(width: Int, height: Int) = width in 1..512 && height in 1..512
}

/** Local images only. Cache four decoded thumbnails in the lifetime of this home activity. */
internal class BookCovers(private val context: Context) {
    private val cache = LruCache<String, Bitmap>(4)

    suspend fun load(relativePath: String?, link: String): Bitmap? = withContext(Dispatchers.IO) {
        if (relativePath != null) {
            try {
                val thumbnail = fromLibrary(relativePath)
                if (thumbnail != null) return@withContext thumbnail
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Keep progress independent of missing, unreadable or malformed thumbnails.
            }
        }
        // Only a user-selected document has a picker grant. Never reuse a hidden pin for Last opened.
        if (link.isBlank()) return@withContext null
        try {
            val uri = Uri.parse(link)
            val resolver = context.contentResolver
            if (resolver.persistedUriPermissions.none { it.isReadPermission && it.uri == uri }) return@withContext null
            resolver.loadThumbnail(uri, Size(192, 256), null)
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun fromLibrary(relativePath: String): Bitmap? {
        if (!NeoReaderProgress.available(context)) return null
        val root = context.getSystemService(StorageManager::class.java).primaryStorageVolume.directory?.absolutePath ?: return null
        val origin = "$root/$relativePath"
        val uri = Uri.parse("content://${NeoReaderProgress.AUTHORITY}/Thumbnail")
        val images = context.contentResolver.query(
            uri, arrayOf("_data", "thumbnailKind", "updatedAt"),
            "originContentPath COLLATE BINARY = ? AND thumbnailKind IN ('Middle','Small')",
            arrayOf(origin), "updatedAt DESC",
        )?.use { cursor ->
            val result = mutableMapOf<String, Pair<String, Long>>()
            val pathColumn = cursor.getColumnIndexOrThrow("_data")
            val kindColumn = cursor.getColumnIndexOrThrow("thumbnailKind")
            val updatedColumn = cursor.getColumnIndexOrThrow("updatedAt")
            while (cursor.moveToNext() && result.size < 2) {
                val kind = cursor.getString(kindColumn) ?: continue
                val path = CoverFiles.accept(root, cursor.getString(pathColumn), kind) ?: continue
                result.putIfAbsent(kind, path to cursor.getLong(updatedColumn))
            }
            result
        } ?: return null
        for (kind in listOf("Middle", "Small")) {
            val (path, revision) = images[kind] ?: continue
            val cacheKey = "$path:$revision"
            cache.get(cacheKey)?.let { return it }
            val bytes = readPng(path) ?: continue
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outMimeType != "image/png" || !CoverFiles.suitable(bounds.outWidth, bounds.outHeight)) continue
            val image = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: continue
            cache.put(cacheKey, image)
            return image
        }
        return null
    }

    private suspend fun readPng(path: String): ByteArray? {
        val file = File(path)
        if (file.canRead() && file.length() in 1L..CoverFiles.MAX_BYTES.toLong()) {
            return file.inputStream().use { stream ->
                val bytes = ByteArray(CoverFiles.MAX_BYTES + 1)
                var size = 0
                while (size < bytes.size) {
                    val read = stream.read(bytes, size, bytes.size - size)
                    if (read <= 0) break
                    size += read
                }
                if (size in 1..CoverFiles.MAX_BYTES) bytes.copyOf(size) else null
            }
        }
        if (!Privileged.ready()) return null
        // Only the fixed, allowlisted cache path reaches the shell. Do not request a grant or log the image.
        val result = Privileged.sh("head -c ${CoverFiles.MAX_BYTES + 1} '$path' 2>/dev/null | base64 -w 0")
        if (!result.ok || result.out.isBlank()) return null
        return Base64.getDecoder().decode(result.out.trim()).takeIf { it.size in 1..CoverFiles.MAX_BYTES }
    }
}

@Composable
internal fun readingCover(model: LauncherModel, data: CardData, relativePath: String?): Bitmap? {
    if (!data.showCover) return null
    val link = if (data.followLast) "" else data.uri
    if (relativePath == null && link.isEmpty()) return null
    return key(relativePath, link) {
        produceState<Bitmap?>(null, model.visibleKey.intValue) {
            value = model.covers.load(relativePath, link)
        }.value
    }
}
