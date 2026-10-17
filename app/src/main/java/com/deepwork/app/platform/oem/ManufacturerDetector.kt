package com.deepwork.app.platform.oem

import android.os.Build
import java.util.Locale

class ManufacturerDetector {
    fun detect(): DeviceManufacturer {
        val identifiers =
            listOf(Build.MANUFACTURER, Build.BRAND)
                .joinToString(separator = " ")
                .lowercase(Locale.ROOT)

        return when {
            "vivo" in identifiers -> DeviceManufacturer.VIVO
            "samsung" in identifiers -> DeviceManufacturer.SAMSUNG
            "oneplus" in identifiers -> DeviceManufacturer.ONEPLUS
            "oppo" in identifiers || "realme" in identifiers -> DeviceManufacturer.OPPO_REALME
            "xiaomi" in identifiers || "poco" in identifiers || "redmi" in identifiers ->
                DeviceManufacturer.XIAOMI_POCO

            else -> DeviceManufacturer.GENERIC
        }
    }
}
