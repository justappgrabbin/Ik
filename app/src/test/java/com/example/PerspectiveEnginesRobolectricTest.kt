package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.engine.BirthInput
import com.example.engine.FourChartSynthesisEngine
import com.example.engine.NodeCalculationMode
import com.example.engine.ZodiacFrame
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PerspectiveEnginesRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun fourChartSynthesisCalculatesAllFourZodiacFrames() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val input = BirthInput(
            name = "Test Twin",
            birthDate = "1990-06-15",
            birthTime = "14:30",
            timezoneId = "America/New_York",
            utcOffsetMinutes = -240,
            nodeMode = NodeCalculationMode.TRUE,
        )
        val synthesis = FourChartSynthesisEngine.calculateFourCharts(input, context)
        assertEquals(4, synthesis.chartsByFrame.size)
        assertTrue(synthesis.tropical.allActivatedGateNumbers.isNotEmpty())
        assertTrue(synthesis.draconicMean.allActivatedGateNumbers.isNotEmpty())
        assertTrue(synthesis.draconicTrue.allActivatedGateNumbers.isNotEmpty())
        assertTrue(synthesis.siderealFagan.allActivatedGateNumbers.isNotEmpty())
        assertEquals(5, synthesis.baseline5DVector.size)
        assertEquals(3, synthesis.frameComparisons.size)
        assertEquals(ZodiacFrame.DRACONIC_MEAN, synthesis.frameComparisons[0].targetFrame)
    }

    @Test
    fun onboardingToTwinAndEcosystemNavigationCuj() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fill_sample_profile_btn").performClick()
        composeRule.onNodeWithTag("save_profile_btn").performClick()

        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithTag("bodygraph_canvas").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("bodygraph_canvas").assertIsDisplayed()

        // Navigate across Knowledge and Lab tabs
        composeRule.onNodeWithTag("nav_knowledge").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ingest_submit_btn").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_lab").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Science Lab").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_verse").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("swarm_5d_canvas").assertIsDisplayed()
    }
}
