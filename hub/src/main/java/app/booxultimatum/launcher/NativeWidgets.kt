package app.booxultimatum.launcher

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.provider.Settings
import android.text.format.Formatter
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.booxultimatum.MainActivity
import app.booxultimatum.R
import app.booxultimatum.core.battery.*
import app.booxultimatum.kit.ui.Glyphs
import app.booxultimatum.kit.ui.Lamp
import app.booxultimatum.kit.ui.theme.Ink
import app.booxultimatum.ui.battery.BatteryText
import app.booxultimatum.ui.screens.chargeLine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

internal fun nativeInfo(kind: WidgetKind) = when (kind) {
    WidgetKind.Reading -> R.string.hw_reading to R.string.hw_reading_info
    WidgetKind.Writing -> R.string.hw_writing to R.string.hw_writing_info
    WidgetKind.Tasks -> R.string.hw_tasks to R.string.hw_tasks_info
    WidgetKind.Sketch -> R.string.hw_sketch to R.string.hw_sketch_info
    WidgetKind.Focus -> R.string.hw_focus to R.string.hw_focus_info
    WidgetKind.Countdown -> R.string.hw_countdown to R.string.hw_countdown_info
    WidgetKind.Habit -> R.string.hw_habit to R.string.hw_habit_info
    WidgetKind.Counter -> R.string.hw_counter to R.string.hw_counter_info
    WidgetKind.File -> R.string.hw_file to R.string.hw_file_info
    WidgetKind.Week -> R.string.hw_week to R.string.hw_week_info
    WidgetKind.Storage -> R.string.hw_storage to R.string.hw_storage_info
    WidgetKind.Recent -> R.string.hw_recent to R.string.hw_recent_info
    else -> error("No card for $kind")
}

internal val editableCards = setOf(WidgetKind.Reading, WidgetKind.Writing, WidgetKind.File, WidgetKind.Tasks, WidgetKind.Sketch,
    WidgetKind.Focus, WidgetKind.Counter, WidgetKind.Countdown, WidgetKind.Habit)

private fun open(context: Context, intent: Intent) {
    runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        .onFailure { Toast.makeText(context, R.string.hw_open_failed, Toast.LENGTH_SHORT).show() }
}

