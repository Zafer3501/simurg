package com.simurg.asistani

import org.junit.Assert.assertEquals
import org.junit.Test

class BuildConfigSmokeTest {
    @Test
    fun debugBuildConfigIsDebug() {
        assertEquals(true, BuildConfig.DEBUG)
    }
}
