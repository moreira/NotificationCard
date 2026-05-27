package com.flashcard.notification.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.flashcard.notification.domain.model.Word
import com.flashcard.notification.ui.theme.WeightHigh
import com.flashcard.notification.ui.theme.WeightLow
import com.flashcard.notification.ui.theme.WeightMedium

@Composable
fun WeightBadge(
    weight: Int,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when {
        weight <= 33 -> WeightLow
        weight <= 66 -> WeightMedium
        else -> WeightHigh
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(backgroundColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = "⚖ $weight",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White
        )
    }
}