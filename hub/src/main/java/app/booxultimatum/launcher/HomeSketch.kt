package app.booxultimatum.launcher

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.booxultimatum.R
import app.booxultimatum.kit.ui.Key
import app.booxultimatum.kit.ui.theme.Ink
import app.booxultimatum.kit.ui.theme.Lines
import app.booxultimatum.kit.ui.theme.Space
import java.nio.ByteBuffer
import java.util.Base64

/** Fixed 3:2 paper. Store two unsigned coordinates per point, independent of density and rotation. */
internal object SketchFormat {
    const val WIDTH = 1500f
    const val HEIGHT = 1000f
    fun encode(points: List<Offset>): String {
        val bytes = ByteBuffer.allocate(points.size * 4)
        for (p in points) {
            bytes.putShort((p.x.coerceIn(0f, WIDTH) * 16).toInt().toShort())
            bytes.putShort((p.y.coerceIn(0f, HEIGHT) * 16).toInt().toShort())
        }
        return Base64.getEncoder().encodeToString(bytes.array())
    }
    fun decode(raw: String): List<Offset> {
        val bytes = ByteBuffer.wrap(Base64.getDecoder().decode(raw))
        require(bytes.remaining() % 4 == 0)
        return List(bytes.remaining() / 4) { Offset(bytes.short / 16f, bytes.short / 16f) }
    }
}

private fun path(points: List<Offset>) = Path().apply {
    val start = points.firstOrNull() ?: return@apply
    moveTo(start.x, start.y)
    lineTo(start.x + 0.01f, start.y)
    for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
}

internal class SketchBook(context: Context, id: String) {
    private val prefs = context.getSharedPreferences("sketch_$id", Context.MODE_PRIVATE)
    val lines = mutableStateListOf<Path>()
    init {
        repeat(prefs.getInt("count", 0)) { i ->
            val data = prefs.getString("s$i", "").orEmpty()
            lines.add(path(runCatching { SketchFormat.decode(data) }.getOrDefault(emptyList())))
        }
    }
    fun add(points: List<Offset>) {
        val index = lines.size
        prefs.edit().putString("s$index", SketchFormat.encode(points)).putInt("count", index + 1).apply()
        lines.add(path(points))
    }
    fun undo() {
        if (lines.isEmpty()) return
        lines.removeAt(lines.lastIndex)
        prefs.edit().remove("s${lines.size}").putInt("count", lines.size).apply()
    }
    fun clear() {
        lines.clear()
        prefs.edit().clear().apply()
    }
}

private fun DrawScope.paintSheet(book: SketchBook, active: Path? = null) {
    val zoom = minOf(size.width / SketchFormat.WIDTH, size.height / SketchFormat.HEIGHT)
    if (zoom <= 0f) return
    val pen = Stroke(width = maxOf(4f, 1.5f / zoom), cap = StrokeCap.Round, join = StrokeJoin.Round)
    withTransform({
        translate((size.width - SketchFormat.WIDTH * zoom) / 2, (size.height - SketchFormat.HEIGHT * zoom) / 2)
        scale(zoom, zoom, Offset.Zero)
    }) {
        for (stroke in book.lines) drawPath(stroke, Ink.Black, style = pen)
        if (active != null) drawPath(active, Ink.Black, style = pen)
    }
}

@Composable
internal fun SketchThumbnail(model: LauncherModel, id: String, modifier: Modifier) {
    val book = remember(id) { model.sketch(id) }
    Box(modifier, contentAlignment = Alignment.CenterStart) {
        if (book.lines.isEmpty()) Text(stringResource(R.string.hw_sketch_start), style = MaterialTheme.typography.titleLarge)
        else Canvas(Modifier.fillMaxSize()) { paintSheet(book) }
    }
}

@Composable
internal fun ColumnScope.SketchEditor(model: LauncherModel, id: String) {
    val book = remember(id) { model.sketch(id) }
    val current = remember(id) { Path() }
    var revision by remember(id) { mutableIntStateOf(0) }
    var confirm by remember(id) { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.s)) {
        Key(stringResource(R.string.action_undo), enabled = book.lines.isNotEmpty(), onClick = { book.undo(); confirm = false })
        Key(stringResource(if (confirm) R.string.hw_confirm_clear else R.string.hw_clear), enabled = book.lines.isNotEmpty(), onClick = {
            if (confirm) { book.clear(); confirm = false } else confirm = true
        })
        if (confirm) Key(stringResource(R.string.l_close), onClick = { confirm = false })
    }
    Spacer(Modifier.height(Space.m))
    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.TopCenter) {
        Canvas(Modifier.aspectRatio(1.5f).border(Lines.rim, Ink.Black).pointerInput(id) {
            awaitEachGesture {
                val down = awaitFirstDown()
                val points = mutableListOf<Offset>()
                val scale = minOf(size.width / SketchFormat.WIDTH, size.height / SketchFormat.HEIGHT)
                fun take(pos: Offset) {
                    val point = Offset((pos.x / scale).coerceIn(0f, SketchFormat.WIDTH), (pos.y / scale).coerceIn(0f, SketchFormat.HEIGHT))
                    if (points.isEmpty()) current.moveTo(point.x, point.y)
                    else if ((point - points.last()).getDistanceSquared() < 1f) return
                    current.lineTo(point.x, point.y)
                    points.add(point)
                    revision++
                }
                current.reset()
                down.consume()
                take(down.position)
                confirm = false
                try {
                    while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                        take(change.position)
                        change.consume()
                        if (!change.pressed) break
                    }
                } finally {
                    book.add(points)
                    current.reset()
                    revision++
                }
            }
        }) {
            if (revision >= 0) paintSheet(book, current)
        }
    }
}
