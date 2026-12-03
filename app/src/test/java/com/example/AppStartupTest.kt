package com.example

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.Robolectric
import com.example.MainActivity

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33])
class AppStartupTest {
    @Test
    fun testActivityStarts() {
        try {
            val activity = Robolectric.buildActivity(MainActivity::class.java).create().start().resume().get()
            println("Activity started successfully!")
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}
