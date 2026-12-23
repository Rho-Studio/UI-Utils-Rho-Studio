/** https://rho.studio/
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████║   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝  ██ ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 * ============================================================================
 * File:         SessionRepositoryImpl.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-23
 * ============================================================================
 * Description: Implementation of SessionRepository using Jetpack DataStore
 *              with in-memory fast-path caching.
 * ============================================================================
 */
package com.rho.studio.ui.core.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.rho.studio.ui.core.domain.model.User
import com.rho.studio.ui.core.domain.repository.SessionRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "session_prefs")

/**
 * Implementation of [SessionRepository] using Preferences DataStore with fast-path memory caching.
 */
@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val context: Context
) : SessionRepository {

    private val gson = Gson()

    @Volatile
    private var cachedOnboardingCompleted: Boolean? = null

    companion object {
        private val PREF_KEY_USER = stringPreferencesKey("pref_current_user")
        private val PREF_KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("pref_onboarding_completed")
    }

    override suspend fun saveUser(user: User) {
        val userJson = gson.toJson(user)
        context.dataStore.edit { preferences ->
            preferences[PREF_KEY_USER] = userJson
        }
    }

    override suspend fun getUser(): User? {
        val preferences = context.dataStore.data.first()
        val userJson = preferences[PREF_KEY_USER] ?: return null
        return try {
            gson.fromJson(userJson, User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun clearSession() {
        cachedOnboardingCompleted = false
        context.dataStore.edit { preferences ->
            preferences.remove(PREF_KEY_USER)
            preferences.remove(PREF_KEY_ONBOARDING_COMPLETED)
        }
    }

    override suspend fun isOnboardingCompleted(): Boolean {
        cachedOnboardingCompleted?.let { return it }
        val preferences = context.dataStore.data.first()
        val completed = preferences[PREF_KEY_ONBOARDING_COMPLETED] ?: false
        cachedOnboardingCompleted = completed
        return completed
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        cachedOnboardingCompleted = completed
        context.dataStore.edit { preferences ->
            preferences[PREF_KEY_ONBOARDING_COMPLETED] = completed
        }
    }
}
