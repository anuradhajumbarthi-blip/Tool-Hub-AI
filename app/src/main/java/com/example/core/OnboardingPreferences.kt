package com.example.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.hubDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ai_tool_hub_prefs",
)

class OnboardingPreferences(private val context: Context) {
    private val onboardingDoneKey = booleanPreferencesKey("onboarding_completed")

    val onboardingCompleted: Flow<Boolean> = context.applicationContext.hubDataStore.data
        .map { prefs -> prefs[onboardingDoneKey] ?: false }

    suspend fun markOnboardingCompleted() {
        context.applicationContext.hubDataStore.edit { prefs ->
            prefs[onboardingDoneKey] = true
        }
    }
}

/**
 * Validates that external tool URLs strictly use HTTPS before opening an ACTION_VIEW intent.
 */
object SafeUrlLauncher {
    fun isSafeHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (!trimmed.startsWith("https://", ignoreCase = true)) return false
        val uri = try {
            Uri.parse(trimmed)
        } catch (_: Exception) {
            return false
        }
        return uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
    }

    fun openExternalTool(context: Context, url: String): Boolean {
        if (!isSafeHttpsUrl(url)) return false
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url.trim())).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
