package com.example

import android.content.Context
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.ui.i18n.appStringsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `read string from context and verify bilingual strings`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())

    val en = appStringsFor(isFarsi = false)
    val fa = appStringsFor(isFarsi = true)
    assertEquals("SK Messages", en.appName)
    assertEquals("پیامک SK", fa.appName)
    composeTestRule.onNodeWithTag("inbox_search_input").assertExists()
    composeTestRule.onNodeWithTag("start_chat_fab").assertExists()
  }
}
