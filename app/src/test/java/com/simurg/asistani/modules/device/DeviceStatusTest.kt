package com.simurg.asistani.modules.device

import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceStatusTest {
    @Test
    fun summaryFormatsAllFieldsAsString() {
        val status = DeviceStatus(42, 1024, "wifi", 36.5f)
        assertEquals("%42 · 1024 MB · wifi · 36.5C", DeviceStatusFormatter.summary(status))
    }

    @Test
    fun summaryReplacesMissingThermalWithNone() {
        val status = DeviceStatus(10, 512, "wifi", null)
        assertEquals("%10 · 512 MB · wifi · yok", DeviceStatusFormatter.summary(status))
    }

    @Test
    fun batteryPctIsClampedToZeroHundred() {
        val over = DeviceStatus(150, 1024, "wifi", null)
        assertEquals("%100 · 1024 MB · wifi · yok", DeviceStatusFormatter.summary(over))
        val under = DeviceStatus(-5, 1024, "wifi", null)
        assertEquals("%0 · 1024 MB · wifi · yok", DeviceStatusFormatter.summary(under))
    }
}
