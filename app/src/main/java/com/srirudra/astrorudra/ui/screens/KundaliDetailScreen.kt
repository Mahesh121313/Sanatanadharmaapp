// file: app/src/main/java/com/srirudra/astrorudra/ui/screens/KundaliDetailScreen.kt
package com.srirudra.astrorudra.ui.screens

import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.gson.GsonBuilder
import com.srirudra.astrorudra.network.KundaliRequest
import com.srirudra.astrorudra.network.PlanetInfo
import com.srirudra.astrorudra.viewmodel.KundaliUiState
import com.srirudra.astrorudra.viewmodel.KundaliViewModel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.sin

private const val TAG = "KundaliDetailScreen"

@Composable
fun KundaliDetailScreen(viewModel: KundaliViewModel = viewModel()) {
    val ui: KundaliUiState = viewModel.uiState.value
    var viewMode by remember { mutableStateOf(ChartMode.North) }

    // Responsive check using LocalConfiguration (avoids BoxWithConstraints)
    val cfg = LocalConfiguration.current
    val narrow = cfg.screenWidthDp < 600

    // <-- IMPORTANT: removed verticalScroll from the root Column to avoid infinite constraints.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Kundali Details — v-final-polished", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("UI debug marker: replace this file to confirm", fontSize = 10.sp, color = Color.Gray)
            }
            Button(onClick = { viewModel.clear() }) { Text("Clear") }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Summary / actions
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), elevation = CardDefaults.cardElevation(6.dp)) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Name", fontSize = 12.sp, color = Color.Gray)
                        Text(ui.name ?: "-", fontWeight = FontWeight.Medium)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Julian Day", fontSize = 12.sp, color = Color.Gray)
                        Text(ui.julianDay?.let { "%.3f".format(it) } ?: "-", fontWeight = FontWeight.Medium)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Ascendant", fontSize = 12.sp, color = Color.Gray)
                        Text(ui.ascendant?.let { "${"%.2f".format(it)}° (${ui.ascendantSign ?: "?"})" } ?: "-", fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = {
                        // viewModel handles async/network; this synchronous call is fine
                        try {
                            viewModel.fetchKundali(
                                KundaliRequest(
                                    firstName = "Test",
                                    lastName = "",
                                    dob = "1990-01-01",
                                    time = "12:00:00",
                                    lat = 17.5033,
                                    lon = 78.4221
                                )
                            )
                        } catch (ex: Exception) {
                            Log.e(TAG, "Generate button error", ex)
                        }
                    }) { Text("Generate (test)") }

                    Spacer(modifier = Modifier.width(12.dp))

                    ChartModeToggle(current = viewMode, onSelected = { viewMode = it })

                    Spacer(modifier = Modifier.weight(1f))
                    if (ui.loading) CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Main content — root Column is NOT scrollable now.
        if (narrow) {
            val wheelHeight = 320.dp
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(modifier = Modifier.fillMaxWidth().height(wheelHeight), shape = RoundedCornerShape(10.dp), elevation = CardDefaults.cardElevation(6.dp)) {
                    Box(modifier = Modifier.fillMaxSize().padding(12.dp), contentAlignment = Alignment.Center) {
                        if (ui.planets.isEmpty()) {
                            Text("No kundali data yet. Press Generate.")
                        } else {
                            when (viewMode) {
                                ChartMode.North -> NorthIndianChart(planets = ui.planets, houses = ui.houses)
                                ChartMode.South -> SouthIndianChart(planets = ui.planets)
                                ChartMode.Wheel -> RadialWheel(planets = ui.planets, asc = ui.ascendant)
                            }
                        }
                    }
                }

                // <-- Make details card take remaining vertical space so LazyColumn inside has finite height
                Card(modifier = Modifier.fillMaxWidth().weight(1f), shape = RoundedCornerShape(10.dp), elevation = CardDefaults.cardElevation(6.dp)) {
                    Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                        KundaliDetailsPanel(planets = ui.planets, houses = ui.houses, asc = ui.ascendant)
                    }
                }
            }
        } else {
            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Left — chart area: constrained by weight and min height to ensure predictable measurement
                Card(modifier = Modifier.weight(0.58f).fillMaxHeight().heightIn(min = 280.dp), shape = RoundedCornerShape(10.dp), elevation = CardDefaults.cardElevation(6.dp)) {
                    Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                        if (ui.planets.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("No kundali data yet. Press Generate.")
                            }
                        } else {
                            when (viewMode) {
                                ChartMode.North -> NorthIndianChart(planets = ui.planets, houses = ui.houses)
                                ChartMode.South -> SouthIndianChart(planets = ui.planets)
                                ChartMode.Wheel -> RadialWheel(planets = ui.planets, asc = ui.ascendant)
                            }
                        }

                        Column(modifier = Modifier.align(Alignment.BottomStart).padding(6.dp)) {
                            Text("planets: ${ui.planets.size}", fontSize = 12.sp, color = Color.DarkGray)
                            ui.ascendant?.let { Text("asc: ${"%.2f".format(it)}°", fontSize = 12.sp, color = Color.DarkGray) }
                        }
                    }
                }

                // Right — details: constrained by weight so LazyColumn can measure
                Card(modifier = Modifier.weight(0.42f).fillMaxHeight().heightIn(min = 280.dp), shape = RoundedCornerShape(10.dp), elevation = CardDefaults.cardElevation(6.dp)) {
                    Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                        KundaliDetailsPanel(planets = ui.planets, houses = ui.houses, asc = ui.ascendant)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        CollapsedRawSection(ui)
    }
}

