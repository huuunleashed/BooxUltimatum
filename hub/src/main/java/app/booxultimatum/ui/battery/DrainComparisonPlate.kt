package app.booxultimatum.ui.battery

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import app.booxultimatum.R
import app.booxultimatum.core.battery.DrainComparison
import app.booxultimatum.core.battery.DrainSample
import app.booxultimatum.kit.ui.Key
import app.booxultimatum.kit.ui.Paragraph
import app.booxultimatum.kit.ui.Plate
import app.booxultimatum.kit.ui.theme.Ink
import app.booxultimatum.kit.ui.theme.Lines
import app.booxultimatum.kit.ui.theme.Space

/** Only the figures shown here go on the clipboard. No dates, marks, apps or tablet identifiers. */
@Composable
fun DrainComparisonPlate(comparison: DrainComparison, window: String, capacityMah: Double) {
    val context = LocalContext.current
    val title = stringResource(R.string.bhi_compare)
    val note = stringResource(R.string.bhi_compare_note)
    val headings = listOf(stringResource(R.string.bhi_previous, window), stringResource(R.string.bhi_recent, window))
    val rows = listOf(
        stringResource(R.string.bt_kind_in_use) to listOf(comparison.previous.inUse, comparison.recent.inUse),
        stringResource(R.string.bt_kind_asleep) to listOf(comparison.previous.asleep, comparison.recent.asleep),
    )
    fun rate(s: DrainSample) = s.averageMa?.let { BatteryText.pctPerHour(context, it, capacityMah) } ?: "—"
    fun time(s: DrainSample) = if (s.durationMs == 0L) context.getString(R.string.bhi_none) else BatteryText.duration(context, s.durationMs)
    var copied by remember(comparison, window) { mutableStateOf(false) }
    Plate(title, action = {
        Key(stringResource(if (copied) R.string.bhi_copied else R.string.bhi_copy), onClick = {
            val text = buildString {
                appendLine(title)
                for ((label, samples) in rows) {
                    appendLine(label)
                    samples.forEachIndexed { i, s -> appendLine("${headings[i]} · ${rate(s)} · ${time(s)}") }
                }
                append(note)
            }
            context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText(title, text))
            copied = true
        }, enabled = rows.any { (_, samples) -> samples.any { it.averageMa != null } })
    }) {
        Row(Modifier.fillMaxWidth().padding(vertical = Space.s)) {
            androidx.compose.foundation.layout.Spacer(Modifier.weight(0.8f))
            headings.forEach { Text(it, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge) }
        }
        for ((label, samples) in rows) {
            HorizontalDivider(thickness = Lines.hairline, color = Ink.Rule)
            Row(Modifier.fillMaxWidth().padding(vertical = Space.m)) {
                Text(label, Modifier.weight(0.8f), style = MaterialTheme.typography.bodyMedium)
                samples.forEach { s ->
                    Column(Modifier.weight(1f)) {
                        Text(rate(s), style = MaterialTheme.typography.titleLarge)
                        Text(time(s), style = MaterialTheme.typography.bodySmall, color = Ink.Legend)
                    }
                }
            }
        }
        Paragraph(note, color = Ink.Legend, modifier = Modifier.padding(vertical = Space.s))
    }
}
