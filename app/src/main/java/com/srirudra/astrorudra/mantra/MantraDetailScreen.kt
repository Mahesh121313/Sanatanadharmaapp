package com.srirudra.astrorudra.mantra

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import java.io.OutputStream

/**
 * Robust Mantra detail screen — compatible with your existing MantraViewModel.
 * - Shows full selectable mantra text
 * - Keeps playback controls intact (play/pause/loop/seek)
 * - Download button creates a single-page PDF in Downloads (API 29+)
 */
@Composable
fun MantraDetailScreen(mantraId: String, vm: MantraViewModel = viewModel()) {
    val state by vm.ui.collectAsState()
    val ctx = LocalContext.current
    val snackHost = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // find the mantra
    val m = state.mantras.firstOrNull { it.id == mantraId }

    // still loading?
    if (state.mantras.isEmpty()) {
        Scaffold(snackbarHost = { SnackbarHost(hostState = snackHost) }) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                Text("Loading mantra...", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(12.dp))
                Text("If this takes too long, please reopen Mantras or restart the app.", style = MaterialTheme.typography.bodySmall)
            }
        }
        return
    }

    if (m == null) {
        Scaffold(snackbarHost = { SnackbarHost(hostState = snackHost) }) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                Text("Mantra not found", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Text("The requested mantra id is not available. Please return to the list and pick another mantra.", style = MaterialTheme.typography.bodySmall)
            }
        }
        return
    }

    var showTransliteration by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableStateOf(1.0f) }
    var showDebug by remember { mutableStateOf(false) }

    val displayText = when {
        !m.text.isNullOrBlank() -> m.text
        !m.transliteration.isNullOrBlank() -> m.transliteration
        else -> "No mantra text available."
    } ?: "No mantra text available."

    val textScroll = rememberScrollState()

    LaunchedEffect(mantraId) {
        // debug if needed
    }

    Scaffold(snackbarHost = { SnackbarHost(snackHost) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(14.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(m.title, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(6.dp))
                    Surface(tonalElevation = 2.dp, shape = MaterialTheme.shapes.small) {
                        Text(
                            text = "Under development",
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 12.sp
                        )
                    }
                }

                Row {
                    IconButton(onClick = { scope.launch { snackHost.showSnackbar("Share not implemented") } }) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }
                    IconButton(onClick = { scope.launch { snackHost.showSnackbar("Favorites under development") } }) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Favorites (disabled)")
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text("Source: ${m.source ?: "-"}", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(12.dp))

            // Full mantra area (selectable & scrollable)
            Card(modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
            ) {
                SelectionContainer {
                    Column(modifier = Modifier
                        .verticalScroll(textScroll)
                        .padding(18.dp)
                    ) {
                        Text(
                            text = if (showTransliteration && !m.transliteration.isNullOrBlank()) m.transliteration!! else displayText,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 22.sp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Controls row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = {
                    if (state.currentPlayingId == m.id && state.isPlaying) vm.pause()
                    else vm.play(m)
                }) {
                    if (state.currentPlayingId == m.id && state.isPlaying) {
                        Icon(Icons.Default.Pause, contentDescription = "Pause")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pause")
                    } else {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Play")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Play")
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedButton(onClick = {
                    val next = (state.loopCount % 10) + 1
                    vm.setLoopCount(next)
                }) {
                    Text("Loop: ${state.loopCount}x")
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Download -> now creates a PDF in Downloads (or app external files for older Android)
                OutlinedButton(onClick = {
                    scope.launch {
                        val fileName = "${m.id}.pdf"
                        val ok = createPdfToDownloads(ctx, fileName, m.title, displayText, m.meaning ?: "", m.source ?: "")
                        if (ok) Toast.makeText(ctx, "Saved PDF: $fileName", Toast.LENGTH_SHORT).show()
                        else Toast.makeText(ctx, "PDF save failed", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Icon(Icons.Default.Download, contentDescription = "Download")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Download")
                }

                Spacer(modifier = Modifier.weight(1f))

                OutlinedButton(onClick = { showTransliteration = !showTransliteration }) {
                    Text(if (showTransliteration) "Show Telugu" else "Show Transliteration")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Position / Duration + slider
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("${(state.positionMs / 1000)}s / ${(state.durationMs / 1000)}s")
                Spacer(modifier = Modifier.weight(1f))
                Text("Speed: ${"%.1fx".format(playbackSpeed)}")
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (state.durationMs > 0) {
                Slider(
                    value = if (state.durationMs > 0) state.positionMs.toFloat() / state.durationMs.toFloat() else 0f,
                    onValueChange = { frac ->
                        val ms = (frac.coerceIn(0f, 1f) * state.durationMs).toInt()
                        vm.seekTo(ms)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // speed slider
            Column {
                Text("Playback speed: ${"%.1f".format(playbackSpeed)}x")
                Slider(
                    value = playbackSpeed,
                    onValueChange = { playbackSpeed = it },
                    valueRange = 0.5f..2.0f,
                    steps = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Meaning block
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Meaning (English)", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(m.meaning ?: "-", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Copy / Share / Debug
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = {
                    val clipboard = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newPlainText("mantra", displayText)
                    clipboard.setPrimaryClip(clip)
                    Toast.makeText(ctx, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                }) {
                    Icon(Icons.Default.Share, contentDescription = "Copy")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy")
                }

                TextButton(onClick = { scope.launch { snackHost.showSnackbar("Share under development") } }) {
                    Icon(Icons.Default.Share, contentDescription = "Share")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share")
                }

                Spacer(modifier = Modifier.weight(1f))
                TextButton(onClick = { showDebug = !showDebug }) {
                    Text(if (showDebug) "Hide raw" else "Show raw")
                }
            }

            if (showDebug) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Raw fields (debug)", style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("title: ${m.title}")
                        Text("text length: ${m.text?.length ?: 0}")
                        Text("transliteration length: ${m.transliteration?.length ?: 0}")
                        Text("meaning length: ${m.meaning?.length ?: 0}")
                        Text("source: ${m.source ?: "-"}")
                    }
                }
            }
        }
    }
}

/**
 * Create a single-page PDF and save it in Downloads (API 29+) or app external files for older devices.
 * Returns true on success.
 */
fun createPdfToDownloads(context: Context, fileName: String, title: String, fullText: String, meaning: String, source: String): Boolean {
    return try {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4-ish points
        val page = pdf.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paintTitle = Paint().apply {
            textSize = 18f * context.resources.displayMetrics.scaledDensity
            isFakeBoldText = true
        }
        val paintText = Paint().apply {
            textSize = 14f * context.resources.displayMetrics.scaledDensity
        }

        var y = 40f
        canvas.drawText(title, 40f, y, paintTitle)
        y += 28f
        canvas.drawText("Source: $source", 40f, y, paintText)
        y += 22f
        y += 12f

        val maxWidth = pageInfo.pageWidth - 80
        val lines = wrapTextLines(fullText, paintText, maxWidth.toFloat())
        for (line in lines) {
            y += paintText.textSize + 6f
            canvas.drawText(line, 40f, y, paintText)
            if (y > pageInfo.pageHeight - 120) break
        }

        y += 24f
        canvas.drawText("Meaning:", 40f, y, paintTitle)
        val meaningLines = wrapTextLines(meaning, paintText, maxWidth.toFloat())
        for (line in meaningLines) {
            y += paintText.textSize + 6f
            canvas.drawText(line, 40f, y, paintText)
            if (y > pageInfo.pageHeight - 60) break
        }

        pdf.finishPage(page)

        val output: OutputStream? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            val resolver = context.contentResolver
            val uri = resolver.insert(collection, values)
            uri?.let { resolver.openOutputStream(it) }
        } else {
            // fallback: save to app external files dir
            context.getExternalFilesDir(null)?.resolve(fileName)?.outputStream()
        }

        if (output != null) {
            pdf.writeTo(output)
            output.flush()
            output.close()
        } else {
            pdf.close()
            return false
        }
        pdf.close()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Best-effort: clear pending. (Uri lookup requires search; keeping simple)
            val values = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
            val resolver = context.contentResolver
            val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            resolver.update(collection, values, "${MediaStore.Downloads.DISPLAY_NAME}=?", arrayOf(fileName))
        }

        true
    } catch (t: Throwable) {
        t.printStackTrace()
        false
    }
}

/** Wrap long text into lines that fit maxWidth (measured by paint). */
fun wrapTextLines(text: String, paint: Paint, maxWidth: Float): List<String> {
    val words = text.replace("\r\n", "\n").split(Regex("\\s+"))
    val lines = mutableListOf<String>()
    var current = StringBuilder()
    for (w in words) {
        val candidate = if (current.isEmpty()) w else "${current} $w"
        val width = paint.measureText(candidate)
        if (width <= maxWidth) {
            if (current.isNotEmpty()) current.append(" ")
            current.append(w)
        } else {
            if (current.isNotEmpty()) {
                lines.add(current.toString())
                current = StringBuilder(w)
            } else {
                // single long word — add as-is
                lines.add(w)
                current = StringBuilder()
            }
        }
    }
    if (current.isNotEmpty()) lines.add(current.toString())
    return lines
}