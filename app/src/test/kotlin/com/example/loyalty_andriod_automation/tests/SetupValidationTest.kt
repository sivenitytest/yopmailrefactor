package com.example.loyalty_andriod_automation.tests

import com.example.loyalty_andriod_automation.utils.DriverFactory
import org.testng.annotations.Test

class SetupValidationTest {

    @Test
    fun verifyEnvironment() {
        println("Java Version: ${System.getProperty("java.version")}")

        val driver = DriverFactory.createDriver()

        println("Platform: ${driver.capabilities.platformName}")
        println("Device Name: ${driver.capabilities.getCapability("appium:deviceName")}")
        println("SUCCESS: Appium session created")

        driver.quit()
    }
}