/* ---------- helpers / charts ---------- */

enum class ChartMode { North, South, Wheel }

@Composable
fun ChartModeToggle(current: ChartMode, onSelected: (ChartMode) -> Unit) {
    Row {
        ChartMode.values().forEach { mode ->
            val selected = mode == current
            val bg = if (selected) Color(0xFF1565C0) else Color(0xFFF2F2F2)
            val fg = if (selected) Color.White else Color.Black
            Box(
                modifier = Modifier
                    .padding(end = 8.dp)
                    .background(bg, RoundedCornerShape(8.dp))
                    .clickable { onSelected(mode) }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) { Text(mode.name, color = fg, fontWeight = FontWeight.SemiBold) }
        }
    }
}

/* NorthIndianChart */
@Composable
fun NorthIndianChart(planets: List<PlanetInfo>, houses: Map<String, Double>) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val w = size.width
            val h = size.height
            val centerX = w / 2f
            val centerY = h / 2f
            val box = min(w, h) / 4f

            val positions = mapOf(
                1 to Offset(centerX, centerY - box),
                2 to Offset(centerX - box * 0.65f, centerY - box * 0.65f),
                3 to Offset(centerX - box, centerY),
                4 to Offset(centerX - box * 0.65f, centerY + box * 0.65f),
                5 to Offset(centerX, centerY + box),
                6 to Offset(centerX + box * 0.65f, centerY + box * 0.65f),
                7 to Offset(centerX + box, centerY),
                8 to Offset(centerX + box * 0.65f, centerY - box * 0.65f),
                9 to Offset(centerX, centerY - box * 1.45f + box * 0.45f),
                10 to Offset(centerX - box * 1.5f, centerY),
                11 to Offset(centerX + box * 1.5f, centerY),
                12 to Offset(centerX, centerY)
            )

            positions.forEach { (house, c) ->
                val left = c.x - box / 2f
                val top = c.y - box / 2f
                drawRect(color = Color(0xFFF8F8F8), topLeft = Offset(left, top),
                    size = androidx.compose.ui.geometry.Size(box, box))
                drawContext.canvas.nativeCanvas.drawText("H$house", c.x - 12f, top + 24f, android.graphics.Paint().apply {
                    textSize = 18f; isFakeBoldText = true; color = android.graphics.Color.DKGRAY
                })
                val cusp = houses[house.toString()]
                cusp?.let {
                    drawContext.canvas.nativeCanvas.drawText("${"%.0f".format(it)}°", c.x - 18f, top + 46f, android.graphics.Paint().apply {
                        textSize = 13f; color = android.graphics.Color.DKGRAY
                    })
                }
            }

            val stacks = mutableMapOf<Int, Int>()
            planets.forEach { p ->
                val hnum = p.house.coerceIn(1, 12)
                val c = positions[hnum] ?: Offset(centerX, centerY)
                val idx = stacks[hnum] ?: 0
                val py = c.y - box / 4f + idx * 20f
                drawCircle(color = Color(0xFF42A5F5), radius = 10f, center = Offset(c.x - box / 4f + 12f, py))
                drawContext.canvas.nativeCanvas.drawText(p.name.take(3), c.x - box / 4f + 34f, py + 8f, android.graphics.Paint().apply {
                    textSize = 16f; color = android.graphics.Color.BLACK
                })
                stacks[hnum] = idx + 1
            }
        }
    }
}

