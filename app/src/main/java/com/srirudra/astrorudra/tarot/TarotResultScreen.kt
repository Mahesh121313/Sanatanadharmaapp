package com.srirudra.astrorudra.tarot

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TarotResultScreen(onClose: () -> Unit, viewModel: TarotViewModel) {
    val picks = viewModel.picked.collectAsState()

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            Text("Tarot Reading", style = MaterialTheme.typography.headlineLarge)

            LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                items(picks.value, key = { it.id }) { card ->
                    Column(modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                    ) {
                        Text(card.name, style = MaterialTheme.typography.titleLarge)
                        Text(card.description, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))

                        // show upright interpretation (or reversed if you want to randomize orientation)
                        Text("Upright: ${card.upright ?: "—"}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
                        Text("Reversed: ${card.reversed ?: "—"}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 2.dp))
                    }
                }
            }

            Button(onClick = {
                viewModel.clearPicked()
                onClose()
            }, modifier = Modifier.padding(top = 8.dp)) {
                Text("Close")
            }
        }
    }
}