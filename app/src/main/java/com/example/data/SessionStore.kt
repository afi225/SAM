package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.samDataStore by preferencesDataStore(name = "sam_club_session")

data class SessionPrefs(
    val activeMemberId: Int? = null,
    val language: String = "EN",
    val glowIntensity: Float = 0.85f,
    val reducedMotion: Boolean = false
)

class SessionStore(private val context: Context) {
    private object Keys {
        val ACTIVE_MEMBER_ID = intPreferencesKey("active_member_id")
        val LANGUAGE = stringPreferencesKey("language")
        val GLOW_INTENSITY = floatPreferencesKey("glow_intensity")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
    }

    val prefsFlow: Flow<SessionPrefs> = context.samDataStore.data.map { prefs ->
        SessionPrefs(
            activeMemberId = prefs[Keys.ACTIVE_MEMBER_ID],
            language = prefs[Keys.LANGUAGE] ?: "EN",
            glowIntensity = prefs[Keys.GLOW_INTENSITY] ?: 0.85f,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false
        )
    }

    suspend fun setActiveMemberId(id: Int?) {
        context.samDataStore.edit { prefs ->
            if (id == null) prefs.remove(Keys.ACTIVE_MEMBER_ID)
            else prefs[Keys.ACTIVE_MEMBER_ID] = id
        }
    }

    suspend fun setLanguage(lang: String) {
        context.samDataStore.edit { prefs -> prefs[Keys.LANGUAGE] = lang }
    }

    suspend fun setGlowIntensity(glow: Float) {
        context.samDataStore.edit { prefs -> prefs[Keys.GLOW_INTENSITY] = glow.coerceIn(0f, 1f) }
    }

    suspend fun setReducedMotion(reduced: Boolean) {
        context.samDataStore.edit { prefs -> prefs[Keys.REDUCED_MOTION] = reduced }
    }
}