/* SouthIndianChart */
@Composable
fun SouthIndianChart(planets: List<PlanetInfo>) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val cols = 4
            val rows = 3
            val cellW = size.width / cols
            val cellH = size.height / rows
            val signLabels = listOf("Aries","Taurus","Gemini","Cancer","Leo","Virgo","Libra","Scorpio","Sagittarius","Capricorn","Aquarius","Pisces")

            for (c in 0..cols) drawLine(Color.LightGray, Offset(c * cellW, 0f), Offset(c * cellW, size.height), strokeWidth = 1f)
            for (r in 0..rows) drawLine(Color.LightGray, Offset(0f, r * cellH), Offset(size.width, r * cellH), strokeWidth = 1f)

            signLabels.forEachIndexed { i, s ->
                val col = i % cols
                val row = i / cols
                val x = col * cellW + 8f
                val y = row * cellH + 24f
                drawContext.canvas.nativeCanvas.drawText(s.take(3), x, y, android.graphics.Paint().apply {
                    textSize = 16f; isFakeBoldText = true; color = android.graphics.Color.DKGRAY
                })
            }

            val stacks = mutableMapOf<Int, Int>()
            planets.forEach { p ->
                val si = (p.signIndex % 12 + 12) % 12
                val col = si % cols
                val row = si / cols
                val cx = col * cellW + cellW / 2f
                val cyBase = row * cellH + cellH / 2f
                val idx = stacks[si] ?: 0
                val cy = cyBase + (idx * 20f) - 12f
                drawCircle(color = Color(0xFF7CB342), radius = 10f, center = Offset(cx - 30f, cy))
                drawContext.canvas.nativeCanvas.drawText(p.name.take(3), cx - 12f, cy + 6f, android.graphics.Paint().apply {
                    textSize = 14f; color = android.graphics.Color.BLACK
                })
                stacks[si] = idx + 1
            }
        }
    }
}

/* Radial wheel */
@Composable
fun RadialWheel(planets: List<PlanetInfo>, asc: Double?) {
    Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f).padding(6.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = min(size.width, size.height) * 0.45f

            drawCircle(color = Color(0xFFF2F2F2), center = Offset(cx, cy), radius = r + 14f, style = Stroke(width = 2f))

            for (i in 0 until 12) {
                val angle = (i * 30f / 180f * PI).toFloat() - PI.toFloat() / 2f
                val inner = Offset(cx + cos(angle) * (r - 10f), cy + sin(angle) * (r - 10f))
                val outer = Offset(cx + cos(angle) * (r + 10f), cy + sin(angle) * (r + 10f))
                drawLine(Color.LightGray, inner, outer, strokeWidth = 1.2f)
            }

            val paint = android.graphics.Paint().apply { isAntiAlias = true; textSize = 16f; color = android.graphics.Color.BLACK }
            val smallPaint = android.graphics.Paint().apply { isAntiAlias = true; textSize = 13f; color = android.graphics.Color.DKGRAY }

            planets.forEach { p ->
                val lon = p.longitude
                if (lon.isNaN()) return@forEach
                val angle = ((lon % 360.0) / 180.0 * PI - PI / 2.0).toFloat()
                val px = cx + cos(angle) * (r - 46f)
                val py = cy + sin(angle) * (r - 46f)

                drawLine(Color(0xFFBBBBBB), Offset(cx, cy), Offset(px, py), strokeWidth = 1f)
                drawCircle(Color.White, radius = 12f, center = Offset(px, py), style = Stroke(width = 4f))
                drawCircle(Color(0xFF1E88E5), radius = 10f, center = Offset(px, py))

                val nameText = if (p.name.length <= 10) p.name else p.name.take(9) + "."
                drawContext.canvas.nativeCanvas.drawText(nameText, px + 14f, py + 6f, paint)
                val degText = if (p.degree.isNotBlank()) p.degree else "%.2f°".format(p.longitude % 30.0)
                drawContext.canvas.nativeCanvas.drawText(degText, px + 14f, py + 24f, smallPaint)
            }

            asc?.let {
                val a = ((it % 360.0) / 180.0 * PI - PI / 2.0).toFloat()
                val ax = cx + cos(a) * (r + 18f)
                val ay = cy + sin(a) * (r + 18f)
                drawContext.canvas.nativeCanvas.drawText("Asc ${"%.1f".format(it)}°", ax - 20f, ay + 6f, android.graphics.Paint().apply {
                    textSize = 13f; color = android.graphics.Color.parseColor("#1565C0"); isFakeBoldText = true
                })
            }
        }
    }
}

