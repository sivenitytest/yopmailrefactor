package com.example.loyalty_andriod_automation.pages

import com.example.loyalty_andriod_automation.config.AppConstants
import com.example.loyalty_andriod_automation.config.Timeouts
import io.appium.java_client.AppiumBy
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By
import org.testng.Assert

class AccountPage(
    driver: AndroidDriver
) : BasePage(driver) {

    private val accountTitle =
        By.xpath("//android.widget.TextView[@text='${AppConstants.Text.ACCOUNT}']")

    private val promotionsOffersHeader =
        By.xpath("//android.widget.TextView[@resource-id=\"${AppConstants.resourceId("sub_header_title_text_view")}\" and @text=\"${AppConstants.Text.PROMOTIONS_OFFERS}\"]")

    private val joinMarriottBonvoyLink =
        By.xpath("//android.widget.TextView[@text='${AppConstants.Text.JOIN_MARRIOTT_BONVOY}']")

    private val viewMoreButton =
        By.xpath("(//android.widget.Button[@resource-id=\"${AppConstants.resourceId("view_all_button")}\"])[1]")

    private val promotionOfferpage =
        AppiumBy.androidUIAutomator(
            "new UiSelector().resourceId(\"${AppConstants.resourceId("collapsable_header_large_text_view")}\")"
        )

    fun isAccountPageDisplayed(): Boolean {

        return isDisplayedOptional(accountTitle, timeout = Timeouts.ACCOUNT_PAGE)
    }

    @Step("Verifying account screen is displayed")
    fun verifyAccountScreen() {

        Assert.assertTrue(
            isAccountPageDisplayed(),
            "Account page was not displayed"
        )
    }

    @Step("Opening promotions and offers")
    fun openPromotionsOffers() {
        scrollToPromotions()
        click(viewMoreButton)
    }

    @Step("Clicking Join Marriott Bonvoy link")
    fun clickJoinMarriottBonvoy() {
        scrollToJoinLink()
        click(joinMarriottBonvoyLink)
    }

    private fun scrollToJoinLink() {
        repeat(5) {
            if (isDisplayedOptional(joinMarriottBonvoyLink, timeout = Timeouts.QUICK)) return
            driver.executeScript(
                "mobile: scrollGesture",
                mapOf(
                    "left" to 100,
                    "top" to 400,
                    "width" to 800,
                    "height" to 1600,
                    "direction" to "down",
                    "percent" to 0.9
                )
            )
        }
    }

    fun isPromotionOfferPageDisplayed(): Boolean {

        return isDisplayedOptional(promotionOfferpage, timeout = Timeouts.PROMOTION_PAGE)
    }

    @Step("Verifying promotion offers page is displayed")
    fun verifyPromotionOffersPage() {

        Assert.assertTrue(
            isPromotionOfferPageDisplayed(),
            "Promotion Offer page was not displayed"
        )
    }

    private fun scrollToPromotions() {
        repeat(5) {
            if (isDisplayedOptional(promotionsOffersHeader, timeout = Timeouts.QUICK)) return
            driver.executeScript(
                "mobile: scrollGesture",
                mapOf(
                    "left" to 100,
                    "top" to 400,
                    "width" to 800,
                    "height" to 1600,
                    "direction" to "down",
                    "percent" to 0.9
                )
            )
        }
        Assert.assertTrue(
            isDisplayedOptional(promotionsOffersHeader),
            "Promotions & Offers header not found after scrolling"
        )
    }
}
