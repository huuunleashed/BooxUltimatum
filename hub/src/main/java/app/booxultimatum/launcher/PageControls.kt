package app.booxultimatum.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.booxultimatum.R
import app.booxultimatum.kit.ui.*
import app.booxultimatum.kit.ui.theme.Ink
import app.booxultimatum.kit.ui.theme.Lines
import app.booxultimatum.kit.ui.theme.Space

private fun outline(name: String, path: String) = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
    .addPath(PathParser().parsePathString(path).toNodes(), stroke = SolidColor(Ink.Black), strokeLineWidth = 1.8f).build()

internal val pageIcons = mapOf(
    PageIcon.Book to outline("book", "M12,6 Q7,3 2,5 V19 Q7,17 12,20 Q17,17 22,19 V5 Q17,3 12,6 V20"),
    PageIcon.Study to outline("study", "M1,9 L12,4 23,9 12,14 Z M6,11 V17 Q12,22 18,17 V11 M22,10 V18"),
    PageIcon.Bag to outline("bag", "M2,7 H22 V20 H2 Z M8,7 V4 H16 V7 M2,12 Q12,16 22,12 M12,12 V16"),
    PageIcon.Nib to Glyphs.Nib,
    PageIcon.Pen to Glyphs.Pencil,
    PageIcon.Home to outline("home", "M2,11 L12,2 22,11 M5,9 V21 H10 V15 H14 V21 H19 V9"),
    PageIcon.Grid to Glyphs.Apps,
    PageIcon.Clock to outline("clock", "M12,2 A10,10 0,1 0,12.01 2 M12,6 V12 L17,15"),
    PageIcon.Camera to outline("camera", "M2,7 H7 L9,4 H15 L17,7 H22 V20 H2 Z M12,9 A4,4 0,1 0,12.01 9"),
    PageIcon.Moon to Glyphs.Sleep,
    PageIcon.Star to outline("star", "M12,2 L15,9 22,9 17,14 18.5,21 12,17 5.5,21 7,14 2,9 9,9 Z"),
    PageIcon.Heart to outline("heart", "M12,21 C-8,7 7,-2 12,7 C17,-2 32,7 12,21 Z"),
)

@Composable
fun PageTabs(model: LauncherModel) {
    val book by model.book
    val context = LocalContext.current
    val pages = book.visible
    if (pages.size == 1) return
    val state = rememberLazyListState()
    BoxWithConstraints(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Ink.Paper).border(Lines.rim, Ink.Black, RoundedCornerShape(28.dp))) {
        val fits = maxWidth / pages.size >= 138.dp
        val width = if (fits) maxWidth / pages.size else 156.dp
        LaunchedEffect(book.selected.id, width, pages) {
            val index = pages.indexOf(book.selected)
            if (fits) state.scrollToItem(0)
            else if (state.layoutInfo.visibleItemsInfo.none { it.index == index && it.offset >= 0 && it.offset + it.size <= state.layoutInfo.viewportEndOffset }) {
                state.scrollToItem(index)
            }
        }
        LazyRow(state = state) {
            items(pages, key = { it.id }) { page ->
                val active = book.selected.id == page.id
                val ink = if (active) Ink.Paper else Ink.Black
                Row(
                    Modifier.width(width).heightIn(min = 50.dp).background(if (active) Ink.Black else Ink.Paper)
                        .semantics { this.selected = active }.clickable(role = Role.Tab) { model.switchPage(page.id) }.padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterHorizontally),
                ) {
                    Icon(pageIcons.getValue(page.icon), null, tint = ink, modifier = Modifier.size(23.dp))
                    Text(page.label(context), color = ink, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
    Spacer(Modifier.height(Space.m))
}

@Composable
internal fun HomeField(value: String, label: String, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    BasicTextField(value, onChange, singleLine = true, textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink.Black),
        cursorBrush = SolidColor(Ink.Black), modifier = modifier.fillMaxWidth().heightIn(min = 54.dp)
            .semantics { contentDescription = label }.border(Lines.rim, Ink.Black, RoundedCornerShape(12.dp)).padding(14.dp),
        decorationBox = { field -> Box { if (value.isEmpty()) Text(label, color = Ink.Legend, maxLines = 1); field() } })
}

@Composable
internal fun HomeTitle(label: String, done: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = Space.m), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
        Key(stringResource(R.string.l_done), primary = true, onClick = done)
    }
}

