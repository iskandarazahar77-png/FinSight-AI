package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.location.LocationManager


@Composable
fun TestLocationScreen() {

    val context = LocalContext.current


    var locationText by remember {
        mutableStateOf("Location not detected")
    }


    val locationManager = remember {
        LocationManager(context)
    }


    // Permission request launcher
    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {

                locationManager.getCurrentLocation { lat, lng ->

                    locationText =
                        "Latitude: $lat\nLongitude: $lng"
                }

            } else {

                locationText =
                    "Location permission denied"
            }
        }



    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center
    ) {


        Text(
            text = locationText
        )


        Spacer(
            modifier =
                Modifier.height(20.dp)
        )


        Button(

            onClick = {


                val permission =
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )


                if (
                    permission ==
                    PackageManager.PERMISSION_GRANTED
                ) {


                    locationManager.getCurrentLocation { lat, lng ->

                        locationText =
                            "Latitude: $lat\nLongitude: $lng"
                    }


                } else {


                    permissionLauncher.launch(
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )

                }

            }

        ) {


            Text(
                "Get Location"
            )

        }

    }
}