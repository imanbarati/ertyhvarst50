package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gardenDataStore: DataStore<Preferences> by preferencesDataStore(name = "harvest50_prefs")

data class UserGardenSettings(
    val climateZone: IranClimateZone = IranClimateZone.CENTRAL_PLATEAU,
    val courtyardAreaSqm: Int = 50,
    val defaultMaxTiers: Int = 4,
    val familySize: Int = 4,
    val language: AppLanguage = AppLanguage.EN,
    val droughtMode: Boolean = false,
    val remindersEnabled: Boolean = false,
    val reminderHour: Int = 6,
    val reminderMinute: Int = 0,
    val completedGuideSteps: Set<String> = emptySet()
)

class GardenPreferences(private val context: Context) {
    private val keyZone = stringPreferencesKey("climate_zone")
    private val keyArea = intPreferencesKey("courtyard_area_sqm")
    private val keyMaxTiers = intPreferencesKey("default_max_tiers")
    private val keyFamilySize = intPreferencesKey("family_size")
    private val keyLanguage = stringPreferencesKey("app_language")
    private val keyDroughtMode = booleanPreferencesKey("drought_mode")
    private val keyRemindersEnabled = booleanPreferencesKey("reminders_enabled")
    private val keyReminderHour = intPreferencesKey("reminder_hour")
    private val keyReminderMinute = intPreferencesKey("reminder_minute")
    private val keyGuideSteps = stringSetPreferencesKey("completed_guide_steps")

    val settingsFlow: Flow<UserGardenSettings> = context.gardenDataStore.data.map { prefs ->
        val zoneName = prefs[keyZone] ?: IranClimateZone.CENTRAL_PLATEAU.name
        val zone = runCatching { IranClimateZone.valueOf(zoneName) }.getOrDefault(IranClimateZone.CENTRAL_PLATEAU)
        val langName = prefs[keyLanguage] ?: AppLanguage.EN.name
        val lang = runCatching { AppLanguage.valueOf(langName) }.getOrDefault(AppLanguage.EN)
        UserGardenSettings(
            climateZone = zone,
            courtyardAreaSqm = (prefs[keyArea] ?: 50).coerceIn(15, 120),
            defaultMaxTiers = (prefs[keyMaxTiers] ?: 4).coerceIn(2, 5),
            familySize = (prefs[keyFamilySize] ?: 4).coerceIn(1, 12),
            language = lang,
            droughtMode = prefs[keyDroughtMode] ?: false,
            remindersEnabled = prefs[keyRemindersEnabled] ?: false,
            reminderHour = (prefs[keyReminderHour] ?: 6).coerceIn(4, 21),
            reminderMinute = (prefs[keyReminderMinute] ?: 0).coerceIn(0, 59),
            completedGuideSteps = prefs[keyGuideSteps] ?: emptySet()
        )
    }

    suspend fun setClimateZone(zone: IranClimateZone) {
        context.gardenDataStore.edit { it[keyZone] = zone.name }
    }

    suspend fun setCourtyardArea(areaSqm: Int) {
        context.gardenDataStore.edit { it[keyArea] = areaSqm.coerceIn(15, 120) }
    }

    suspend fun setDefaultMaxTiers(tiers: Int) {
        context.gardenDataStore.edit { it[keyMaxTiers] = tiers.coerceIn(2, 5) }
    }

    suspend fun setFamilySize(size: Int) {
        context.gardenDataStore.edit { it[keyFamilySize] = size.coerceIn(1, 12) }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.gardenDataStore.edit { it[keyLanguage] = language.name }
    }

    suspend fun setDroughtMode(enabled: Boolean) {
        context.gardenDataStore.edit { it[keyDroughtMode] = enabled }
    }

    suspend fun setReminders(enabled: Boolean, hour: Int, minute: Int) {
        context.gardenDataStore.edit {
            it[keyRemindersEnabled] = enabled
            it[keyReminderHour] = hour.coerceIn(4, 21)
            it[keyReminderMinute] = minute.coerceIn(0, 59)
        }
    }

    suspend fun toggleGuideStep(stepKey: String) {
        context.gardenDataStore.edit { prefs ->
            val current = (prefs[keyGuideSteps] ?: emptySet()).toMutableSet()
            if (stepKey in current) current.remove(stepKey) else current.add(stepKey)
            prefs[keyGuideSteps] = current
        }
    }
}
