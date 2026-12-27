package app.booxultimatum.launcher

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test

class BookCoversTest {
    private val root = "/storage/emulated/0"
    private val id = "0123456789abcdef0123456789abcdef"
    private val folder = "$root/.thumbnails/com.onyx.kreader"

    @Test fun onlyAcceptKnownLocalCacheFiles() {
        val path = "$folder/$id.Middle.png"
        assertEquals(path, CoverFiles.accept(root, path, "Middle"))
        val small = "$root/.thumbnails/com.onyx/$id.Small.png"
        assertEquals(small, CoverFiles.accept(root, small, "Small"))
        assertNull(CoverFiles.accept(root, path, "Small"))
        assertNull(CoverFiles.accept(root, "$folder/$id.Original.png", "Original"))
    }

    @Test fun rejectNonCachePathsAndMismatchedUsers() {
        listOf(null, "", "$folder/../$id.Middle.png", "$folder/$id.Middle.png\n",
            "$root/Download/$id.Middle.png", "$folder/Book title.Middle.png", "$folder/'$id.Middle.png",
            "$folder/$id.Middle.png/extra", "https://example.org/$id.Middle.png",
            "/storage/emulated/10/.thumbnails/com.onyx.kreader/$id.Middle.png").forEach {
            assertNull(CoverFiles.accept(root, it, "Middle"), it)
        }
        assertNull(CoverFiles.accept("/storage/emulated/0/..", "$folder/$id.Middle.png", "Middle"))
    }

    @Test fun rejectOversizedImagesBeforeAllocatingPixels() {
        assertTrue(CoverFiles.suitable(192, 256))
        assertFalse(CoverFiles.suitable(0, 256))
        assertFalse(CoverFiles.suitable(5000, 3000))
        assertTrue((CoverFiles.MAX_BYTES + 3) / 3 * 4 < 250_000)
    }

    @Test fun coverChoiceStaysWithItsWidgetAcrossModeChanges() {
        assertTrue(CardData.decode("{}").showCover)
        val hidden = CardData(showCover = false).chooseDocument("content://example/book", "Book")
        assertFalse(CardData.decode(hidden.copy(followLast = true).encode()).showCover)
        assertTrue(CardData().showCover)
    }
}
