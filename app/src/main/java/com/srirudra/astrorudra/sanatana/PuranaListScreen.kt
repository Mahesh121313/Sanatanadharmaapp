package com.srirudra.astrorudra.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.srirudra.astrorudra.sanatana.Purana

/**
 * Purana list with search + "Read in book mode" button per item.
 *
 * onOpenPurana -> opens the detail page
 * onOpenBook -> opens the immersive Book Mode for this purana
 */
@Composable
fun PuranaListScreen(
    puranas: List<Purana>,
    onOpenPurana: (String) -> Unit,
    onOpenBook: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(puranas, query) {
        if (query.isBlank()) puranas
        else puranas.filter {
            it.title.contains(query, ignoreCase = true)
                    || it.short.contains(query, ignoreCase = true)
                    || it.overview.contains(query, ignoreCase = true)
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Puranas", style = MaterialTheme.typography.headlineLarge)

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                placeholder = { Text("Search puranas, topics or themes") },
                modifier = Modifier.fillMaxWidth()
            )

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                items(filtered) { p ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenPurana(p.id) }
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = p.title,
                                modifier = Modifier.width(36.dp)
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.title, style = MaterialTheme.typography.titleMedium)
                                Text(p.short, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
                            }

                            // Book-mode icon button (taps only the book)
                            IconButton(onClick = { onOpenBook(p.id) }) {
                                Icon(Icons.Default.Book, contentDescription = "Read in book mode")
                            }
                        }
                    }
                }
            }
        }
    }
}