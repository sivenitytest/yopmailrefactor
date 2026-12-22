package com.example.loyalty_andriod_automation.pages

import com.example.loyalty_andriod_automation.config.Timeouts
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By
import org.testng.Assert

class BeforeYouGoPage(
    driver: AndroidDriver
) : BasePage(driver) {

    private val dialogTitle =
        By.xpath(
            "//*[contains(@text, 'Before you go') or contains(@text, 'Before You Go')]"
        )

    private val joinButton =
        By.xpath(
            "//*[contains(@text, 'Join') and not(contains(@text, 'Sign In')) " +
                "and (@clickable='true' or contains(@resource-id, 'join'))]"
        )

    private val signInButton =
        By.xpath(
            "//*[(@text='Sign In' or @text='SIGN IN' or @text='Sign in') " +
                "and (@clickable='true' or contains(@resource-id, 'sign_in'))]"
        )

    @Step("Verifying 'Before you go' popup is displayed")
    fun verifyBeforeYouGoPopupDisplayed() {
        Assert.assertTrue(
            isDisplayedOptional(dialogTitle, timeout = Timeouts.DEFAULT),
            "'Before you go' popup was not displayed"
        )
    }

    fun isBeforeYouGoPopupDisplayed(timeout: Long = Timeouts.QUICK): Boolean {
        return isDisplayedOptional(dialogTitle, timeout = timeout)
    }

    @Step("Choosing Join on Before you go popup")
    fun chooseJoin(): JoinPage {
        verifyBeforeYouGoPopupDisplayed()
        click(joinButton)
        val joinPage = JoinPage(driver)
        joinPage.verifyJoinPageDisplayed()
        return joinPage
    }

    @Step("Choosing Sign In on Before you go popup")
    fun chooseSignIn(): LoginPage {
        verifyBeforeYouGoPopupDisplayed()
        click(signInButton)
        val loginPage = LoginPage(driver)
        loginPage.verifyLoginScreenDisplayed()
        return loginPage
    }
}
