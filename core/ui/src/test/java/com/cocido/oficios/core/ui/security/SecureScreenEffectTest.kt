package com.cocido.oficios.core.ui.security

import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SecureScreenEffectTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun appliesAndClearsFlagSecureWhenComposableLeaves() {
        val showSensitive = mutableStateOf(true)
        composeRule.setContent {
            if (showSensitive.value) {
                SecureScreenEffect()
            }
        }

        composeRule.runOnIdle {
            val flags = composeRule.activity.window.attributes.flags
            assertTrue((flags and WindowManager.LayoutParams.FLAG_SECURE) != 0)
        }

        composeRule.runOnUiThread {
            showSensitive.value = false
        }
        composeRule.waitForIdle()

        composeRule.runOnIdle {
            val flags = composeRule.activity.window.attributes.flags
            assertFalse((flags and WindowManager.LayoutParams.FLAG_SECURE) != 0)
        }
    }
}
