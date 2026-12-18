package com.fvn.kb

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class ClipEntry(
    val id: Long,
    val text: String,
    var timestamp: Long,
    var isPinned: Boolean
)

class ClipboardStore(context: Context) {
    private val file = File(context.filesDir, "clipboard.json")
    private val entries = mutableListOf<ClipEntry>()

    init {
        load()
    }

    private fun load() {
        if (!file.exists()) return
        try {
            val array = JSONArray(file.readText())
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                entries.add(
                    ClipEntry(
                        item.getLong("id"),
                        item.getString("text"),
                        item.getLong("timestamp"),
                        item.getBoolean("isPinned")
                    )
                )
            }
        } catch (e: Exception) {
            entries.clear()
        }
    }

    private fun save() {
        val array = JSONArray()
        for (entry in entries) {
            array.put(
                JSONObject()
                    .put("id", entry.id)
                    .put("text", entry.text)
                    .put("timestamp", entry.timestamp)
                    .put("isPinned", entry.isPinned)
            )
        }
        file.writeText(array.toString())
    }

    fun prune() {
        val now = System.currentTimeMillis()
        if (entries.removeAll { !it.isPinned && now - it.timestamp > 600_000L }) save()
    }

    fun add(text: String) {
        if (text.isBlank()) return
        val now = System.currentTimeMillis()
        val existing = entries.firstOrNull { it.text == text }
        if (existing != null) {
            existing.timestamp = now
        } else {
            val id = (entries.maxOfOrNull { it.id } ?: 0L) + 1L
            entries.add(ClipEntry(id, text, now, false))
        }
        prune()
        save()
    }

    fun pinned(): List<ClipEntry> = entries.filter { it.isPinned }.sortedByDescending { it.timestamp }

    fun recent(): List<ClipEntry> = entries.filter { !it.isPinned }.sortedByDescending { it.timestamp }

    fun togglePin(id: Long) {
        entries.firstOrNull { it.id == id }?.apply {
            isPinned = !isPinned
            timestamp = System.currentTimeMillis()
        }
        save()
    }

    fun delete(id: Long) {
        entries.removeAll { it.id == id }
        save()
    }
}
