package dev.local.still.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.heldStore by preferencesDataStore(name = "held")

data class HeldNotification(val key: String, val pkg: String, val title: String, val text: String, val time: Long)

class HeldStore(context: Context) {
    private val ds = context.applicationContext.heldStore
    private val K = stringPreferencesKey("items")

    val items: Flow<List<HeldNotification>> = ds.data.map { decode(it[K]) }

    suspend fun add(n: HeldNotification) = ds.edit {
        // A re-posted notification (same key) replaces the old copy.
        val list = (listOf(n) + decode(it[K]).filterNot { o -> o.key == n.key }).take(MAX)
        it[K] = encode(list)
    }

    suspend fun clear() = ds.edit { it.remove(K) }

    private fun decode(s: String?): List<HeldNotification> {
        if (s.isNullOrBlank()) return emptyList()
        val a = JSONArray(s)
        return (0 until a.length()).map { i ->
            val o = a.getJSONObject(i)
            HeldNotification(o.getString("k"), o.getString("p"), o.optString("t"), o.optString("x"), o.getLong("w"))
        }
    }

    private fun encode(list: List<HeldNotification>) = JSONArray(list.map {
        JSONObject().put("k", it.key).put("p", it.pkg).put("t", it.title).put("x", it.text).put("w", it.time)
    }).toString()

    companion object { const val MAX = 200 }
}
