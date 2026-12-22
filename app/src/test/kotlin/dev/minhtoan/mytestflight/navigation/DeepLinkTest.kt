package dev.minhtoan.mytestflight.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeepLinkTest {

    @Test
    fun `app link targets the app`() {
        assertEquals("com.company.crm", deepLinkAppId("testflight://apps/com.company.crm"))
        assertEquals("blank_app", deepLinkAppId("testflight://apps/blank_app/"))
    }

    @Test
    fun `scheme and host are case insensitive but the id is not`() {
        assertEquals("com.Demo", deepLinkAppId("TestFlight://Apps/com.Demo"))
    }

    @Test
    fun `query and fragment are ignored`() {
        assertEquals("crm", deepLinkAppId("testflight://apps/crm?from=chat#latest"))
    }

    @Test
    fun `links without an app only open MyTestflight`() {
        listOf(
            null,
            "",
            "testflight:",
            "testflight://",
            "testflight:///",
            "testflight://apps",
            "testflight://apps/",
            "testflight://settings/crm",
        ).forEach { assertNull("$it", deepLinkAppId(it)) }
    }

    @Test
    fun `malformed or foreign links are rejected`() {
        listOf(
            "https://apps/crm",
            "testflight://apps/crm/versions/1.0",
            "testflight://apps/..",
            "testflight://apps/..%2Fhealth",
            "testflight://apps/a b",
            "testflight://apps/" + "a".repeat(65),
        ).forEach { assertNull(it, deepLinkAppId(it)) }
    }
}
