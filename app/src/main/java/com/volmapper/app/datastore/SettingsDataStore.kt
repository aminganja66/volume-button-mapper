package com.volmapper.app.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.volmapper.app.actions.ActionType
import com.volmapper.app.models.AppSettings
import com.volmapper.app.models.ButtonConfig
import com.volmapper.app.models.ButtonKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "volume_mapper_settings"
)

object SettingsDataStore {

    // ── Settings keys ──────────────────────────────────────────────────────

    private val KEY_START_ON_BOOT = booleanPreferencesKey("start_on_boot")
    private val KEY_VIBRATE = booleanPreferencesKey("vibrate_on_action")
    private val KEY_SOUND = booleanPreferencesKey("sound_feedback")
    private val KEY_DOUBLE_DELAY = longPreferencesKey("double_press_delay_ms")
    private val KEY_LONG_DURATION = longPreferencesKey("long_press_duration_ms")

    private fun keyForAction(bk: ButtonKey) = stringPreferencesKey("action_${bk.name}")
    private fun keyForExtra(bk: ButtonKey) = stringPreferencesKey("extra_${bk.name}")

    // ── Button configs ─────────────────────────────────────────────────────

    fun getAllButtonConfigs(context: Context): Flow<Map<ButtonKey, ButtonConfig>> =
        context.dataStore.data.map { prefs ->
            ButtonKey.entries.associateWith { key ->
                ButtonConfig(
                    buttonKey = key,
                    actionType = ActionType.fromName(
                        prefs[keyForAction(key)] ?: ActionType.NONE.name
                    ),
                    extraData = prefs[keyForExtra(key)] ?: ""
                )
            }
        }

    suspend fun saveButtonConfig(context: Context, config: ButtonConfig) {
        context.dataStore.edit { prefs ->
            prefs[keyForAction(config.buttonKey)] = config.actionType.name
            prefs[keyForExtra(config.buttonKey)] = config.extraData
        }
    }

    // ── App settings ───────────────────────────────────────────────────────

    fun getAppSettings(context: Context): Flow<AppSettings> =
        context.dataStore.data.map { prefs ->
            AppSettings(
                startOnBoot = prefs[KEY_START_ON_BOOT] ?: false,
                vibrateOnAction = prefs[KEY_VIBRATE] ?: true,
                soundFeedback = prefs[KEY_SOUND] ?: false,
                doublePressDelayMs = prefs[KEY_DOUBLE_DELAY]
                    ?: AppSettings.DEFAULT_DOUBLE_PRESS_DELAY_MS,
                longPressDurationMs = prefs[KEY_LONG_DURATION]
                    ?: AppSettings.DEFAULT_LONG_PRESS_DURATION_MS
            )
        }

    suspend fun saveAppSettings(context: Context, settings: AppSettings) {
        context.dataStore.edit { prefs ->
            prefs[KEY_START_ON_BOOT] = settings.startOnBoot
            prefs[KEY_VIBRATE] = settings.vibrateOnAction
            prefs[KEY_SOUND] = settings.soundFeedback
            prefs[KEY_DOUBLE_DELAY] = settings.doublePressDelayMs
            prefs[KEY_LONG_DURATION] = settings.longPressDurationMs
        }
    }

    suspend fun resetAll(context: Context) {
        context.dataStore.edit { it.clear() }
    }

    // ── Import / Export helpers ────────────────────────────────────────────

    suspend fun exportToJson(context: Context): String {
        val prefs = context.dataStore.data.first()
        val sb = StringBuilder("{")
        prefs.asMap().entries.forEachIndexed { i, entry ->
            if (i > 0) sb.append(",")
            sb.append("\"${entry.key.name}\":\"${entry.value}\"")
        }
        sb.append("}")
        return sb.toString()
    }

    suspend fun importFromJson(context: Context, json: String) {
        val trimmed = json.trim().removePrefix("{").removeSuffix("}")
        context.dataStore.edit { prefs ->
            trimmed.split(",").forEach { pair ->
                val (rawKey, rawValue) = pair.split(":").map { it.trim().removeSurrounding("\"") }
                // Identify key type by prefix convention
                when {
                    rawKey.startsWith("action_") -> {
                        val enumKey = rawKey.removePrefix("action_")
                        ButtonKey.entries.firstOrNull { it.name == enumKey }?.let {
                            prefs[stringPreferencesKey(rawKey)] = rawValue
                        }
                    }
                    rawKey.startsWith("extra_") -> {
                        prefs[stringPreferencesKey(rawKey)] = rawValue
                    }
                    rawKey == KEY_START_ON_BOOT.name -> prefs[KEY_START_ON_BOOT] = rawValue.toBoolean()
                    rawKey == KEY_VIBRATE.name -> prefs[KEY_VIBRATE] = rawValue.toBoolean()
                    rawKey == KEY_SOUND.name -> prefs[KEY_SOUND] = rawValue.toBoolean()
                    rawKey == KEY_DOUBLE_DELAY.name -> prefs[KEY_DOUBLE_DELAY] = rawValue.toLongOrNull()
                        ?: AppSettings.DEFAULT_DOUBLE_PRESS_DELAY_MS
                    rawKey == KEY_LONG_DURATION.name -> prefs[KEY_LONG_DURATION] = rawValue.toLongOrNull()
                        ?: AppSettings.DEFAULT_LONG_PRESS_DURATION_MS
                }
            }
        }
    }
}
