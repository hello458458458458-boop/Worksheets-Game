package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.model.ActivityId
import com.example.viewmodel.AppScreen
import com.example.viewmodel.BrightSheetViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BrightSheetRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `welcome screen navigates to home displaying 13 activities and level lock progression`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithText("BrightSheet").assertIsDisplayed()
        composeRule.onNodeWithTag("start_learning_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("All Activities (13)").assertIsDisplayed()
        composeRule.onNodeWithTag("activity_card_1").assertIsDisplayed()
        composeRule.onNodeWithTag("activity_card_1").performClick()
        composeRule.waitForIdle()

        // Level 1 is unlocked, Level 2 is locked initially
        composeRule.onNodeWithTag("level_card_1").assertIsDisplayed()
        composeRule.onNodeWithTag("level_card_2").performClick()
        composeRule.waitForIdle()
        // Should still remain on LevelSelectScreen because Level 2 is locked
        composeRule.onNodeWithTag("level_card_1").assertIsDisplayed()
    }

    @Test
    fun `viewmodel progression unlocks next level, restarts fresh on game over, and celebrates 130 levels`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = BrightSheetViewModel(app)

        vm.enterHome()
        vm.startLevel(ActivityId.DICE_ADDITION, 1)
        val initialSig = vm.uiState.value.currentLevelData!!.signature

        // Simulate Game Over
        vm.submitLevelResult(passed = false)
        assertFalse(vm.uiState.value.progress.isLevelCompleted(ActivityId.DICE_ADDITION, 1))

        // Retry same level -> must produce fresh non-repeating content
        vm.retryFreshSameLevel()
        val retrySig = vm.uiState.value.currentLevelData!!.signature
        assertNotEquals(initialSig, retrySig)

        // Pass Level 1 -> unlocks Level 2
        vm.submitLevelResult(passed = true)
        assertTrue(vm.uiState.value.progress.isLevelCompleted(ActivityId.DICE_ADDITION, 1))
        assertTrue(vm.uiState.value.progress.isLevelUnlocked(ActivityId.DICE_ADDITION, 2))
        assertFalse(vm.uiState.value.progress.isLevelUnlocked(ActivityId.DICE_ADDITION, 3))

        // Complete all 130 levels programmatically to verify Grand Celebration trigger
        for (act in ActivityId.entries) {
            for (lvl in 1..ActivityId.LEVELS_PER_ACTIVITY) {
                vm.startLevel(act, lvl)
                vm.submitLevelResult(passed = true)
            }
        }
        assertEquals(130, vm.uiState.value.progress.totalCompletedLevels)
        assertTrue(vm.uiState.value.progress.isAll130Completed)
        vm.openGrandCelebration()
        assertEquals(AppScreen.GrandCelebration, vm.uiState.value.screen)
    }
}
