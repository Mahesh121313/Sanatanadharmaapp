@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    com.google.accompanist.pager.ExperimentalPagerApi::class
)

package com.srirudra.astrorudra.ui

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.NavigateBefore
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.rememberPagerState
import com.srirudra.astrorudra.sanatana.Purana
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * BookModeScreen — improved safe-area-aware bottom controls so buttons never overflow.
 */
@Composable
fun BookModeScreen(
    purana: Purana,
    onClose: () -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    // Build combined text
    val combined = remember(purana) {
        buildString {
            append(purana.title).append("\n\n")
            append(purana.overview).append("\n\n")
            if (!purana.keyStories.isNullOrEmpty()) {
                append("Key Stories\n\n")
                purana.keyStories.forEach { ks ->
                    append(ks.title).append("\n")
                    append(ks.text).append("\n\n")
                }
            }
            if (!purana.themes.isNullOrEmpty()) {
                append("Themes: ").append(purana.themes.joinToString(" • ")).append("\n\n")
            }
            if (!purana.practices.isNullOrEmpty()) {
                append("Practices:\n")
                purana.practices.forEach { p -> append("- ").append(p).append("\n") }
            }
        }
    }

    val pages = remember(combined) { paginateText(combined, charsPerPage = 1200) }

    // resume prefs
    val prefsKey = "book_last_${purana.id}"
    val prefs = ctx.getSharedPreferences("book_prefs", Context.MODE_PRIVATE)
    val savedPage = prefs.getInt(prefsKey, 0).coerceIn(0, (pages.size - 1).coerceAtLeast(0))

    val pagerState = rememberPagerState(initialPage = savedPage)

    // UI state
    var fontSize by remember { mutableStateOf(18f) }
    var isNightMode by remember { mutableStateOf(false) }
    var ttsEnabled by remember { mutableStateOf(false) }
    var ttsSpeaking by remember { mutableStateOf(false) }

    // TTS holder
    val ttsState: MutableState<TextToSpeech?> = remember { mutableStateOf(null) }

    DisposableEffect(ctx) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(ctx) { status: Int ->
            if (status == TextToSpeech.SUCCESS) {
                try {
                    instance?.language = Locale.getDefault()
                    instance?.setSpeechRate(0.95f)
                } catch (_: Throwable) { /* ignore */ }
            }
        }
        ttsState.value = instance
        onDispose {
            try {
                ttsState.value?.stop()
                ttsState.value?.shutdown()
            } catch (_: Throwable) { /* ignore */ }
            ttsState.value = null
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        prefs.edit().putInt(prefsKey, pagerState.currentPage).apply()
        if (ttsEnabled && ttsSpeaking) {
            val text = pages.getOrNull(pagerState.currentPage) ?: ""
            try {
                ttsState.value?.stop()
                ttsState.value?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "pageSpeak")
            } catch (_: Throwable) { /* ignore */ }
        }
    }

    var showCover by remember { mutableStateOf(true) }
    LaunchedEffect(purana.id) {
        delay(280L)
        showCover = false
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = if (isNightMode) MaterialTheme.colorScheme.surface.copy(alpha = 0.03f) else MaterialTheme.colorScheme.background
    ) {
        if (showCover) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Card(modifier = Modifier.padding(28.dp)) {
                    Column(modifier = Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(purana.title, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
                        Text("Opening book...", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
            return@Surface
        }

        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text("${purana.title} — Book mode") },
                navigationIcon = {
                    IconButton(onClick = {
                        try { ttsState.value?.stop() } catch (_: Throwable) {}
                        onClose()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Close")
                    }
                },
                actions = {
                    IconButton(onClick = { fontSize = (fontSize - 2f).coerceAtLeast(12f) }) {
                        Icon(Icons.Default.FormatSize, contentDescription = "Smaller")
                    }
                    IconButton(onClick = { fontSize = (fontSize + 2f).coerceAtMost(34f) }) {
                        Icon(Icons.Default.FormatSize, contentDescription = "Larger")
                    }
                    IconButton(onClick = { isNightMode = !isNightMode }) {
                        Icon(Icons.Default.NightsStay, contentDescription = "Night mode")
                    }
                    IconButton(onClick = {
                        ttsEnabled = !ttsEnabled
                        if (!ttsEnabled) {
                            try { ttsState.value?.stop() } catch (_: Throwable) {}
                            ttsSpeaking = false
                        }
                    }) {
                        Icon(
                            imageVector = if (ttsEnabled) Icons.Default.PlayArrow else Icons.Default.VolumeOff,
                            contentDescription = "TTS"
                        )
                    }
                }
            )

            // Pager area (takes remaining space)
            val pageCount = pages.size
            HorizontalPager(
                count = pageCount,
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page: Int ->
                val pageText = pages.getOrNull(page) ?: ""
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp)
                            .widthIn(max = 920.dp)
                            .align(Alignment.TopCenter)
                    ) {
                        Text(
                            text = pageText,
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = fontSize.sp,
                            color = if (isNightMode) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            // Bottom controls — three flexible zones so buttons don't overflow.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding() // <-- respects system nav bar
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Prev / Next (left-aligned)
                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.Start) {
                    val current = pagerState.currentPage
                    val atStart = current <= 0
                    val atEnd = current >= pages.size - 1

                    Button(
                        onClick = { if (!atStart) scope.launch { pagerState.animateScrollToPage(current - 1) } },
                        enabled = !atStart,
                        modifier = Modifier.widthIn(min = 88.dp)
                    ) {
                        Icon(Icons.Default.NavigateBefore, contentDescription = "Prev")
                        Text("Prev", modifier = Modifier.padding(start = 6.dp))
                    }

                    Button(
                        onClick = { if (!atEnd) scope.launch { pagerState.animateScrollToPage(current + 1) } },
                        enabled = !atEnd,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .widthIn(min = 88.dp)
                    ) {
                        Text("Next", modifier = Modifier.padding(end = 6.dp))
                        Icon(Icons.Default.NavigateNext, contentDescription = "Next")
                    }
                }

                // Center: page indicator
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    val page = pagerState.currentPage
                    Text("${page + 1} / ${pages.size}", style = MaterialTheme.typography.bodyMedium)
                }

                // Right: Listen (TTS) — right aligned
                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.End) {
                    Button(
                        onClick = {
                            if (!ttsEnabled) {
                                ttsEnabled = true
                            }
                            if (!ttsSpeaking) {
                                val toSpeak = pages.getOrNull(pagerState.currentPage) ?: ""
                                try {
                                    ttsState.value?.stop()
                                    ttsState.value?.speak(toSpeak, TextToSpeech.QUEUE_FLUSH, null, "ttsPage")
                                    ttsSpeaking = true
                                } catch (_: Throwable) { /* ignore */ }
                            } else {
                                try { ttsState.value?.stop() } catch (_: Throwable) { /* ignore */ }
                                ttsSpeaking = false
                            }
                        },
                        modifier = Modifier.widthIn(min = 100.dp)
                    ) {
                        Icon(
                            imageVector = if (ttsSpeaking) Icons.Default.VolumeOff else Icons.Default.PlayArrow,
                            contentDescription = "Play/Pause"
                        )
                        Text(if (ttsSpeaking) "Pause" else "Listen", modifier = Modifier.padding(start = 6.dp))
                    }
                }
            }
        }
    }
}

/** Simple text paginator: splits by words into pages with ~charsPerPage characters each. */
fun paginateText(text: String, charsPerPage: Int = 900): List<String> {
    val words = text.split(Regex("\\s+"))
    val pages = mutableListOf<StringBuilder>()
    var current = StringBuilder()

    for (w in words) {
        if (current.length + w.length + 1 > charsPerPage) {
            pages.add(current)
            current = StringBuilder()
        }
        if (current.isNotEmpty()) current.append(' ')
        current.append(w)
    }
    if (current.isNotEmpty()) pages.add(current)
    return pages.map { it.toString().trim() }
}