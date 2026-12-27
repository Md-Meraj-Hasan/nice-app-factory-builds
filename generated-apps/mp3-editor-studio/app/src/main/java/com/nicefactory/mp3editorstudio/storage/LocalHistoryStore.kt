package com.nicefactory.mp3editorstudio.storage

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class HistoryEntry(
    val id: Long,
    val title: String,
    val operation: String,
    val uriString: String,
    val sizeBytes: Long,
    val timestampMs: Long
)

object LocalHistoryStore {

    private const val PREFS_NAME = "nice_app_export_history"
    private const val KEY_ENTRIES = "entries_json"
    private const val MAX_ENTRIES = 50

    fun record(
        context: Context,
        title: String,
        operation: String,
        uriString: String,
        sizeBytes: Long
    ) {
        val existing = getAll(context).toMutableList()
        existing.add(
            0,
            HistoryEntry(
                id = System.currentTimeMillis(),
                title = title,
                operation = operation,
                uriString = uriString,
                sizeBytes = sizeBytes,
                timestampMs = System.currentTimeMillis()
            )
        )
        val trimmed = existing.take(MAX_ENTRIES)
        val array = JSONArray()
        for (item in trimmed) {
            val obj = JSONObject()
                .put("id", item.id)
                .put("title", item.title)
                .put("operation", item.operation)
                .put("uriString", item.uriString)
                .put("sizeBytes", item.sizeBytes)
                .put("timestampMs", item.timestampMs)
            array.put(obj)
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ENTRIES, array.toString())
            .apply()
    }

    fun getAll(context: Context): List<HistoryEntry> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ENTRIES, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            val list = mutableListOf<HistoryEntry>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                list.add(
                    HistoryEntry(
                        id = obj.optLong("id", i.toLong()),
                        title = obj.optString("title", "Export"),
                        operation = obj.optString("operation", "Saved"),
                        uriString = obj.optString("uriString", ""),
                        sizeBytes = obj.optLong("sizeBytes", 0L),
                        timestampMs = obj.optLong("timestampMs", 0L)
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_ENTRIES)
            .apply()
    }
}
