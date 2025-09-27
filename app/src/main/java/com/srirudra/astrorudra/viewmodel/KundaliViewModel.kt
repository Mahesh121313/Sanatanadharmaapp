package com.srirudra.astrorudra.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.srirudra.astrorudra.network.BodyPosition
import com.srirudra.astrorudra.network.KundaliRequest
import com.srirudra.astrorudra.network.KundaliResponse
import com.srirudra.astrorudra.network.PlanetInfo
import com.srirudra.astrorudra.network.RetrofitClient
import kotlinx.coroutines.launch

private const val TAG = "KundaliVM"

/**
 * UI state for the Kundali screen.
 *
 * New fields:
 *  - reportGeneral: short general textual summary returned by server (if any)
 *  - remedies: list of remedy strings returned by server (if any)
 *
 * Default values keep backward compatibility if server/model doesn't include these fields.
 */
data class KundaliUiState(
    val loading: Boolean = false,
    val name: String? = null,
    val julianDay: Double? = null,
    val positions: Map<String, BodyPosition> = emptyMap(),
    val planets: List<PlanetInfo> = emptyList(),
    val houses: Map<String, Double> = emptyMap(),
    val ascendant: Double? = null,
    val ascendantSign: String? = null,
    val reportGeneral: String? = null,         // NEW
    val remedies: List<String> = emptyList(),  // NEW
    val error: String? = null
)

class KundaliViewModel : ViewModel() {
    private val api = RetrofitClient.api

    private val _ui = mutableStateOf(KundaliUiState())
    val uiState = _ui

