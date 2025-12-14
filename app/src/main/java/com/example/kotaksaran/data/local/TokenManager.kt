package com.example.kotaksaran.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Extension to create DataStore
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kotak_saran_prefs")

class TokenManager(private val context: Context) {
    
    companion object {
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
        private val ROLE_KEY = stringPreferencesKey("user_role")
        private val NIM_KEY = stringPreferencesKey("user_nim")
    }
    
    // Save JWT Token
    suspend fun saveToken(token: String, role: String = "", nim: String = "") {
        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
            preferences[ROLE_KEY] = role
            preferences[NIM_KEY] = nim
        }
    }
    
    // Get JWT Token
    suspend fun getToken(): String? {
        val preferences = context.dataStore.data.first()
        return preferences[TOKEN_KEY]
    }
    
    // Get Token as Flow
    fun getTokenFlow(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[TOKEN_KEY]
        }
    }
    
    // Get User Role
    suspend fun getUserRole(): String? {
        val preferences = context.dataStore.data.first()
        return preferences[ROLE_KEY]
    }
    
    // Get User NIM
    suspend fun getUserNim(): String? {
        val preferences = context.dataStore.data.first()
        return preferences[NIM_KEY]
    }
    
    // Check if user is logged in
    suspend fun isLoggedIn(): Boolean {
        return getToken() != null
    }
    
    // Clear all data (logout)
    suspend fun clearToken() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
