package com.example.loyalty_andriod_automation.helpers

import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step

object EmailOtpHelper {

    @Step("Wait for verification code email at {email} (Chrome / Yopmail)")
    fun waitForVerificationCode(
        driver: AndroidDriver,
        email: String
    ): String = YopmailChromeHelper(driver).waitForVerificationCode(email)
}