    fun fetchKundali(req: KundaliRequest) {
        _ui.value = KundaliUiState(loading = true)
        viewModelScope.launch {
            try {
                val resp: KundaliResponse = api.generateKundali(req)
                Log.d(TAG, "RAW RESPONSE: $resp")

                // defensive logging for key fields
                Log.d(
                    TAG,
                    "resp.planets present: ${resp.planets != null}, resp.positions present: ${resp.positions != null}, resp.houses present: ${resp.houses != null}, asc=${resp.ascendant}"
                )

                // Build planetList: prefer resp.planets, else convert resp.positions
                val planetList: List<PlanetInfo> = resp.planets ?: run {
                    Log.d(TAG, "resp.planets null — converting positions -> PlanetInfo")
                    val list = mutableListOf<PlanetInfo>()
                    val positionsMap: Map<String, BodyPosition> = resp.positions ?: emptyMap()
                    positionsMap.forEach { (name, pos) ->
                        val lon = pos.longitude
                        if (!lon.isFinite()) {
                            Log.w(TAG, "skipping planet $name because longitude invalid")
                            return@forEach
                        }
                        val signIndex = computeSignIndex(lon)
                        val degreeFloat = ((lon % 30.0) + 30.0) % 30.0
                        val degreeStr = "%.3f°".format(degreeFloat)
                        val house = computeHouseFallback(lon)
                        list.add(
                            PlanetInfo(
                                name = name,
                                longitude = lon,
                                sign = signName(signIndex),
                                signIndex = signIndex,
                                signLord = null,
                                degree = degreeStr,
                                degreeFloat = degreeFloat,
                                house = house
                            )
                        )
                    }
                    list.sortedBy { it.longitude }
                }

                // Robust normalization (fills missing fields / sensible defaults)
                val normalizedPlanets = planetList.map { raw ->
                    val name = raw.name.ifBlank { "Unknown" }
                    val signIdx = if (raw.signIndex in 0..11) raw.signIndex else computeSignIndex(raw.longitude)
                    val degF = when {
                        raw.degreeFloat.isFinite() && !raw.degreeFloat.isNaN() -> raw.degreeFloat
                        else -> ((raw.longitude % 30.0) + 30.0) % 30.0
                    }
                    val degS = when {
                        raw.degree.isNotBlank() -> raw.degree
                        else -> "%.3f°".format(degF)
                    }
                    val signNameVal = when {
                        raw.sign.isNotBlank() -> raw.sign
                        else -> signName(signIdx)
                    }
                    val houseVal = if (raw.house in 1..12) raw.house else computeHouseFallback(raw.longitude)
                    val signLordVal = raw.signLord ?: run {
                        mapOf(
                            "Aries" to "Mars","Taurus" to "Venus","Gemini" to "Mercury","Cancer" to "Moon",
                            "Leo" to "Sun","Virgo" to "Mercury","Libra" to "Venus","Scorpio" to "Mars",
                            "Sagittarius" to "Jupiter","Capricorn" to "Saturn","Aquarius" to "Saturn","Pisces" to "Jupiter"
                        )[signNameVal]
                    }

                    raw.copy(
                        name = name,
                        signIndex = signIdx,
                        sign = signNameVal,
                        degreeFloat = degF,
                        degree = degS,
                        house = houseVal,
                        signLord = signLordVal
                    )
                }.sortedWith(compareBy({ it.house }, { it.longitude }))

                // Extract report data (safe null-checks). If your models include resp.report this will pick it up.
                val reportGeneral = try {
                    resp::class.members.firstOrNull { it.name == "report" }?.call(resp)
                        ?.let { reportObj ->
                            // attempt to read 'general' field reflectively; fallback null if not present
                            reportObj::class.members.firstOrNull { it.name == "general" }?.call(reportObj) as? String
                        }
                } catch (t: Throwable) {
                    // reflection fallback suppressed — if your models contain report field directly, you
                    // can replace this with resp.report?.general for compile-time safety after adding the model.
                    null
                }

                val remediesList = try {
                    resp::class.members.firstOrNull { it.name == "report" }?.call(resp)
                        ?.let { reportObj ->
                            val rem = reportObj::class.members.firstOrNull { it.name == "remedies" }?.call(reportObj)
                            when (rem) {
                                is List<*> -> rem.filterIsInstance<String>()
                                else -> emptyList()
                            }
                        } ?: emptyList()
                } catch (t: Throwable) {
                    emptyList()
                }

                // NOTE: if you prefer compile-time access and your models have report field, replace the
                // above reflection with:
                // val reportGeneral = resp.report?.general
                // val remediesList = resp.report?.remedies ?: emptyList()

                _ui.value = KundaliUiState(
                    loading = false,
                    name = resp.name,
                    julianDay = resp.julianDay,
                    positions = resp.positions ?: emptyMap(),
                    planets = normalizedPlanets,
                    houses = resp.houses ?: emptyMap(),
                    ascendant = resp.ascendant,
                    ascendantSign = resp.ascendantSign,
                    reportGeneral = reportGeneral,    // new field populated
                    remedies = remediesList,         // new field populated
                    error = resp.error
                )

                // Debug: dump JSON to Logcat so you can copy/paste it if needed
                dumpDebug(_ui.value)

                Log.d(TAG, "UI STATE updated: planets=${normalizedPlanets.size}, firstPlanet=${normalizedPlanets.firstOrNull()}, reportPresent=${!reportGeneral.isNullOrBlank()}, remedies=${remediesList.size}")
            } catch (t: Throwable) {
                Log.e(TAG, "fetch failed", t)
                _ui.value = KundaliUiState(
                    loading = false,
                    error = t.localizedMessage ?: "Network error"
                )
                // still dump debug (empty/error state) to help debugging
                dumpDebug(_ui.value)
            }
        }
    }

    fun clear() {
        // ensure we clear the new fields as well
        _ui.value = KundaliUiState()
    }

    /**
     * Debug helper: dump planets/houses/positions as JSON to Logcat.
     * Call dumpDebug(_ui.value) after updating _ui to see current raw data.
     */
    private fun dumpDebug(ui: KundaliUiState) {
        try {
            val gson = Gson()
            Log.d(TAG, "PLANETS_JSON: ${gson.toJson(ui.planets)}")
            Log.d(TAG, "HOUSES_JSON: ${gson.toJson(ui.houses)}")
            Log.d(TAG, "POSITIONS_JSON: ${gson.toJson(ui.positions)}")
        } catch (e: Exception) {
            Log.e(TAG, "dumpDebug err", e)
        }
    }

