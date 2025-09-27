@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.srirudra.astrorudra.ui
import com.srirudra.astrorudra.ui.screens.KundaliDetailScreen

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.srirudra.astrorudra.mantra.MantraDetailScreen
import com.srirudra.astrorudra.mantra.MantraListScreen
import com.srirudra.astrorudra.sanatana.Purana
import com.srirudra.astrorudra.sanatana.PuranaViewModel
import com.srirudra.astrorudra.tarot.TarotPickScreen
import com.srirudra.astrorudra.tarot.TarotResultScreen
import com.srirudra.astrorudra.tarot.TarotViewModel
import com.srirudra.astrorudra.temple.Temple
import com.srirudra.astrorudra.temple.TempleDetailScreen
import com.srirudra.astrorudra.temple.TempleViewModel
import com.srirudra.astrorudra.temple.TemplesListScreen
import com.srirudra.astrorudra.viewmodel.KundaliViewModel

/**
 * Main app navigation host.
 *
 * Keeps previous behavior unchanged. Adds conservative, non-breaking wiring
 * for Tarot and Temples flows.
 */
@Composable
fun AstroRudraApp() {
    val vm: KundaliViewModel = viewModel()
    val nav = rememberNavController()
    val ctx = LocalContext.current

    MaterialTheme {
        NavHost(navController = nav, startDestination = "splash") {
            // Splash
            composable("splash") { SplashScreen(nav = nav) }

            // Login
            composable("login") { LoginScreen(onLogin = { nav.navigate("home") }) }

            // Home
            composable("home") {
                HomeScreen(
                    onAstrologyClick = { nav.navigate("kundali_input") },
                    onMantrasClick = { nav.navigate("mantras") },
                    onReadingsClick = { nav.navigate("readings") },
                    onTemplesClick = { nav.navigate("temples") }, // temples added (non-breaking)
                    onTarotClick = { nav.navigate("tarot") },     // tarot added (non-breaking)
                    onLogout = {
                        nav.navigate("login") { popUpTo("login") { inclusive = true } }
                    }
                )
            }

            // Kundali flow — call site lambda param explicitly typed with fully-qualified DTO
            composable("kundali_input") {
                KundaliInputScreen { req: com.srirudra.astrorudra.network.KundaliRequest ->
                    vm.fetchKundali(req)
                    // <- FIX: navigate directly to the detailed view (so the constrained left/right layout appears)
                    nav.navigate("kundali_detail")
                }
            }

            // keep any existing result screen route if you still use it elsewhere;
            // but our Generate now takes you to the detailed screen that contains both the wheel and details.
            composable("kundali_result") { KundaliResultScreen(viewModel = vm) }
            composable("kundali_detail") { KundaliDetailScreen(viewModel = vm) }

            // Mantras
            composable("mantras") { MantraListScreen(nav = nav) }
            composable("mantra_detail/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                MantraDetailScreen(mantraId = id)
            }

            // Readings -> Puranas
            composable("readings") {
                val puranaVm: PuranaViewModel = viewModel()
                val state by puranaVm.ui.collectAsState()
                PuranaListScreen(
                    puranas = state.puranas,
                    onOpenPurana = { id -> nav.navigate("sanatana/purana/$id") },
                    onOpenBook = { id -> nav.navigate("sanatana/purana/$id/book") }
                )
            }

            // Purana detail + book mode
            composable("sanatana/purana/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                val puranaVm: PuranaViewModel = viewModel()
                val purana: Purana? = puranaVm.findById(id)
                val ctxLocal = androidx.compose.ui.platform.LocalContext.current
                if (purana != null) PuranaDetailScreen(purana = purana, context = ctxLocal)
                else androidx.compose.material3.Text("Loading or Purana not found")
            }
            composable("sanatana/purana/{id}/book") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                val puranaVm: PuranaViewModel = viewModel()
                val purana = puranaVm.findById(id)
                if (purana != null) BookModeScreen(purana = purana, onClose = { nav.popBackStack() })
                else androidx.compose.material3.Text("Loading or Purana not found")
            }

            // Temples list + detail
            composable("temples") {
                val templeVm: TempleViewModel = viewModel()
                val state by templeVm.ui.collectAsState()
                TemplesListScreen(temples = state.temples, onOpenTemple = { id -> nav.navigate("temple/$id") })
            }
            composable("temple/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                val templeVm: TempleViewModel = viewModel()
                val temple: Temple? = templeVm.findById(id)
                val ctxLocal = androidx.compose.ui.platform.LocalContext.current
                if (temple != null) TempleDetailScreen(temple = temple, context = ctxLocal)
                else androidx.compose.material3.Text("Loading or Temple not found")
            }

            // -------------------------
            // Tarot flow (pick -> result)
            // -------------------------
            composable("tarot") {
                val tarotVm: TarotViewModel = viewModel()
                TarotPickScreen(
                    navToResult = { nav.navigate("tarot/result") },
                    viewModel = tarotVm
                )
            }

            composable("tarot/result") {
                val tarotVm: TarotViewModel = viewModel()
                TarotResultScreen(
                    viewModel = tarotVm,
                    onClose = { nav.popBackStack() }
                )
            }
        }
    }
}