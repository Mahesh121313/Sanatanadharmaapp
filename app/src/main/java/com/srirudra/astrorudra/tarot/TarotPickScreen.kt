package com.srirudra.astrorudra.tarot

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * TarotPickScreen
 *
 * @param navToResult callback for navigation to result screen
 * @param viewModel TarotViewModel instance provided by caller (viewModel())
 */
@Composable
fun TarotPickScreen(navToResult: () -> Unit, viewModel: TarotViewModel) {
    // ensure deck is observed
    val deckState = viewModel.deck.collectAsState()

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Tarot — choose a question, then draw 3 cards", style = MaterialTheme.typography.headlineSmall)

            Button(onClick = { viewModel.shuffleDeck() }) {
                Text("Shuffle")
            }

            // grid of cards (simple visual)
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 140.dp),
                contentPadding = PaddingValues(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = true)
            ) {
                items(deckState.value, key = { it.id }) { card ->
                    Card(
                        modifier = Modifier
                            .padding(8.dp)
                            .height(120.dp)
                            .clickable {
                                // on card tap just pick 3 (or you could allow selecting)
                                viewModel.pickCards(3)
                                navToResult()
                            }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(card.name, style = MaterialTheme.typography.titleMedium)
                            Text(card.description, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
            }

            Button(onClick = {
                viewModel.pickCards(3)
                navToResult()
            }) {
                Text("Draw 3 cards")
            }
        }
    }
}