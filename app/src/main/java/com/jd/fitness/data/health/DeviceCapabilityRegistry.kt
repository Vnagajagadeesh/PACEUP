package com.jd.fitness.data.health

/**
 * Capability registry for PACEUP 4.0 device & wearable integrations.
 * Clearly distinguishes supported Android/standard integrations from unsupported or unverified hardware.
 */
enum class IntegrationSupportStatus {
    SUPPORTED,
    PARTIAL,
    UNAVAILABLE_IN_APP
}

data class DeviceCapability(
    val id: String,
    val displayName: String,
    val supportedMetrics: List<String>,
    val status: IntegrationSupportStatus,
    val limitationNote: String
)

object DeviceCapabilityRegistry {

    val capabilities: List<DeviceCapability> = listOf(
        DeviceCapability(
            id = "health_connect",
            displayName = "Android Health Connect",
            supportedMetrics = listOf("Steps", "Sleep", "Exercise Sessions"),
            status = IntegrationSupportStatus.SUPPORTED,
            limitationNote = "Requires Android Health Connect app and explicit user permission."
        ),
        DeviceCapability(
            id = "bluetooth_gatt_hr",
            displayName = "Standard Bluetooth GATT Heart Rate",
            supportedMetrics = listOf("Heart Rate"),
            status = IntegrationSupportStatus.UNAVAILABLE_IN_APP,
            limitationNote = "BLE GATT scanning/pairing is not yet implemented in this release."
        ),
        DeviceCapability(
            id = "wear_os_companion",
            displayName = "Wear OS Companion",
            supportedMetrics = listOf("Steps", "Workouts"),
            status = IntegrationSupportStatus.UNAVAILABLE_IN_APP,
            limitationNote = "Requires dedicated Wear OS module; currently synced via Health Connect."
        )
    )

    fun getSupportedCapabilities(): List<DeviceCapability> =
        capabilities.filter { it.status == IntegrationSupportStatus.SUPPORTED }
}
