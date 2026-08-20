package com.ivinnovations.bmitrack.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ivinnovations.bmitrack.domain.model.BmiCategory
import com.ivinnovations.bmitrack.presentation.theme.NormalColor
import com.ivinnovations.bmitrack.presentation.theme.ObeseColor
import com.ivinnovations.bmitrack.presentation.theme.OverweightColor
import com.ivinnovations.bmitrack.presentation.theme.UnderweightColor

fun categoryColor(category: BmiCategory) = when (category) {
    BmiCategory.UNDERWEIGHT -> UnderweightColor
    BmiCategory.NORMAL -> NormalColor
    BmiCategory.OVERWEIGHT -> OverweightColor
    BmiCategory.OBESE -> ObeseColor
}

@Composable
fun BmiScoreCard(bmi: Double, category: BmiCategory, modifier: Modifier = Modifier) {
    val color = categoryColor(category)
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Your BMI", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = if (bmi > 0) String.format("%.1f", bmi) else "--",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(8.dp))
            Surface(color = color.copy(alpha = 0.15f), shape = RoundedCornerShape(50)) {
                Text(
                    text = category.label,
                    color = color,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            BmiCategoryBar(bmi = bmi)
            Spacer(Modifier.height(10.dp))
            Text(
                "This is a general indicator, not a medical diagnosis.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * A simple 4-segment BMI range bar (Underweight | Normal | Overweight | Obese)
 * with a marker positioned at the user's current BMI value.
 */
@Composable
fun BmiCategoryBar(bmi: Double, modifier: Modifier = Modifier) {
    // Visual range clamps at 40 for marker positioning purposes.
    val clamped = bmi.coerceIn(10.0, 40.0)
    val fraction = ((clamped - 10.0) / (40.0 - 10.0)).toFloat()

    Column(modifier = modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth().height(10.dp)) {
            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceBetween) {
                Box(Modifier.weight(1f).fillMaxHeight().background(UnderweightColor, RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp)))
                Box(Modifier.weight(1.5f).fillMaxHeight().background(NormalColor))
                Box(Modifier.weight(1.5f).fillMaxHeight().background(OverweightColor))
                Box(Modifier.weight(1f).fillMaxHeight().background(ObeseColor, RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp)))
            }
            if (bmi > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceIn(0f, 1f))
                        .fillMaxHeight()
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(16.dp)
                            .background(MaterialTheme.colorScheme.onBackground, androidx.compose.foundation.shape.CircleShape)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Underweight", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Obese", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
