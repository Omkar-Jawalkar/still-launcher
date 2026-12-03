package dev.local.still.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dev.local.still.domain.ThemeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.store by preferencesDataStore(name = "still")

data class Settings(
    val favorites: List<String> = emptyList(),
    val hidden: Set<String> = emptySet(),
    val limits: Map<String, Int> = emptyMap(),
    val allowlist: Set<String> = emptySet(),
    val filterEnabled: Boolean = false,
    val grace: Map<String, Long> = emptyMap(),
    val theme: ThemeId = ThemeId.DEFAULT,
)

class Prefs(context: Context) {
    private val ds = context.applicationContext.store

    private object K {
        val favorites = stringPreferencesKey("favorites")
        val hidden = stringPreferencesKey("hidden")
        val limits = stringPreferencesKey("limits")
        val allowlist = stringPreferencesKey("allowlist")
        val filterEnabled = booleanPreferencesKey("filter_enabled")
        val grace = stringPreferencesKey("grace")
        val theme = stringPreferencesKey("theme")
    }

    val settings: Flow<Settings> = ds.data.map { p ->
        Settings(
            favorites = p.list(K.favorites),
            hidden = p.list(K.hidden).toSet(),
            limits = p.map(K.limits).mapValues { it.value.toInt() },
            allowlist = p.list(K.allowlist).toSet(),
            filterEnabled = p[K.filterEnabled] ?: false,
            grace = p.map(K.grace).mapValues { it.value.toLong() },
            theme = ThemeId.from(p[K.theme]),
        )
    }

    suspend fun setFavorites(pkgs: List<String>) = ds.edit { it[K.favorites] = pkgs.distinct().joinToString("\n") }
    suspend fun toggleFavorite(pkg: String) = ds.edit {
        val cur = it.list(K.favorites)
        it[K.favorites] = (if (pkg in cur) cur - pkg else cur + pkg).joinToString("\n")
    }
    suspend fun toggleHidden(pkg: String) = ds.edit { it.toggle(K.hidden, pkg) }
    suspend fun toggleAllowed(pkg: String) = ds.edit { it.toggle(K.allowlist, pkg) }
    suspend fun setTheme(t: ThemeId) = ds.edit { it[K.theme] = t.id }
    suspend fun setFilterEnabled(on: Boolean) = ds.edit { it[K.filterEnabled] = on }
    suspend fun setLimit(pkg: String, minutes: Int?) = ds.edit {
        val m = it.map(K.limits).toMutableMap()
        if (minutes == null || minutes <= 0) m.remove(pkg) else m[pkg] = minutes.toString()
        it[K.limits] = m.encode()
    }
    suspend fun grantGrace(pkg: String, until: Long) = ds.edit {
        val now = System.currentTimeMillis()
        val m = it.map(K.grace).filterValues { v -> v.toLong() > now }.toMutableMap()
        m[pkg] = until.toString()
        it[K.grace] = m.encode()
    }

    private fun Preferences.list(k: Preferences.Key<String>) =
        this[k]?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()

    private fun Preferences.map(k: Preferences.Key<String>): Map<String, String> =
        list(k).mapNotNull { line -> line.split("=", limit = 2).takeIf { it.size == 2 }?.let { it[0] to it[1] } }.toMap()

    private fun androidx.datastore.preferences.core.MutablePreferences.toggle(k: Preferences.Key<String>, v: String) {
        val cur = list(k).toSet()
        this[k] = (if (v in cur) cur - v else cur + v).joinToString("\n")
    }

    private fun Map<String, String>.encode() = entries.joinToString("\n") { "${it.key}=${it.value}" }
}
