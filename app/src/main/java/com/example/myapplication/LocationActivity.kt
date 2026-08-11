package com.example.myapplication

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.firestore.FirebaseFirestore

class LocationActivity :
    AppCompatActivity(),
    OnMapReadyCallback {

    private lateinit var googleMap: GoogleMap

    private lateinit var fusedLocationClient:
            FusedLocationProviderClient

    private lateinit var firestore:
            FirebaseFirestore

    companion object {

        private const val LOCATION_PERMISSION_REQUEST_CODE = 200
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_location)

        // =========================================
        // Firebase
        // =========================================

        firestore =
            FirebaseFirestore.getInstance()


        // =========================================
        // Location Client
        // =========================================

        fusedLocationClient =
            LocationServices
                .getFusedLocationProviderClient(this)


        // =========================================
        // Google Map
        // =========================================

        val mapFragment =
            supportFragmentManager
                .findFragmentById(
                    R.id.map
                ) as SupportMapFragment?

        mapFragment?.getMapAsync(this)
    }


    // =========================================
    // Map Ready
    // =========================================

    override fun onMapReady(map: GoogleMap) {

        googleMap = map

        googleMap.mapType =
            GoogleMap.MAP_TYPE_NORMAL


        // =========================================
        // Location Permission
        // =========================================

        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            requestLocationPermission()

            return
        }


        googleMap.isMyLocationEnabled = true


        // =========================================
        // Get Own Location
        // =========================================

        getCurrentLocation()


        // =========================================
        // Load All Users
        // =========================================

        loadAllUsersOnMap()
    }


    // =========================================
    // Request Permission
    // =========================================

    private fun requestLocationPermission() {

        ActivityCompat.requestPermissions(
            this,
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ),
            LOCATION_PERMISSION_REQUEST_CODE
        )
    }


    // =========================================
    // Permission Result
    // =========================================

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {

        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (
            requestCode ==
            LOCATION_PERMISSION_REQUEST_CODE
        ) {

            if (
                grantResults.isNotEmpty() &&
                (
                        grantResults[0] ==
                                PackageManager.PERMISSION_GRANTED ||
                                (
                                        grantResults.size > 1 &&
                                                grantResults[1] ==
                                                PackageManager.PERMISSION_GRANTED
                                        )
                        )
            ) {

                if (
                    ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED ||
                    ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                ) {

                    googleMap.isMyLocationEnabled = true

                    getCurrentLocation()

                    loadAllUsersOnMap()
                }

            } else {

                Toast.makeText(
                    this,
                    "Location permission is required",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }


    // =========================================
    // Get Current Location
    // =========================================

    private fun getCurrentLocation() {

        if (
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            return
        }


        fusedLocationClient
            .lastLocation
            .addOnSuccessListener { location: Location? ->

                if (location != null) {

                    val currentLocation =
                        LatLng(
                            location.latitude,
                            location.longitude
                        )


                    // =================================
                    // Save Current Location
                    // =================================

                    saveCurrentLocation(
                        location.latitude,
                        location.longitude
                    )


                    // =================================
                    // Move Camera To Own Location
                    // =================================

                    googleMap.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            currentLocation,
                            12f
                        )
                    )

                } else {

                    Toast.makeText(
                        this,
                        "Unable to get current location",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .addOnFailureListener { exception ->

                Toast.makeText(
                    this,
                    "Location error: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }


    // =========================================
    // Save Current Location
    // =========================================

    private fun saveCurrentLocation(
        latitude: Double,
        longitude: Double
    ) {

        val currentUser =
            com.google.firebase.auth.FirebaseAuth
                .getInstance()
                .currentUser

        if (currentUser == null) {

            return
        }

        val uid =
            currentUser.uid


        val locationData: Map<String, Any> =
            mapOf(
                "latitude" to latitude,
                "longitude" to longitude
            )


        firestore
            .collection("users")
            .document(uid)
            .update(locationData)
            .addOnFailureListener {

                // Registration-এর সময় document না থাকলে
                // এখানে কিছু করার দরকার নেই।
            }
    }


    // =========================================
    // Load All Users
    // =========================================

    private fun loadAllUsersOnMap() {

        firestore
            .collection("users")
            .get()
            .addOnSuccessListener { result ->

                for (document in result) {

                    val uid =
                        document.id

                    val name =
                        document.getString("name")
                            ?: "Unknown"

                    val latitude =
                        document.getDouble("latitude")
                            ?: 0.0

                    val longitude =
                        document.getDouble("longitude")
                            ?: 0.0


                    // =================================
                    // Ignore users without location
                    // =================================

                    if (
                        latitude == 0.0 &&
                        longitude == 0.0
                    ) {

                        continue
                    }


                    val userLocation =
                        LatLng(
                            latitude,
                            longitude
                        )


                    // =================================
                    // Add User Marker
                    // =================================

                    googleMap.addMarker(
                        MarkerOptions()
                            .position(userLocation)
                            .title(name)
                            .snippet(
                                "Latitude: $latitude\n" +
                                        "Longitude: $longitude"
                            )
                    )
                }
            }
            .addOnFailureListener { exception ->

                Toast.makeText(
                    this,
                    "Failed to load users: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}