internal fun openDocument(context: Context, data: CardData) {
    val uri = Uri.parse(data.uri)
    val type = runCatching { context.contentResolver.getType(uri) }.getOrNull()
    open(context, Intent(Intent.ACTION_VIEW).setDataAndType(uri, type).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
}

internal fun openRecent(context: Context, book: RecentBook) = open(context, NeoReaderProgress.viewIntent(book))

@Composable
private fun Caption(label: String, icon: ImageVector, end: String? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, null, tint = Ink.Black, modifier = Modifier.size(20.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        if (end != null) Text(end, style = MaterialTheme.typography.labelMedium, color = Ink.Legend, maxLines = 1)
    }
}

@Composable
private fun Detail(text: String, prominent: Boolean = false, lines: Int = 1) {
    Text(text, style = if (prominent) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyMedium,
        color = if (prominent) Ink.Black else Ink.Legend, maxLines = lines, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun Meter(value: Int) {
    Row(Modifier.fillMaxWidth().height(7.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(24) { i ->
            Spacer(Modifier.weight(1f).fillMaxHeight().background(if (i * 100 < value * 24) Ink.Black else Ink.Rule))
        }
    }
}

/** Only the launcher-visible card uses this cache. Never request a privileged snapshot or schedule an alarm. */
internal class HomeEstimate {
    private var loadedAt = 0L
    private var rate: Double? = null

    @Synchronized
    fun remaining(context: Context, now: Long, level: Int): Long? {
        if (now - loadedAt !in 0L until 900_000L) {
            val t = Timelines.build(BatteryRows.read(context, now - 30L * 86_400_000), now)
            rate = Estimates.timeLeft(t, Baselines.of(t, now), t.capacityMah, now)?.hours
            loadedAt = now
        }
        return rate?.takeIf { level in 1..100 }?.let { (it * level / 100 * 3_600_000).toLong() }
    }
}

@Composable
internal fun HomeBattery(model: LauncherModel, height: Dp, modifier: Modifier) {
    val context = LocalContext.current
    val b = model.battery.value
    val hours by produceState<Long?>(null, model.visibleKey.intValue, b?.levelPct, b?.charging) {
        value = if (b == null || b.charging) null else withContext(Dispatchers.IO) {
            runCatching { model.estimate.remaining(context, System.currentTimeMillis(), b.levelPct) }.getOrNull()
        }
    }
    WidgetFace(modifier, { open(context, Intent(context, MainActivity::class.java).putExtra(MainActivity.EXTRA_DESTINATION, "Battery").addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)) }) {
        if (b == null) return@WidgetFace
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Caption(stringResource(R.string.w_battery), Glyphs.Battery)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${b.levelPct} %", style = if (height > 125.dp) MaterialTheme.typography.displaySmall else MaterialTheme.typography.titleLarge)
                if (b.charging) Lamp(true)
            }
            Meter(b.levelPct)
            Detail(hours?.let { stringResource(R.string.hw_left, BatteryText.duration(context, it)) } ?: chargeLine(context, b))
        }
    }
}

@Composable
private fun BookCard(
    model: LauncherModel, data: CardData, title: String, last: RecentBook?, height: Dp, edit: () -> Unit,
) {
    val pin = pinnedNeoReaderBook(data, model.visibleKey.intValue)
    val cover = readingCover(model, data, last?.relativePath ?: pin?.relativePath)
    val saved = last?.place ?: pin?.place
    val marker = when {
        saved != null -> stringResource(R.string.hw_neo_marker, saved.page, saved.total)
        data.page > 0 -> stringResource(R.string.hw_place, data.page, data.total)
        else -> stringResource(R.string.hp_configure)
    }
    DocumentCard(title, pageIcons.getValue(PageIcon.Book), cover, last?.title ?: data.fileName,
        saved?.percent ?: data.progress(), marker, saved, height, edit)
}

@Composable
private fun WritingWidget(model: LauncherModel, data: CardData, title: String, height: Dp, modifier: Modifier, edit: () -> Unit) {
    val context = LocalContext.current
    val note = lastBooxNote(data, model.visibleKey.intValue)
    val name = note?.name?.takeIf { it.isNotBlank() } ?: stringResource(
        if (note == null) R.string.hw_notes_library else R.string.hw_notes_open)
    val marker = note?.place?.let { stringResource(R.string.hw_notes_marker, it.page, it.total) }
        ?: stringResource(R.string.hw_notes)
    WidgetFace(modifier, {
        val target = note?.let { BooxNotes.openIntent(it) }
        val direct = target?.resolveActivityInfo(context.packageManager, 0)?.exported == true
        open(context, if (target != null && direct) target else BooxNotes.libraryIntent())
    }) {
        DocumentCard(title, Glyphs.Nib, note?.preview, name, note?.place?.percent, marker, note?.place, height, edit)
    }
}

@Composable
private fun DocumentCard(
    title: String, icon: ImageVector, cover: Bitmap?, name: String, percent: Int?, marker: String,
    place: BookPlace?, height: Dp, edit: () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val coverWidth = minOf(maxWidth * 0.32f, maxHeight * 0.75f, 128.dp)
        val show = cover != null && maxWidth - coverWidth >= 146.dp
        val compact = maxWidth < 280.dp || height < 145.dp
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            if (show) {
                Image(
                    bitmap = cover.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Fit,
                    modifier = Modifier.width(coverWidth).fillMaxHeight(),
                )
                Spacer(Modifier.width(if (compact) 9.dp else 15.dp))
            }
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
                if (compact && show) {
                    Text(title, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                } else Caption(title, icon)
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    Text(name, style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                        maxLines = if (height >= 150.dp) 2 else 1, overflow = TextOverflow.Ellipsis)
                }
                percent?.let { Meter(it) }
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(onClick = edit), verticalAlignment = Alignment.CenterVertically) {
                    BoxWithConstraints(Modifier.weight(1f)) {
                        val style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge
                        val measurer = rememberTextMeasurer()
                        val label = if (place != null && measurer.measure(marker, style, softWrap = false).size.width > constraints.maxWidth) {
                            stringResource(R.string.hw_page_pair, place.page, place.total)
                        } else marker
                        Text(label, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(Glyphs.Pencil, stringResource(R.string.hp_configure), modifier = Modifier.size(17.dp))
                }
            }
        }
    }
}

