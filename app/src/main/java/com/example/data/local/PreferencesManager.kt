package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.MushafStyle
import com.example.data.model.ScrollDirectionMode
import com.example.ui.theme.MushafBgTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "sadaqah_quran_prefs")

data class UserPreferences(
    val bgTheme: MushafBgTheme = MushafBgTheme.CREAM,
    val mushafStyle: MushafStyle = MushafStyle.MADINAH,
    val scrollDirection: ScrollDirectionMode = ScrollDirectionMode.HORIZONTAL,
    val fontSizeSp: Float = 24f,
    val startOfDayHour: Int = 4,
    val lastReadPage: Int = 1,
    val selectedTafsirId: String = "muyassar",
    val selectedReciterId: String = "ar.alafasy",
    val keepScreenOn: Boolean = true,
    val ameenCount: Int = 12
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val BG_THEME = stringPreferencesKey("bg_theme")
        val MUSHAF_STYLE = stringPreferencesKey("mushaf_style")
        val SCROLL_DIRECTION = stringPreferencesKey("scroll_direction")
        val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
        val START_OF_DAY_HOUR = intPreferencesKey("start_of_day_hour")
        val LAST_READ_PAGE = intPreferencesKey("last_read_page")
        val SELECTED_TAFSIR = stringPreferencesKey("selected_tafsir")
        val SELECTED_RECITER = stringPreferencesKey("selected_reciter")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val AMEEN_COUNT = intPreferencesKey("ameen_count")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            bgTheme = MushafBgTheme.fromId(prefs[Keys.BG_THEME] ?: MushafBgTheme.CREAM.id),
            mushafStyle = MushafStyle.fromId(prefs[Keys.MUSHAF_STYLE] ?: MushafStyle.MADINAH.id),
            scrollDirection = ScrollDirectionMode.fromId(prefs[Keys.SCROLL_DIRECTION] ?: ScrollDirectionMode.HORIZONTAL.id),
            fontSizeSp = prefs[Keys.FONT_SIZE_SP] ?: 24f,
            startOfDayHour = prefs[Keys.START_OF_DAY_HOUR] ?: 4,
            lastReadPage = prefs[Keys.LAST_READ_PAGE] ?: 1,
            selectedTafsirId = prefs[Keys.SELECTED_TAFSIR] ?: "muyassar",
            selectedReciterId = prefs[Keys.SELECTED_RECITER] ?: "ar.alafasy",
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            ameenCount = prefs[Keys.AMEEN_COUNT] ?: 12
        )
    }

    suspend fun setBgTheme(theme: MushafBgTheme) {
        context.dataStore.edit { it[Keys.BG_THEME] = theme.id }
    }

    suspend fun setMushafStyle(style: MushafStyle) {
        context.dataStore.edit { it[Keys.MUSHAF_STYLE] = style.id }
    }

    suspend fun setScrollDirection(mode: ScrollDirectionMode) {
        context.dataStore.edit { it[Keys.SCROLL_DIRECTION] = mode.id }
    }

    suspend fun setFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.FONT_SIZE_SP] = sizeSp.coerceIn(16f, 38f) }
    }

    suspend fun setStartOfDayHour(hour: Int) {
        context.dataStore.edit { it[Keys.START_OF_DAY_HOUR] = hour.coerceIn(0, 23) }
    }

    suspend fun setLastReadPage(page: Int) {
        context.dataStore.edit { it[Keys.LAST_READ_PAGE] = page.coerceIn(1, 604) }
    }

    suspend fun setSelectedTafsir(tafsirId: String) {
        context.dataStore.edit { it[Keys.SELECTED_TAFSIR] = tafsirId }
    }

    suspend fun setSelectedReciter(reciterId: String) {
        context.dataStore.edit { it[Keys.SELECTED_RECITER] = reciterId }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun incrementAmeenCount() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.AMEEN_COUNT] ?: 12
            prefs[Keys.AMEEN_COUNT] = current + 1
        }
    }
}
