package com.srirudra.astrorudra.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Centered magical home screen (non-breaking).
 *
 * Original API preserved:
 *   HomeScreen(onAstrologyClick, onMantrasClick, onReadingsClick, onLogout)
 *
 * Extended with optional params:
 *   onTemplesClick, onTarotClick (default no-ops so old callers don't break).
 */
@Composable
fun HomeScreen(
    onAstrologyClick: () -> Unit,
    onMantrasClick: () -> Unit,
    onReadingsClick: () -> Unit,
    onLogout: () -> Unit,
    onTemplesClick: () -> Unit = {},   // optional, default no-op
    onTarotClick: () -> Unit = {}      // optional, default no-op
) {
    val background = Brush.verticalGradient(
        colors = listOf(Color(0xFF07021A), Color(0xFF2A1250), Color(0xFF003B4C))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
    ) {
        FloatingMagicLayer(modifier = Modifier.fillMaxSize())

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .padding(8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "AstroRudra",
                        color = Color(0xFFF8F7FF),
                        fontSize = 30.sp,
                        style = MaterialTheme.typography.headlineMedium
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // original 3 + Tarot + Temples (non-breaking)
                val cards = listOf(
                    Quad("Astrology", "Kundali", onAstrologyClick),
                    Quad("Mantras", "Sanatan", onMantrasClick),
                    Quad("Sanatana Dharma", "Explore Puranas & teachings", onReadingsClick),
                    Quad("Tarot Reading", "Ask a question & draw cards", onTarotClick),
                    Quad("Temples", "Pilgrimage & directions", onTemplesClick)
                )

                val visibleStates = remember { mutableStateListOf<Boolean>().apply { repeat(cards.size) { add(false) } } }
                val scope = rememberCoroutineScope()

                LaunchedEffect(Unit) {
                    scope.launch {
                        for (i in cards.indices) {
                            delay(120L * i)
                            visibleStates[i] = true
                        }
                    }
                }

                for ((index, item) in cards.withIndex()) {
                    val (title, subtitle, action) = item
                    AnimatedVisibility(
                        visible = visibleStates[index],
                        enter = fadeIn(animationSpec = tween(420, easing = FastOutSlowInEasing)) +
                                slideInVertically(animationSpec = tween(420, easing = FastOutSlowInEasing), initialOffsetY = { it / 6 })
                    ) {
                        SimpleGradientCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp),
                            startColor = when (index) {
                                0 -> Color(0xFF6E35FF)
                                1 -> Color(0xFF4B1D9C)
                                2 -> Color(0xFF2A1250)
                                3 -> Color(0xFF8B2ACB)
                                else -> Color(0xFF7A4B1E)
                            },
                            endColor = when (index) {
                                0 -> Color(0xFF37E6F6)
                                1 -> Color(0xFF55C6FF)
                                2 -> Color(0xFF2FB6A1)
                                3 -> Color(0xFFFF7DD1)
                                else -> Color(0xFFFFB86B)
                            },
                            onClick = action
                        ) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                androidx.compose.foundation.layout.Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .background(Color.White.copy(alpha = 0.09f), RoundedCornerShape(18.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = title,
                                        tint = Color(0xFFFFFFFF),
                                        modifier = Modifier.size(36.dp)
                                    )
                                }

                                androidx.compose.foundation.layout.Column(
                                    Modifier
                                        .weight(1f)
                                        .padding(start = 16.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = title,
                                        fontSize = 20.sp,
                                        color = Color(0xFFF8FBFF),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = subtitle,
                                        fontSize = 13.sp,
                                        color = Color(0xFFBAC8FF)
                                    )
                                }

                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                    }
                }
            }
        }

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopEnd) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Logout",
                tint = Color(0xFFFFE09A),
                modifier = Modifier
                    .padding(14.dp)
                    .size(30.dp)
                    .clickable { onLogout() }
            )
        }
    }
}

/** Decorative orbs and sparkles — unchanged visual helper */
@Composable
private fun FloatingMagicLayer(modifier: Modifier = Modifier) {
    val stars = remember { listOf(Offset(40f, 80f), Offset(320f, 160f), Offset(120f, 420f), Offset(300f, 520f)) }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawCircle(
            color = Color(0xFF6E35FF).copy(alpha = 0.06f),
            radius = w * 0.5f,
            center = Offset(w * 0.12f, h * 0.08f)
        )
        drawCircle(
            color = Color(0xFF37E6F6).copy(alpha = 0.05f),
            radius = w * 0.45f,
            center = Offset(w * 0.86f, h * 0.22f)
        )

        val glowWidth = w * 0.9f
        val glowHeight = h * 0.4f
        drawRoundRect(
            color = Color(0x10FFFFFF),
            topLeft = Offset(w * 0.06f, h * 0.28f),
            size = Size(glowWidth, glowHeight),
            cornerRadius = CornerRadius(40f, 40f)
        )

        for ((i, pos) in stars.withIndex()) {
            val cx = (pos.x / 400f) * w
            val cy = (pos.y / 800f) * h
            drawCircle(color = Color.White.copy(alpha = 0.9f - i * 0.12f), radius = 3f, center = Offset(cx, cy))
        }
    }
}

/** Simple gradient card (drop-in) */
@Composable
fun SimpleGradientCard(
    modifier: Modifier = Modifier,
    startColor: Color,
    endColor: Color,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    Card(modifier = modifier, shape = RoundedCornerShape(12.dp)) {
        Box(
            modifier = Modifier
                .background(Brush.horizontalGradient(listOf(startColor, endColor)))
                .clickable { onClick() }
                .fillMaxHeight()
                .padding(8.dp)
        ) {
            content()
        }
    }
}

private data class Quad(val title: String, val subtitle: String, val action: () -> Unit)