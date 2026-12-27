package com.northfield.frostgauge.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.northfield.frostgauge.domain.MeteringType
import com.northfield.frostgauge.domain.UnitSystem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

private fun resolveDataStore(context: Context): DataStore<Preferences> {
    val appCtx = context.applicationContext
    val file = appCtx.preferencesDataStoreFile("frostgauge_prefs")
    val key = file.canonicalPath
    return SettingsStoreRegistry.stores.getOrPut(key) {
        PreferenceDataStoreFactory.create(produceFile = { file })
    }
}

private object SettingsStoreRegistry {
    val stores = ConcurrentHashMap<String, DataStore<Preferences>>()
}

data class UserSettings(
    val unitSystem: UnitSystem = UnitSystem.IMPERIAL,
    val elevationFt: Int = 0,
    val selectedRefrigerantId: String = "r454b",
    val pinnedWidgetRefrigerantId: String = "r454b",
    val widgetPressurePsig: Double = 112.0,
    val favoriteRefrigerantIds: Set<String> = setOf("r454b", "r410a", "r32"),
    val dynamicColorEnabled: Boolean = false,
    val testProPreviewEnabled: Boolean = false,
    val suctionPsig: Double = 112.0,
    val liquidPsig: Double = 325.0,
    val suctionLineTempF: Double = 53.0,
    val liquidLineTempF: Double = 94.0,
    val meteringType: MeteringType = MeteringType.TXV,
    val targetSubcoolingF: Double = 10.0,
    val indoorWetBulbF: Double = 65.0,
    val outdoorDryBulbF: Double = 85.0,
)

class SettingsRepository(context: Context) {
    private val dataStore = resolveDataStore(context)

    private object Keys {
        val unitSystem = stringPreferencesKey("unit_system")
        val elevationFt = intPreferencesKey("elevation_ft")
        val selectedRefrigerantId = stringPreferencesKey("selected_refrigerant_id")
        val pinnedWidgetRefrigerantId = stringPreferencesKey("pinned_widget_refrigerant_id")
        val widgetPressurePsig = doublePreferencesKey("widget_pressure_psig")
        val favoriteRefrigerants = stringSetPreferencesKey("favorite_refrigerant_ids")
        val dynamicColor = booleanPreferencesKey("dynamic_color_enabled")
        val testProPreview = booleanPreferencesKey("test_pro_preview_enabled")
        val suctionPsig = doublePreferencesKey("suction_psig")
        val liquidPsig = doublePreferencesKey("liquid_psig")
        val suctionLineTempF = doublePreferencesKey("suction_line_temp_f")
        val liquidLineTempF = doublePreferencesKey("liquid_line_temp_f")
        val meteringType = stringPreferencesKey("metering_type")
        val targetSubcoolingF = doublePreferencesKey("target_subcooling_f")
        val indoorWetBulbF = doublePreferencesKey("indoor_wet_bulb_f")
        val outdoorDryBulbF = doublePreferencesKey("outdoor_dry_bulb_f")
    }

    val settingsFlow: Flow<UserSettings> =
        dataStore.data.map { prefs ->
            UserSettings(
                unitSystem =
                    prefs[Keys.unitSystem]?.let { runCatching { UnitSystem.valueOf(it) }.getOrNull() }
                        ?: UnitSystem.IMPERIAL,
                elevationFt = prefs[Keys.elevationFt] ?: 0,
                selectedRefrigerantId = prefs[Keys.selectedRefrigerantId] ?: "r454b",
                pinnedWidgetRefrigerantId = prefs[Keys.pinnedWidgetRefrigerantId] ?: "r454b",
                widgetPressurePsig = prefs[Keys.widgetPressurePsig] ?: 112.0,
                favoriteRefrigerantIds =
                    prefs[Keys.favoriteRefrigerants] ?: setOf("r454b", "r410a", "r32"),
                dynamicColorEnabled = prefs[Keys.dynamicColor] ?: false,
                testProPreviewEnabled = prefs[Keys.testProPreview] ?: false,
                suctionPsig = prefs[Keys.suctionPsig] ?: 112.0,
                liquidPsig = prefs[Keys.liquidPsig] ?: 325.0,
                suctionLineTempF = prefs[Keys.suctionLineTempF] ?: 53.0,
                liquidLineTempF = prefs[Keys.liquidLineTempF] ?: 94.0,
                meteringType =
                    prefs[Keys.meteringType]?.let { runCatching { MeteringType.valueOf(it) }.getOrNull() }
                        ?: MeteringType.TXV,
                targetSubcoolingF = prefs[Keys.targetSubcoolingF] ?: 10.0,
                indoorWetBulbF = prefs[Keys.indoorWetBulbF] ?: 65.0,
                outdoorDryBulbF = prefs[Keys.outdoorDryBulbF] ?: 85.0,
            )
        }

    suspend fun getSnapshot(): UserSettings =
        withContext(Dispatchers.IO) {
            settingsFlow.first()
        }

    suspend fun updateUnitSystem(unitSystem: UnitSystem) =
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.unitSystem] = unitSystem.name }
        }

    suspend fun updateElevationFt(elevationFt: Int) =
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.elevationFt] = elevationFt.coerceIn(0, 14_000) }
        }

    suspend fun updateSelectedRefrigerant(refrigerantId: String) =
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.selectedRefrigerantId] = refrigerantId }
        }

    suspend fun pinWidgetRefrigerant(refrigerantId: String) =
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.pinnedWidgetRefrigerantId] = refrigerantId }
        }

    suspend fun stepWidgetPressure(deltaPsig: Double) =
        withContext(Dispatchers.IO) {
            dataStore.edit { prefs ->
                val current = prefs[Keys.widgetPressurePsig] ?: 112.0
                prefs[Keys.widgetPressurePsig] = (current + deltaPsig).coerceIn(-10.0, 600.0)
            }
        }

    suspend fun toggleFavoriteRefrigerant(refrigerantId: String) =
        withContext(Dispatchers.IO) {
            dataStore.edit { prefs ->
                val current = prefs[Keys.favoriteRefrigerants] ?: setOf("r454b", "r410a", "r32")
                prefs[Keys.favoriteRefrigerants] =
                    if (refrigerantId in current) current - refrigerantId else current + refrigerantId
            }
        }

    suspend fun setDynamicColorEnabled(enabled: Boolean) =
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.dynamicColor] = enabled }
        }

    suspend fun setTestProPreviewEnabled(enabled: Boolean) =
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.testProPreview] = enabled }
        }

    suspend fun saveManifoldReadings(
        suctionPsig: Double,
        liquidPsig: Double,
        suctionLineTempF: Double,
        liquidLineTempF: Double,
        meteringType: MeteringType,
        targetSubcoolingF: Double,
        indoorWetBulbF: Double,
        outdoorDryBulbF: Double,
    ) = withContext(Dispatchers.IO) {
        dataStore.edit { prefs ->
            prefs[Keys.suctionPsig] = suctionPsig
            prefs[Keys.liquidPsig] = liquidPsig
            prefs[Keys.suctionLineTempF] = suctionLineTempF
            prefs[Keys.liquidLineTempF] = liquidLineTempF
            prefs[Keys.meteringType] = meteringType.name
            prefs[Keys.targetSubcoolingF] = targetSubcoolingF
            prefs[Keys.indoorWetBulbF] = indoorWetBulbF
            prefs[Keys.outdoorDryBulbF] = outdoorDryBulbF
        }
    }
}
