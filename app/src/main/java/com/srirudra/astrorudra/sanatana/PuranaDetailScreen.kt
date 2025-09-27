package com.srirudra.astrorudra.ui

import android.content.Context
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.srirudra.astrorudra.sanatana.Purana

/**
 * Polished Purana detail that:
 * - shows header
 * - Overview
 * - Key stories (expandable long text)
 * - Themes
 * - Practices
 *
 * Accepts optional context param so NavHost calls with or without context will compile.
 */
@Composable
fun PuranaDetailScreen(purana: Purana, context: Context? = null) {
    val ctx = context ?: LocalContext.current

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Title
            Text(purana.title, style = MaterialTheme.typography.headlineLarge)

            // Overview card
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Text("Overview", style = MaterialTheme.typography.titleMedium)
                    Text(
                        purana.overview,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            // Key stories (expandable)
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Key stories", style = MaterialTheme.typography.titleMedium)
                    purana.keyStories.forEach { s ->
                        ExpandableStory(title = s.title, body = s.text)
                    }
                }
            }

            // Themes
            if (!purana.themes.isNullOrEmpty()) {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Text("Themes", style = MaterialTheme.typography.titleMedium)
                        Text(
                            purana.themes.joinToString(" • "),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }

            // Practices & actions
            if (!purana.practices.isNullOrEmpty()) {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Text("Practices", style = MaterialTheme.typography.titleMedium)
                        purana.practices.forEach {
                            Text("- $it", style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(modifier = Modifier.padding(top = 8.dp))
                        // quick action placeholders: play audio / share
                        RowActionButtons()
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandableStory(title: String, body: String) {
    var expanded by remember { mutableStateOf(false) }
    ElevatedCard(modifier = Modifier
        .fillMaxWidth()
        .animateContentSize()
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                if (expanded) body else body.take(240).trimEnd() + if (body.length > 240) "…" else "",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            Button(onClick = { expanded = !expanded }, modifier = Modifier.padding(top = 8.dp)) {
                Text(if (expanded) "Show less" else "Read full story")
            }
        }
    }
}

@Composable
private fun RowActionButtons() {
    // Hook up real TTS / share logic here
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Button(onClick = { /* TODO: play audio / TTS */ }) {
            Icon(Icons.Default.PlayArrow, contentDescription = "Play")
            Spacer(modifier = Modifier.padding(horizontal = 6.dp))
            Text("Listen")
        }
        Button(onClick = { /* TODO: share story text */ }) {
            Icon(Icons.Default.Share, contentDescription = "Share")
            Spacer(modifier = Modifier.padding(horizontal = 6.dp))
            Text("Share")
        }
    }
}