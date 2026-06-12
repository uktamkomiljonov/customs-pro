// benchmark/src/main/kotlin/com/vireon/customs/benchmark/BaselineProfileGenerator.kt
package com.vireon.customs.benchmark

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generateBaselineProfile() {
        rule.collect(
            packageName = "com.vireon.customs",
            maxIterations = 15,
            stableIterations = 3
        ) {
            // Launch app
            pressHome()
            startActivityAndWait()

            // Navigate through critical paths
            device.waitForIdle()

            // Home -> Calculator
            device.findObject(By.text("Калькулятор")).click()
            device.waitForIdle()

            // Navigate back
            device.pressBack()
            device.waitForIdle()

            // Home -> Create Declaration
            device.findObject(By.text("Создать декларацию")).click()
            device.waitForIdle()

            // Navigate through wizard steps
            repeat(3) {
                device.findObject(By.text("Далее")).click()
                device.waitForIdle()
            }

            // Back to home
            device.pressBack()
            device.waitForIdle()

            // HS Search
            device.findObject(By.text("Поиск HS")).click()
            device.waitForIdle()
        }
    }
}