package com.example.jsonlab9

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONException

class MainActivity : AppCompatActivity() {

    private val allTracks = mutableListOf<Track>()
    private lateinit var adapter: TrackAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tvStats = findViewById<TextView>(R.id.tvStats)
        val etFilterDuration = findViewById<EditText>(R.id.etFilterDuration)
        val btnFilter = findViewById<Button>(R.id.btnFilter)
        val btnSort = findViewById<Button>(R.id.btnSort)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)

        val etNewTitle = findViewById<EditText>(R.id.etNewTitle)
        val etNewDuration = findViewById<EditText>(R.id.etNewDuration)
        val etNewArtist = findViewById<EditText>(R.id.etNewArtist)
        val etNewTags = findViewById<EditText>(R.id.etNewTags)
        val btnAdd = findViewById<Button>(R.id.btnAdd)
        val tvJsonOutput = findViewById<TextView>(R.id.tvJsonOutput)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = TrackAdapter(emptyList())
        recyclerView.adapter = adapter

        // 1-3. Чтение и парсинг из res/raw/data.json
        try {
            val jsonText = resources.openRawResource(R.raw.data)
                .bufferedReader()
                .use { it.readText() }
            allTracks.addAll(TrackJsonParser.parseTracks(jsonText))
            adapter.updateList(allTracks)
            updateAverageDuration(tvStats)
        } catch (e: JSONException) {
            tvStats.text = "Ошибка синтаксиса JSON: ${e.message}"
        } catch (e: Exception) {
            tvStats.text = "Ошибка чтения файла: ${e.message}"
        }

        // 4. Фильтрация (durationSec > введённого числа)
        btnFilter.setOnClickListener {
            val input = etFilterDuration.text.toString().trim()
            if (input.isEmpty()) {
                adapter.updateList(allTracks)
                return@setOnClickListener
            }
            val minDuration = input.toIntOrNull()
            if (minDuration == null) {
                etFilterDuration.error = "Введите целое число"
                return@setOnClickListener
            }
            val filtered = allTracks.filter { it.durationSec > minDuration }
            adapter.updateList(filtered)
        }

        // 5. Сортировка по алфавиту (title)
        btnSort.setOnClickListener {
            val sorted = allTracks.sortedBy { it.title.lowercase() }
            adapter.updateList(sorted)
        }

        // 7. Добавление новой записи и обратная сериализация в JSON
        btnAdd.setOnClickListener {
            val title = etNewTitle.text.toString().trim()
            val duration = etNewDuration.text.toString().trim().toIntOrNull()
            val artistName = etNewArtist.text.toString().trim()
            val tagsRaw = etNewTags.text.toString().trim()

            if (title.isEmpty() || duration == null) {
                Toast.makeText(this, "Заполните название и длительность", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val artist = if (artistName.isEmpty()) null else Artist(artistName, "Не указана")
            val tags = if (tagsRaw.isEmpty()) emptyList() else tagsRaw.split(",").map { it.trim() }

            val newTrack = Track(
                id = (allTracks.maxOfOrNull { it.id } ?: 0) + 1,
                title = title,
                durationSec = duration,
                explicit = false,
                artist = artist,
                tags = tags
            )

            allTracks.add(newTrack)
            adapter.updateList(allTracks)
            updateAverageDuration(tvStats)

            val jsonResult = TrackJsonParser.serializeTracks(allTracks)
            Log.d("JSON_LAB_9", jsonResult)
            tvJsonOutput.text = jsonResult
        }
    }

    // 6. Вычисление среднего значения durationSec
    private fun updateAverageDuration(tvStats: TextView) {
        if (allTracks.isEmpty()) {
            tvStats.text = "Список треков пуст"
            return
        }
        val avg = allTracks.map { it.durationSec }.average()
        tvStats.text = String.format("Всего треков: %d | Средняя длительность: %.1f сек", allTracks.size, avg)
    }
}