@Composable
internal fun NativeWidget(model: LauncherModel, w: WidgetSpec, modifier: Modifier, height: Dp) {
    val context = LocalContext.current
    val d = remember(w.id, model.visibleKey.intValue) { derivedStateOf { model.cards.read(w.id) } }.value
    val title = d.title.ifBlank { stringResource(builtinName(w.kind)) }
    val today = LocalDate.now()
    val now = model.now.longValue
    fun edit() = model.openWidget(w)
    if (w.kind == WidgetKind.Writing) {
        WritingWidget(model, d, title, height, modifier, ::edit)
        return
    }
    if (w.kind == WidgetKind.Recent) {
        RecentWidget(model, modifier)
        return
    }
    val follow = w.kind == WidgetKind.Reading && d.followLast
    val lastBook = if (follow) lastNeoReaderBook(model.visibleKey.intValue) else null
    val action: () -> Unit = {
        when (w.kind) {
            WidgetKind.Week -> openCalendar(context, now)
            WidgetKind.Storage -> open(context, Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS))
            WidgetKind.Reading, WidgetKind.File -> when {
                lastBook != null -> openRecent(context, lastBook)
                follow || d.uri.isBlank() -> edit()
                else -> openDocument(context, d)
            }
            else -> edit()
        }
    }
    WidgetFace(modifier, action) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            when (w.kind) {
                WidgetKind.Reading, WidgetKind.File -> {
                    val book = w.kind == WidgetKind.Reading
                    if (book && (lastBook != null || (!follow && d.uri.isNotEmpty()))) {
                        BookCard(model, d, title, lastBook, height, ::edit)
                    } else {
                        Caption(title, if (book) pageIcons.getValue(PageIcon.Book) else Glyphs.Logbook)
                        when {
                            follow -> {
                                Detail(stringResource(R.string.hw_last_empty), lines = 2)
                                Detail(stringResource(R.string.hp_configure))
                            }
                            d.uri.isEmpty() -> {
                                Detail(stringResource(if (book) R.string.hw_choose_book else R.string.hw_choose_file), true)
                                Detail(stringResource(R.string.hw_picker_hint))
                            }
                            else -> {
                                Detail(d.fileName, height >= 145.dp, if (height >= 175.dp) 2 else 1)
                                Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { edit() }, contentAlignment = Alignment.CenterStart) {
                                    Text(stringResource(R.string.hp_configure), style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
                WidgetKind.Tasks -> {
                    Caption(title, Glyphs.Logbook, "${d.tasks.count { it.done }} / ${d.tasks.size}")
                    val pending = d.tasks.filterNot { it.done }
                    if (pending.isEmpty()) Detail(stringResource(if (d.tasks.isEmpty()) R.string.hw_add_task else R.string.hw_all_done), true)
                    else pending.take(((height.value - 60) / 29).toInt().coerceIn(1, 10)).forEach { task ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.size(12.dp).background(Ink.Black))
                            Detail(task.text)
                        }
                    }
                    if (height >= 140.dp && pending.isEmpty()) Detail(stringResource(R.string.hw_tasks_hint), lines = 2)
                }
                WidgetKind.Sketch -> {
                    Caption(title, Glyphs.Pencil)
                    SketchThumbnail(model, w.id, Modifier.fillMaxWidth().weight(1f))
                }
                WidgetKind.Focus -> {
                    val left = d.remaining(now)
                    Caption(title, pageIcons.getValue(PageIcon.Clock))
                    val minutes = if (d.until == 0L) d.minutes else left
                    Detail(pluralStringResource(R.plurals.hw_minutes, minutes, minutes), true)
                    if (left > 0) Meter(100 - left * 100 / d.minutes)
                    Detail(stringResource(when { d.until == 0L -> R.string.hw_start; left > 0 -> R.string.hw_running; else -> R.string.hw_finished }))
                }
                WidgetKind.Countdown -> {
                    Caption(title, pageIcons.getValue(PageIcon.Star))
                    val date = d.date?.let(LocalDate::ofEpochDay)
                    if (date == null) Detail(stringResource(R.string.hw_pick_date), true)
                    else {
                        val days = (date.toEpochDay() - today.toEpochDay()).toInt()
                        Detail(if (days == 0) stringResource(R.string.hw_today) else pluralStringResource(
                            if (days > 0) R.plurals.hw_until else R.plurals.hw_ago, kotlin.math.abs(days), kotlin.math.abs(days)), true)
                        Detail(date.format(DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.MEDIUM)))
                    }
                }
                WidgetKind.Habit -> {
                    val day = today.toEpochDay()
                    Caption(title, pageIcons.getValue(PageIcon.Heart))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        for (i in 6 downTo 0) {
                            val marked = day - i in d.days
                            Box(Modifier.size(24.dp).clip(CircleShape).background(if (marked) Ink.Black else Ink.Paper), contentAlignment = Alignment.Center) {
                                Text(today.minusDays(i.toLong()).dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                                    color = if (marked) Ink.Paper else Ink.Black, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    Detail(pluralStringResource(R.plurals.hw_streak, d.streak(day), d.streak(day)))
                }
                WidgetKind.Counter -> {
                    Caption(title, Glyphs.Apps)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        CounterKey("−") { model.cards.write(w.id, d.copy(value = (d.value - 1).coerceAtLeast(0))) }
                        Detail(d.value.toString(), true)
                        CounterKey("+") { model.cards.write(w.id, d.copy(value = (d.value + 1).coerceAtMost(999999))) }
                    }
                }
                WidgetKind.Week -> {
                    Caption(title, pageIcons.getValue(PageIcon.Clock))
                    WeekStrip(today)
                }
                WidgetKind.Storage -> {
                    val bytes = remember(model.visibleKey.intValue) { context.filesDir.usableSpace to context.filesDir.totalSpace }
                    Caption(title, Glyphs.Device)
                    Detail(Formatter.formatFileSize(context, bytes.first), true)
                    if (bytes.second > 0) Meter((100.0 * bytes.first / bytes.second).toInt())
                    Detail(stringResource(R.string.hw_total_space, Formatter.formatFileSize(context, bytes.second)))
                }
                else -> Unit
            }
        }
    }
}

@Composable
private fun CounterKey(text: String, clicked: () -> Unit) {
    Box(Modifier.size(48.dp).clip(CircleShape).background(Ink.Black).clickable(onClick = clicked), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.titleLarge, color = Ink.Paper)
    }
}