/* Details + lists (unchanged structure) */
@Composable
fun KundaliDetailsPanel(planets: List<PlanetInfo>, houses: Map<String, Double>, asc: Double?) {
    var tabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Planets", "Houses", "Summary")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tabIndex) {
            tabs.forEachIndexed { idx, title ->
                Tab(selected = tabIndex == idx, onClick = { tabIndex = idx }) {
                    Text(title, modifier = Modifier.padding(12.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            when (tabIndex) {
                0 -> PlanetDetailsList(planets = planets, modifier = Modifier.fillMaxSize())
                1 -> HousesList(houses = houses)
                2 -> SummaryPanel(planets = planets, houses = houses, asc = asc)
            }
        }
    }
}

@Composable
fun PlanetDetailsList(planets: List<PlanetInfo>, modifier: Modifier = Modifier) {
    if (planets.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No planet data available", color = Color.Gray)
        }
        return
    }

    val state = rememberLazyListState()
    LazyColumn(state = state, modifier = modifier.padding(6.dp)) {
        items(planets) { p ->
            PlanetDetailCard(p)
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
fun PlanetDetailCard(p: PlanetInfo) {
    var expanded by remember { mutableStateOf(false) }
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 6.dp).clickable { expanded = !expanded }, shape = RoundedCornerShape(8.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(p.name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text("${getSignName(p.signIndex)} • H${p.house}", fontSize = 12.sp, color = Color.Gray)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(p.degree.ifEmpty { "%.2f°".format(p.degreeFloat % 30.0) }, fontWeight = FontWeight.Medium)
                    Text("${"%.2f".format(p.longitude % 360.0)}°", fontSize = 12.sp, color = Color.Gray)
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                val nak = computeNakshatra(p.longitude)
                Text("Nakshatra: ${nak.first} (Pada ${nak.second})", fontSize = 13.sp, color = Color.DarkGray)
                Spacer(modifier = Modifier.height(6.dp))
                Text(planetLongExplanation(p), fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun SummaryPanel(planets: List<PlanetInfo>, houses: Map<String, Double>, asc: Double?) {
    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text("Summary", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Planets: ${planets.size}")
        Text("Houses with cusps: ${houses.keys.size}")
        Text("Ascendant: ${asc?.let { "%.2f°".format(it) } ?: "—"}")
        Spacer(modifier = Modifier.height(12.dp))
        val sun = planets.find { it.name.equals("Sun", true) }
        val moon = planets.find { it.name.equals("Moon", true) }
        if (sun != null) Text("Sun: ${shortMeaningFor(sun)}", fontSize = 13.sp)
        if (moon != null) Text("Moon: ${shortMeaningFor(moon)}", fontSize = 13.sp)
        Spacer(modifier = Modifier.height(12.dp))

        Card(shape = RoundedCornerShape(8.dp), elevation = CardDefaults.cardElevation(4.dp)) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Remedies", fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                Text("— Remedy suggestions will appear here (gemstones, mantras, dates).")
            }
        }
    }
}

@Composable
fun HousesList(houses: Map<String, Double>) {
    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
        Text("House cusps", fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        if (houses.isEmpty()) {
            Text("No houses data available", color = Color.Gray)
        } else {
            houses.toSortedMap(compareBy { it.toInt() }).forEach { (k, v) ->
                Text("House $k: ${v?.let { "%.3f°".format(it) } ?: "-"}")
            }
        }
    }
}

/* helpers */
fun getSignName(index: Int): String {
    val names = listOf("Aries","Taurus","Gemini","Cancer","Leo","Virgo","Libra","Scorpio","Sagittarius","Capricorn","Aquarius","Pisces")
    val i = ((index % 12) + 12) % 12
    return names[i]
}

fun computeNakshatra(longitude: Double): Pair<String, Int> {
    val names = listOf(
        "Ashwini","Bharani","Krittika","Rohini","Mrigashira","Ardra",
        "Punarvasu","Pushya","Ashlesha","Magha","Purva Phalguni","Uttara Phalguni",
        "Hasta","Chitra","Swati","Vishakha","Anuradha","Jyeshtha",
        "Mula","Purva Ashadha","Uttara Ashadha","Shravana","Dhanishta","Shatabhisha",
        "Purva Bhadrapada","Uttara Bhadrapada","Revati"
    )
    val size = 360.0 / 27.0
    val normalized = ((longitude % 360.0) + 360.0) % 360.0
    val nIndex = floor(normalized / size).toInt()
    val fractional = (normalized / size) - nIndex
    val pada = (floor(fractional * 4.0).toInt() + 1).coerceIn(1,4)
    val name = names[nIndex.coerceIn(0,26)]
    return Pair(name, pada)
}

fun shortMeaningFor(p: PlanetInfo): String {
    return when (p.name.lowercase()) {
        "sun" -> "Focus, leadership, career — house shows where you shine."
        "moon" -> "Mind, emotions, comfort — house shows where you feel secure."
        "mercury" -> "Communication and intellect; learn & trade areas."
        "venus" -> "Relationships, pleasures, creativity."
        "mars" -> "Energy, action, courage — physical drive and conflicts."
        "jupiter" -> "Expansion, wisdom, luck and higher learning."
        "saturn" -> "Discipline, delay, structure, long-term efforts."
        else -> "General planetary influence; check sign and house for nuance."
    }
}

fun planetLongExplanation(p: PlanetInfo): String {
    val basic = "${p.name} in ${if (p.sign.isNotEmpty()) p.sign else "sign ${p.signIndex + 1}"} at ${p.degree} in house ${p.house}."
    val meaning = when (p.name.lowercase()) {
        "sun" -> "Sun: self, authority, vitality, career. House placement shows where you shine."
        "moon" -> "Moon: mind, emotions, mother, mental comfort. House shows where you feel secure."
        "mercury" -> "Mercury: communication, intellect, trade. House shows mental focus and learning."
        "venus" -> "Venus: relationships, beauty, comforts, pleasures."
        "mars" -> "Mars: energy, action, courage, physical drive."
        "jupiter" -> "Jupiter: wisdom, expansion, luck, higher learning."
        "saturn" -> "Saturn: discipline, delays, structure, long-term work."
        else -> "Planetary influence; check aspects, sign and house for nuance."
    }
    return "$basic $meaning"
}

/* Raw JSON debug */
@Composable
fun CollapsedRawSection(ui: KundaliUiState) {
    var show by remember { mutableStateOf(false) }
    val gson = remember { GsonBuilder().setPrettyPrinting().create() }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("Raw state", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = { show = !show }) { Text(if (show) "Hide" else "Show") }
        }
        if (show) {
            Card(modifier = Modifier.fillMaxWidth().height(260.dp)) {
                Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                    val txt = buildString {
                        append("loading: ${ui.loading}\n")
                        append("error: ${ui.error}\n\n")
                        append("name: ${ui.name}\n")
                        append("julianDay: ${ui.julianDay}\n")
                        append("ascendant: ${ui.ascendant} (${ui.ascendantSign})\n\n")
                        append("houses:\n")
                        append(gson.toJson(ui.houses))
                        append("\n\nplanets (full objects):\n")
                        append(gson.toJson(ui.planets))
                        append("\n\npositions:\n")
                        append(gson.toJson(ui.positions))
                    }
                    Text(txt, fontSize = 12.sp)
                }
            }
        }
    }
}