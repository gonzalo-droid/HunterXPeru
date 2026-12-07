package pe.cazadores.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import okio.Path.Companion.toPath
import pe.cazadores.domain.model.ThemeMode
import pe.cazadores.domain.repository.ReviewStats

const val SETTINGS_FILE_NAME = "cazadores.preferences_pb"

fun createDataStore(absolutePath: String): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(produceFile = { absolutePath.toPath() })

class SettingsDataSource(private val store: DataStore<Preferences>) {
    private val onboardingDone = booleanPreferencesKey("onboarding_done")
    private val themeMode = stringPreferencesKey("theme_mode")
    private val reviewFirstOpen = longPreferencesKey("review_first_open_at")
    private val reviewLastAsked = longPreferencesKey("review_last_asked_at")

    val onboardingDoneFlow: Flow<Boolean> = store.data.map { it[onboardingDone] ?: false }

    val themeModeFlow: Flow<ThemeMode> = store.data.map { prefs ->
        ThemeMode.entries.firstOrNull { it.name == prefs[themeMode] } ?: ThemeMode.SYSTEM
    }

    suspend fun setOnboardingDone() {
        store.edit { it[onboardingDone] = true }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        store.edit { it[themeMode] = mode.name }
    }

    suspend fun reviewStats(): ReviewStats = store.data.first().let {
        ReviewStats(firstOpenAt = it[reviewFirstOpen], lastAskedAt = it[reviewLastAsked])
    }

    suspend fun markReviewFirstOpen(nowMillis: Long) {
        // Se llama en cada arranque: solo escribe la primera vez.
        if (store.data.first()[reviewFirstOpen] != null) return
        store.edit { if (it[reviewFirstOpen] == null) it[reviewFirstOpen] = nowMillis }
    }

    suspend fun markReviewAsked(nowMillis: Long) {
        store.edit { it[reviewLastAsked] = nowMillis }
    }
}
