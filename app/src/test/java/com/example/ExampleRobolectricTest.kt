package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.config.AppConfigDefaults
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Dark Terminal", appName)
    }

    @Test
    fun `url and email validation rejects insecure or empty values`() {
        assertFalse(AppConfigDefaults.isValidHttpsUrl(""))
        assertFalse(AppConfigDefaults.isValidHttpsUrl("http://example.com"))
        assertTrue(AppConfigDefaults.isValidHttpsUrl("https://nmap.org/docs.html"))
        assertFalse(AppConfigDefaults.isValidEmail("invalid"))
        assertTrue(AppConfigDefaults.isValidEmail("admin@example.org"))
    }
}
