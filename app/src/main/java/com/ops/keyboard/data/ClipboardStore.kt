package com.ops.keyboard.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class ClipItem(
    val id: String,
    val text: String,
    val timestamp: Long,
    val pinned: Boolean = false
)

class ClipboardStore(context: Context) {
    private val prefs = context.getSharedPreferences("ops_clipboard_store", Context.MODE_PRIVATE)
    private val maxItems = 40

    fun getAll(): List<ClipItem> {
        val raw = prefs.getString("items", "[]") ?: "[]"
        val list = mutableListOf<ClipItem>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    ClipItem(
                        id = obj.getString("id"),
                        text = obj.getString("text"),
                        timestamp = obj.optLong("ts", 0L),
                        pinned = obj.optBoolean("pinned", false)
                    )
                )
            }
        } catch (_: Exception) {
        }
        return list.sortedWith(compareByDescending<ClipItem> { it.pinned }.thenByDescending { it.timestamp })
    }

    fun add(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val current = getAll().toMutableList()
        val existing = current.firstOrNull { it.text == trimmed }
        if (existing != null) {
            current.remove(existing)
            current.add(0, existing.copy(timestamp = System.currentTimeMillis()))
        } else {
            current.add(
                0,
                ClipItem(
                    id = "${System.currentTimeMillis()}_${trimmed.hashCode()}",
                    text = trimmed,
                    timestamp = System.currentTimeMillis(),
                    pinned = false
                )
            )
        }
        val pinned = current.filter { it.pinned }
        val unpinned = current.filter { !it.pinned }.take(maxItems)
        save(pinned + unpinned)
    }

    fun togglePin(id: String) {
        val updated = getAll().map {
            if (it.id == id) it.copy(pinned = !it.pinned) else it
        }
        save(updated)
    }

    fun delete(id: String) {
        save(getAll().filterNot { it.id == id })
    }

    fun clearUnpinned() {
        save(getAll().filter { it.pinned })
    }

    private fun save(items: List<ClipItem>) {
        val arr = JSONArray()
        for (item in items) {
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("text", item.text)
            obj.put("ts", item.timestamp)
            obj.put("pinned", item.pinned)
            arr.put(obj)
        }
        prefs.edit().putString("items", arr.toString()).apply()
    }
}
