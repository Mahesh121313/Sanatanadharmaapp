package com.srirudra.astrorudra.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KundaliInputScreen(
    // fully-qualified type to avoid ambiguous references / inference errors
    onGenerate: (com.srirudra.astrorudra.network.KundaliRequest) -> Unit
) {
    val ctx = LocalContext.current
    val calendar = Calendar.getInstance()

    // state
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }   // YYYY-MM-DD
    var time by remember { mutableStateOf("") }  // HH:MM:SS

    // Date & Time pickers
    val datePicker = DatePickerDialog(
        ctx,
        { _, year, month, dayOfMonth ->
            dob = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    val timePicker = TimePickerDialog(
        ctx,
        { _, hourOfDay, minute ->
            time = String.format(Locale.US, "%02d:%02d:00", hourOfDay, minute)
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true
    )

    val canGenerate = firstName.isNotBlank() && lastName.isNotBlank() && dob.isNotBlank() && time.isNotBlank()

    // Dark background gradient
    val bgGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF00223A), // very dark blue
            Color(0xFF052B45)
        )
    )

    // Outline text field colors — use safe params for your Compose version
    val tfColors = TextFieldDefaults.outlinedTextFieldColors(
        containerColor = Color.White,
        focusedBorderColor = Color.White,
        unfocusedBorderColor = Color.White.copy(alpha = 0.9f),
        cursorColor = Color.Black
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgGradient),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .clip(RoundedCornerShape(16.dp)),
            color = Color(0x22000000),
            tonalElevation = 6.dp,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Heading (white)
                Text(
                    text = "Enter birth details",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )

                // First name
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text("First Name", color = Color.White) },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "First name",
                            tint = Color(0xFF0B3A67)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = tfColors,
                    textStyle = TextStyle(color = Color.Black),
                    placeholder = { Text("First Name", color = Color.Black.copy(alpha = 0.35f)) }
                )

                // Last name
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text("Last Name", color = Color.White) },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Last name",
                            tint = Color(0xFF0B3A67)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = tfColors,
                    textStyle = TextStyle(color = Color.Black),
                    placeholder = { Text("Last Name", color = Color.Black.copy(alpha = 0.35f)) }
                )

                // DOB
                OutlinedTextField(
                    value = dob,
                    onValueChange = { dob = it },
                    label = { Text("Date of Birth (YYYY-MM-DD)", color = Color.White) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { datePicker.show() },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Pick date",
                            tint = Color(0xFF0B3A67),
                            modifier = Modifier.clickable { datePicker.show() }
                        )
                    },
                    colors = tfColors,
                    textStyle = TextStyle(color = Color.Black),
                    placeholder = { Text("YYYY-MM-DD", color = Color.Black.copy(alpha = 0.35f)) }
                )

                // Time
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Time of Birth (HH:MM:SS)", color = Color.White) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { timePicker.show() },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = "Pick time",
                            tint = Color(0xFF0B3A67),
                            modifier = Modifier.clickable { timePicker.show() }
                        )
                    },
                    colors = tfColors,
                    textStyle = TextStyle(color = Color.Black),
                    placeholder = { Text("HH:MM:SS", color = Color.Black.copy(alpha = 0.35f)) }
                )

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = {
                        onGenerate(
                            com.srirudra.astrorudra.network.KundaliRequest(
                                firstName = firstName,
                                lastName = lastName,
                                dob = dob,
                                time = time,
                                lat = 17.5033,
                                lon = 78.4221
                            )
                        )
                    },
                    enabled = canGenerate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F6FEB))
                ) {
                    Text(text = "Generate Kundali", color = Color.White)
                }
            }
        }
    }
}