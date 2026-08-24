package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AppReleaseInfo
import com.example.data.model.DownloadState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
        assertEquals("AM Power", appName)
    }

    @Test
    fun `verify release info defaults`() {
        val releaseInfo = AppReleaseInfo()
        assertEquals("AM Power", releaseInfo.appName)
        assertEquals("1.2.4", releaseInfo.latestVersion)
        assertEquals("28.4 MB", releaseInfo.fileSizeFormatted)
        assertTrue(releaseInfo.isUpdateAvailable)
        assertTrue(releaseInfo.officialDownloadUrl.startsWith("https://"))
    }
}
