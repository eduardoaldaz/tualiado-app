package com.tualiado.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tualiado_prefs")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    companion object {
        private val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        private val KEY_AUTH_TOKEN      = stringPreferencesKey("auth_token")
        private val KEY_USER_ID         = stringPreferencesKey("user_id")
        private val KEY_USER_ROLE       = stringPreferencesKey("user_role")
        private val KEY_FCM_TOKEN       = stringPreferencesKey("fcm_token")
        private val KEY_USER_NAME       = stringPreferencesKey("user_name")
    }

    val onboardingDone: Flow<Boolean> = context.dataStore.data.map { it[KEY_ONBOARDING_DONE] ?: false }
    val authToken: Flow<String?>       = context.dataStore.data.map { it[KEY_AUTH_TOKEN] }
    val userId: Flow<String?>          = context.dataStore.data.map { it[KEY_USER_ID] }
    val userRole: Flow<String?>        = context.dataStore.data.map { it[KEY_USER_ROLE] }
    val userName: Flow<String?>        = context.dataStore.data.map { it[KEY_USER_NAME] }

    suspend fun setOnboardingDone() {
        context.dataStore.edit { it[KEY_ONBOARDING_DONE] = true }
    }

    suspend fun saveSession(token: String, userId: String, role: String) {
        context.dataStore.edit {
            it[KEY_AUTH_TOKEN] = token
            it[KEY_USER_ID]    = userId
            it[KEY_USER_ROLE]  = role
        }
    }

    suspend fun saveUserName(name: String) {
        context.dataStore.edit { it[KEY_USER_NAME] = name }
    }

    suspend fun saveFcmToken(token: String) {
        context.dataStore.edit { it[KEY_FCM_TOKEN] = token }
    }

    suspend fun clearSession() {
        context.dataStore.edit {
            it.remove(KEY_AUTH_TOKEN)
            it.remove(KEY_USER_ID)
            it.remove(KEY_USER_ROLE)
        }
    }
}
