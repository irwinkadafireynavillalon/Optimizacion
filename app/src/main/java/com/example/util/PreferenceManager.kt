package com.example.util

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.KdfThemeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_settings")

class PreferenceManager(private val context: Context) {
    companion object {
        val IS_PREMIUM = booleanPreferencesKey("is_premium")
        val SELECTED_THEME_ID = stringPreferencesKey("selected_theme_id")
        val SELECTED_DNS_PROVIDER_ID = stringPreferencesKey("selected_dns_provider_id")
        val CUSTOM_DNS_ENDPOINT = stringPreferencesKey("custom_dns_endpoint")
        val DNS_BLOCK_TRACKERS = booleanPreferencesKey("dns_block_trackers")
        val DNS_ENFORCE_DNSSEC = booleanPreferencesKey("dns_enforce_dnssec")
        val CLOAKING_ENABLED = booleanPreferencesKey("cloaking_enabled")
    }

    val isPremium: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[IS_PREMIUM] ?: false
    }

    val selectedThemeId: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[SELECTED_THEME_ID] ?: KdfThemeId.LAUNCH_KDF_GOLD_SILVER.id
    }

    val selectedDnsProviderId: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[SELECTED_DNS_PROVIDER_ID] ?: "CLOUDFLARE"
    }

    val customDnsEndpoint: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[CUSTOM_DNS_ENDPOINT] ?: "https://cloudflare-dns.com/dns-query"
    }

    val dnsBlockTrackers: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[DNS_BLOCK_TRACKERS] ?: true
    }

    val dnsEnforceDnssec: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[DNS_ENFORCE_DNSSEC] ?: true
    }

    val cloakingEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[CLOAKING_ENABLED] ?: true
    }

    suspend fun setPremium(premium: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IS_PREMIUM] = premium
        }
    }

    suspend fun setSelectedTheme(themeId: String) {
        context.dataStore.edit { preferences ->
            preferences[SELECTED_THEME_ID] = themeId
        }
    }

    suspend fun setSelectedDnsProvider(providerId: String) {
        context.dataStore.edit { preferences ->
            preferences[SELECTED_DNS_PROVIDER_ID] = providerId
        }
    }

    suspend fun setCustomDnsEndpoint(endpoint: String) {
        context.dataStore.edit { preferences ->
            preferences[CUSTOM_DNS_ENDPOINT] = endpoint
        }
    }

    suspend fun setDnsBlockTrackers(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DNS_BLOCK_TRACKERS] = enabled
        }
    }

    suspend fun setDnsEnforceDnssec(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DNS_ENFORCE_DNSSEC] = enabled
        }
    }

    suspend fun setCloakingEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[CLOAKING_ENABLED] = enabled
        }
    }
}
