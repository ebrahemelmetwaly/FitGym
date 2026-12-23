package com.example.fitgym

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The installed app must carry the v3 applicationId. (The code namespace
 * stays com.example.fitgym; only the applicationId changed in v3.)
 */
@RunWith(AndroidJUnit4::class)
class FitGymPackageTest {

    @Test
    fun appContext_hasV3ApplicationId() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.ebrahemelmetwaly.fitgym", appContext.packageName)
    }
}
