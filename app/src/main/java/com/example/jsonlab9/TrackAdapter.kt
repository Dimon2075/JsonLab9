package com.example.jsonlab9

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TrackAdapter(private var items: List<Track>) :
    RecyclerView.Adapter<TrackAdapter.TrackVH>() {

    class TrackVH(view: View) : RecyclerView.ViewHolder(view) {
        val text1: TextView = view.findViewById(android.R.id.text1)
        val text2: TextView = view.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrackVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return TrackVH(view)
    }

    override fun onBindViewHolder(holder: TrackVH, position: Int) {
        val track = items[position]
        val artistName = track.artist?.name ?: "Исполнитель не указан"
        holder.text1.text = "${track.title} — $artistName"
        holder.text2.text = "Длительность: ${track.durationSec} сек | Тегов: ${track.tags.size}"
    }

    override fun getItemCount(): Int = items.size

    fun updateList(newList: List<Track>) {
        items = newList
        notifyDataSetChanged()
    }
}
