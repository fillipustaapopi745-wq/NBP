package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.Formatters
import com.example.data.model.NamibiaGeography
import com.example.data.model.PropertyListing
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Date

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("NamBuild", appName)
    }

    @Test
    fun `namibia geography contains all 14 regions and major cities`() {
        assertEquals(14, NamibiaGeography.regions.size)
        assertTrue(NamibiaGeography.findCity("Windhoek")?.region == "Khomas")
        assertTrue(NamibiaGeography.findCity("Swakopmund")?.region == "Erongo")
        assertTrue(NamibiaGeography.findCity("Oshakati")?.region == "Oshana")
    }

    @Test
    fun `listing expiry and compact currency formatting work accurately`() {
        val now = 1_700_000_000_000L
        val expiringSoon = PropertyListing(
            id = "test_expiring",
            priceAmount = 1_450_000L,
            expiresAt = Timestamp(Date(now + 2 * 86_400_000L)),
            status = "published"
        )
        val expired = PropertyListing(
            id = "test_expired",
            expiresAt = Timestamp(Date(now - 60_000L)),
            status = "published"
        )
        assertFalse(expiringSoon.isListingExpired(now))
        assertTrue(expiringSoon.isListingExpiringSoon(now))
        assertTrue(expired.isListingExpired(now))
        assertEquals("N$ 1.45M", Formatters.formatCompactNamb(expiringSoon.priceAmount))
    }
}
