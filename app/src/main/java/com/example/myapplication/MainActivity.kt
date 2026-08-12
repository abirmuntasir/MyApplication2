//package com.example.myapplication
//
//import android.Manifest
//import android.content.Intent
//import android.content.pm.PackageManager
//import android.location.Location
//import android.os.Bundle
//import android.widget.TextView
//import android.widget.Toast
//import androidx.appcompat.app.AppCompatActivity
//import androidx.core.app.ActivityCompat
//import androidx.core.content.ContextCompat
//import androidx.drawerlayout.widget.DrawerLayout
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.example.myapplication.adapter.FriendAdapter
//import com.example.myapplication.model.FriendModel
//import com.google.android.gms.location.FusedLocationProviderClient
//import com.google.android.gms.location.LocationServices
//import com.google.android.material.appbar.MaterialToolbar
//import com.google.android.material.navigation.NavigationView
//import com.google.firebase.auth.FirebaseAuth
//import com.google.firebase.firestore.FirebaseFirestore
//
//class MainActivity : AppCompatActivity() {
//
//    private lateinit var fusedLocationClient:
//            FusedLocationProviderClient
//
//    private lateinit var drawerLayout: DrawerLayout
//    private lateinit var toolbar: MaterialToolbar
//    private lateinit var navigationView: NavigationView
//
//    private lateinit var auth: FirebaseAuth
//    private lateinit var firestore: FirebaseFirestore
//
//    private lateinit var recyclerHomeFriends: RecyclerView
//
//    private val homeFriendList =
//        ArrayList<FriendModel>()
//
//    companion object {
//
//        private const val LOCATION_PERMISSION_REQUEST_CODE = 100
//    }
//
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//
//        super.onCreate(savedInstanceState)
//
//        setContentView(R.layout.activity_main)
//
//
//        // =========================================
//        // Initialize Views
//        // =========================================
//
//        drawerLayout =
//            findViewById(R.id.drawerLayout)
//
//        toolbar =
//            findViewById(R.id.toolbar)
//
//        navigationView =
//            findViewById(R.id.navigationView)
//
//        recyclerHomeFriends =
//            findViewById(R.id.recyclerHomeFriends)
//
//
//        // =========================================
//        // Firebase
//        // =========================================
//
//        auth =
//            FirebaseAuth.getInstance()
//
//        firestore =
//            FirebaseFirestore.getInstance()
//
//
//        // =========================================
//        // Location Client
//        // =========================================
//
//        fusedLocationClient =
//            LocationServices
//                .getFusedLocationProviderClient(this)
//
//
//        // =========================================
//        // RecyclerView
//        // =========================================
//
//        recyclerHomeFriends.layoutManager =
//            LinearLayoutManager(this)
//
//
//        // =========================================
//        // Open Drawer
//        // =========================================
//
//        toolbar.setNavigationOnClickListener {
//
//            drawerLayout.openDrawer(navigationView)
//        }
//
//
//        // =========================================
//        // Drawer Header
//        // =========================================
//
//        val headerView =
//            navigationView.getHeaderView(0)
//
//        val tvUserName =
//            headerView.findViewById<TextView>(
//                R.id.tvUserName
//            )
//
//        val tvUserId =
//            headerView.findViewById<TextView>(
//                R.id.tvUserId
//            )
//
//
//        // =========================================
//        // Current User
//        // =========================================
//
//        val currentUser =
//            auth.currentUser
//
//        if (currentUser != null) {
//
//            val uid =
//                currentUser.uid
//
//            tvUserId.text =
//                "User ID: $uid"
//
//            firestore
//                .collection("users")
//                .document(uid)
//                .get()
//                .addOnSuccessListener { document ->
//
//                    if (document.exists()) {
//
//                        val name =
//                            document.getString("name")
//
//                        tvUserName.text =
//                            name ?: "User"
//
//                    } else {
//
//                        tvUserName.text =
//                            "User"
//                    }
//                }
//                .addOnFailureListener {
//
//                    tvUserName.text =
//                        "User"
//                }
//
//        } else {
//
//            tvUserName.text =
//                "User"
//
//            tvUserId.text =
//                "User ID: Not logged in"
//        }
//
//
//        // =========================================
//        // Load Home Friends
//        // =========================================
//
//        loadHomeFriends()
//
//
//        // =========================================
//        // Request Location Permission
//        // =========================================
//
//        requestLocationPermission()
//
//
//        // =========================================
//        // Drawer Menu
//        // =========================================
//
//        navigationView.setNavigationItemSelectedListener { item ->
//
//            when (item.itemId) {
//
//                // ---------------------------------
//                // Home
//                // ---------------------------------
//
//                R.id.nav_home -> {
//
//                    // Already on Home
//                }
//
//
//                // ---------------------------------
//                // Friends
//                // ---------------------------------
//
//                R.id.nav_friends -> {
//
//                    val intent =
//                        Intent(
//                            this,
//                            FriendsActivity::class.java
//                        )
//
//                    startActivity(intent)
//                }
//
//
//                // ---------------------------------
//                // My Location
//                // ---------------------------------
//
//                R.id.nav_my_location -> {
//
//                    val intent =
//                        Intent(
//                            this,
//                            LocationActivity::class.java
//                        )
//
//                    startActivity(intent)
//                }
//
//
//                // ---------------------------------
//                // Settings
//                // ---------------------------------
//
//                R.id.nav_settings -> {
//
//                    Toast.makeText(
//                        this,
//                        "Settings will be added later",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                }
//
//
//                // ---------------------------------
//                // Logout
//                // ---------------------------------
//
//                R.id.nav_logout -> {
//
//                    auth.signOut()
//
//                    Toast.makeText(
//                        this,
//                        "Logged out successfully",
//                        Toast.LENGTH_SHORT
//                    ).show()
//
//                    val intent =
//                        Intent(
//                            this,
//                            LoginActivity::class.java
//                        )
//
//                    intent.flags =
//                        Intent.FLAG_ACTIVITY_NEW_TASK or
//                                Intent.FLAG_ACTIVITY_CLEAR_TASK
//
//                    startActivity(intent)
//
//                    finish()
//                }
//            }
//
//            drawerLayout.closeDrawers()
//
//            true
//        }
//    }
//
//
//    // =====================================================
//    // Request Location Permission
//    // =====================================================
//
//    private fun requestLocationPermission() {
//
//        val fineLocationPermission =
//            ContextCompat.checkSelfPermission(
//                this,
//                Manifest.permission.ACCESS_FINE_LOCATION
//            )
//
//        val coarseLocationPermission =
//            ContextCompat.checkSelfPermission(
//                this,
//                Manifest.permission.ACCESS_COARSE_LOCATION
//            )
//
//        if (
//            fineLocationPermission !=
//            PackageManager.PERMISSION_GRANTED &&
//            coarseLocationPermission !=
//            PackageManager.PERMISSION_GRANTED
//        ) {
//
//            ActivityCompat.requestPermissions(
//                this,
//                arrayOf(
//                    Manifest.permission.ACCESS_FINE_LOCATION,
//                    Manifest.permission.ACCESS_COARSE_LOCATION
//                ),
//                LOCATION_PERMISSION_REQUEST_CODE
//            )
//
//        } else {
//
//            getCurrentLocation()
//        }
//    }
//
//
//    // =====================================================
//    // Permission Result
//    // =====================================================
//
//    override fun onRequestPermissionsResult(
//        requestCode: Int,
//        permissions: Array<out String>,
//        grantResults: IntArray
//    ) {
//
//        super.onRequestPermissionsResult(
//            requestCode,
//            permissions,
//            grantResults
//        )
//
//        if (
//            requestCode ==
//            LOCATION_PERMISSION_REQUEST_CODE
//        ) {
//
//            if (
//                grantResults.isNotEmpty() &&
//                (
//                        grantResults[0] ==
//                                PackageManager.PERMISSION_GRANTED ||
//                                (
//                                        grantResults.size > 1 &&
//                                                grantResults[1] ==
//                                                PackageManager.PERMISSION_GRANTED
//                                        )
//                        )
//            ) {
//
//                getCurrentLocation()
//
//            } else {
//
//                Toast.makeText(
//                    this,
//                    "Location permission is required",
//                    Toast.LENGTH_LONG
//                ).show()
//            }
//        }
//    }
//
//
//    // =====================================================
//    // Get Current Location
//    // =====================================================
//
//    private fun getCurrentLocation() {
//
//        if (
//            ActivityCompat.checkSelfPermission(
//                this,
//                Manifest.permission.ACCESS_FINE_LOCATION
//            ) != PackageManager.PERMISSION_GRANTED &&
//            ActivityCompat.checkSelfPermission(
//                this,
//                Manifest.permission.ACCESS_COARSE_LOCATION
//            ) != PackageManager.PERMISSION_GRANTED
//        ) {
//
//            return
//        }
//
//        fusedLocationClient
//            .lastLocation
//            .addOnSuccessListener { location: Location? ->
//
//                if (location != null) {
//
//                    saveLocationToFirestore(
//                        location.latitude,
//                        location.longitude
//                    )
//
//                } else {
//
//                    Toast.makeText(
//                        this,
//                        "Unable to get current location",
//                        Toast.LENGTH_LONG
//                    ).show()
//                }
//            }
//    }
//
//
//    // =====================================================
//    // Save Location
//    // =====================================================
//
//    private fun saveLocationToFirestore(
//        latitude: Double,
//        longitude: Double
//    ) {
//
//        val currentUser =
//            auth.currentUser
//
//        if (currentUser == null) {
//            return
//        }
//
//        val uid =
//            currentUser.uid
//
//        val locationData: Map<String, Any> =
//            mapOf(
//                "latitude" to latitude,
//                "longitude" to longitude
//            )
//
//        firestore
//            .collection("users")
//            .document(uid)
//            .update(locationData)
//            .addOnSuccessListener {
//
//                loadHomeFriends()
//            }
//    }
//
//
//    // =====================================================
//    // Load All Users
//    // =====================================================
//
//    private fun loadHomeFriends() {
//
//        firestore
//            .collection("users")
//            .get()
//            .addOnSuccessListener { result ->
//
//                homeFriendList.clear()
//
//                for (document in result) {
//
//                    val uid =
//                        document.id
//
//                    val name =
//                        document.getString("name")
//                            ?: "Unknown"
//
//                    val latitude =
//                        document.getDouble("latitude")
//                            ?: 0.0
//
//                    val longitude =
//                        document.getDouble("longitude")
//                            ?: 0.0
//
//                    homeFriendList.add(
//                        FriendModel(
//                            uid = uid,
//                            name = name,
//                            latitude = latitude,
//                            longitude = longitude
//                        )
//                    )
//                }
//
//
//                val adapter =
//                    FriendAdapter(
//                        homeFriendList
//                    ) { friend ->
//
//                        Toast.makeText(
//                            this,
//                            "${friend.name}\n" +
//                                    "Latitude: ${friend.latitude}\n" +
//                                    "Longitude: ${friend.longitude}",
//                            Toast.LENGTH_LONG
//                        ).show()
//                    }
//
//                recyclerHomeFriends.adapter =
//                    adapter
//            }
//            .addOnFailureListener { exception ->
//
//                Toast.makeText(
//                    this,
//                    "Failed to load users: ${exception.message}",
//                    Toast.LENGTH_LONG
//                ).show()
//            }
//    }
//}

