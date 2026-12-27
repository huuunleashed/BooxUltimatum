package app.booxultimatum.launcher

import androidx.compose.ui.geometry.Offset
import org.junit.Test
import kotlin.test.*

class HomePagesTest {
    @Test fun aFreshHomeHasFourDistinctPagesAndNoArchivedContent() {
        val book = PageBook.defaults(false)
        assertEquals(listOf(PageType.Reading, PageType.Study, PageType.Work, PageType.Drawing), book.visible.map { it.type })
        assertEquals(book.visible.size, book.entries.size)
        assertEquals(book.visible.first(), book.selected)
        assertEquals(WidgetKind.Reading, book.selected.type.shelf().first().kind)
        book.entries.forEach { page ->
            val widgets = page.type.shelf()
            assertEquals(1, packRows(widgets).size)
            assertEquals(6, widgets.sumOf { widgetUnits(it.span) })
            assertFalse(widgets.any { it.id in page.type.shelf().map(WidgetSpec::id) })
        }
    }

    @Test fun theOriginalSurvivesSelectionRenamingHidingAndReordering() {
        val initial = PageBook.defaults(true)
        val original = initial.entries.last()
        assertEquals(PageType.Original, original.type)
        val custom = initial.select(original.id).rename(original.id, "  My notes ✎  ", PageIcon.Pen)
            .move(original.id, -1).show(original.id, false)
        assertEquals(4, custom.visible.size)
        assertFalse(custom.selected.hidden)
        val again = PageBook.decode(custom.encode()).show(original.id, true)
        assertEquals("My notes ✎", again.selected.name)
        assertEquals(PageIcon.Pen, again.selected.icon)
        assertEquals(original.type, again.selected.type)
        assertEquals(3, again.visible.indexOf(again.selected))
    }

    @Test fun theLastPageCannotBeHiddenAndNewPagesCanStartBlank() {
        var book = PageBook.defaults(false)
        book.entries.forEach { book = book.show(it.id, false) }
        assertEquals(1, book.visible.size)
        assertEquals(book, book.select("missing"))
        val extra = book.add(HomePage("extra", PageType.Blank, "Personal"))
        assertTrue(extra.selected.type.shelf().isEmpty())
        assertEquals("extra", PageBook.decode(extra.encode()).selected.id)
        assertFails { PageBook.decode(extra.copy(entries = extra.entries + extra.selected).encode()) }
    }

    @Test fun onlyAddedPagesCanBeDeletedAndLayoutChoiceSurvivesReload() {
        val book = PageBook.defaults(true)
        val custom = book.add(HomePage("custom", PageType.Blank)).arrange(ShelfPosition.Beside)
        val again = PageBook.decode(custom.encode())
        assertEquals(ShelfPosition.Beside, again.selected.position)
        assertEquals(again, again.deleteCustom("Original"))
        assertEquals(book, again.deleteCustom("custom"))
        assertEquals(again, again.deleteCustom("missing"))
    }

    @Test fun narrowShelvesAdaptWithoutChangingTheSavedSize() {
        val w = WidgetSpec("week", WidgetKind.Week, 3)
        assertEquals(1, fitWidth(w, androidx.compose.ui.unit.Dp(530f)).span)
        assertEquals(2, fitWidth(w, androidx.compose.ui.unit.Dp(320f)).span)
        assertEquals(3, fitWidth(w, androidx.compose.ui.unit.Dp(980f)).span)
        assertEquals(3, w.span)
    }

    @Test fun arbitraryWidgetWidthsPreserveOrderAndRespectTheRowBudget() {
        val widths = listOf(3, 3, 3, 1, 1, 2, 3, 1, 2)
        val widgets = widths.mapIndexed { i, width -> WidgetSpec(i.toString(), WidgetKind.Note, width) }
        val rows = packRows(widgets)
        assertEquals(listOf(3, 2, 1, 2, 1), rows.map { it.size })
        assertEquals(widgets, rows.flatten())
        assertTrue(rows.all { row -> row.sumOf { widgetUnits(it.span) } <= 6 })
        assertTrue(packRows(emptyList()).isEmpty())
    }

    @Test fun marksAndADeadlineSurviveStorage() {
        val d = CardData(title = "My list", uri = "content://sample/test", page = 3, total = 10,
            minutes = 5, until = 300_000, tasks = listOf(TaskLine("α,β\nnotes", true)), days = setOf(4L, 6L, 7L))
        assertEquals(d, CardData.decode(d.encode()))
        assertNull(CardData.decode(CardData().encode()).date)
        assertEquals(30, d.progress())
        assertNull(d.copy(total = 0).progress())
        assertNull(d.copy(page = 11).progress())
        assertEquals(5, d.remaining(0))
        assertEquals(1, d.remaining(299_999))
        assertEquals(0, d.remaining(300_001))
        assertEquals(2, d.streak(8))
        assertEquals(0, d.streak(9))
        assertEquals(5, d.mark(5).mark(8).streak(8))
        assertEquals(d, d.mark(8).mark(8))
    }

    @Test fun sketchCoordinatesHaveTheSameScaleAcrossTurns() {
        val path = listOf(Offset.Zero, Offset(321.5f, 56.25f), Offset(1500f, 1000f))
        assertEquals(path, SketchFormat.decode(SketchFormat.encode(path)))
        assertFails { SketchFormat.decode("AA==") }
    }
}
