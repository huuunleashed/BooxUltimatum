package app.booxultimatum.launcher

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test

class BooxNotesTest {
    private val note = NoteAccess(1, 1, 0, null)
    private val folder = NoteAccess(0, 1, 0, null)

    @Test fun followsEveryFolderBeforeShowingContent() {
        val rows = mapOf("doc" to note.copy(parent = "A"), "A" to folder.copy(parent = "B"), "B" to folder)
        assertTrue(BooxNotes.canShow("doc", rows::get))
        assertTrue(BooxNotes.canShow("doc") { note.copy(parent = "") })
        assertFalse(BooxNotes.canShow("doc", (rows - "B")::get))
        for (bad in listOf(folder.copy(encryption = 1), folder.copy(encryption = null), folder.copy(status = 0),
            folder.copy(status = 2), folder.copy(status = null), note, folder.copy(type = null))) {
            assertFalse(BooxNotes.canShow("doc", (rows + ("B" to bad))::get))
        }
    }

    @Test fun stopsAtUnknownRemovedOrLockedDocument() {
        for (bad in listOf(null, folder, note.copy(type = null), note.copy(status = null), note.copy(status = 0),
            note.copy(status = 2), note.copy(encryption = null), note.copy(encryption = -1), note.copy(encryption = 2))) {
            assertFalse(BooxNotes.canShow("doc") {
                assertEquals("doc", it)
                bad?.copy(parent = "parent")
            })
        }
    }

    @Test fun rejectsMalformedIdsAndBoundsFolderWalk() {
        for (bad in listOf("", ".", "../a", "a/b", "a%2Fb", "a?b", "abc ", "a".repeat(129))) {
            assertFalse(BooxNotes.canShow(bad) { error("invalid ID reached the provider") })
        }
        assertFalse(BooxNotes.canShow("doc") { note.copy(parent = " ") })
        var calls = 0
        assertFalse(BooxNotes.canShow("doc") {
            calls++
            if (it == "doc") note.copy(parent = "A") else folder.copy(parent = "A")
        })
        assertEquals(2, calls)
        calls = 0
        assertFalse(BooxNotes.canShow("doc") {
            calls++
            (if (it == "doc") note else folder).copy(parent = "folder_$calls")
        })
        assertEquals(32, calls)
    }

    @Test fun onlyShowsValidSavedPagesForPagedNotes() {
        assertEquals(BookPlace(1, 3), BooxNotes.place(0, 0, 3))
        assertEquals(BookPlace(2, 2), BooxNotes.place(0, 1, 2))
        assertNull(BooxNotes.place(1, 0, 3))
        assertNull(BooxNotes.place(null, 0, 3))
        assertNull(BooxNotes.place(0, null, 3))
        assertNull(BooxNotes.place(0, 0, null))
        assertNull(BooxNotes.place(0, 0, 0))
        assertNull(BooxNotes.place(0, -1, 2))
        assertNull(BooxNotes.place(0, 2, 2))
        assertNull(BooxNotes.place(0, Int.MAX_VALUE, Int.MAX_VALUE))
    }
}
