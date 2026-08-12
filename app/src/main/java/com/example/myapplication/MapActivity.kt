package com.example.myapplication

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MapActivity : AppCompatActivity(), OnMapReadyCallback {

    private var friendName: String = "Friend"
    private var latitude: Double = 0.0
    private var longitude: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        // Intent থেকে ডাটা রিসিভ করা
        friendName = intent.getStringExtra("EXTRA_NAME") ?: "Friend"
        latitude = intent.getDoubleExtra("EXTRA_LATITUDE", 0.0)
        longitude = intent.getDoubleExtra("EXTRA_LONGITUDE", 0.0)

        // MapFragment সেটআপ
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        val friendLocation = LatLng(latitude, longitude)

        // মার্কার (Marker) যোগ করা
        googleMap.addMarker(
            MarkerOptions()
                .position(friendLocation)
                .title(friendName)
        )

        // ক্যামেরা নির্দিষ্ট লোকেশনে জুম করা (Zoom Level 15)
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(friendLocation, 15f))
    }
}