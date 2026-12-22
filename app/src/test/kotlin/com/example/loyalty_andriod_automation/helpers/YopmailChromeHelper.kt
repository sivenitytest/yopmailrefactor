package com.example.loyalty_andriod_automation.helpers

import com.example.loyalty_andriod_automation.config.Config
import com.example.loyalty_andriod_automation.config.Timeouts
import com.example.loyalty_andriod_automation.pages.NewPasswordPage
import com.example.loyalty_andriod_automation.testdata.TestData
import com.example.loyalty_andriod_automation.utils.FrameworkLog
import com.example.loyalty_andriod_automation.utils.WaitUtils
import com.example.loyalty_andriod_automation.utils.yopmail.ResetPasswordLinkExtractor
import com.example.loyalty_andriod_automation.utils.yopmail.VerificationCodeExtractor
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By
import org.openqa.selenium.WebElement

/**
 * Opens Yopmail in mobile Chrome, reads the latest mail from the UI / page source, returns OTP.
 */
class YopmailChromeHelper(
    private val driver: AndroidDriver
) {

    // -------------------------------------------------------------------------
    // Locators & XPath helpers
    // -------------------------------------------------------------------------

    private val chromePackage: String = TestData.Otp.chromePackage

    private val chromeAcceptButtons = listOf(
        By.id("com.android.chrome:id/terms_accept"),
        By.id("com.android.chrome:id/negative_button"),
        By.xpath("//*[contains(@text, 'Accept') and contains(@text, 'Continue')]"),
        By.xpath("//*[@text='Use without an account' or @text='No thanks' or @text='No Thanks']")
    )

    private val yopmailLoginField = By.xpath(
        "//android.widget.EditText[contains(@resource-id, 'login') " +
                "or contains(@text, '@yopmail') or @hint='Enter your inbox here']"
    )

    private val yopmailCheckInbox = By.xpath(
        "//*[contains(@text, 'Check Inbox') or contains(@text, 'Check inbox') " +
                "or contains(@content-desc, 'Check')]"
    )

    private val inboxLoadedMarkers = listOf(
        By.xpath("//*[contains(@text, 'today') or contains(@text, 'Today')]"),
        By.xpath("//*[contains(@text, 'mails')]"),
        By.xpath("//*[contains(@text, 'page 1')]")
    )

    private val resetLinkTapLocators = listOf(
        By.xpath("//*[contains(@text, 'newPasswordForm.mi')]"),
        By.xpath("//*[contains(@text, 'resetToken=')]"),
        By.xpath("//*[contains(@content-desc, 'newPasswordForm.mi')]"),
        By.xpath("//*[contains(@content-desc, 'resetToken=')]"),
        By.xpath("//*[contains(@text, 'marriott.com') and contains(@text, 'reset')]")
    )

    private fun mailRowCandidates(
        subjectContains: String,
        senderContains: String? = null
    ): List<By> {
        val locators = mutableListOf<By>()
        val subjectVariants = subjectTextVariants(subjectContains)
        for (variant in subjectVariants) {
            locators.add(firstTextMatchXPath(variant))
        }
        senderContains?.takeIf { it.isNotBlank() }?.let { sender ->
            locators.add(
                By.xpath(
                    "(//*[contains(@text, '$sender') and not(contains(@text, '@yopmail.com'))])[1]"
                )
            )
        }
        locators.add(By.xpath("(//*[contains(@text, 'Temporary Code')])[1]"))
        locators.add(By.xpath("(//*[contains(@text, 'verification')])[1]"))
        return locators.distinct()
    }

    private fun subjectTextVariants(subjectContains: String): List<String> {
        val trimmed = subjectContains.trim()
        if (trimmed.isEmpty()) {
            return emptyList()
        }
        val lower = trimmed.lowercase()
        return listOf(trimmed, lower, trimmed.replaceFirstChar { it.uppercaseChar() })
            .distinct()
    }

    private fun firstTextMatchXPath(text: String): By {
        val escaped = text.replace("'", "\\'")
        return By.xpath(
            "(//*[" +
                    "contains(@text, '$escaped') or " +
                    "contains(translate(@text, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), " +
                    "'${escaped.lowercase()}')" +
                    "])[1]"
        )
    }

    // -------------------------------------------------------------------------
    // Public: OTP verification mail
    // -------------------------------------------------------------------------

    @Step("Wait for verification code in Yopmail (Chrome) for {email}")
    fun waitForVerificationCode(email: String): String {
        val localPart = localPartFromEmail(email)
        val intervalMs = TestData.Otp.pollIntervalSeconds * 1000
        val deadline = System.currentTimeMillis() + (TestData.Otp.pollMaxSeconds * 1000)
        var lastError = "No mail yet"

        while (System.currentTimeMillis() < deadline) {
            try {
                openYopmailInbox(localPart)
                openLatestMail(
                    mailSubjectContains = TestData.Otp.yopmailLatestMailTextContains,
                    senderContains = TestData.Otp.yopmailSenderContains,
                    forOtpVerification = true
                )
                val body = readOpenedMailBody()
                if (!body.isNullOrBlank()) {
                    val code = VerificationCodeExtractor.extract(body)
                    FrameworkLog.debug("OTP read from Yopmail in Chrome")
                    returnToMarriottApp()
                    return code
                }
                lastError = "Inbox empty or mail body not readable"
            } catch (e: Exception) {
                lastError = e.message ?: e.toString()
                FrameworkLog.debug("Yopmail Chrome attempt failed: $lastError")
            }
            returnToMarriottApp()
            Thread.sleep(intervalMs)
        }

        error(
            "Timed out after ${TestData.Otp.pollMaxSeconds}s waiting for OTP in Yopmail (Chrome). Last: $lastError"
        )
    }

    // -------------------------------------------------------------------------
    // Public: Reset password mail
    // -------------------------------------------------------------------------

    @Step("Wait for reset password mail in Yopmail, extract link, and open in Chrome")
    fun waitForResetPasswordLinkAndOpen(email: String): String {
        val changePasswordPage = NewPasswordPage(driver)
        if (changePasswordPage.isChangePasswordScreenDisplayed(timeout = Timeouts.DEFAULT)) {
            FrameworkLog.debug("Change Password screen already open; skipping Yopmail")
            return "change-password-screen-already-open"
        }

        val localPart = localPartFromEmail(email)
        val subjectFilter = TestData.ResetPassword.yopmailLatestMailTextContains
        val intervalMs = TestData.ResetPassword.pollIntervalSeconds * 1000
        val deadline = System.currentTimeMillis() + (TestData.ResetPassword.pollMaxSeconds * 1000)
        var lastError = "No reset mail yet"
        var lastResetUrl: String? = null

        while (System.currentTimeMillis() < deadline) {
            if (changePasswordPage.isChangePasswordScreenDisplayed(timeout = Timeouts.BRIEF)) {
                FrameworkLog.debug("Change Password screen detected; stopping Yopmail polling")
                return lastResetUrl ?: "change-password-screen-open"
            }

            try {
                openYopmailInbox(localPart)
                openLatestMail(
                    mailSubjectContains = subjectFilter,
                    senderContains = TestData.ResetPassword.yopmailSenderContains
                )
                val body = readOpenedMailBody()
                if (!body.isNullOrBlank()) {
                    val resetUrl = resolveResetPasswordUrl(body)
                    lastResetUrl = resetUrl
                    FrameworkLog.debug("Opening reset password URL")
                    openResetPasswordUrl(resetUrl)
                    if (waitForChangePasswordScreen(changePasswordPage)) {
                        return resetUrl
                    }
                    if (changePasswordPage.isChangePasswordScreenDisplayed(timeout = Timeouts.BRIEF)) {
                        return resetUrl
                    }
                }
                lastError = "Inbox empty or reset mail body not readable"
            } catch (e: Exception) {
                lastError = e.message ?: e.toString()
                FrameworkLog.debug("Yopmail reset-password attempt failed: $lastError")
                if (changePasswordPage.isChangePasswordScreenDisplayed(timeout = Timeouts.BRIEF)) {
                    return lastResetUrl ?: "change-password-screen-open"
                }
            }

            if (changePasswordPage.isChangePasswordScreenDisplayed(timeout = Timeouts.BRIEF)) {
                return lastResetUrl ?: "change-password-screen-open"
            }
            returnToMarriottApp()
            Thread.sleep(intervalMs)
        }

        if (changePasswordPage.isChangePasswordScreenDisplayed(timeout = Timeouts.BRIEF)) {
            return lastResetUrl ?: "change-password-screen-open"
        }

        error(
            "Timed out after ${TestData.ResetPassword.pollMaxSeconds}s waiting for reset password mail in Yopmail. Last: $lastError"
        )
    }

    private fun waitForChangePasswordScreen(changePasswordPage: NewPasswordPage): Boolean {
        val deadline = System.currentTimeMillis() + (Timeouts.DEFAULT * 1000)
        while (System.currentTimeMillis() < deadline) {
            if (changePasswordPage.isChangePasswordScreenDisplayed(timeout = Timeouts.PROBE)) {
                return true
            }
            Thread.sleep(Timeouts.POLL_INTERVAL_MS)
        }
        return false
    }

    private fun openResetPasswordUrl(url: String) {
        try {
            driver.executeScript(
                "mobile: deepLink",
                mapOf(
                    "url" to url,
                    "package" to Config.appPackage
                )
            )
        } catch (_: Exception) {
            openExternalUrl(url)
        }
        Thread.sleep(2000)
        try {
            driver.activateApp(Config.appPackage)
        } catch (_: Exception) {
        }
        Thread.sleep(800)
    }

    private fun resolveResetPasswordUrl(mailBody: String): String {
        try {
            return ResetPasswordLinkExtractor.extract(mailBody)
        } catch (primary: Exception) {
            if (!tryTapResetLinkInMail()) {
                throw primary
            }
            Thread.sleep(2000)
            try {
                val afterTap = readOpenedMailBody()
                if (!afterTap.isNullOrBlank()) {
                    return ResetPasswordLinkExtractor.extract(afterTap)
                }
            } catch (_: Exception) {
            }
            val currentUrl = driver.currentUrl
            if (currentUrl != null &&
                (currentUrl.contains("newPasswordForm", ignoreCase = true) ||
                        currentUrl.contains("resetToken", ignoreCase = true))
            ) {
                return currentUrl
            }
            throw primary
        }
    }

    private fun tryTapResetLinkInMail(): Boolean {
        for (locator in resetLinkTapLocators) {
            if (!WaitUtils.tryWaitForVisible(driver, locator, Timeouts.BRIEF)) {
                continue
            }
            try {
                driver.findElement(locator).click()
                return true
            } catch (_: Exception) {
            }
        }
        return false
    }

    // -------------------------------------------------------------------------
    // Public: Chrome / Yopmail navigation
    // -------------------------------------------------------------------------

    @Step("Open Yopmail inbox in Chrome for {localPart}")
    fun openYopmailInbox(localPart: String) {
        val url = yopmailDeepLink()
        FrameworkLog.debug("Opening Yopmail in Chrome: $url")
        openUrlInChrome(url)
        Thread.sleep(1500)
        dismissChromeStartupIfNeeded()
        submitLoginIfNeeded(localPart)
        Thread.sleep(1000)
    }

    @Step("Open URL in Chrome")
    fun openExternalUrl(url: String) {
        openUrlInChrome(url)
        Thread.sleep(1500)
        dismissChromeStartupIfNeeded()
    }

    private fun openUrlInChrome(url: String) {
        try {
            driver.executeScript(
                "mobile: deepLink",
                mapOf(
                    "url" to url,
                    "package" to chromePackage
                )
            )
        } catch (_: Exception) {
            driver.executeScript(
                "mobile: shell",
                mapOf(
                    "command" to "am start -a android.intent.action.VIEW -d \"$url\" $chromePackage",
                    "includeStderr" to true,
                    "timeout" to 15_000
                )
            )
        }
    }

    private fun dismissChromeStartupIfNeeded() {
        repeat(2) {
            for (locator in chromeAcceptButtons) {
                if (isVisibleNow(locator)) {
                    try {
                        driver.findElement(locator).click()
                        Thread.sleep(500)
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }

    private fun submitLoginIfNeeded(localPart: String) {
        if (!WaitUtils.tryWaitForVisible(driver, yopmailLoginField, Timeouts.BRIEF)) {
            return
        }
        val field = driver.findElement(yopmailLoginField)
        field.click()
        field.clear()
        field.sendKeys(localPart)
        if (isVisibleNow(yopmailCheckInbox)) {
            driver.findElement(yopmailCheckInbox).click()
        } else {
            try {
                driver.hideKeyboard()
            } catch (_: Exception) {
            }
            driver.executeScript(
                "mobile: performEditorAction",
                mapOf("action" to "search")
            )
        }
        Thread.sleep(1500)
    }

    // -------------------------------------------------------------------------
    // Public: Open mail in inbox
    // -------------------------------------------------------------------------

    @Step("Open latest mail in Yopmail inbox")
    fun openLatestMail(
        mailSubjectContains: String = TestData.Otp.yopmailLatestMailTextContains,
        senderContains: String? = null,
        forOtpVerification: Boolean = false
    ) {
        waitForInboxLoaded()
        val opened = openLatestMessageIfPresent(
            mailSubjectContains = mailSubjectContains,
            senderContains = senderContains,
            forOtpVerification = forOtpVerification
        )
        require(opened) {
            "No mail row found in Yopmail inbox to open (subject~=$mailSubjectContains, sender~=$senderContains)"
        }
        Thread.sleep(1000)
    }

    private fun waitForInboxLoaded() {
        WaitUtils.tryWaitForAnyVisible(driver, inboxLoadedMarkers, Timeouts.DEFAULT)
        Thread.sleep(500)
    }

    private fun openLatestMessageIfPresent(
        mailSubjectContains: String,
        senderContains: String? = null,
        forOtpVerification: Boolean = false
    ): Boolean {
        val candidates = mailRowCandidates(mailSubjectContains, senderContains)
        for (locator in candidates) {
            if (!WaitUtils.tryWaitForVisible(driver, locator, Timeouts.DEFAULT)) {
                continue
            }
            val element = driver.findElement(locator)
            if (isInboxHeaderLabel(element)) {
                continue
            }
            if (clickMailRow(element, forOtpVerification) &&
                waitForMailMessageOpen(forOtpVerification)
            ) {
                return true
            }
        }
        return clickLatestMailRowByGesture() && waitForMailMessageOpen(forOtpVerification)
    }

    private fun waitForMailMessageOpen(forOtpVerification: Boolean = false): Boolean {
        val deadline = System.currentTimeMillis() + (Timeouts.DEFAULT * 1000)
        while (System.currentTimeMillis() < deadline) {
            if (isMailMessageOpen(forOtpVerification)) {
                return true
            }
            Thread.sleep(Timeouts.POLL_INTERVAL_MS)
        }
        return false
    }

    private fun isInboxHeaderLabel(element: WebElement): Boolean {
        val text = element.text?.trim() ?: return false
        if (text.contains("alt.", ignoreCase = true)) {
            return true
        }
        return text.endsWith("@yopmail.com", ignoreCase = true) &&
                !text.contains("marriott", ignoreCase = true)
    }

    private fun clickMailRow(
        element: WebElement,
        forOtpVerification: Boolean = false
    ): Boolean {
        try {
            element.click()
            Thread.sleep(800)
            if (isMailMessageOpen(forOtpVerification)) {
                return true
            }
        } catch (_: Exception) {
        }
        try {
            val rect = element.rect
            driver.executeScript(
                "mobile: clickGesture",
                mapOf(
                    "x" to rect.x + rect.width / 2,
                    "y" to rect.y + rect.height / 2
                )
            )
            Thread.sleep(800)
            return true
        } catch (_: Exception) {
            return false
        }
    }

    /**
     * Yopmail mobile inbox: first message row sits below the "today" heading.
     */
    private fun clickLatestMailRowByGesture(): Boolean {
        val today = driver.findElements(By.xpath("//*[contains(@text, 'today') or contains(@text, 'Today')]"))
            .firstOrNull()
        val size = driver.manage().window().size
        val x = size.width / 2
        val y = if (today != null) {
            today.rect.y + today.rect.height + (size.height * 0.06).toInt()
        } else {
            (size.height * 0.38).toInt()
        }
        try {
            driver.executeScript(
                "mobile: clickGesture",
                mapOf("x" to x, "y" to y)
            )
            Thread.sleep(800)
            return true
        } catch (_: Exception) {
            return false
        }
    }

    // -------------------------------------------------------------------------
    // Mail body & WebView
    // -------------------------------------------------------------------------

    private fun readOpenedMailBody(): String? {
        val fromWebView = readFromWebViewContext()
        if (!fromWebView.isNullOrBlank()) {
            return fromWebView
        }
        return driver.pageSource
    }

    private fun readFromWebViewContext(): String? {
        val webContext = driver.contextHandles.firstOrNull {
            it.contains("CHROMIUM", ignoreCase = true) ||
                    it.contains("WEBVIEW", ignoreCase = true)
        }
        if (webContext == null) {
            return null
        }
        val original = driver.context
        try {
            driver.context(webContext)
            return driver.pageSource
        } catch (_: Exception) {
            return null
        } finally {
            try {
                driver.context(original)
            } catch (_: Exception) {
                driver.context("NATIVE_APP")
            }
        }
    }

    private fun isMailMessageOpen(forOtpVerification: Boolean = false): Boolean {
        val webBody = readFromWebViewContext()
        val source = webBody ?: driver.pageSource

        if (source.contains("newPasswordForm", ignoreCase = true) ||
            source.contains("resetToken", ignoreCase = true)
        ) {
            return true
        }

        if (forOtpVerification && isOtpMailBody(source)) {
            return true
        }

        if (source.contains("Temporary Code", ignoreCase = true)) {
            return true
        }

        return !isOnInboxList()
    }

    private fun isOtpMailBody(text: String): Boolean {
        if (text.contains("verification code", ignoreCase = true) ||
            text.contains("temporary code", ignoreCase = true)
        ) {
            return true
        }
        return TestData.Otp.codePattern.containsMatchIn(text)
    }

    private fun isOnInboxList(): Boolean {
        return isVisibleNow(By.xpath("//*[contains(@text, 'mails')]")) &&
                isVisibleNow(By.xpath("//*[contains(@text, 'page')]"))
    }

    // -------------------------------------------------------------------------
    // Return to app & small utilities
    // -------------------------------------------------------------------------

    @Step("Return to Marriott app from Chrome")
    fun returnToMarriottApp() {
        try {
            driver.activateApp(Config.appPackage)
        } catch (_: Exception) {
            driver.executeScript(
                "mobile: shell",
                mapOf(
                    "command" to "am start -n ${Config.appPackage}/${Config.mainActivity}",
                    "includeStderr" to true,
                    "timeout" to 15_000
                )
            )
        }
        Thread.sleep(800)
    }

    private fun yopmailDeepLink(): String =
        "https://yopmail.com/?login=${TestData.Login.email}"

    private fun localPartFromEmail(email: String): String {
        val at = email.indexOf('@')
        require(at > 0) { "Invalid email: $email" }
        return email.substring(0, at)
    }

    private fun isVisibleNow(locator: By): Boolean =
        WaitUtils.isVisibleNow(driver, locator)
}