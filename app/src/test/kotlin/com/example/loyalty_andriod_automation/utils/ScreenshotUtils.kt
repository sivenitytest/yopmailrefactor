package com.example.loyalty_andriod_automation.utils

import com.example.loyalty_andriod_automation.config.DeviceSession
import io.appium.java_client.android.AndroidDriver
import org.openqa.selenium.OutputType
import org.openqa.selenium.TakesScreenshot
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object ScreenshotUtils {

    fun takeScreenshot(driver: AndroidDriver, testName: String): String? {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
        val udidSuffix = DeviceSession.currentUdid()
            .replace(":", "-")
        val fileName = "${testName}_${udidSuffix}_$timeStamp.png"
        val directory = File("app/build/screenshots/")
        
        if (!directory.exists()) {
            directory.mkdirs()
        }

        val destination = File(directory, fileName)

        return try {
            val source = (driver as TakesScreenshot).getScreenshotAs(OutputType.FILE)
            source.copyTo(destination, overwrite = true)
            println("Screenshot saved to: ${destination.absolutePath}")
            destination.absolutePath
        } catch (e: Exception) {
            println("Failed to capture screenshot: ${e.message}")
            null
        }
    }
}
