package com.myworkout

import android.content.Context
import android.content.res.Configuration
import android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ThemeSettingsFlowTest {
    @Test
    fun explicitThemesSurviveRelaunchAndSystemModeUsesDeviceTheme() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val preferences =
            instrumentation.targetContext.getSharedPreferences(
                "workout_settings",
                Context.MODE_PRIVATE,
            )
        val original = preferences.getString("theme_mode", null)
        val actions = UiActions(UiDevice.getInstance(instrumentation))
        fun assertBars(scenario: ActivityScenario<MainActivity>, light: Boolean) {
            instrumentation.waitForIdleSync()
            scenario.onActivity { activity ->
                val appearance = activity.window.insetsController!!.systemBarsAppearance
                assertEquals(light, appearance and APPEARANCE_LIGHT_STATUS_BARS != 0)
            }
        }
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                actions.click("設定")
                actions.click("ライト")
                actions.click("閉じる")
                actions.visible("今日のトレーニング")
                assertBars(scenario, light = true)
            }
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                assertBars(scenario, light = true)
                actions.click("設定")
                actions.click("ダーク")
                actions.click("閉じる")
                actions.visible("今日のトレーニング")
                assertBars(scenario, light = false)
            }
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                assertBars(scenario, light = false)
                actions.click("設定")
                actions.click("システム設定に合わせる")
                actions.click("閉じる")
                val night =
                    instrumentation.targetContext.resources.configuration.uiMode and
                        Configuration.UI_MODE_NIGHT_MASK
                assertBars(scenario, light = night != Configuration.UI_MODE_NIGHT_YES)
            }
        } finally {
            preferences.edit().putString("theme_mode", original).commit()
        }
    }
}
