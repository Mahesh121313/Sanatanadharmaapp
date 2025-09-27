package com.srirudra.astrorudra.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.srirudra.astrorudra.network.BodyPosition
import com.srirudra.astrorudra.viewmodel.KundaliViewModel
import kotlin.math.cos
import kotlin.math.sin

/**
 * Robust Kundali result screen that:
 * - converts various server shapes into Map<String, BodyPosition>
 * - uses explicit types everywhere to avoid "Cannot infer type for this parameter"
 * - safe for older / mixed DTO definitions
 */

@Composable
fun KundaliResultScreen(viewModel: KundaliViewModel) {
    // read state explicitly
    val uiState = viewModel.uiState.value

    // Convert whatever uiState.positions contains into a stable Map<String, BodyPosition>
    val positionsMap: Map<String, BodyPosition> = buildPositionsMap(uiState.positions)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        when {
            uiState.loading -> {
                CircularProgressIndicator()
            }

            uiState.error != null -> {
                Text(text = "Error: ${uiState.error}", modifier = Modifier.align(Alignment.Center))
            }

            positionsMap.isNotEmpty() -> {
                BirthChartWheel(
                    positions = positionsMap,
                    modifier = Modifier
                        .fillMaxWidth(0.80f)
                        .aspectRatio(1f)
                )
            }

            else -> {
                Text(text = "Tap Generate Kundali", fontSize = 16.sp)
            }
        }
    }
}

/**
 * Try to coerce the server-returned 'positions' into Map<String, BodyPosition>.
 * Accepts:
 *  - already deserialized Map<String, BodyPosition>
 *  - Map<String, Map<String, Any>> (typical JSON -> Map deserialization)
 *  - other shapes -> ignored
 */
@Suppress("UNCHECKED_CAST")
private fun buildPositionsMap(rawPositions: Any?): Map<String, BodyPosition> {
    val out = mutableMapOf<String, BodyPosition>()

    if (rawPositions == null) return out

    // If already the correct type, just return (safe cast)
    if (rawPositions is Map<*, *>) {
        // case A: each value might already be BodyPosition
        for (entry in rawPositions.entries) {
            val rawKey = entry.key ?: continue
            val key = rawKey.toString()
            val rawValue = entry.value

            val bp: BodyPosition? = when (rawValue) {
                is BodyPosition -> {
                    rawValue
                }
                is Map<*, *> -> {
                    // expected shape: {"longitude": num, "latitude": num?, "distance": num?}
                    val lonNum = rawValue["longitude"]
                    val lon = when (lonNum) {
                        is Number -> lonNum.toDouble()
                        is String -> lonNum.toDoubleOrNull()
                        else -> null
                    }
                    if (lon == null) {
                        // skip entries without parseable longitude
                        null
                    } else {
                        val lat = (rawValue["latitude"] as? Number)?.toDouble()
                        val dist = (rawValue["distance"] as? Number)?.toDouble()
                        val err = rawValue["error"]?.toString()
                        BodyPosition(longitude = lon, latitude = lat, distance = dist, error = err)
                    }
                }
                is Number -> {
                    // weird case: value is number -> interpret as longitude
                    BodyPosition(longitude = rawValue.toDouble())
                }
                else -> null
            }

            if (bp != null) {
                out[key] = bp
            }
        }
    }

    return out
}

@Composable
fun BirthChartWheel(
    positions: Map<String, BodyPosition>,
    modifier: Modifier = Modifier,
    outerStroke: Dp = 4.dp
) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(radius, radius)

        // Outer circle
        drawCircle(
            color = Color.LightGray,
            center = center,
            radius = radius,
            style = Stroke(width = outerStroke.toPx(), cap = StrokeCap.Round)
        )

        // 12 house lines
        repeat(12) { i: Int ->
            val angleDeg: Double = i * 30.0 - 90.0
            val angleRad: Double = Math.toRadians(angleDeg)
            val end = Offset(
                x = center.x + radius * cos(angleRad).toFloat(),
                y = center.y + radius * sin(angleRad).toFloat()
            )
            drawLine(
                color = Color.LightGray,
                start = center,
                end = end,
                strokeWidth = 2.dp.toPx()
            )
        }

        // Plot planets — explicit iteration
        val innerRadius = radius - 22.dp.toPx()
        for ((name: String, pos: BodyPosition) in positions) {
            // defensive: skip if longitude missing (models usually make it non-null)
            val lon: Double = pos.longitude

            // normalize angle and rotate so 0° at top
            val lonNorm: Double = ((lon % 360.0) + 360.0) % 360.0
            val angleRad = Math.toRadians(lonNorm - 90.0)

            val px = center.x + innerRadius * cos(angleRad).toFloat()
            val py = center.y + innerRadius * sin(angleRad).toFloat()
            val point = Offset(px, py)

            // Planet dot
            drawCircle(
                color = Color.Cyan,
                center = point,
                radius = 6.dp.toPx()
            )

            // label using native canvas
            drawIntoCanvas { canvas ->
                canvas.nativeCanvas.drawText(
                    name,
                    point.x + 8.dp.toPx(),
                    point.y + 4.dp.toPx(),
                    android.graphics.Paint().apply {
                        textSize = 14.dp.toPx()
                        isAntiAlias = true
                        color = android.graphics.Color.WHITE
                    }
                )
            }
        }
    }
}