    /**
     * Temporary test data you can call during UI/dev to force the screen to render
     * without backend data.
     *
     * Usage:
     *  - Call setTestData() from the ViewModel init{} (temporary) OR hook a debug button in UI to call it.
     */
    fun setTestData() {
        val samplePlanets = listOf(
            PlanetInfo(
                name = "Sun",
                longitude = 120.5,
                sign = signName(computeSignIndex(120.5)),
                signIndex = computeSignIndex(120.5),
                signLord = "Sun",
                degree = "%.3f°".format(((120.5 % 30.0) + 30.0) % 30.0),
                degreeFloat = ((120.5 % 30.0) + 30.0) % 30.0,
                house = computeHouseFallback(120.5)
            ),
            PlanetInfo(
                name = "Moon",
                longitude = 333.267688,
                sign = signName(computeSignIndex(333.267688)),
                signIndex = computeSignIndex(333.267688),
                signLord = "Moon",
                degree = "%.3f°".format(((333.267688 % 30.0) + 30.0) % 30.0),
                degreeFloat = ((333.267688 % 30.0) + 30.0) % 30.0,
                house = computeHouseFallback(333.267688)
            ),
            PlanetInfo(
                name = "Mars",
                longitude = 250.000087,
                sign = signName(computeSignIndex(250.000087)),
                signIndex = computeSignIndex(250.000087),
                signLord = "Mars",
                degree = "%.3f°".format(((250.000087 % 30.0) + 30.0) % 30.0),
                degreeFloat = ((250.000087 % 30.0) + 30.0) % 30.0,
                house = computeHouseFallback(250.000087)
            ),
            PlanetInfo(
                name = "Mercury",
                longitude = 295.672805,
                sign = signName(computeSignIndex(295.672805)),
                signIndex = computeSignIndex(295.672805),
                signLord = "Mercury",
                degree = "%.3f°".format(((295.672805 % 30.0) + 30.0) % 30.0),
                degreeFloat = ((295.672805 % 30.0) + 30.0) % 30.0,
                house = computeHouseFallback(295.672805)
            ),
            PlanetInfo(
                name = "Jupiter",
                longitude = 95.148726,
                sign = signName(computeSignIndex(95.148726)),
                signIndex = computeSignIndex(95.148726),
                signLord = "Jupiter",
                degree = "%.3f°".format(((95.148726 % 30.0) + 30.0) % 30.0),
                degreeFloat = ((95.148726 % 30.0) + 30.0) % 30.0,
                house = computeHouseFallback(95.148726)
            ),
            PlanetInfo(
                name = "Saturn",
                longitude = 285.657522,
                sign = signName(computeSignIndex(285.657522)),
                signIndex = computeSignIndex(285.657522),
                signLord = "Saturn",
                degree = "%.3f°".format(((285.657522 % 30.0) + 30.0) % 30.0),
                degreeFloat = ((285.657522 % 30.0) + 30.0) % 30.0,
                house = computeHouseFallback(285.657522)
            )
        )

        val sampleHouses = mapOf(
            "1" to 120.0,
            "2" to 150.0,
            "3" to 180.0,
            "4" to 210.0,
            "5" to 240.0,
            "6" to 270.0,
            "7" to 300.0,
            "8" to 330.0,
            "9" to 0.0,
            "10" to 30.0,
            "11" to 60.0,
            "12" to 90.0
        )

        _ui.value = _ui.value.copy(
            loading = false,
            name = "Test User",
            julianDay = 2451545.0,
            positions = emptyMap(),
            planets = samplePlanets,
            houses = sampleHouses,
            ascendant = 120.0,
            ascendantSign = signName(computeSignIndex(120.0)),
            reportGeneral = "Sample general report",
            remedies = listOf("Chant Om 108 times", "Wear gemstone X on Tuesday"),
            error = null
        )

        // Dump to Logcat so you can copy/paste the JSON if needed
        dumpDebug(_ui.value)
        Log.d(TAG, "setTestData() applied: planets=${samplePlanets.size}, houses=${sampleHouses.size}")
    }

    // Helpers
    private fun computeSignIndex(longitude: Double): Int {
        val idx = (((longitude / 30.0).toInt()) % 12 + 12) % 12
        return idx
    }

    private fun signName(index: Int): String {
        val names = listOf(
            "Aries","Taurus","Gemini","Cancer","Leo","Virgo","Libra","Scorpio","Sagittarius","Capricorn","Aquarius","Pisces"
        )
        val i = ((index % 12) + 12) % 12
        return names.getOrNull(i) ?: "Sign${i+1}"
    }

    private fun computeHouseFallback(longitude: Double): Int {
        // Simple fallback: house = signIndex + 1 (NOT astronomically accurate but safe for UI)
        val si = computeSignIndex(longitude)
        return (si + 1).coerceIn(1, 12)
    }
}