package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import com.example.ui.SplashScreen
import com.example.ui.theme.AdeyatiTheme

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33])
class AdeyatiTests {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun splashScreenShowsTitle() {
        composeTestRule.setContent {
            AdeyatiTheme {
                SplashScreen()
            }
        }
        composeTestRule.onNodeWithText("المسلم").assertExists()
    }
}
