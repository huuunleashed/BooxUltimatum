package app.booxultimatum.launcher

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test

class NeoReaderProgressTest {
    private val primary = "/storage/emulated/0"
    private val downloads = "com.android.providers.downloads.documents"
    private val external = "com.android.externalstorage.documents"

    @Test fun lastOpenedIsTheDefaultOnlyForEmptyReadingWidgets() {
        assertTrue(CardData().followLast)
        assertTrue(CardData.decode("{}").followLast)
        assertFalse(CardData.decode("""{"uri":"content://example/book"}""").followLast)
        assertFalse(CardData.decode("""{"page":12,"total":88}""").followLast)
        assertFalse(CardData.decode(CardData(followLast = false).encode()).followLast)
    }

    @Test fun switchingBooksDoesNotConfuseARecentPositionWithAPin() {
        val pinned = CardData(uri = "content://reader/a", fileName = "A", page = 7, total = 120, automatic = false)
        val following = CardData.decode(pinned.copy(followLast = true).encode())
        assertTrue(following.followLast)
        assertEquals(pinned, following.chooseDocument(pinned.uri, "A"))
        val replacement = following.chooseDocument("content://reader/b", "B")
        assertFalse(replacement.followLast)
        assertEquals("B", replacement.fileName)
        assertNull(replacement.progress())
    }

    @Test fun lastBookUsesExactRelativePathAndOneBasedProgress() {
        val name = "Books/A #1 + 20%.pdf"
        assertEquals(RecentBook(name, "Part one", BookPlace(2, 8)),
            NeoReaderProgress.recentBook(primary, "$primary/$name", " Part one ", "2/8"))
        assertEquals("A #1 + 20%.pdf", NeoReaderProgress.recentBook(primary, "$primary/$name", "", "8/8")?.title)
    }

    @Test fun ignoreUnavailableAndNonLocalReferences() {
        listOf(null, "", "$primary/", "/storage/emulated/01/a.epub", "$primary/Android/data/reader/book.pdf",
            "$primary/Books/../a.epub", "$primary/Books/\na.epub", "https://example.org/a").forEach {
            assertNull(NeoReaderProgress.recentBook(primary, it, "Title", "2/3"))
        }
        assertNull(NeoReaderProgress.recentBook(primary, "$primary/Books/a.pdf", "Title", "0/3"))
    }

    @Test fun neoReaderAlreadyCountsFromOne() {
        assertEquals(BookPlace(1, 12), BookPlace.parse("1/12"))
        assertEquals(25, BookPlace.parse("3/12")?.percent)
        assertEquals(100, BookPlace.parse("12/12")?.percent)
        assertEquals(100, BookPlace.parse("2147483647/2147483647")?.percent)
        assertEquals(BookPlace(4, 12), BookPlace.parse("٤/١٢"))
    }

    @Test fun badOrMissingRepliesLeaveTheManualMarkerAlone() {
        listOf(null, "", "0/12", "-3/12", "13/12", "4/0", "3/4/5", "35%", "+2/4", "2/9999999999").forEach {
            assertNull(BookPlace.parse(it), it)
        }
    }

    @Test fun thePickerMustIdentifyTheWholePath() {
        val relative = "Download/Notes/Reader’s 50% + #1.pdf"
        assertEquals("$primary/$relative", NeoReaderProgress.pathFor(external, "primary:$relative", primary))
        assertEquals("$primary/$relative", NeoReaderProgress.pathFor(downloads, "raw:$primary/$relative", primary))
        assertEquals("/storage/emulated/10/Books/test.epub", NeoReaderProgress.pathFor(external, "primary:Books/test.epub", "/storage/emulated/10"))
    }

    @Test fun neverGuessFromTheTitleOrReadOtherVolumes() {
        for (id in listOf("primary:../a", "primary:/a", "primary:Books/./a", "primary:", "primary:a//b", "secondary:book")) {
            assertNull(NeoReaderProgress.pathFor(external, id, primary))
        }
        for (id in listOf("msf:123", "789", "raw:$primary/Download/../x", "raw:/storage/emulated/10/Download/a")) {
            assertNull(NeoReaderProgress.pathFor(downloads, id, primary))
        }
        assertNull(NeoReaderProgress.pathFor("unknown", "primary:Books/a", primary))
    }

    @Test fun matchingCoverSurvivesAManualOrUnavailablePosition() {
        assertEquals(PinnedBook("Books/sample.pdf", null), NeoReaderProgress.match("Books/sample.pdf", null, 12, 12, false))
        assertNull(NeoReaderProgress.match("Books/sample.pdf", null, 12, 10, false))
    }

    @Test fun skipReplacedFilesAndAmbiguousRows() {
        assertEquals(BookPlace(4, 12), NeoReaderProgress.match("Books/sample.pdf", "4/12", 7756, 7756, false)?.place)
        assertNull(NeoReaderProgress.match("Books/sample.pdf", "4/12", 7756, 7756, true))
        assertNull(NeoReaderProgress.match("Books/sample.pdf", "4/12", 7756, 9832, false))
        assertNull(NeoReaderProgress.match("Books/sample.pdf", "4/12", null, 7756, false))
        assertNull(NeoReaderProgress.match("Books/sample.pdf", "4/12", 0, 0, false))
    }

    @Test fun theChoiceIsPerWidgetAndPreservesTheManualMarker() {
        val old = CardData.decode("""{"page":2,"total":12}""")
        assertTrue(old.automatic)
        val manual = CardData.decode(old.copy(automatic = false).encode())
        assertFalse(manual.automatic)
        assertEquals(2, manual.page)
        assertEquals(12, manual.total)
    }
}
