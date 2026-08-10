package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.location.Location
import com.google.android.gms.location.LocationServices


class MainActivity : AppCompatActivity() {
    private lateinit var fusedLocationClient:
            com.google.android.gms.location.FusedLocationProviderClient
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var toolbar: MaterialToolbar
    private lateinit var navigationView: NavigationView
    private lateinit var auth: FirebaseAuth

    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        drawerLayout = findViewById(R.id.drawerLayout)
        toolbar = findViewById(R.id.toolbar)
        navigationView = findViewById(R.id.navigationView)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
        fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(this)

        // Open drawer
        toolbar.setNavigationOnClickListener {
            drawerLayout.openDrawer(navigationView)
        }

        // Show Firebase User ID
        val headerView = navigationView.getHeaderView(0)

        val tvUserName =
            headerView.findViewById<TextView>(R.id.tvUserName)

        val tvUserId =
            headerView.findViewById<TextView>(R.id.tvUserId)

        val currentUser = auth.currentUser

        if (currentUser != null) {

            val uid = currentUser.uid

            // Firebase UID দেখানো
            tvUserId.text = "User ID: $uid"

            // Firestore থেকে User Name নেওয়া
            firestore
                .collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener { document ->

                    if (document.exists()) {

                        val name =
                            document.getString("name")

                        tvUserName.text =
                            name ?: "User"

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

        // Drawer menu click
        navigationView.setNavigationItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_home -> {
                    // Home
                }

                R.id.nav_friends -> {

                    val intent = Intent(
                        this,
                        FriendsActivity::class.java
                    )

                    startActivity(intent)
                }

                R.id.nav_my_location -> {
                    // My Location
                }

                R.id.nav_settings -> {
                    // Settings
                }

                R.id.nav_logout -> {

                    // Firebase logout
                    auth.signOut()

                    Toast.makeText(
                        this,
                        "Logged out successfully",
                        Toast.LENGTH_SHORT
                    ).show()

                    // Login page
                    val intent = Intent(
                        this,
                        LoginActivity::class.java
                    )

                    // Home page-এ back করে যেতে না দেওয়ার জন্য
                    intent.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TASK

                    startActivity(intent)

                    finish()
                }
            }

            drawerLayout.closeDrawers()

            true
        }

    }

}