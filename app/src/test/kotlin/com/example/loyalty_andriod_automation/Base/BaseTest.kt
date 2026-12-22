package com.example.loyalty_andriod_automation.base

import com.example.loyalty_andriod_automation.config.AppConstants
import com.example.loyalty_andriod_automation.config.DeviceSession
import com.example.loyalty_andriod_automation.utils.DriverFactory
import com.example.loyalty_andriod_automation.utils.ScreenshotUtils
import com.example.loyalty_andriod_automation.utils.StepLog
import com.example.loyalty_andriod_automation.utils.TestReportListener
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Attachment
import org.openqa.selenium.OutputType
import org.openqa.selenium.TakesScreenshot
import org.testng.ITestContext
import org.testng.ITestResult
import org.testng.annotations.*
import java.lang.reflect.Method

@Listeners(TestReportListener::class)
open class BaseTest {

    lateinit var driver: AndroidDriver

    @BeforeSuite(alwaysRun = true)
    fun startAppium() {
        DriverFactory.startService()
    }

    @AfterSuite(alwaysRun = true)
    fun stopAppium() {
        DriverFactory.stopService()
    }

    @BeforeMethod(alwaysRun = true)
    @Parameters(
        "deviceUdid",
        "systemPort",
        "bsDeviceName",
        "bsOsVersion",
        "bsSessionName",
    )
    fun setup(
        method: Method,
        @Optional("") deviceUdid: String,
        @Optional("0") systemPort: String,
        @Optional("") bsDeviceName: String,
        @Optional("") bsOsVersion: String,
        @Optional("") bsSessionName: String,
        context: ITestContext,
    ) {
        val xmlTest = context.currentXmlTest

        val bsName = bsDeviceName.ifBlank { xmlTest.getParameter("bsDeviceName") ?: "" }
        val bsOs = bsOsVersion.ifBlank { xmlTest.getParameter("bsOsVersion") ?: "" }
        val bsSession = bsSessionName.ifBlank { xmlTest.getParameter("bsSessionName") ?: "" }
        val udid = deviceUdid.ifBlank { xmlTest.getParameter("deviceUdid") ?: "" }
        val portParam = if (systemPort == "0" || systemPort.isBlank()) {
            xmlTest.getParameter("systemPort") ?: "0"
        } else {
            systemPort
        }

        val testDescription = method.getAnnotation(Test::class.java)?.description?.takeIf { it.isNotBlank() }
        StepLog.beginTest(method.name, testDescription)

        if (bsName.isNotBlank() && bsOs.isNotBlank()) {
            val sessionLabel = bsSession.ifBlank { "${method.name} - $bsName" }
            DeviceSession.setBrowserStack(bsName, bsOs, sessionLabel)
            StepLog.detail("BrowserStack device=$bsName os=$bsOs session=$sessionLabel")
        }
        if (udid.isNotBlank()) {
            val port = portParam.toIntOrNull()?.takeIf { it > 0 }
                ?: error("Parallel local run requires a unique systemPort per device (e.g. 8200, 8201)")
            DeviceSession.setLocalDevice(udid, port)
            StepLog.detail("Local device udid=$udid systemPort=$port")
        }

        StepLog.step("Start Appium session and launch application")
        driver = DriverFactory.createDriver()

        if (driver.isDeviceLocked) {
            driver.unlockDevice()
        }

        driver.activateApp(AppConstants.appPackage)
    }

    @AfterMethod(alwaysRun = true)
    fun teardown(result: ITestResult) {
        val testName = result.method.methodName

        if (!::driver.isInitialized) {
            DeviceSession.clear()
            StepLog.endTest("ERROR (no driver)")
            return
        }

        when (result.status) {
            ITestResult.FAILURE -> {
                StepLog.info("Failure reason: ${result.throwable?.message}")
                saveScreenshot(testName)
                ScreenshotUtils.takeScreenshot(driver, testName)
            }
            ITestResult.SKIP -> Unit
            ITestResult.SUCCESS -> Unit
        }

        val statusLabel = when (result.status) {
            ITestResult.SUCCESS -> "PASSED"
            ITestResult.FAILURE -> "FAILED"
            ITestResult.SKIP -> "SKIPPED"
            else -> "FINISHED"
        }

        StepLog.step("Close application and end driver session")
        try {
            driver.terminateApp(AppConstants.appPackage)
        } catch (e: Exception) {
            println("Error terminating app: ${e.message}")
        }

        driver.quit()
        DeviceSession.clear()
        StepLog.endTest(statusLabel)
    }

    @Attachment(value = "Failure Screenshot - {testName}", type = "image/png")
    fun saveScreenshot(testName: String): ByteArray {
        return (driver as TakesScreenshot).getScreenshotAs(OutputType.BYTES)
    }
}
