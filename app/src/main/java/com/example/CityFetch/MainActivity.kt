package com.example.CityFetch

import android.annotation.SuppressLint
import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.CityFetch.ui.theme.FuelUpTheme
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices


class MainActivity : ComponentActivity() {
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FuelUpTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HomeScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
    }
}
@SuppressLint("MissingPermission")
@Composable
fun HomeScreen(modifier: Modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center)) {
    var result by remember { mutableStateOf(1) }
    var locationValue by remember {mutableStateOf("")}
    var latitude by remember {mutableStateOf<Double?>(null)}
    var longitude by remember {mutableStateOf<Double?>(null)}
    var latitudetext by remember {mutableStateOf("")}
    var longitudetext by remember {mutableStateOf("")}
    var locationDisplay by remember { mutableStateOf("No location fetched yet") }
    var lastRequestTime by remember { mutableStateOf(0L) }
    var showMap by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val fusedLocationClient = remember{LocationServices.getFusedLocationProviderClient(context)}

    val locationPermissionRequest = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions())
    { permissions ->
        when {
            permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false) -> {
                fusedLocationClient.lastLocation.addOnSuccessListener {
                        location ->
                    if (location != null){
                        latitude = location.latitude
                        longitude = location.longitude
                    }
                    else{
                        latitude = -1.0
                        longitude = -1.0
                    }
                }
            }
            permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION,false)->{

            }
            else ->{
                latitude = latitudetext.toDoubleOrNull()
                longitude = longitudetext.toDoubleOrNull()
            }
        }}

    BackHandler(enabled = showMap) {
        showMap = false
    }

    if (showMap && latitude != null && longitude != null) {
        MapScreen(latitude = latitude!!, longitude = longitude!!)
    } else {
    Column (
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "hello $latitude $longitude"
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Display location information
        Text(
            text = locationDisplay,
            modifier = Modifier.padding(16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = "Latitude") },
            placeholder = { Text(text = "Enter the latitude") },
            leadingIcon = {
                Icon(
                    Icons.Rounded.LocationOn,
                    contentDescription = stringResource(id = R.string.location_desc_string)
                )
            },
            value = latitudetext,
            onValueChange = {
                latitudetext = it
                latitude = latitudetext.toDoubleOrNull()
            },

            )

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = "Longitude") },
            placeholder = { Text(text = "Enter the longitude") },
            leadingIcon = {
                Icon(
                    Icons.Rounded.LocationOn,
                    contentDescription = stringResource(id = R.string.location_desc_string)
                )
            },
            value = longitudetext,
            onValueChange = {
                longitudetext = it
                longitude = longitudetext.toDoubleOrNull()
            },

            )

        Button(onClick = {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastRequestTime < 1000) {
                locationDisplay = "Please wait 1 second between requests"
                return@Button
            }

            if (latitude != null && longitude != null) {
                lastRequestTime = currentTime
                locationDisplay = "Loading..."

                val call = RetrofitInstance.api.reverseGeocode(latitude!!, longitude!!)
                call.enqueue(object : retrofit2.Callback<NominatimResponse> {
                    override fun onResponse(
                        call: retrofit2.Call<NominatimResponse>,
                        response: retrofit2.Response<NominatimResponse>
                    ) {
                        if (response.isSuccessful) {
                            val nominatimResponse = response.body()
                            locationDisplay = nominatimResponse?.displayName ?: "No address found"
                        } else {
                            locationDisplay = "Error: ${response.code()} - ${response.message()}"
                        }
                    }

                    override fun onFailure(call: retrofit2.Call<NominatimResponse>, t: Throwable) {
                        locationDisplay = "Failed: ${t.message}"
                    }
                })
            } else {
                locationDisplay = "Please enter valid coordinates"
            }
        }) {
            Text(stringResource(R.string.search))
        }

        Button(
            onClick = {
                if (latitude != null && longitude != null) {
                    showMap = true
                }
            }
        ) {
            Text("Show on Map")
        }

        Button(
            onClick = {
                locationPermissionRequest.launch(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
                )
            }
        ) {
            Text("Enable Geolocation")
        }
    }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    FuelUpTheme {
        HomeScreen()
    }
}