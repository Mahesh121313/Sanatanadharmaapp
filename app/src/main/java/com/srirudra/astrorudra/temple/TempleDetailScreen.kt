@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.srirudra.astrorudra.temple

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Safe Temple detail screen — checks permission before reading lastLocation.
 *
 * Expects a Temple data class:
 * data class Temple(val id: String, val name: String, val lat: Double, val lng: Double, val overview: String, val importance: String?)
 */
@Composable
fun TempleDetailScreen(
    temple: Temple,
    context: Context = LocalContext.current,
    onClose: (() -> Unit)? = null
) {
    val ctx = context

    var lastDistance by remember { mutableStateOf<String?>(null) }
    var locationError by remember { mutableStateOf<String?>(null) }

    // initial permission state
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    // launcher for runtime permission
    val requestPermissionLauncher = rememberLauncherForActivityResult(RequestPermission()) { granted ->
        hasPermission = granted
        if (!granted) {
            locationError = "Location permission denied. Distance unavailable."
        } else {
            // permission granted — try fetch
            fetchAndSetDistance(ctx, temple) { distText, err ->
                lastDistance = distText
                locationError = err
            }
        }
    }

    // If already granted, fetch once
    LaunchedEffect(hasPermission) {
        if (hasPermission && lastDistance == null && locationError == null) {
            fetchAndSetDistance(ctx, temple) { distText, err ->
                lastDistance = distText
                locationError = err
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.Top) {
        TopAppBar(
            title = { Text(temple.name) },
            navigationIcon = {
                IconButton(onClick = { onClose?.invoke() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(modifier = Modifier.fillMaxWidth().padding(6.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                Text("Overview", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(temple.overview.ifBlank { temple.importance ?: "-" }, style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = {
                // request permission if needed, otherwise fetch
                if (hasPermission) {
                    fetchAndSetDistance(ctx, temple) { distText, err ->
                        lastDistance = distText
                        locationError = err
                    }
                } else {
                    requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }
            }) {
                Text("Get distance")
            }

            Button(onClick = {
                // Open Google Maps navigation (no permission required)
                openNavigationInMaps(ctx, temple.lat, temple.lng, temple.name)
            }) {
                Icon(Icons.Default.Navigation, contentDescription = "Navigate")
                Spacer(modifier = Modifier.height(4.dp))
                Text("Navigate")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (lastDistance != null) {
            Text("Distance: $lastDistance", style = MaterialTheme.typography.bodyLarge)
        } else if (locationError != null) {
            Text(locationError ?: "", style = MaterialTheme.typography.bodyMedium)
        } else {
            Text("Distance: —", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Safe wrapper to fetch last location and compute distance. Caller must ensure permission was granted or handle SecurityException. */
@SuppressLint("MissingPermission") // checked by caller before calling fetch in UI logic
private fun fetchAndSetDistance(ctx: Context, temple: Temple, cb: (distanceText: String?, error: String?) -> Unit) {
    try {
        val fusedClient = LocationServices.getFusedLocationProviderClient(ctx)
        fusedClient.lastLocation
            .addOnSuccessListener { loc: Location? ->
                if (loc != null) {
                    val meters = haversine(loc.latitude, loc.longitude, temple.lat, temple.lng)
                    val km = meters / 1000.0
                    val text = if (km >= 1.0) String.format("%.1f km", km) else String.format("%.0f m", meters)
                    cb(text, null)
                } else {
                    cb(null, "Unable to get current location (null). Try again or enable high accuracy/location services.")
                }
            }.addOnFailureListener { ex ->
                cb(null, "Failed to fetch location: ${ex.localizedMessage ?: ex.message}")
            }
    } catch (se: SecurityException) {
        cb(null, "Location permission missing.")
    } catch (t: Throwable) {
        cb(null, "Error: ${t.localizedMessage ?: t.message}")
    }
}

/** Haversine in metres */
private fun haversine(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val R = 6371000.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2.0) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2.0)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return R * c
}

/** Open Google Maps navigation; falls back to geo if Maps not installed. */
private fun openNavigationInMaps(context: Context, lat: Double, lng: Double, label: String) {
    val gmmIntentUri = Uri.parse("google.navigation:q=$lat,$lng&mode=d")
    val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply { setPackage("com.google.android.apps.maps") }
    if (mapIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(mapIntent)
    } else {
        val geo = Uri.parse("geo:$lat,$lng?q=${Uri.encode(label)}")
        context.startActivity(Intent(Intent.ACTION_VIEW, geo))
    }
}