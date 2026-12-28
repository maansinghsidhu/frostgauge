package com.northfield.frostgauge.data

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.frostgauge.BuildConfig
import com.northfield.frostgauge.data.local.RackAssetEntity
import com.northfield.frostgauge.data.local.ServiceTicketEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAuthState(
    val isFirebaseConfigured: Boolean = false,
    val uid: String? = null,
    val email: String? = null,
    val displayName: String? = null,
    val lastSyncedCount: Int = 0,
    val isSyncing: Boolean = false,
    val errorMessage: String? = null,
)

class CloudSyncRepository(private val context: Context) {
    private val appContext = context.applicationContext
    private val _authState = MutableStateFlow(readInitialAuthState())
    val authState: StateFlow<CloudAuthState> = _authState.asStateFlow()

    private fun isFirebaseReady(): Boolean = FirebaseApp.getApps(appContext).isNotEmpty()

    private fun tenantAuthOrNull(): FirebaseAuth? {
        if (!isFirebaseReady()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }

    private fun firestoreOrNull(): FirebaseFirestore? {
        if (!isFirebaseReady()) return null
        return runCatching {
            FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
        }.getOrNull()
    }

    private fun readInitialAuthState(): CloudAuthState {
        val ready = isFirebaseReady()
        val user = if (ready) tenantAuthOrNull()?.currentUser else null
        return CloudAuthState(
            isFirebaseConfigured = ready,
            uid = user?.uid,
            email = user?.email,
            displayName = user?.displayName,
        )
    }

    suspend fun signInWithGoogle(activity: Activity): Result<Unit> =
        withContext(Dispatchers.IO) {
            val auth = tenantAuthOrNull()
            val webClientIdRes =
                appContext.resources.getIdentifier(
                    "default_web_client_id",
                    "string",
                    appContext.packageName,
                )
            val webClientId = if (webClientIdRes != 0) appContext.getString(webClientIdRes) else ""
            if (auth == null || webClientId.isBlank()) {
                val reason = "Google Sign-In is unavailable in this build configuration."
                _authState.value = _authState.value.copy(errorMessage = reason)
                return@withContext Result.failure(IllegalStateException(reason))
            }

            runCatching {
                val googleIdOption =
                    GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(false)
                        .setServerClientId(webClientId)
                        .build()
                val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
                val manager = CredentialManager.create(activity)
                val response = manager.getCredential(activity, request)
                val tokenCred = GoogleIdTokenCredential.createFrom(response.credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(tokenCred.idToken, null)
                val authResult = auth.signInWithCredential(firebaseCred).await()
                val user = authResult.user
                _authState.value =
                    CloudAuthState(
                        isFirebaseConfigured = true,
                        uid = user?.uid,
                        email = user?.email,
                        displayName = user?.displayName,
                    )
            }.onFailure { err ->
                _authState.value = _authState.value.copy(errorMessage = err.message)
            }
        }

    fun signOut() {
        tenantAuthOrNull()?.signOut()
        _authState.value = CloudAuthState(isFirebaseConfigured = isFirebaseReady())
    }

    suspend fun syncRecords(
        tickets: List<ServiceTicketEntity>,
        assets: List<RackAssetEntity>,
        settings: UserSettings,
    ): Result<Int> =
        withContext(Dispatchers.IO) {
            val auth = tenantAuthOrNull()
            val db = firestoreOrNull()
            val uid = auth?.currentUser?.uid
            if (auth == null || db == null || uid.isNullOrBlank()) {
                return@withContext Result.failure(IllegalStateException("Sign in required for cloud sync."))
            }
            _authState.value = _authState.value.copy(isSyncing = true, errorMessage = null)
            runCatching {
                val userRoot = db.collection("users").document(uid)
                var count = 0
                tickets.take(100).forEach { t ->
                    val data =
                        mapOf(
                            "id" to t.id,
                            "customerName" to t.customerName,
                            "unitTag" to t.unitTag,
                            "refrigerantId" to t.refrigerantId,
                            "refrigerantCode" to t.refrigerantCode,
                            "meteringType" to t.meteringType,
                            "suctionPsig" to t.suctionPsig,
                            "liquidPsig" to t.liquidPsig,
                            "superheatF" to t.superheatF,
                            "subcoolingF" to t.subcoolingF,
                            "verdict" to t.verdict,
                            "notes" to t.notes,
                            "createdAtEpochMs" to t.createdAtEpochMs,
                        )
                    userRoot.collection("records").document("service_tickets")
                        .collection("items").document(t.id)
                        .set(data, SetOptions.merge()).await()
                    count++
                }
                assets.take(100).forEach { a ->
                    val data =
                        mapOf(
                            "id" to a.id,
                            "siteName" to a.siteName,
                            "unitTag" to a.unitTag,
                            "manufacturer" to a.manufacturer,
                            "modelNumber" to a.modelNumber,
                            "refrigerantId" to a.refrigerantId,
                            "targetSubcoolingF" to a.targetSubcoolingF,
                            "factoryChargeOz" to a.factoryChargeOz,
                            "updatedAtEpochMs" to a.updatedAtEpochMs,
                        )
                    userRoot.collection("records").document("rack_assets")
                        .collection("items").document(a.id)
                        .set(data, SetOptions.merge()).await()
                    count++
                }
                userRoot.collection("preferences").document("app_settings")
                    .set(
                        mapOf(
                            "unitSystem" to settings.unitSystem.name,
                            "elevationFt" to settings.elevationFt,
                            "selectedRefrigerantId" to settings.selectedRefrigerantId,
                        ),
                        SetOptions.merge(),
                    ).await()
                _authState.value =
                    _authState.value.copy(
                        isSyncing = false,
                        lastSyncedCount = count,
                        errorMessage = null,
                    )
                count
            }.onFailure { err ->
                _authState.value = _authState.value.copy(isSyncing = false, errorMessage = err.message)
            }
        }
}
