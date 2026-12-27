package com.northfield.frostgauge

import android.app.Application
import com.northfield.frostgauge.data.BillingRepository
import com.northfield.frostgauge.data.CloudSyncRepository
import com.northfield.frostgauge.data.NameplateAiInterpreter
import com.northfield.frostgauge.data.SettingsRepository
import com.northfield.frostgauge.data.local.FrostGaugeDatabase
import com.northfield.frostgauge.notifications.ServiceNotificationManager

class FrostGaugeApplication : Application() {
    val database: FrostGaugeDatabase by lazy { FrostGaugeDatabase.getInstance(this) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
    val billingRepository: BillingRepository by lazy { BillingRepository(this) }
    val nameplateAiInterpreter: NameplateAiInterpreter by lazy { NameplateAiInterpreter(this) }
    val cloudSyncRepository: CloudSyncRepository by lazy { CloudSyncRepository(this) }
    val serviceNotificationManager: ServiceNotificationManager by lazy { ServiceNotificationManager(this) }
}
