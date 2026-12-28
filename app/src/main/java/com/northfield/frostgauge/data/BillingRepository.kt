package com.northfield.frostgauge.data

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppTier {
    FREE,
    PRO,
}

data class BillingPlanOffer(
    val productId: String,
    val fallbackPrice: String,
    val formattedPrice: String,
    val isSubscription: Boolean,
    val productDetails: ProductDetails? = null,
)

data class BillingUiState(
    val hasPlayPro: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val isPlayAvailable: Boolean = false,
    val statusMessage: String? = null,
    val offers: List<BillingPlanOffer> = defaultOffers(),
) {
    companion object {
        const val PRODUCT_MONTHLY = "frostgauge_pro_monthly"
        const val PRODUCT_YEARLY = "frostgauge_pro_yearly"
        const val PRODUCT_LIFETIME = "frostgauge_pro_lifetime"

        fun defaultOffers(): List<BillingPlanOffer> =
            listOf(
                BillingPlanOffer(PRODUCT_YEARLY, "$34.99/yr", "$34.99/yr", isSubscription = true),
                BillingPlanOffer(PRODUCT_MONTHLY, "$4.99/mo", "$4.99/mo", isSubscription = true),
                BillingPlanOffer(PRODUCT_LIFETIME, "$59.99", "$59.99", isSubscription = false),
            )
    }
}

class BillingRepository(context: Context) : PurchasesUpdatedListener {
    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private var billingClient: BillingClient? = null
    private var isConnecting = false

    fun connectAndRefresh() {
        val existing = billingClient
        if (existing != null && existing.isReady) {
            queryCatalogAndPurchases(existing)
            return
        }
        if (isConnecting) return
        isConnecting = true

        val client =
            existing ?: BillingClient.newBuilder(appContext)
                .setListener(this)
                .enablePendingPurchases(
                    PendingPurchasesParams.newBuilder()
                        .enableOneTimeProducts()
                        .build(),
                )
                .build()
                .also { billingClient = it }

        runCatching {
            client.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        isConnecting = false
                        val ready = result.responseCode == BillingClient.BillingResponseCode.OK
                        _state.update { it.copy(isPlayAvailable = ready) }
                        if (ready) {
                            queryCatalogAndPurchases(client)
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        isConnecting = false
                        _state.update { it.copy(isPlayAvailable = false) }
                    }
                },
            )
        }.onFailure {
            isConnecting = false
            _state.update { it.copy(isPlayAvailable = false) }
        }
    }

    fun restorePurchases() {
        val client = billingClient
        if (client != null && client.isReady) {
            queryActivePurchases(client)
        } else {
            connectAndRefresh()
        }
    }

    fun launchPurchase(
        activity: Activity,
        productId: String,
    ): Boolean {
        val readyClient = billingClient?.takeIf { it.isReady }
        val offer = _state.value.offers.firstOrNull { it.productId == productId }
        val details = offer?.productDetails
        val offerToken =
            if (offer?.isSubscription == true) {
                details?.subscriptionOfferDetails?.firstOrNull()?.offerToken
            } else {
                ""
            }
        if (readyClient == null || details == null || offerToken == null) {
            _state.update { it.copy(statusMessage = "Play Billing unavailable offline.") }
            return false
        }
        val paramsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(details)
        if (offer.isSubscription) {
            paramsBuilder.setOfferToken(offerToken)
        }
        val flowParams =
            BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(listOf(paramsBuilder.build()))
                .build()
        return readyClient.launchBillingFlow(activity, flowParams).responseCode == BillingClient.BillingResponseCode.OK
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            handlePurchases(purchases)
        } else if (billingResult.responseCode != BillingClient.BillingResponseCode.USER_CANCELED) {
            _state.update { it.copy(statusMessage = billingResult.debugMessage.ifBlank { null }) }
        }
    }

    private fun queryCatalogAndPurchases(client: BillingClient) {
        queryProducts(
            client,
            BillingClient.ProductType.SUBS,
            listOf(BillingUiState.PRODUCT_YEARLY, BillingUiState.PRODUCT_MONTHLY),
        )
        queryProducts(client, BillingClient.ProductType.INAPP, listOf(BillingUiState.PRODUCT_LIFETIME))
        queryActivePurchases(client)
    }

    private fun queryProducts(
        client: BillingClient,
        productType: String,
        productIds: List<String>,
    ) {
        val products =
            productIds.map { id ->
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(id)
                    .setProductType(productType)
                    .build()
            }
        val params = QueryProductDetailsParams.newBuilder().setProductList(products).build()
        client.queryProductDetailsAsync(params) { billingResult, productDetailsResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val mapById = productDetailsResult.productDetailsList.associateBy { it.productId }
                _state.update { current ->
                    val updated =
                        current.offers.map { offer ->
                            val details = mapById[offer.productId]
                            if (details != null) {
                                val price =
                                    if (offer.isSubscription) {
                                        details.subscriptionOfferDetails
                                            ?.firstOrNull()
                                            ?.pricingPhases
                                            ?.pricingPhaseList
                                            ?.firstOrNull()
                                            ?.formattedPrice
                                            ?: offer.fallbackPrice
                                    } else {
                                        details.oneTimePurchaseOfferDetails?.formattedPrice ?: offer.fallbackPrice
                                    }
                                offer.copy(formattedPrice = price, productDetails = details)
                            } else {
                                offer
                            }
                        }
                    current.copy(offers = updated)
                }
            }
        }
    }

    private fun queryActivePurchases(client: BillingClient) {
        val subsParams = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()
        val inAppParams = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
        val collected = mutableListOf<Purchase>()
        client.queryPurchasesAsync(subsParams) { subsRes, subsList ->
            if (subsRes.responseCode == BillingClient.BillingResponseCode.OK) {
                collected.addAll(subsList)
            }
            client.queryPurchasesAsync(inAppParams) { inAppRes, inAppList ->
                if (inAppRes.responseCode == BillingClient.BillingResponseCode.OK) {
                    collected.addAll(inAppList)
                }
                handlePurchases(collected)
            }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>) {
        val targetIds =
            setOf(
                BillingUiState.PRODUCT_MONTHLY,
                BillingUiState.PRODUCT_YEARLY,
                BillingUiState.PRODUCT_LIFETIME,
            )
        val matching = purchases.filter { p -> p.products.any { it in targetIds } }
        val activePurchased = matching.any { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        val pending = matching.any { it.purchaseState == Purchase.PurchaseState.PENDING }

        val client = billingClient
        matching.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED && !it.isAcknowledged }
            .forEach { purchase ->
                val ackParams =
                    AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken)
                        .build()
                client?.acknowledgePurchase(ackParams) { }
            }

        _state.update {
            it.copy(
                hasPlayPro = activePurchased,
                isPendingPurchase = pending,
            )
        }
    }

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }
}
