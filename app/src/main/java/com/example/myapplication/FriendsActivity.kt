package com.example.myapplication

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.adapter.FriendAdapter
import com.example.myapplication.model.FriendModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class FriendsActivity : AppCompatActivity() {

    private lateinit var recyclerFriends: RecyclerView

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    private val friendList = ArrayList<FriendModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_friends)

        recyclerFriends =
            findViewById(R.id.recyclerFriends)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        recyclerFriends.layoutManager =
            LinearLayoutManager(this)

        loadAllUsers()
    }

    private fun loadAllUsers() {

        val currentUser = auth.currentUser

        if (currentUser == null) {

            Toast.makeText(
                this,
                "Please login first",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val currentUserUid = currentUser.uid

        firestore
            .collection("users")
            .get()
            .addOnSuccessListener { result ->

                friendList.clear()

                for (document in result) {

                    val uid = document.id

                    // নিজের account বাদ দেওয়া
                    if (uid == currentUserUid) {
                        continue
                    }

                    val name =
                        document.getString("name") ?: "Unknown"

                    val latitude =
                        document.getDouble("latitude") ?: 0.0

                    val longitude =
                        document.getDouble("longitude") ?: 0.0

                    val friend = FriendModel(
                        uid = uid,
                        name = name,
                        latitude = latitude,
                        longitude = longitude
                    )

                    friendList.add(friend)
                }

                val adapter = FriendAdapter(
                    friendList
                ) { friend ->

                    Toast.makeText(
                        this,
                        "Selected: ${friend.name}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                recyclerFriends.adapter = adapter
            }
            .addOnFailureListener { exception ->

                Toast.makeText(
                    this,
                    "Error: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}