package com.example.jsonlab9

data class Artist(
    val name: String,
    val country: String
)

data class Track(
    val id: Int,
    val title: String,
    val durationSec: Int,
    val explicit: Boolean,
    val artist: Artist?, // Nullable для поддержки null/отсутствующего исполнителя
    val tags: List<String>
)
