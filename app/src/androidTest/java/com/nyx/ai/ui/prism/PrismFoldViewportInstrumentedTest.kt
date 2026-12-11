package com.nyx.ai.ui.prism

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.floor

@RunWith(AndroidJUnit4::class)
class PrismFoldViewportInstrumentedTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun continuousPaneMovesWithoutRecreatingItsInteractiveContent() {
        var fold by mutableStateOf<PrismFold?>(null)
        var measured = Rect.Zero
        compose.setContent {
            PrismFoldViewport(fold) {
                Box(Modifier.fillMaxSize().onGloballyPositioned { measured = it.boundsInWindow() }) {
                    var count by remember { mutableIntStateOf(0) }
                    Button(onClick = { count++ }) { Text("Clicked $count") }
                }
            }
        }
        compose.onNodeWithText("Clicked 0").performClick()
        compose.runOnIdle {
            assertTrue(measured.width > 100)
            val hingeStart = floor(measured.left + measured.width / 3f).toInt()
            fold = PrismFold(vertical = true, start = hingeStart, end = hingeStart + 12)
        }
        compose.onNodeWithText("Clicked 1").assertIsDisplayed()
        compose.runOnIdle { assertTrue(measured.left >= checkNotNull(fold).end) }

        compose.onNodeWithText("Clicked 1").performClick()
        compose.runOnIdle { fold = null }
        compose.onNodeWithText("Clicked 2").assertIsDisplayed()
    }
}
