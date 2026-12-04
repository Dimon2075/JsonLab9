package com.example.jsonlab9

import org.json.JSONArray
import org.json.JSONObject

object TrackJsonParser {

    fun parseTracks(jsonText: String): List<Track> {
        val root = JSONObject(jsonText)
        val tracksArray = root.getJSONArray("tracks")
        val list = mutableListOf<Track>()

        for (i in 0 until tracksArray.length()) {
            val item = tracksArray.getJSONObject(i)

            // Безопасная обработка null или отсутствующего объекта artist
            val artistObj = item.optJSONObject("artist")
            val artist = if (artistObj != null && !item.isNull("artist")) {
                Artist(
                    name = artistObj.optString("name", "Неизвестен"),
                    country = artistObj.optString("country", "—")
                )
            } else {
                null
            }

            val tagsArray = item.optJSONArray("tags")
            val tags = mutableListOf<String>()
            if (tagsArray != null) {
                for (j in 0 until tagsArray.length()) {
                    tags.add(tagsArray.optString(j))
                }
            }

            list.add(
                Track(
                    id = item.optInt("id", i + 1),
                    title = item.optString("title", "Без названия"),
                    durationSec = item.optInt("durationSec", 0),
                    explicit = item.optBoolean("explicit", false),
                    artist = artist,
                    tags = tags
                )
            )
        }
        return list
    }

    fun serializeTracks(tracks: List<Track>): String {
        val array = JSONArray()
        for (track in tracks) {
            val obj = JSONObject().apply {
                put("id", track.id)
                put("title", track.title)
                put("durationSec", track.durationSec)
                put("explicit", track.explicit)
                if (track.artist != null) {
                    put("artist", JSONObject().apply {
                        put("name", track.artist.name)
                        put("country", track.artist.country)
                    })
                } else {
                    put("artist", JSONObject.NULL)
                }
                put("tags", JSONArray(track.tags))
            }
            array.put(obj)
        }
        val root = JSONObject().apply {
            put("tracks", array)
            put("total", tracks.size)
        }
        return root.toString(2)
    }
}
