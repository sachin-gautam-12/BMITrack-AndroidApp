package com.ivinnovations.bmitrack.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivinnovations.bmitrack.domain.model.WeightRecord
import com.ivinnovations.bmitrack.presentation.theme.Primary
import com.ivinnovations.bmitrack.utils.DateFormatter

/**
 * Custom-drawn line chart (no external chart dependency needed) for the
 * 7-day weight history. Handles 0, 1, or many points gracefully and never
 * fabricates data — it only plots what's passed in.
 */
@Composable
fun WeightHistoryChart(
    records: List<WeightRecord>,
    unitLabel: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Weight Progress", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                "Last 7 days",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))

            if (records.isEmpty()) {
                EmptyState(
                    title = "No weight history yet",
                    message = "Update your weight to start tracking your progress.",
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                val sorted = records.sortedBy { it.recordedAt }
                ChartCanvas(sorted, unitLabel)
            }
        }
    }
}

@Composable
private fun ChartCanvas(points: List<WeightRecord>, unitLabel: String) {
    val lineColor = Primary
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant

    val minWeight = (points.minOf { it.displayWeight } - 1.0)
    val maxWeight = (points.maxOf { it.displayWeight } + 1.0)
    val range = (maxWeight - minWeight).takeIf { it > 0 } ?: 1.0

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(top = 8.dp, bottom = 4.dp)
        ) {
            val widthStep = if (points.size > 1) size.width / (points.size - 1) else 0f
            val coords = points.mapIndexed { index, record ->
                val x = if (points.size == 1) size.width / 2f else index * widthStep
                val normalized = ((record.displayWeight - minWeight) / range).toFloat()
                val y = size.height - (normalized * size.height)
                Offset(x, y)
            }

            // Connect points with a line.
            for (i in 0 until coords.size - 1) {
                drawLine(
                    color = lineColor,
                    start = coords[i],
                    end = coords[i + 1],
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
            }
            // Draw markers for each data point.
            coords.forEach { point ->
                drawCircle(color = lineColor, radius = 9f, center = point)
                drawCircle(color = Color.White, radius = 4f, center = point)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            points.forEach { record ->
                Text(
                    text = DateFormatter.shortDate(record.recordedAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor,
                    fontSize = 10.sp
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "Latest: ${String.format("%.1f", points.last().displayWeight)} $unitLabel",
            style = MaterialTheme.typography.bodySmall,
            color = textColor
        )
    }
}
