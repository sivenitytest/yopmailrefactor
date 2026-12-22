package com.example.loyalty_andriod_automation.pages

import com.example.loyalty_andriod_automation.config.AppConstants
import com.example.loyalty_andriod_automation.config.Timeouts
import com.example.loyalty_andriod_automation.utils.FrameworkLog
import com.example.loyalty_andriod_automation.utils.WaitUtils
import io.appium.java_client.AppiumBy
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By
import org.testng.Assert
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class SearchPage(driver: AndroidDriver) : BasePage(driver) {

    private val searchField = AppiumBy.androidUIAutomator(
        "new UiSelector().className(\"androidx.cardview.widget.CardView\").instance(0)"
    )

    private val destinationSearchInput = By.className("android.widget.EditText")

    private val locationSuggestionList = By.xpath(
        "//*[contains(@resource-id, 'location_suggestion') " +
            "or contains(@resource-id, 'search_suggestion') " +
            "or contains(@resource-id, 'autocomplete') " +
            "or contains(@resource-id, 'suggestions') " +
            "or contains(@resource-id, 'search_result')]"
    )

    private val closeDefaultCoachMarkLocators = listOf(
        AppiumBy.androidUIAutomator(
            "new UiSelector().resourceId(\"${AppConstants.resourceId("close_default_coach_mark")}\")"
        ),
        By.xpath(AppConstants.xpathByResourceId("close_default_coach_mark")),
        By.xpath(
            "//*[contains(@text, 'Easy-Edit')]/ancestor::*" +
                "[.//*[@content-desc='Close']]//*[@content-desc='Close'][1]"
        ),
        By.xpath("//android.widget.ImageView[@content-desc=\"Close\"]"),
        AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\".*${AppConstants.resourceIdSuffix("close_default_coach_mark")}\")"
        ),
        AppiumBy.accessibilityId("Close")
    )

    private val searchResultsIndicators = listOf(
        By.xpath(
            "//*[contains(@resource-id, 'hotel_tile') or contains(@resource-id, 'property') " +
                "or contains(@text, 'properties') or contains(@text, 'Properties') " +
                "or contains(@text, 'Results')]"
        )
    )
    @Step("Entering destination '{destination}' in search")
    fun enterDestination(destination: String) {
        if (!isDisplayedOptional(destinationSearchInput, timeout = Timeouts.BRIEF)) {
            click(searchField)
        }
        type(destinationSearchInput, destination)
    }

    @Step("Verifying location suggestions are displayed for '{destinationQuery}'")
    fun verifyLocationSuggestionsDisplayed(destinationQuery: String) {
        val queryToken = destinationQuery.trim().substringBefore(",").substringBefore(" ").ifBlank {
            destinationQuery.trim()
        }
        val suggestionByText =
            By.xpath("//*[contains(@text, '$queryToken') and not(@class='android.widget.EditText')]")

        val suggestionsVisible = waitForAnyVisible(
            listOf(suggestionByText, locationSuggestionList),
            timeout = Timeouts.DEFAULT
        )

        Assert.assertTrue(
            suggestionsVisible,
            "Location suggestions were not displayed after entering '$destinationQuery'"
        )
    }

    @Step("Entering location '{location}' and selecting '{selectionText}' from list")
    fun enterLocationAndSelect(location: String, selectionText: String) {
        click(searchField)
        
        val inputLocator = By.className("android.widget.EditText")
        if (isDisplayedOptional(inputLocator, 2)) {
            type(inputLocator, location)
        } else {
            type(searchField, location)
        }

        val selectionLocator = By.xpath("//*[contains(@text, '$selectionText')]")
        
        repeat(3) {
            if (isDisplayedOptional(selectionLocator, 2)) {
                return@repeat
            }
            try {
                driver.executeScript(
                    "mobile: scrollGesture",
                    mapOf(
                        "left" to 100,
                        "top" to 400,
                        "width" to 800,
                        "height" to 1000,
                        "direction" to "down",
                        "percent" to 0.5
                    )
                )
            } catch (_: Exception) {}
        }
        
        click(selectionLocator)
    }

    @Step("Verifying 'Dates' page is displayed")
    fun verifyDatesPageDisplayed() {
        val datesHeader = By.xpath("//*[contains(@text, 'Dates') or contains(@text, 'Select Dates')]")
        Assert.assertTrue(isDisplayedOptional(datesHeader, 5), "'Dates' page is not displayed")
    }

    @Step("Selecting today and tomorrow's dates")
    fun selectTodayAndTomorrow() {
        val today = LocalDate.now()
        val tomorrow = today.plusDays(1)

        fun getLocator(date: LocalDate): By {
            val dayName = date.format(DateTimeFormatter.ofPattern("EEE", java.util.Locale.ENGLISH))
            val monthName = date.format(DateTimeFormatter.ofPattern("MMM", java.util.Locale.ENGLISH))
            val dayOfMonth = date.dayOfMonth.toString()

            // Robust XPath that looks for day name, month name prefix, and day of month
            // This handles variations like "Sep" vs "Sept" or different punctuation.
            val xpath = "//*[(contains(@content-desc, '$dayName') or contains(@text, '$dayName')) " +
                    "and (contains(@content-desc, '$monthName') or contains(@text, '$monthName')) " +
                    "and (contains(@content-desc, '$dayOfMonth') or contains(@text, '$dayOfMonth'))]"
            
            FrameworkLog.debug("Searching for date using XPath: $xpath")
            return By.xpath(xpath)
        }

        click(getLocator(today))
        click(getLocator(tomorrow))
    }

    @Step("Selecting dates 3 months from current date")
    fun selectDatesThreeMonthsAway() {
        val checkIn = LocalDate.now().plusMonths(3)
        val checkOut = checkIn.plusDays(1)

        fun getLocator(date: LocalDate): By {
            val dayName = date.format(DateTimeFormatter.ofPattern("EEE", java.util.Locale.ENGLISH))
            val monthName = date.format(DateTimeFormatter.ofPattern("MMM", java.util.Locale.ENGLISH))
            val dayOfMonth = date.dayOfMonth.toString()

            val xpath = "//*[(contains(@content-desc, '$dayName') or contains(@text, '$dayName')) " +
                    "and (contains(@content-desc, '$monthName') or contains(@text, '$monthName')) " +
                    "and (contains(@content-desc, '$dayOfMonth') or contains(@text, '$dayOfMonth'))]"
            
            FrameworkLog.debug("Searching for date using XPath: $xpath")
            return By.xpath(xpath)
        }

        repeat(3) {
            try {
                driver.executeScript(
                    "mobile: scrollGesture",
                    mapOf(
                        "left" to 200,
                        "top" to 400,
                        "width" to 700,
                        "height" to 1000,
                        "direction" to "down",
                        "percent" to 0.8
                    )
                )
                Thread.sleep(Timeouts.POLL_INTERVAL_MS)
            } catch (_: Exception) {}
        }

        click(getLocator(checkIn))
        click(getLocator(checkOut))
    }

    @Step("Clicking 'Save' button on dates popup")
    fun clickSaveDates() {
        val saveButton = By.id("text_view_okay")
        if (isDisplayedOptional(saveButton, timeout = 5)) {
            click(saveButton)
        }
    }

    @Step("Clicking 'Apply' dates button")
    fun clickBookForNights() {
        val applyButton = By.id("booking_calendar_continue_button")
        click(applyButton)
    }

    @Step("Verifying 'Your Search' page is displayed")
    fun verifyYourSearchPageDisplayed() {

        val yourSearchHeader = By.id("your_search_top_sheet_layout")
     //   val yourSearchHeader = By.xpath("//*[contains(@text, 'Your Search')]")
        Assert.assertTrue(isDisplayedOptional(yourSearchHeader, 5), "'Your Search' page is not displayed")
    }

 /*   @Step("Clicking 'Search' button")
    fun clickSearchButton() {
        val searchButton = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceId(\"${AppConstants.resourceId("gallery_skeleton_component")}\").instance(1)"
        )
        click(searchButton)
    }
*/
 @Step("Clicking 'Search' button")
 fun clickSearchButton() {
     val searchButtonByResourceId = AppiumBy.androidUIAutomator(
         "new UiSelector().resourceId(\"${AppConstants.resourceId("gallery_skeleton_component")}\").instance(1)"
     )
     val searchButtonByText = By.xpath("//*[@text='Search']")
     val searchButtonByText1 = AppiumBy.androidUIAutomator(
         "new UiSelector().text(\"Search\")"
     )

     if (isDisplayedOptional(searchButtonByResourceId, Timeouts.DEFAULT)) {
         click(searchButtonByResourceId)
         return
     }
     if (isDisplayedOptional(searchButtonByText, Timeouts.DEFAULT)) {
         click(searchButtonByText)
         return
     }
     if (isDisplayedOptional(searchButtonByText1, Timeouts.DEFAULT)) {
         click(searchButtonByText)
         return
     }
     Assert.fail("'Search' button not found (gallery_skeleton instance(1) or text 'Search')")
 }

    @Step("Dismissing default coach mark if displayed")
    fun dismissDefaultCoachMarkIfPresent() {
        val closeButton = pollFirstProbeVisible(
            closeDefaultCoachMarkLocators,
            timeoutSeconds = Timeouts.SHORT
        )
        if (closeButton != null) {
            FrameworkLog.debug("Default coach mark visible — tapping close")
            tapElementCenter(closeButton)
            Thread.sleep(500)
        } else {
            FrameworkLog.debug("Default coach mark not displayed — continuing")
        }
    }

    @Step("Verifying Search Results page is displayed")
    fun verifySearchResultsDisplayed() {
        dismissDefaultCoachMarkIfPresent()
        Assert.assertTrue(
            waitForAnyVisible(searchResultsIndicators, timeout = Timeouts.DEFAULT),
            "Search Results page was not displayed"
        )
    }

    private fun tapElementCenter(locator: By) {
        val element = WaitUtils.waitForElementVisible(driver, locator, Timeouts.QUICK)
        val rect = element.rect
        driver.executeScript(
            "mobile: clickGesture",
            mapOf(
                "x" to rect.x + rect.width / 2,
                "y" to rect.y + rect.height / 2
            )
        )
    }



    @Step("Scrolling through properties list")
    fun scrollProperties() {
        val resultsIndicator = By.xpath(
            "//*[contains(@resource-id, 'hotel_tile') or contains(@resource-id, 'property')]"
        )
        try {
            WaitUtils.waitForElementVisible(driver, resultsIndicator, timeout = 15)
        } catch (_: Exception) {
            FrameworkLog.debug("Warning: Property results indicator not found before scroll")
        }

        try {
            driver.executeScript(
                "mobile: scrollGesture",
                mapOf(
                    "left" to 100,
                    "top" to 600,
                    "width" to 800,
                    "height" to 1000,
                    "direction" to "down",
                    "percent" to 0.7
                )
            )
        } catch (_: Exception) {}
    }

    @Step("Selecting property '{propertyName}'")
    fun selectProperty(propertyName: String): HotelDetailsPage {
        return selectProperty(propertyName, "Residence Inn by Marriott New York Manhattan/Midtown East")
    }

    @Step("Selecting property among '{propertyNames}'")
    fun selectProperty(vararg propertyNames: String): HotelDetailsPage {
        var foundLocator: By? = null

        repeat(12) {
            for (name in propertyNames) {
                val locator = By.xpath("//*[contains(@text, '$name')]")
                if (isDisplayedOptional(locator, 1)) {
                    foundLocator = locator
                    FrameworkLog.debug("Found property: $name")
                    return@repeat
                }
            }
            try {
                driver.executeScript(
                    "mobile: scrollGesture",
                    mapOf(
                        "left" to 100,
                        "top" to 600,
                        "width" to 800,
                        "height" to 1000,
                        "direction" to "down",
                        "percent" to 0.7
                    )
                )
            } catch (_: Exception) {}
        }

        Assert.assertNotNull(foundLocator, "None of the properties ${propertyNames.contentToString()} were found after scrolling")
        click(foundLocator!!)
        return HotelDetailsPage(driver)
    }
}


