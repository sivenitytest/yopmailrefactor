package com.example.loyalty_andriod_automation.config

/**
 * Per-thread overrides for parallel runs (local emulators or BrowserStack devices).
 */
object DeviceSession {

    private val udid = ThreadLocal<String?>()
    private val systemPort = ThreadLocal<Int?>()

    private val bsDeviceName = ThreadLocal<String?>()
    private val bsOsVersion = ThreadLocal<String?>()
    private val bsSessionName = ThreadLocal<String?>()

    fun setLocalDevice(udid: String, systemPort: Int) {
        this.udid.set(udid)
        this.systemPort.set(systemPort)
    }

    fun setBrowserStack(deviceName: String, osVersion: String, sessionName: String) {
        bsDeviceName.set(deviceName)
        bsOsVersion.set(osVersion)
        bsSessionName.set(sessionName)
    }

    fun clear() {
        udid.remove()
        systemPort.remove()
        bsDeviceName.remove()
        bsOsVersion.remove()
        bsSessionName.remove()
    }

    fun currentUdid(): String = udid.get()?.takeIf { it.isNotBlank() } ?: Config.udid

    fun currentSystemPort(): Int? = systemPort.get()

    fun currentBsDeviceName(): String? = bsDeviceName.get()?.takeIf { it.isNotBlank() }

    fun currentBsOsVersion(): String? = bsOsVersion.get()?.takeIf { it.isNotBlank() }

    fun currentBsSessionName(): String? = bsSessionName.get()?.takeIf { it.isNotBlank() }
}
