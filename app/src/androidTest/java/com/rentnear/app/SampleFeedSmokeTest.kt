package com.rentnear.app

import androidx.test.platform.app.InstrumentationRegistry
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URI
import javax.net.ssl.HttpsURLConnection

class SampleFeedSmokeTest {
    @Test
    fun readsAndParsesSampleListing() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val hostedUrl = InstrumentationRegistry.getArguments().getString("sampleJsonUrl")
        val json = if (hostedUrl == null) {
            instrumentation.context.assets.open("sample-listings.json").bufferedReader().use {
                it.readText()
            }
        } else {
            fetchHostedFeed(hostedUrl)
        }

        val feed = JSONObject(json)
        assertEquals(1, feed.getInt("schemaVersion"))
        val listings = feed.getJSONArray("listings")
        assertTrue("The feed must contain at least one sample listing.", listings.length() > 0)
        val listing = listings.getJSONObject(0)
        assertTrue(listing.getString("id").isNotBlank())
        assertTrue(listing.getString("title").isNotBlank())
        assertTrue(listing.getString("area").isNotBlank())
        assertTrue(listing.getDouble("latitude") in -90.0..90.0)
        assertTrue(listing.getDouble("longitude") in -180.0..180.0)
        assertTrue(listing.getInt("monthlyRentBdt") > 0)
    }

    private fun fetchHostedFeed(url: String): String {
        val uri = URI(url)
        require(uri.scheme == "https" && uri.host != null) { "Use the raw HTTPS feed URL." }
        val connection = uri.toURL().openConnection() as HttpsURLConnection
        return try {
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.instanceFollowRedirects = false
            assertEquals("HTTP status for the hosted feed", 200, connection.responseCode)
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}
