package com.nuvio.app.core.ui.kino

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.nuvio

private val TwoColumnWidth = 1200.dp
private val ColumnWidth = 480.dp
private val LabelWidth = 160.dp

@Composable
fun KinoFactList(facts: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        if (maxWidth >= TwoColumnWidth && facts.size >= 5) {
            Row(horizontalArrangement = Arrangement.spacedBy(48.dp)) {
                facts.chunked((facts.size + 1) / 2).forEach { column ->
                    FactColumn(column, Modifier.width(ColumnWidth))
                }
            }
        } else {
            FactColumn(facts, Modifier.widthIn(max = KinoMeasure.facts).fillMaxWidth())
        }
    }
}

@Composable
private fun FactColumn(facts: List<Pair<String, String>>, modifier: Modifier) {
    val colors = MaterialTheme.nuvio.colors
    Column(modifier = modifier) {
        facts.forEach { (label, value) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {}
                    .padding(vertical = 6.dp),
            ) {
                Text(
                    text = label,
                    modifier = Modifier.width(LabelWidth).padding(end = 12.dp).alignByBaseline(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                )
                Text(
                    text = value,
                    modifier = Modifier.weight(1f).alignByBaseline(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
