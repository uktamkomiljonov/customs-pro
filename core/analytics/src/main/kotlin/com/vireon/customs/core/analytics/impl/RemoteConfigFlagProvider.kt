// core/featureflags/src/main/kotlin/com/vireon/customs/core/featureflags/impl/RemoteConfigFlagProvider.kt
package com.vireon.customs.core.featureflags.impl

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.vireon.customs.core.featureflags.FeatureFlag
import com.vireon.customs.core.featureflags.FlagProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.tasks.await
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteConfigFlagProvider @Inject constructor() : FlagProvider {

    private val remoteConfig: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()
    private val flagStates = mutableMapOf<FeatureFlag, MutableStateFlow<Boolean>>()

    init {
        val configSettings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(3600) // 1 hour
            .build()
        remoteConfig.setConfigSettingsAsync(configSettings)

        // Set defaults
        remoteConfig.setDefaultsAsync(mapOf(
            FeatureFlag.HS_ML_ASSIST.key to false,
            FeatureFlag.WHAT_IF_CALC.key to true,
            FeatureFlag.AR_MEASURE.key to false,
            FeatureFlag.DOC_OCR.key to true,
            FeatureFlag.PAYMENT_GATEWAY_2.key to false
        ))
    }

    suspend fun fetchAndActivate() {
        try {
            val activated = remoteConfig.fetchAndActivate().await()
            if (activated) {
                Timber.d("Remote config fetched and activated")
                updateAllFlags()
            } else {
                Timber.d("Remote config fetched but not activated (no changes)")
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to fetch remote config")
        }
    }

    private fun updateAllFlags() {
        FeatureFlag.values().forEach { flag ->
            val state = flagStates.getOrPut(flag) { MutableStateFlow(getDefaultValue(flag)) }
            state.value = remoteConfig.getBoolean(flag.key)
        }
    }

    override fun isEnabled(flag: FeatureFlag): Boolean {
        return remoteConfig.getBoolean(flag.key)
    }

    override fun flow(flag: FeatureFlag): Flow<Boolean> {
        return flagStates.getOrPut(flag) {
            MutableStateFlow(remoteConfig.getBoolean(flag.key))
        }
    }

    private fun getDefaultValue(flag: FeatureFlag): Boolean = when (flag) {
        FeatureFlag.WHAT_IF_CALC, FeatureFlag.DOC_OCR -> true
        else -> false
    }
}

// Update FeatureFlag enum
enum class FeatureFlag(val key: String) {
    HS_ML_ASSIST("feature_hs_ml_assist"),
    WHAT_IF_CALC("feature_what_if_calc"),
    AR_MEASURE("feature_ar_measure"),
    DOC_OCR("feature_doc_ocr"),
    PAYMENT_GATEWAY_2("feature_payment_gateway_2")
}