package com.simurg.asistani.modules.notifications

import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationCategorizerTest {
    @Test
    fun whatsappPackageIsSocial() {
        assertEquals("sosyal", NotificationCategorizer.categorize("com.whatsapp", ""))
    }

    @Test
    fun googleMessagingPackageIsSms() {
        assertEquals("sms", NotificationCategorizer.categorize("com.google.android.apps.messaging", ""))
    }

    @Test
    fun kargoKeywordInTextIsCargo() {
        assertEquals("kargo", NotificationCategorizer.categorize("com.example.shop", "Kargonuz yola çıktı"))
    }

    @Test
    fun unknownPackageIsOther() {
        assertEquals("diger", NotificationCategorizer.categorize("com.unknown.app", ""))
    }
}
