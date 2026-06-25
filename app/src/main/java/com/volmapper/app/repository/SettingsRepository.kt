package com.volmapper.app.repository

import android.content.Context
import com.volmapper.app.datastore.SettingsDataStore
import com.volmapper.app.models.AppSettings
import com.volmapper.app.models.ButtonConfig
import com.volmapper.app.models.ButtonKey
import kotlinx.coroutines.flow.Flow

class SettingsRepository(private val context: Context) {

    fun getButtonConfigs(): Flow<Map<ButtonKey, ButtonConfig>> =
        SettingsDataStore.getAllButtonConfigs(context)

    suspend fun saveButtonConfig(config: ButtonConfig) =
        SettingsDataStore.saveButtonConfig(context, config)

    fun getAppSettings(): Flow<AppSettings> =
        SettingsDataStore.getAppSettings(context)

    suspend fun saveAppSettings(settings: AppSettings) =
        SettingsDataStore.saveAppSettings(context, settings)

    suspend fun resetAll() = SettingsDataStore.resetAll(context)

    suspend fun exportToJson(): String = SettingsDataStore.exportToJson(context)

    suspend fun importFromJson(json: String) = SettingsDataStore.importFromJson(context, json)
}
