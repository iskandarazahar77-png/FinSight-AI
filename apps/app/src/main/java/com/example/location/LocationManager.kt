package com.example.location

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.*

class LocationManager(
    private val context: Context
) {

    private val fusedLocationClient =
        LocationServices
            .getFusedLocationProviderClient(context)


    @SuppressLint("MissingPermission")
    fun getCurrentLocation(
        onResult: (
            latitude: Double,
            longitude: Double
        ) -> Unit
    ) {

        fusedLocationClient
            .lastLocation
            .addOnSuccessListener { location ->

                if (location != null) {

                    onResult(
                        location.latitude,
                        location.longitude
                    )

                }

            }
    }
}