// app/src/main/java/com/srirudra/astrorudra/ui/SplashScreen.kt
package com.srirudra.astrorudra.ui

import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay

/**
 * Animated splash screen — typewriter effect writing "AstroRudra".
 *
 * Usage: composable("splash") { SplashScreen(nav) }
 * Make sure your NavHost's startDestination is "splash".
 */
@Composable
fun SplashScreen(
    nav: NavController,
    appName: String = "AstroRudra",
    perCharDelayMs: Long = 80L,
    afterHoldMs: Long = 700L,
    navigateTo: String = "login"
) {
    // how many characters are currently revealed
    var revealedChars by remember { mutableIntStateOf(0) }
    // whether the small caption has faded in
    var captionVisible by remember { mutableStateOf(false) }

    // blinking cursor alpha (infinite transition)
    val infiniteTransition: InfiniteTransition = rememberInfiniteTransition()
    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.05f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 800
                1f at 0
                0.05f at 400
            }
        )
    )

    // Kick off the typewriter animation & navigation
    LaunchedEffect(key1 = appName) {
        // progressively reveal characters
        for (i in 1..appName.length) {
            revealedChars = i
            delay(perCharDelayMs)
        }
        // small pause with full name shown
        delay(afterHoldMs)
        // fade in caption
        captionVisible = true
        // keep splash a moment so caption is visible
        delay(600)
        // navigate to login and remove splash from backstack
        nav.navigate(navigateTo) {
            popUpTo(navigateTo) { inclusive = true } // ensure stack clean (navigates to login only)
        }
    }

    // UI layout
    val gradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF0D1B2A), Color(0xFF1B263B))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // circular accent above the text (subtle)
            Surface(
                modifier = Modifier.size(64.dp).clip(CircleShape),
                color = Color(0xFF3F51B5)
            ) {}

            // spacing
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(18.dp))

            // Typewriter Title row (text + blinking cursor)
            val displayed = remember(revealedChars, appName) {
                if (revealedChars <= 0) "" else appName.substring(0, revealedChars)
            }

            // Title text + cursor
            Box(modifier = Modifier) {
                Text(
                    text = displayed,
                    color = Color.White,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineLarge
                )

                // cursor placed right after the text:
                // simple approach: show a vertical bar with alpha blink
                // note: with variable-width fonts the cursor may not align pixel-perfectly for every device,
                // but it creates a pleasant typewriter impression.
                val density = LocalDensity.current
                val cursorOffsetDp = with(density) { (displayed.length * 14).dp } // approximate x offset
                Text(
                    text = "|",
                    color = Color.White,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(start = 8.dp) // put some padding so bar isn't on top of first char
                        .alpha(cursorAlpha)
                )
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(18.dp))

            // Caption (powered by) — fade via alpha change
            val captionAlpha = if (captionVisible) 1f else 0f
            Text(
                text = "Powered by Sri Rudra IT Solutions",
                color = Color(0xFFB0BEC5),
                fontSize = 12.sp,
                modifier = Modifier.alpha(captionAlpha),
                textAlign = TextAlign.Center
            )
        }
    }
}