@Composable
private fun WeekStrip(today: LocalDate) {
    val locale = Locale.getDefault()
    val first = WeekFields.of(locale).firstDayOfWeek
    val start = today.minusDays(((today.dayOfWeek.value - first.value + 7) % 7).toLong())
    Row(Modifier.fillMaxWidth()) {
        repeat(7) { index ->
            val date = start.plusDays(index.toLong())
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(date.dayOfWeek.getDisplayName(TextStyle.NARROW, locale), style = MaterialTheme.typography.labelSmall)
                Box(Modifier.size(28.dp).clip(CircleShape).background(if (date == today) Ink.Black else Ink.Paper), contentAlignment = Alignment.Center) {
                    Text(date.dayOfMonth.toString(), color = if (date == today) Ink.Paper else Ink.Black, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun RecentWidget(model: LauncherModel, modifier: Modifier) {
    val context = LocalContext.current
    val last by produceState<Map<String, Long>?>(null, model.visibleKey.intValue) {
        value = withContext(Dispatchers.IO) { recentUse(context) }
    }
    val apps = model.apps.value.filter { it.key !in model.prefs.value.hidden && !it.key.startsWith("boox:") &&
        it.component.packageName != context.packageName && (last?.get(it.component.packageName) ?: 0L) > 0L }
        .distinctBy { it.component.packageName }.sortedByDescending { last?.get(it.component.packageName) }
    WidgetFace(modifier, { if (apps.isEmpty()) open(context, Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) else model.overlay.value = Overlay.Drawer }) {
        Column(Modifier.fillMaxSize()) {
            Caption(stringResource(R.string.hw_recent), Glyphs.Apps)
            BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
                if (apps.isEmpty()) Detail(stringResource(if (last == null) R.string.hw_recent else R.string.hw_usage), lines = 2)
                else Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    apps.take((this@BoxWithConstraints.maxWidth / 76.dp).toInt().coerceIn(1, 8)).forEach { app ->
                        Column(Modifier.weight(1f).clickable { if (!model.catalog.launch(app) { model.selected.value = app }) model.selected.value = app }
                            .heightIn(min = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            AppIcon(model, app, 40.dp)
                            if (this@BoxWithConstraints.maxHeight > 75.dp) Text(app.label, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}
