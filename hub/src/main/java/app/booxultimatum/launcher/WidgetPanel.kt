package app.booxultimatum.launcher

import android.app.DatePickerDialog
import android.content.Intent
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.booxultimatum.R
import app.booxultimatum.kit.ui.*
import app.booxultimatum.kit.ui.theme.Ink
import app.booxultimatum.kit.ui.theme.Space
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun WidgetPanel(model: LauncherModel) {
    val w = model.editingWidget.value ?: return
    val id = w.id
    val d = model.cards.read(id)
    val name = stringResource(builtinName(w.kind))
    fun save(next: CardData) = model.cards.write(id, next)
    fun done() { model.overlay.value = model.returnTo }
    Column(Modifier.fillMaxSize().wrapContentWidth().widthIn(max = 900.dp).padding(Space.xl)) {
        HomeTitle(name, ::done)
        if (w.kind == WidgetKind.Sketch) {
            SketchEditor(model, id)
            return@Column
        }
        HomeField(d.title, stringResource(R.string.hw_title)) { save(d.copy(title = it.take(60))) }
        Spacer(Modifier.height(Space.m))
        when (w.kind) {
            WidgetKind.Tasks -> TaskEditor(id, d, ::save)
            WidgetKind.Reading, WidgetKind.File -> DocumentEditor(id, d, w.kind == WidgetKind.Reading, model.visibleKey.intValue, ::save)
            else -> LazyColumn {
                item {
                    when (w.kind) {
                        WidgetKind.Writing -> {
                            WidgetOption(stringResource(R.string.hw_show_note_name), d.showNoteName) { save(d.copy(showNoteName = it)) }
                            WidgetOption(stringResource(R.string.hw_show_preview), d.showCover) { save(d.copy(showCover = it)) }
                            Text(stringResource(R.string.hw_notes_hint), color = Ink.Legend)
                        }
                        WidgetKind.Focus -> FocusEditor(d, model.now.longValue, ::save)
                        WidgetKind.Habit -> HabitEditor(d, ::save)
                        WidgetKind.Counter -> {
                            Stepper(stringResource(R.string.hw_counter), d.value, 0..999999) { save(d.copy(value = it)) }
                            Key(stringResource(R.string.hw_zero), onClick = { save(d.copy(value = 0)) })
                        }
                        WidgetKind.Countdown -> {
                            val context = LocalContext.current
                            val date = d.date?.let(LocalDate::ofEpochDay) ?: LocalDate.now()
                            if (d.date != null) Text(date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)), style = MaterialTheme.typography.titleLarge)
                            Key(stringResource(R.string.hw_pick_date), onClick = {
                                DatePickerDialog(context, R.style.HomeDatePicker, { _, y, m, day -> save(d.copy(date = LocalDate.of(y, m + 1, day).toEpochDay())) },
                                    date.year, date.monthValue - 1, date.dayOfMonth).show()
                            })
                        }
                        else -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskEditor(id: String, data: CardData, save: (CardData) -> Unit) {
    var text by rememberSaveable(id) { mutableStateOf("") }
    var edit by rememberSaveable(id) { mutableIntStateOf(-1) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.m)) {
        HomeField(text, stringResource(R.string.hw_add_task), Modifier.weight(1f)) { text = it.take(250) }
        Key(stringResource(if (edit < 0) R.string.l_add else R.string.l_save), enabled = text.isNotBlank(), primary = true, onClick = {
            val next = data.tasks.toMutableList()
            if (edit in next.indices) next[edit] = next[edit].copy(text = text.trim()) else next.add(TaskLine(text.trim()))
            save(data.copy(tasks = next))
            text = ""
            edit = -1
        })
    }
    Spacer(Modifier.height(Space.m))
    LazyColumn {
        itemsIndexed(data.tasks) { i, task ->
            Row(Modifier.fillMaxWidth().heightIn(min = 64.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.m)) {
                Key(stringResource(if (task.done) R.string.action_undo else R.string.l_done), primary = task.done, onClick = {
                    save(data.copy(tasks = data.tasks.toMutableList().apply { set(i, task.copy(done = !task.done)) }))
                })
                Text(task.text, style = MaterialTheme.typography.bodyLarge, color = if (task.done) Ink.Legend else Ink.Black,
                    textDecoration = if (task.done) androidx.compose.ui.text.style.TextDecoration.LineThrough else null,
                    modifier = Modifier.weight(1f).clickable { text = task.text; edit = i }.padding(vertical = 14.dp))
                IconKey(Glyphs.Close, stringResource(R.string.l_remove), onClick = {
                    save(data.copy(tasks = data.tasks.toMutableList().apply { removeAt(i) }))
                    if (edit == i) { edit = -1; text = "" } else if (edit > i) edit--
                })
            }
            HorizontalDivider(color = Ink.Rule)
        }
    }
}

@Composable
private fun FocusEditor(d: CardData, now: Long, save: (CardData) -> Unit) {
    val left = d.remaining(now)
    Text(stringResource(R.string.hw_focus_hint), style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(Space.m))
    if (left > 0) Text(pluralStringResource(R.plurals.hw_minutes, left, left), style = MaterialTheme.typography.headlineLarge)
    else {
        Stepper(stringResource(R.string.hw_duration), d.minutes, 1..180) { save(d.copy(minutes = it, until = 0)) }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
            listOf(5, 15, 25, 45, 60).forEach { m ->
                Key(pluralStringResource(R.plurals.hw_minutes, m, m), primary = d.minutes == m, onClick = { save(d.copy(minutes = m, until = 0)) })
            }
        }
    }
    Spacer(Modifier.height(Space.l))
    Key(stringResource(if (left > 0) R.string.hw_stop else R.string.hw_start), primary = true,
        onClick = { save(d.copy(until = if (left > 0) 0 else System.currentTimeMillis() + d.minutes * 60_000L)) })
}

@Composable
private fun HabitEditor(d: CardData, save: (CardData) -> Unit) {
    val today = LocalDate.now()
    val streak = d.streak(today.toEpochDay())
    Text(pluralStringResource(R.plurals.hw_streak, streak, streak), style = MaterialTheme.typography.titleLarge)
    repeat(7) { i ->
        val day = today.minusDays(i.toLong())
        val label = if (i == 0) stringResource(R.string.hw_today) else day.format(DateTimeFormatter.ofPattern("EEE d MMM"))
        val marked = day.toEpochDay() in d.days
        Row(Modifier.fillMaxWidth().heightIn(min = 62.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Key(stringResource(if (marked) R.string.action_undo else R.string.l_done), primary = marked,
                onClick = { save(d.mark(day.toEpochDay())) })
        }
    }
}

@Composable
private fun WidgetOption(label: String, enabled: Boolean, change: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.s)) {
        Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Key(stringResource(R.string.l_on), primary = enabled, onClick = { change(true) })
        Key(stringResource(R.string.l_off), primary = !enabled, onClick = { change(false) })
    }
}

@Composable
private fun DocumentEditor(id: String, d: CardData, book: Boolean, visibleKey: Int, save: (CardData) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val latest by rememberUpdatedState(d)
    val choose = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val label = withContext(Dispatchers.IO) {
                runCatching {
                    val resolver = context.contentResolver
                    val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                        ?.use { if (it.moveToFirst()) it.getString(0) else null }
                    resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    name ?: context.getString(R.string.hw_file)
                }.getOrNull()
            }
            if (label == null) Toast.makeText(context, R.string.hw_open_failed, Toast.LENGTH_SHORT).show()
            else save(latest.chooseDocument(uri.toString(), label))
        }
    }
    var page by rememberSaveable(id, d.uri) { mutableStateOf(d.page.takeIf { it > 0 }?.toString().orEmpty()) }
    var total by rememberSaveable(id, d.uri) { mutableStateOf(d.total.takeIf { it > 0 }?.toString().orEmpty()) }
    val saved = if (book) pinnedNeoReaderBook(d, visibleKey)?.place else null
    val follow = book && d.followLast
    val recent = if (follow) lastNeoReaderBook(visibleKey) else null
    LazyColumn(verticalArrangement = Arrangement.spacedBy(Space.m)) {
        if (book) item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.s), verticalArrangement = Arrangement.spacedBy(Space.s)) {
                Key(stringResource(R.string.hw_last), primary = follow, onClick = { save(d.copy(followLast = true)) })
                Key(stringResource(R.string.hw_fixed), primary = !follow, onClick = { save(d.copy(followLast = false)) })
            }
        }
        if (book) item {
            WidgetOption(stringResource(R.string.hw_show_cover), d.showCover) { save(d.copy(showCover = it)) }
            Text(stringResource(R.string.hw_cover_note), color = Ink.Legend, style = MaterialTheme.typography.bodySmall)
        }
        if (follow) {
            item { Text(stringResource(R.string.hw_last_hint), color = Ink.Legend) }
            if (recent == null) item { Text(stringResource(R.string.hw_last_empty)) }
            else item {
                Text(recent.title, style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.hw_neo_marker, recent.place.page, recent.place.total), modifier = Modifier.padding(vertical = Space.m))
                Key(stringResource(R.string.action_open), primary = true, onClick = { openRecent(context, recent) })
            }
        } else if (d.uri.isNotBlank()) {
            item { Text(d.fileName, style = MaterialTheme.typography.titleMedium) }
            if (book) item {
                Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    Key(stringResource(R.string.hw_neo), primary = d.automatic, onClick = { save(d.copy(automatic = true)) })
                    Key(stringResource(R.string.hw_manual_mode), primary = !d.automatic, onClick = { save(d.copy(automatic = false)) })
                }
                Spacer(Modifier.height(Space.m))
                Text(stringResource(if (d.automatic) R.string.hw_neo_hint else R.string.hw_manual), color = Ink.Legend)
                if (d.automatic) {
                    Text(if (saved != null) stringResource(R.string.hw_neo_marker, saved.page, saved.total)
                        else stringResource(R.string.hw_neo_missing), style = MaterialTheme.typography.titleMedium)
                }
            }
            if (book && !d.automatic) item {
                Row(Modifier.padding(vertical = Space.m), horizontalArrangement = Arrangement.spacedBy(Space.m)) {
                    HomeField(page, stringResource(R.string.hw_page), Modifier.weight(1f)) { page = it.filter(Char::isDigit).take(6) }
                    HomeField(total, stringResource(R.string.hw_pages), Modifier.weight(1f)) { total = it.filter(Char::isDigit).take(6) }
                }
                val p = page.toIntOrNull() ?: 0
                val count = total.toIntOrNull() ?: 0
                val valid = p in 1..count
                if (page.isNotBlank() && total.isNotBlank() && !valid) Text(stringResource(R.string.hw_invalid))
                Key(stringResource(R.string.hw_save_place), enabled = valid, onClick = { save(d.copy(page = p, total = count)) })
                if (d.page > 0) Text(stringResource(R.string.hw_place, d.page, d.total), style = MaterialTheme.typography.titleMedium)
            }
            item { Key(stringResource(R.string.action_open), primary = true, onClick = { openDocument(context, d) }) }
        }
        item {
            Key(stringResource(if (book) R.string.hw_choose_book else R.string.hw_choose_file), onClick = {
                runCatching { choose.launch(arrayOf("*/*")) }.onFailure { Toast.makeText(context, R.string.hw_open_failed, Toast.LENGTH_SHORT).show() }
            })
            if (!follow && d.uri.isNotBlank()) Key(stringResource(R.string.hw_forget), onClick = { save(d.copy(uri = "", fileName = "", page = 0, total = 0)) })
        }
    }
}