@Composable
fun PageManager(model: LauncherModel) {
    val context = LocalContext.current
    val book by model.book
    var edit by rememberSaveable { mutableStateOf<String?>(null) }
    val page = book.entries.firstOrNull { it.id == edit }
    Column(Modifier.fillMaxSize().padding(Space.xl)) {
        if (edit != null) {
            var name by rememberSaveable(edit) { mutableStateOf(page?.label(context).orEmpty()) }
            var icon by rememberSaveable(edit) { mutableStateOf(page?.icon ?: PageIcon.Grid) }
            var confirm by remember(edit) { mutableStateOf(false) }
            androidx.activity.compose.BackHandler { edit = null }
            HomeTitle(stringResource(if (page == null) R.string.hp_add else R.string.hp_edit)) {
                if (page == null) {
                    model.changeBook(book.add(HomePage(WidgetStore.newId(), PageType.Blank, name.trim(), icon)))
                } else model.changeBook(book.rename(page.id, name, icon))
                edit = null
            }
            HomeField(name, stringResource(R.string.hp_name)) { name = it.take(40) }
            LazyColumn {
                item {
                    Spacer(Modifier.height(Space.l))
                    Plate(stringResource(R.string.hp_icon)) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.s), verticalArrangement = Arrangement.spacedBy(Space.s)) {
                            PageIcon.entries.forEach { option ->
                                IconKey(pageIcons.getValue(option), stringResource(option.label), primary = icon == option, onClick = { icon = option })
                            }
                        }
                    }
                    Spacer(Modifier.height(Space.m))
                    Key(stringResource(R.string.l_close), onClick = { edit = null })
                    if (page != null && page.type == PageType.Blank && (page.hidden || book.visible.size > 1)) {
                        Spacer(Modifier.height(Space.xl))
                        if (confirm) Text(stringResource(R.string.hp_delete_hint), modifier = Modifier.padding(bottom = Space.m))
                        Key(stringResource(if (confirm) R.string.hp_delete_all else R.string.hp_delete), onClick = {
                            if (confirm) { model.deletePage(page); edit = null } else confirm = true
                        })
                    }
                }
            }
            return
        }
        HomeTitle(stringResource(R.string.hp_pages)) { model.overlay.value = Overlay.Edit }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(Space.m)) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.hp_hint), color = Ink.Legend, modifier = Modifier.weight(1f).padding(end = Space.m))
                    Key(stringResource(R.string.hp_add), onClick = { edit = "" })
                }
            }
            items(book.visible + book.entries.filter { it.hidden }, key = { it.id }) { p ->
                val i = book.visible.indexOf(p)
                HorizontalDivider(thickness = Lines.hairline, color = Ink.Rule)
                FlowRow(Modifier.fillMaxWidth().padding(top = Space.m), horizontalArrangement = Arrangement.spacedBy(Space.s),
                    verticalArrangement = Arrangement.spacedBy(Space.s), itemVerticalAlignment = Alignment.CenterVertically) {
                    IconKey(pageIcons.getValue(p.icon), p.label(context), primary = p == book.selected, onClick = {
                        model.changeBook(book.show(p.id, true))
                        model.overlay.value = Overlay.Edit
                    })
                    Text(p.label(context), style = MaterialTheme.typography.titleMedium, modifier = Modifier.widthIn(min = 108.dp, max = 210.dp))
                    Key(stringResource(R.string.hp_edit), onClick = { edit = p.id })
                    if (!p.hidden) {
                        Key(stringResource(R.string.l_earlier), enabled = i > 0, onClick = { model.changeBook(book.move(p.id, -1)) })
                        Key(stringResource(R.string.l_later), enabled = i < book.visible.lastIndex, onClick = { model.changeBook(book.move(p.id, 1)) })
                    }
                    Key(stringResource(if (p.hidden) R.string.l_unhide else R.string.l_hide), enabled = p.hidden || book.visible.size > 1,
                        onClick = { model.changeBook(book.show(p.id, p.hidden)) })
                }
            }
        }
    }
}

@Composable
fun PagePins(model: LauncherModel) {
    val context = LocalContext.current
    val prefs by model.prefs
    var query by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(Space.xl)) {
        HomeTitle(model.book.value.selected.label(context)) { model.overlay.value = Overlay.Edit }
        SearchField(query, { query = it }, stringResource(R.string.l_search))
        Spacer(Modifier.height(Space.m))
        val apps = model.apps.value.filter { it.key !in prefs.hidden && it.label.contains(query.trim(), ignoreCase = true) }
        LazyColumn {
            items(apps, key = { it.key }) { target ->
                val folder = model.folderOf(target.key)
                val pinned = target.key in prefs.favourites || folder != null
                Row(Modifier.fillMaxWidth().heightIn(min = 68.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Space.m)) {
                    AppIcon(model, target, 40.dp)
                    Text(target.label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    if (folder != null) Text(folder.name, style = MaterialTheme.typography.bodySmall, maxLines = 1, modifier = Modifier.widthIn(max = 140.dp))
                    Key(stringResource(if (pinned) R.string.l_unpin else R.string.l_pin), primary = pinned, onClick = { model.togglePin(target) })
                }
                HorizontalDivider(thickness = Lines.hairline, color = Ink.Rule)
            }
        }
    }
}
