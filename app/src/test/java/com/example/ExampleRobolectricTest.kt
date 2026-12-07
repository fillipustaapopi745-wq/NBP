package com.example

import android.content.Context
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.Formatters
import com.example.data.model.NamibiaGeography
import com.example.data.model.PropertyListing
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Date

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("NamBuild", appName)
    }

    @Test
    fun `firebase and google services config resources are present and valid`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("com.aistudio.nambuild.kwxmpq", context.packageName)
        assertTrue(context.getString(R.string.default_web_client_id).endsWith(".apps.googleusercontent.com"))
        assertTrue(context.getString(R.string.firestore_database_id).isNotBlank())
        assertTrue(context.getString(R.string.google_app_id).isNotBlank())
        assertTrue(FirebaseApp.getApps(context).isNotEmpty())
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

    @Test
    fun `main activity launches and navigates across all tabs without crashing`() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("explore_location_chip").assertExists()
        composeTestRule.onNodeWithTag("theme_toggle_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_map").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("interactive_namibia_map").assertExists()

        composeTestRule.onNodeWithTag("nav_builders").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("builders_tab_builders").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_saved").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("saved_tab_1").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_workspace").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("workspace_list")
            .performScrollToNode(hasTestTag("publish_listing_cta"))
        composeTestRule.onNodeWithTag("publish_listing_cta").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("account_required_dialog").assertExists()
        composeTestRule.onNodeWithTag("account_required_dismiss_button").performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun `returning home from search via top search button and bottom bar always responds`() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("category_chip_house").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("explore_search_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("interactive_namibia_map").assertExists()
        composeTestRule.onNodeWithTag("map_layers_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_explore").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("explore_location_chip").assertExists()
    }
}
