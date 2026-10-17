package com.deepwork.app.platform.oem

import com.deepwork.app.domain.model.OemGuidance
import com.deepwork.app.domain.repository.OemGuidanceRepository
import com.deepwork.app.domain.repository.SettingsRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OemGuidanceProvider
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
    ) : OemGuidanceRepository {
        private val manufacturerDetector = ManufacturerDetector()

        override fun currentGuidance(): OemGuidance =
            when (manufacturerDetector.detect()) {
                DeviceManufacturer.VIVO -> vivoGuidance()
                DeviceManufacturer.SAMSUNG -> samsungGuidance()
                DeviceManufacturer.OPPO_REALME -> oppoRealmeGuidance()
                DeviceManufacturer.ONEPLUS -> onePlusGuidance()
                DeviceManufacturer.XIAOMI_POCO -> xiaomiPocoFallback()
                DeviceManufacturer.GENERIC -> genericGuidance()
            }

        override suspend fun acknowledgeGuidance() {
            settingsRepository.acknowledgeOemGuidance()
        }

        private fun vivoGuidance() =
            OemGuidance(
                deviceLabel = "vivo",
                summary = "vivo may restrict background activity separately from Android's standard battery setting.",
                steps =
                    listOf(
                        "Open Settings and find Deep Work in App management.",
                        "Look for Allow background usage or the equivalent background-activity control.",
                        "Keep Deep Work allowed while a focus commitment is active.",
                    ),
                isGenericFallback = false,
            )

        private fun samsungGuidance() =
            OemGuidance(
                deviceLabel = "Samsung",
                summary =
                    "Samsung can place unused apps in sleeping lists that limit background work.",
                steps =
                    listOf(
                        "Open Settings > Battery and device care > Battery > Background usage limits.",
                        "Keep Deep Work out of Sleeping apps and Deep sleeping apps.",
                        "In Deep Work app info, allow background battery use if your device offers that option.",
                    ),
                isGenericFallback = false,
            )

        private fun oppoRealmeGuidance() =
            OemGuidance(
                deviceLabel = "OPPO / realme",
                summary =
                    "OPPO and realme background controls can stop apps independently of the standard " +
                        "battery setting.",
                steps =
                    listOf(
                        "Open Settings and find Deep Work in App management.",
                        "Look for App battery management, App battery usage, or a background activity control.",
                        "Allow Deep Work to run in the background while you rely on focus protection.",
                    ),
                isGenericFallback = false,
            )

        private fun onePlusGuidance() =
            OemGuidance(
                deviceLabel = "OnePlus",
                summary =
                    "OnePlus battery optimization can limit background work unless Deep Work is allowed " +
                        "to keep running.",
                steps =
                    listOf(
                        "Open Settings > Battery and look for Optimize battery use.",
                        "Set Deep Work to Don't optimize if the option is available.",
                        "Allow background activity for Deep Work when your device offers a separate control.",
                    ),
                isGenericFallback = false,
            )

        private fun xiaomiPocoFallback() =
            OemGuidance(
                deviceLabel = "Xiaomi / POCO",
                summary =
                    "Background settings vary across Xiaomi and POCO devices. Deep Work has not yet " +
                        "verified device-specific steps for this family.",
                steps =
                    listOf(
                        "Open your device's App info or battery settings for Deep Work.",
                        "Keep background activity allowed while you rely on focus protection.",
                        "Use your device documentation if the setting names differ.",
                    ),
                isGenericFallback = true,
            )

        private fun genericGuidance() =
            OemGuidance(
                deviceLabel = "your device",
                summary = "Some Android devices restrict background work to save battery.",
                steps =
                    listOf(
                        "Open your device's App info or battery settings for Deep Work.",
                        "Keep background activity allowed while you rely on focus protection.",
                    ),
                isGenericFallback = true,
            )
    }
