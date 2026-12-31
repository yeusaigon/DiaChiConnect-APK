package vn.connectopen.diachi.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.diachiDataStore by preferencesDataStore(name = "diachi_connect_prefs")

data class UserPrefs(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColorEnabled: Boolean = false,
    val copyFormatMode: CopyFormatMode = CopyFormatMode.FULL,
    val recentQueries: List<String> = emptyList(),
    val pinnedAddresses: List<PinnedAddress> = emptyList()
)

class PreferencesStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val COPY_FORMAT = stringPreferencesKey("copy_format")
        val RECENT_QUERIES = stringPreferencesKey("recent_queries_json")
        val PINNED_ADDRESSES = stringPreferencesKey("pinned_addresses_json")
    }

    val prefsFlow: Flow<UserPrefs> = context.diachiDataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME_MODE]?.let { name ->
            ThemeMode.entries.firstOrNull { it.name == name }
        } ?: ThemeMode.SYSTEM
        val copyMode = prefs[Keys.COPY_FORMAT]?.let { name ->
            CopyFormatMode.entries.firstOrNull { it.name == name }
        } ?: CopyFormatMode.FULL
        UserPrefs(
            themeMode = theme,
            dynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR] ?: false,
            copyFormatMode = copyMode,
            recentQueries = decodeStringList(prefs[Keys.RECENT_QUERIES]),
            pinnedAddresses = decodePinnedList(prefs[Keys.PINNED_ADDRESSES])
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.diachiDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.diachiDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setCopyFormatMode(mode: CopyFormatMode) {
        context.diachiDataStore.edit { it[Keys.COPY_FORMAT] = mode.name }
    }

    suspend fun addRecentQuery(query: String) {
        val clean = query.trim()
        if (clean.length < 2) return
        context.diachiDataStore.edit { prefs ->
            val current = decodeStringList(prefs[Keys.RECENT_QUERIES])
            val updated = (listOf(clean) + current.filterNot { it.equals(clean, ignoreCase = true) })
                .take(8)
            prefs[Keys.RECENT_QUERIES] = JSONArray(updated).toString()
        }
    }

    suspend fun clearRecentQueries() {
        context.diachiDataStore.edit { it.remove(Keys.RECENT_QUERIES) }
    }

    suspend fun savePinnedAddress(item: PinnedAddress) {
        context.diachiDataStore.edit { prefs ->
            val current = decodePinnedList(prefs[Keys.PINNED_ADDRESSES])
            val updated = listOf(item) + current.filterNot { it.id == item.id }
            prefs[Keys.PINNED_ADDRESSES] = encodePinnedList(updated)
        }
    }

    suspend fun removePinnedAddress(id: String) {
        context.diachiDataStore.edit { prefs ->
            val current = decodePinnedList(prefs[Keys.PINNED_ADDRESSES])
            val updated = current.filterNot { it.id == id }
            prefs[Keys.PINNED_ADDRESSES] = encodePinnedList(updated)
        }
    }

    private fun decodeStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx -> arr.optString(idx) }.filter { it.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    private fun decodePinnedList(raw: String?): List<PinnedAddress> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        PinnedAddress(
                            id = obj.optString("id"),
                            label = obj.optString("label"),
                            streetNote = obj.optString("streetNote"),
                            wardCode = obj.optString("wardCode"),
                            wardName = obj.optString("wardName"),
                            provinceName = obj.optString("provinceName"),
                            postalCode = obj.optString("postalCode"),
                            oldAddressHint = obj.optString("oldAddressHint"),
                            centerLat = obj.optDouble("centerLat", 0.0),
                            centerLon = obj.optDouble("centerLon", 0.0),
                            createdAtMillis = obj.optLong("createdAtMillis", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodePinnedList(items: List<PinnedAddress>): String {
        val arr = JSONArray()
        for (item in items) {
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("label", item.label)
                    put("streetNote", item.streetNote)
                    put("wardCode", item.wardCode)
                    put("wardName", item.wardName)
                    put("provinceName", item.provinceName)
                    put("postalCode", item.postalCode)
                    put("oldAddressHint", item.oldAddressHint)
                    put("centerLat", item.centerLat)
                    put("centerLon", item.centerLon)
                    put("createdAtMillis", item.createdAtMillis)
                }
            )
        }
        return arr.toString()
    }
}
