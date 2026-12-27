package com.northfield.frostgauge.ui

import android.app.Activity
import com.northfield.frostgauge.FrostGaugeApplication
import com.northfield.frostgauge.widget.FrostGaugeWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class FrostGaugeAccountController(
    private val app: FrostGaugeApplication,
    private val scope: CoroutineScope,
    private val stateProvider: () -> FrostGaugeUiState,
) {
    private val settingsRepo = app.settingsRepository
    private val billingRepo = app.billingRepository
    private val cloudSync = app.cloudSyncRepository

    fun refreshBillingOnResume() = billingRepo.connectAndRefresh()

    fun launchBilling(
        activity: Activity,
        productId: String,
    ) = billingRepo.launchPurchase(activity, productId)

    fun restorePurchases() = billingRepo.restorePurchases()

    fun signInWithGoogle(activity: Activity) {
        scope.launch { cloudSync.signInWithGoogle(activity) }
    }

    fun signOut() = cloudSync.signOut()

    fun syncCloudNow(onResult: (Result<Int>) -> Unit) {
        scope.launch {
            val current = stateProvider()
            onResult(cloudSync.syncRecords(current.tickets, current.assets, current.settings))
        }
    }

    fun toggleFavoriteRefrigerant(id: String) {
        scope.launch { settingsRepo.toggleFavoriteRefrigerant(id) }
    }

    fun pinRefrigerantToWidget(id: String) {
        scope.launch {
            settingsRepo.pinWidgetRefrigerant(id)
            runCatching { FrostGaugeWidget.refreshAll(app) }
        }
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        scope.launch { settingsRepo.setDynamicColorEnabled(enabled) }
    }

    fun setTestProPreviewEnabled(enabled: Boolean) {
        scope.launch { settingsRepo.setTestProPreviewEnabled(enabled) }
    }
}
