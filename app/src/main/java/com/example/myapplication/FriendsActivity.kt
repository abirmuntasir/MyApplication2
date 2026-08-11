package com.example.myapplication

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.adapter.FriendAdapter
import com.example.myapplication.model.FriendModel
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class FriendsActivity : AppCompatActivity() {

    private lateinit var toolbarFriends: MaterialToolbar
    private lateinit var recyclerFriends: RecyclerView

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    private val friendList =
        ArrayList<FriendModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_friends)

        // -----------------------------
        // Initialize Views
        // -----------------------------

        toolbarFriends =
            findViewById(R.id.toolbarFriends)

        recyclerFriends =
            findViewById(R.id.recyclerFriends)

        // -----------------------------
        // Firebase
        // -----------------------------

        auth =
            FirebaseAuth.getInstance()

        firestore =
            FirebaseFirestore.getInstance()

        // -----------------------------
        // RecyclerView
        // -----------------------------

        recyclerFriends.layoutManager =
            LinearLayoutManager(this)

        // -----------------------------
        // Back Button
        // -----------------------------

        toolbarFriends.setNavigationOnClickListener {

            finish()
        }

        // -----------------------------
        // Load All Users
        // -----------------------------

        loadAllUsers()
    }


    private fun loadAllUsers() {

        val currentUser =
            auth.currentUser

        // User login করা আছে কিনা
        if (currentUser == null) {

            Toast.makeText(
                this,
                "Please login first",
                Toast.LENGTH_SHORT
            ).show()

            finish()

            return
        }

        // -----------------------------
        // Get users from Firestore
        // -----------------------------

        firestore
            .collection("users")
            .get()
            .addOnSuccessListener { result ->

                friendList.clear()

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

                    // Create FriendModel
                    val friend =
                        FriendModel(
                            uid = uid,
                            name = name,
                            latitude = latitude,
                            longitude = longitude
                        )

                    friendList.add(friend)
                }

                // -----------------------------
                // Create Adapter
                // -----------------------------

                val adapter =
                    FriendAdapter(
                        friendList
                    ) { friend ->

                        Toast.makeText(
                            this,
                            "${friend.name}\n" +
                                    "Latitude: ${friend.latitude}\n" +
                                    "Longitude: ${friend.longitude}",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                recyclerFriends.adapter =
                    adapter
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