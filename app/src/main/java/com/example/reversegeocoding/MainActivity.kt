package com.example.reversegeocoding

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.reversegeocoding.ui.theme.ReverseGeocodingTheme
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*

// BITS Pilani Colors
val BitsBlue = Color(0xFF003366)
val BitsBackground = Color(0xFFF4F7F9)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ReverseGeocodingTheme {
                Scaffold(
                    topBar = { Header() },
                    bottomBar = { Footer() },
                    containerColor = BitsBackground
                ) { innerPadding ->
                    ReverseGeocodeScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun Header() {
    Column(
        modifier = Modifier.fillMaxWidth().background(BitsBlue).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("BITS PILANI", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text("SDPD: Reverse Geocoding Demo", color = Color.White.copy(0.8f), fontSize = 12.sp)
    }
}

@Composable
fun Footer() {
    Surface(modifier = Modifier.fillMaxWidth(), color = Color.White, shadowElevation = 8.dp) {
        Text(
            "Developed by SDPD Faculty Team",
            modifier = Modifier.padding(12.dp),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            color = BitsBlue
        )
    }
}

@Composable
fun ReverseGeocodeScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope() // Needed for background tasks
    val fusedClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    // UI States
    var addressText by remember { mutableStateOf("Press the button to find address") }
    var latLngText by remember { mutableStateOf("---") }
    var isSearching by remember { mutableStateOf(false) }

    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasPermission = it }

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Address Finder", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = BitsBlue)
        Text("Converting Coordinates to Landmarks", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 24.dp))

        // Data Display Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("CURRENT COORDINATES", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Text(latLngText, fontSize = 16.sp, color = BitsBlue, fontWeight = FontWeight.Bold)

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                Text("HUMAN-READABLE ADDRESS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                if (isSearching) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = BitsBlue)
                } else {
                    Text(addressText, fontSize = 18.sp, color = BitsBlue, fontWeight = FontWeight.Medium)
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = {
                if (hasPermission) {
                    isSearching = true
                    fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                        .addOnSuccessListener { location ->
                            if (location != null) {
                                latLngText = "${location.latitude}, ${location.longitude}"

                                // Geocoding is a network call, so we MUST use a Coroutine (Background thread)
                                scope.launch(Dispatchers.IO) {
                                    val geocoder = Geocoder(context, Locale.getDefault())
                                    try {
                                        val results = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                                        val resultAddress = results?.firstOrNull()?.getAddressLine(0) ?: "Address Not Found"

                                        // Switch back to Main thread to update the UI
                                        addressText = resultAddress
                                    } catch (e: Exception) {
                                        addressText = "Service Error: Check Internet"
                                    } finally {
                                        isSearching = false
                                    }
                                }
                            }
                        }
                } else {
                    launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }
            },
            modifier = Modifier.fillMaxWidth(0.7f).height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BitsBlue)
        ) {
            Text("GET CURRENT ADDRESS", fontWeight = FontWeight.Bold)
        }
    }
}