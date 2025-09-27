package com.srirudra.astrorudra.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * A simple Material3 card with a vertical gradient background.
 *
 * @param startColor The top color of the gradient.
 * @param endColor The bottom color of the gradient.
 * @param content Composable content to display inside the card.
 */
@Composable
fun SimpleGradientCard(
    modifier: Modifier = Modifier,
    startColor: Color,
    endColor: Color,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(startColor, endColor)
                    )
                )
                .padding(16.dp)
        ) {
            content()
        }
    }
}