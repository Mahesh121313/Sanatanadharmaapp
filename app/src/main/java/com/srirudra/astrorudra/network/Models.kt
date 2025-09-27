package com.srirudra.astrorudra.network

data class KundaliRequest(
    val firstName: String,
    val lastName: String = "",
    val dob: String,   // YYYY-MM-DD
    val time: String,  // HH:MM:SS
    val lat: Double = 17.5033,
    val lon: Double = 78.4221
)

data class BodyPosition(
    val longitude: Double,
    val latitude: Double? = null,
    val distance: Double? = null,
    val error: String? = null
)

data class PlanetInfo(
    val name: String,
    val longitude: Double,
    val sign: String,
    val signIndex: Int,
    val signLord: String? = null,
    val degree: String,
    val degreeFloat: Double,
    val house: Int
)

// New: typed Report so the UI can safely access general + remedies
data class Report(
    val general: String? = null,
    val remedies: List<String>? = null
)

data class KundaliResponse(
    val ok: Boolean? = null,
    val name: String? = null,
    val input: Map<String, Any>? = null,
    val julianDay: Double? = null,
    val positions: Map<String, BodyPosition>? = null,
    val planets: List<PlanetInfo>? = null,
    val houses: Map<String, Double>? = null,
    val ascendant: Double? = null,
    val ascendantSign: String? = null,
    val report: Report? = null,   // <--- added
    val error: String? = null
)