package com.example.myapplication

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.adapter.FriendAdapter
import com.example.myapplication.model.FriendModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var toolbar: MaterialToolbar
    private lateinit var navigationView: NavigationView

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    private lateinit var recyclerHomeFriends: RecyclerView

    private val homeFriendList = ArrayList<FriendModel>()

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // =========================================
        // Initialize Views
        // =========================================
        drawerLayout = findViewById(R.id.drawerLayout)
        toolbar = findViewById(R.id.toolbar)
        navigationView = findViewById(R.id.navigationView)
        recyclerHomeFriends = findViewById(R.id.recyclerHomeFriends)

        // =========================================
        // Firebase
        // =========================================
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // =========================================
        // Location Client
        // =========================================
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // =========================================
        // RecyclerView
        // =========================================
        recyclerHomeFriends.layoutManager = LinearLayoutManager(this)

        // =========================================
        // Open Drawer
        // =========================================
        toolbar.setNavigationOnClickListener {
            drawerLayout.openDrawer(navigationView)
        }

        // =========================================
        // Drawer Header
        // =========================================
        val headerView = navigationView.getHeaderView(0)
        val tvUserName = headerView.findViewById<TextView>(R.id.tvUserName)
        val tvUserId = headerView.findViewById<TextView>(R.id.tvUserId)

        // =========================================
        // Current User
        // =========================================
        val currentUser = auth.currentUser

        if (currentUser != null) {
            val uid = currentUser.uid
            tvUserId.text = "User ID: $uid"

            firestore.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val name = document.getString("name")
                        tvUserName.text = name ?: "User"
                    } else {
                        tvUserName.text = "User"
                    }
                }
                .addOnFailureListener {
                    tvUserName.text = "User"
                }

        } else {
            tvUserName.text = "User"
            tvUserId.text = "User ID: Not logged in"
        }

        // =========================================
        // Load Home Friends
        // =========================================
        loadHomeFriends()

        // =========================================
        // Request Location Permission
        // =========================================
        requestLocationPermission()

        // =========================================
        // Drawer Menu
        // =========================================
        navigationView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    // Already on Home
                }

                R.id.nav_friends -> {
                    val intent = Intent(this, FriendsActivity::class.java)
                    startActivity(intent)
                }

                R.id.nav_my_location -> {
                    val intent = Intent(this, LocationActivity::class.java)
                    startActivity(intent)
                }

                R.id.nav_settings -> {
                    Toast.makeText(
                        this,
                        "Settings will be added later",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                R.id.nav_logout -> {
                    auth.signOut()
                    Toast.makeText(
                        this,
                        "Logged out successfully",
                        Toast.LENGTH_SHORT
                    ).show()

                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
            }

            drawerLayout.closeDrawers()
            true
        }
    }

    // =====================================================
    // Request Location Permission
    // =====================================================
    private fun requestLocationPermission() {
        val fineLocationPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        val coarseLocationPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (
            fineLocationPermission != PackageManager.PERMISSION_GRANTED &&
            coarseLocationPermission != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        } else {
            getCurrentLocation()
        }
    }

    // =====================================================
    // Permission Result
    // =====================================================
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (
                grantResults.isNotEmpty() &&
                (
                        grantResults[0] == PackageManager.PERMISSION_GRANTED ||
                                (grantResults.size > 1 && grantResults[1] == PackageManager.PERMISSION_GRANTED)
                        )
            ) {
                getCurrentLocation()
            } else {
                Toast.makeText(
                    this,
                    "Location permission is required",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // =====================================================
    // Get Current Location
    // =====================================================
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

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    saveLocationToFirestore(
                        location.latitude,
                        location.longitude
                    )
                } else {
                    Toast.makeText(
                        this,
                        "Unable to get current location",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    // =====================================================
    // Save Location
    // =====================================================
    private fun saveLocationToFirestore(
        latitude: Double,
        longitude: Double
    ) {
        val currentUser = auth.currentUser ?: return
        val uid = currentUser.uid

        val locationData: Map<String, Any> = mapOf(
            "latitude" to latitude,
            "longitude" to longitude
        )

        firestore.collection("users")
            .document(uid)
            .update(locationData)
            .addOnSuccessListener {
                loadHomeFriends()
            }
    }

    // =====================================================
    // Load All Users
    // =====================================================
    private fun loadHomeFriends() {
        firestore.collection("users")
            .get()
            .addOnSuccessListener { result ->
                homeFriendList.clear()

                for (document in result) {
                    val uid = document.id
                    val name = document.getString("name") ?: "Unknown"
                    val latitude = document.getDouble("latitude") ?: 0.0
                    val longitude = document.getDouble("longitude") ?: 0.0

                    homeFriendList.add(
                        FriendModel(
                            uid = uid,
                            name = name,
                            latitude = latitude,
                            longitude = longitude
                        )
                    )
                }

                // Adapter-এ ক্লিক করলে Google Maps ওপেন করার ফাংশন যুক্ত করা হয়েছে
                val adapter = FriendAdapter(homeFriendList) { friend ->
                    openLocationInMap(friend)
                }

                recyclerHomeFriends.adapter = adapter
            }
            .addOnFailureListener { exception ->
                Toast.makeText(
                    this,
                    "Failed to load users: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // =====================================================
    // Open Friend's Location in Google Maps / Browser
    // =====================================================
//    private fun openLocationInMap(friend: FriendModel) {
//        val latitude = friend.latitude
//        val longitude = friend.longitude
//        val friendName = Uri.encode(friend.name)
//
//        // Google Maps Uri setup
//        val mapUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($friendName)")
//
//        val mapIntent = Intent(Intent.ACTION_VIEW, mapUri).apply {
//            setPackage("com.google.android.apps.maps")
//        }
//
//        try {
//            // Google Maps অ্যাপ দিয়ে ওপেন করা
//            startActivity(mapIntent)
//        } catch (e: Exception) {
//            // Google Maps অ্যাপ না থাকলে ব্রাউজারে গুগল ম্যাপস ওপেন হবে
//            val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$latitude,$longitude")
//            val webIntent = Intent(Intent.ACTION_VIEW, webUri)
//
//            try {
//                startActivity(webIntent)
//            } catch (ex: Exception) {
//                Toast.makeText(this, "Could not open map", Toast.LENGTH_SHORT).show()
//            }
//        }
//    }

    private fun openLocationInMap(friend: FriendModel) {
        val intent = Intent(this, MapActivity::class.java).apply {
            putExtra("EXTRA_NAME", friend.name)
            putExtra("EXTRA_LATITUDE", friend.latitude)
            putExtra("EXTRA_LONGITUDE", friend.longitude)
        }
        startActivity(intent)
    }
}

