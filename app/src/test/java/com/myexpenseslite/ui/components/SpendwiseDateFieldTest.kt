package com.myexpenseslite.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SpendwiseDateFieldTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun dateField_announcesTheSelectedDate() {
        composeRule.setContent {
            SpendwiseDateField(
                label = "Start date",
                date = LocalDate.of(2026, 12, 2),
                onDateChange = {},
            )
        }

        composeRule.onNodeWithContentDescription("Start date, Dec 2, 2026").assertIsDisplayed()
    }

    @Test
    fun dateField_clearActionClearsAnOptionalDate() {
        var selected: LocalDate? = LocalDate.of(2026, 12, 2)
        composeRule.setContent {
            var date by mutableStateOf(selected)
            SpendwiseDateField(
                label = "Deadline",
                date = date,
                onDateChange = {
                    date = it
                    selected = it
                },
                optional = true,
            )
        }

        composeRule.onNodeWithContentDescription("Deadline, Dec 2, 2026").performClick()
        composeRule.onNodeWithText("Clear").performClick()
        composeRule.waitForIdle()

        assertEquals(null, selected)
    }

    @Test
    fun dateField_opensPickerAndReturnsSelectedDate() {
        var selected: LocalDate? = null
        composeRule.setContent {
            var date by mutableStateOf<LocalDate?>(null)
            SpendwiseDateField(
                label = "Start date",
                date = date,
                onDateChange = {
                    date = it
                    selected = it
                },
            )
        }

        composeRule.onNodeWithContentDescription("Start date, not set").performClick()
        composeRule.onNodeWithText("Select date").assertIsDisplayed()
        composeRule.onNodeWithText("OK").performClick()
        composeRule.waitForIdle()

        assertNotNull(selected)
        assertEquals(LocalDate.now(), selected)
    }
}
