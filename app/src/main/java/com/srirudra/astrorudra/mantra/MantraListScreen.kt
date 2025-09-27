package com.srirudra.astrorudra.mantra

import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallTopAppBar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MantraListScreen(nav: NavController, vm: MantraViewModel = viewModel()) {
    val state by vm.ui.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var selectedTag by remember { mutableStateOf("All") }
    val availableTags = remember(state.mantras) {
        val tags = state.mantras.flatMap { it.tags ?: emptyList() }.toSet().toMutableList()
        tags.sort()
        listOf("All") + tags
    }

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = { Text("Mantras") },
                actions = {
                    TextButton(onClick = { scope.launch { snackbarHostState.showSnackbar("Favorites under development") } }) {
                        Text("Favorites")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(12.dp)
        ) {

            OutlinedTextField(
                value = state.query,
                onValueChange = { vm.setQuery(it) },
                placeholder = { Text("Search mantras...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            // Tag chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableTags.forEach { tag ->
                    FilterChip(
                        selected = selectedTag == tag,
                        onClick = { selectedTag = tag },
                        label = { Text(tag) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            val filtered = remember(state.mantras, state.query, selectedTag) {
                state.mantras.filter { m ->
                    val matchesQuery = state.query.isBlank() ||
                            (m.title?.contains(state.query, true) == true) ||
                            (m.text?.contains(state.query, true) == true) ||
                            (m.meaning?.contains(state.query, true) == true)
                    val matchesTag = selectedTag == "All" || (m.tags?.contains(selectedTag) == true)
                    matchesQuery && matchesTag
                }
            }

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(filtered) { m ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    // always encode id for safe navigation
                                    val safeId = Uri.encode(m.id ?: "")
                                    nav.navigate("mantra_detail/$safeId")
                                }
                                .padding(12.dp)
                                .animateContentSize()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.title ?: "(untitled)", style = MaterialTheme.typography.titleMedium, fontSize = 18.sp)
                                    if (!m.source.isNullOrBlank()) Text(m.source!!, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                }

                                IconButton(onClick = {
                                    // local play via ViewModel
                                    if (state.currentPlayingId == m.id && state.isPlaying) vm.pause()
                                    else vm.play(m)
                                }) {
                                    if (state.currentPlayingId == m.id && state.isPlaying) Icon(Icons.Default.Pause, contentDescription = "Pause")
                                    else Icon(Icons.Default.PlayArrow, contentDescription = "Play")
                                }

                                IconButton(onClick = {
                                    scope.launch { snackbarHostState.showSnackbar("Share not implemented") }
                                }) {
                                    Icon(Icons.Default.Share, contentDescription = "Share")
                                }
                            }

                            Spacer(Modifier.height(6.dp))

                            // small description / first line (safe handling nulls)
                            val preview = (m.text ?: m.transliteration ?: "").let { t ->
                                if (t.length <= 120) t else t.take(120) + "..."
                            }
                            Text(preview, style = MaterialTheme.typography.bodySmall)

                            Spacer(Modifier.height(8.dp))

                            // tags row
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                (m.tags ?: emptyList()).forEach { tag ->
                                    Surface(shape = MaterialTheme.shapes.small, tonalElevation = 1.dp) {
                                        Text(tag, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}