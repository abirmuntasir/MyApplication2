//package com.example.myapplication.adapter
//
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.Button
//import android.widget.TextView
//import androidx.recyclerview.widget.RecyclerView
//import com.example.myapplication.R
//import com.example.myapplication.model.FriendModel
//
//class FriendAdapter(
//    private val friendList: List<FriendModel>,
//    private val onViewLocationClick: (FriendModel) -> Unit
//) : RecyclerView.Adapter<FriendAdapter.FriendViewHolder>() {
//
//    class FriendViewHolder(itemView: View) :
//        RecyclerView.ViewHolder(itemView) {
//
//        val tvFriendName: TextView =
//            itemView.findViewById(R.id.tvFriendName)
//
//        val tvFriendLocation: TextView =
//            itemView.findViewById(R.id.tvFriendLocation)
//
//        val btnViewLocation: Button =
//            itemView.findViewById(R.id.btnViewLocation)
//    }
//
//    override fun onCreateViewHolder(
//        parent: ViewGroup,
//        viewType: Int
//    ): FriendViewHolder {
//
//        val view = LayoutInflater.from(parent.context)
//            .inflate(
//                R.layout.item_friend,
//                parent,
//                false
//            )
//
//        return FriendViewHolder(view)
//    }
//
//    override fun onBindViewHolder(
//        holder: FriendViewHolder,
//        position: Int
//    ) {
//
//        val friend = friendList[position]
//
//        holder.tvFriendName.text =
//            friend.name
//
//        holder.tvFriendLocation.text =
//            "Location: ${friend.latitude}, ${friend.longitude}"
//
//        holder.btnViewLocation.setOnClickListener {
//
//            onViewLocationClick(friend)
//        }
//    }
//
//    override fun getItemCount(): Int {
//
//        return friendList.size
//    }
//}


package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.model.FriendModel

class FriendAdapter(
    private val friendList: List<FriendModel>,
    private val onViewLocationClick: (FriendModel) -> Unit
) : RecyclerView.Adapter<FriendAdapter.FriendViewHolder>() {

    class FriendViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvFriendName: TextView = itemView.findViewById(R.id.tvFriendName)
        val tvFriendLocation: TextView = itemView.findViewById(R.id.tvFriendLocation)
        val btnViewLocation: Button = itemView.findViewById(R.id.btnViewLocation)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FriendViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_friend, parent, false)
        return FriendViewHolder(view)
    }

    override fun onBindViewHolder(holder: FriendViewHolder, position: Int) {
        val friend = friendList[position]

        holder.tvFriendName.text = friend.name
        holder.tvFriendLocation.text = "Location: ${friend.latitude}, ${friend.longitude}"

        holder.btnViewLocation.setOnClickListener {
            onViewLocationClick(friend)
        }
    }

    override fun getItemCount(): Int = friendList.size
}