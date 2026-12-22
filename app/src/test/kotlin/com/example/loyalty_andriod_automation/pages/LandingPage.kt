package com.example.loyalty_andriod_automation.pages

import com.example.loyalty_andriod_automation.config.AppConstants
import com.example.loyalty_andriod_automation.config.Config
import com.example.loyalty_andriod_automation.config.Timeouts
import com.example.loyalty_andriod_automation.utils.FrameworkLog
import com.example.loyalty_andriod_automation.utils.WaitUtils
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By
import org.testng.Assert

class LandingPage(
    driver: AndroidDriver
) : BasePage(driver) {

    companion object {
        private const val HOME_OR_LOGIN_READY_XPATH =
            "//*[contains(@resource-id, 'home_header_member_info_layout') " +
                "or contains(@resource-id, 'home_signed_out_state_signin_or_join_button') " +
                "or contains(@resource-id, 'home_signed_out_secondary_button') " +
                "or contains(@resource-id, 'sign_in_email_edit_text') " +
                "or contains(@resource-id, 'home_hero_search_bar') " +
                "or contains(@resource-id, 'marriott_bottom_navigation_view')]"
    }

    private val memberInfoHeader =
        By.xpath("//*[contains(@resource-id, 'home_header_member_info_layout')]")

    private val memberInfoHeaderLegacy =
        By.id("home_header_member_info_layout")

    private val memberGreeting =
        By.id("home_header_name_text_view")

    private val bottomNavigation =
        By.xpath("//*[contains(@resource-id, 'marriott_bottom_navigation_view')]")

    private val homeSearchBar =
        By.xpath("//*[contains(@resource-id, 'home_hero_search_bar')]")

    private val signedOutHomeSearchBar =
        By.xpath(AppConstants.xpathByResourceId("home_signed_out_state_search_bar_include"))

    private val whereToSearchBar =
        By.xpath(
            "//*[contains(@text, 'Where to') or contains(@content-desc, 'Where to') " +
                "or contains(@resource-id, 'home_signed_out_state_search_bar_include') " +
                "or contains(@resource-id, 'home_hero_search_bar')]"
        )

    private val onboardingSkipButton =
        By.xpath(AppConstants.xpathByResourceId("onboarding_recipe_b_skip_text_view"))

    private val onboardingContinueAsGuestButton =
        By.xpath(AppConstants.xpathByResourceId("onboarding_phase_one_marriott_continue_button_text_view"))

    private val homeContinueAsGuestButton =
        By.xpath(
            "//*[(@text='Continue as Guest' or @text='Continue as guest') " +
                "and not(contains(@resource-id, 'onboarding_phase_one'))]"
        )

    private val loginEmailField =
        By.xpath("//*[contains(@resource-id, 'sign_in_email_edit_text')]")

    private val homeOrLoginReadyLocator = By.xpath(HOME_OR_LOGIN_READY_XPATH)

    private val genericAppLoadedLocator =
        By.xpath(
            "$HOME_OR_LOGIN_READY_XPATH " +
                "or contains(@resource-id, 'onboarding_recipe_b_skip_text_view') " +
                "or contains(@resource-id, 'onboarding_phase_one_marriott_continue_button_text_view') " +
                "or (@text='Sign In' and not(contains(@text, 'Join')))"
        )

    private val systemPermissionAllowButton =
        By.xpath(
            "//*[contains(@resource-id, 'permission_allow_button') " +
                "or @text='Allow' or @text='While using the app' or @text='Only this time']"
        )

    private val onboardingNextOrDoneButton =
        By.xpath(
            "//*[contains(@resource-id, 'onboarding') and " +
                "(contains(@text, 'Next') or contains(@text, 'Get Started') or contains(@text, 'Done'))]"
        )

    private val joinBonvoyHeader =
        By.xpath("//android.widget.TextView[contains(@text,'${AppConstants.Text.JOIN_MARRIOTT_BONVOY}')]")

    private val signOutConfirmButton =
        By.xpath("//*[@resource-id='android:id/button1' or contains(@text, 'Sign Out') or contains(@text, 'SIGN OUT')]")

    private val profileHubUserName =
        By.id("profile_hub_user_name")

    private val accountTab =
        By.xpath("//*[contains(@resource-id, ':id/account') or @content-desc='Account']")

    private val homeTab =
        By.xpath(
            "//android.widget.FrameLayout[@content-desc='Home']" +
                " | //*[contains(@resource-id, ':id/home')]"
        )

    private val bookTab =
        By.xpath("//*[contains(@resource-id, ':id/booking') or @content-desc='Book']")

    private val accountTabLabel =
        By.xpath(
            "//*[contains(@resource-id, 'navigation_bar_item_small_label_view') and @text='${AppConstants.Text.ACCOUNT}']" +
                " | //*[@text='${AppConstants.Text.ACCOUNT}' and contains(@resource-id, 'navigation')]"
        )

    private val loginErrorIndicator =
        By.xpath(
            "//*[contains(@text, 'incorrect') or contains(@text, 'Incorrect') " +
                "or contains(@text, 'Invalid') or contains(@text, 'try again') " +
                "or contains(@text, 'unable to sign') or contains(@text, 'Something went wrong')]"
        )

    private val postLoginDismissButton =
        By.xpath(
            "//*[contains(@text, 'Not Now') or contains(@text, 'Maybe Later') " +
                "or contains(@text, 'No Thanks') or contains(@text, 'Later')]"
        )

    private val profileImage =
        By.id("profile_image_view")

    private val signOutMenuItem =
        By.xpath(
            "//android.widget.TextView[@resource-id='${AppConstants.resourceId("profile_hub_menu_name_text_view")}' and @text='${AppConstants.Text.SIGN_OUT}']"
        )

    private val securityMenuItem =
        By.xpath(
            "//android.widget.TextView[@resource-id='${AppConstants.resourceId("profile_hub_menu_name_text_view")}' and @text='Security']"
        )

    private val enhancedSecuritySwitch =
        By.xpath("//android.widget.Switch[@content-desc='Enhanced Security']")

    private val mfaSubmitButton =
        By.id("mfa_submit_button")

    private val notificationCloseButton =
        By.xpath("//*[contains(@resource-id, 'notification_close_button_image_view')]")

    private val notificationNudgeSkipButton =
        By.xpath(AppConstants.xpathByResourceId("notification_skip_text_view"))

    private val notificationNudgeSkipLocators = listOf(
        notificationNudgeSkipButton,
        By.xpath("//android.widget.TextView[@resource-id='${AppConstants.resourceId("notification_skip_text_view")}']"),
        By.xpath("//android.widget.TextView[@resource-id='${AppConstants.resourceIdSuffix("notification_skip_text_view")}']")
    )

    private val protectYourAccountSkipButton =
        By.xpath(AppConstants.xpathByResourceId("protect_your_account_skip_text_view"))

    private val protectYourAccountSkipLocators = listOf(
        protectYourAccountSkipButton,
        By.xpath(AppConstants.xpathByResourceId("protect_your_account_nested_child_layout")),
        By.xpath("//android.view.ViewGroup[@resource-id='${AppConstants.resourceId("protect_your_account_nested_child_layout")}']"),
        By.xpath("//*[contains(@resource-id, 'protect_your_account')]"),
        By.xpath("//*[@text='Skip' or @text='SKIP']")
    )

    private val welcomeNudgeGreeting =
        By.xpath("//*[contains(@text, '${AppConstants.Text.WELCOME_GREETING_PREFIX}')]")

    private val confettiAnimationView =
        By.xpath(AppConstants.xpathByResourceId("confetti_animation_view"))

    private val secureAccountNudgeTitle =
        By.xpath("//*[contains(@text, 'Secure Your Account')]")

    private val secureAccountNudgeCloseButtons = listOf(
        By.xpath("//*[contains(@resource-id, 'mfa_nudge_close_button')]"),
        By.xpath(
            "//*[contains(@text, 'Secure Your Account')]" +
                "/ancestor::*[contains(@resource-id, 'bottom_sheet') or contains(@resource-id, 'nudge')]" +
                "//*[contains(@resource-id, 'close')]"
        ),
        By.xpath(
            "//*[contains(@resource-id, 'mfa_nudge') and contains(@resource-id, 'close')]"
        ),
        By.xpath(
            "//*[contains(@text, 'Secure Your Account')]/ancestor::*[2]" +
                "//*[contains(@resource-id, 'close') or @content-desc='Close']"
        ),
    )

    private val mfaNudgeCloseButton =
        By.xpath("//*[contains(@resource-id, 'mfa_nudge_close_button_image_view')]")

    private val touchOutside =
        By.xpath("//*[contains(@resource-id, 'touch_outside')]")

    private val signedInLandingLocators = listOf(
        bottomNavigation,
        memberInfoHeader,
        homeSearchBar,
        accountTab,
        bookTab
    )

    private val guestHomeSearchLocators = listOf(
        signedOutHomeSearchBar,
        whereToSearchBar,
        homeSearchBar
    )

    private val guestHomeLocators = guestHomeSearchLocators + listOf(bottomNavigation)

    private fun isSecureAccountNudgeVisible(): Boolean {
        return isVisibleNow(secureAccountNudgeTitle)
    }

    @Step("Dismissing Secure Your Account nudge if shown")
    private fun dismissSecureAccountNudgeIfPresent() {
        if (!isSecureAccountNudgeVisible() && !probeVisible(mfaNudgeCloseButton)) {
            return
        }
        val closeLocator = firstProbeVisible(secureAccountNudgeCloseButtons)
            ?: if (probeVisible(mfaNudgeCloseButton)) mfaNudgeCloseButton else null
        if (closeLocator != null) {
            FrameworkLog.debug("Dismissing Secure Your Account / MFA nudge via $closeLocator")
            click(closeLocator)
        }
    }

    @Step("Dismissing common overlays (notifications, nudges)")
    fun dismissCommonOverlays() {
        repeat(2) {
            dismissCommonOverlaysQuick()
        }
    }

    /** Fast overlay pass — probe-first, no multi-second optional chains. */
    fun dismissCommonOverlaysQuick() {
        dismissSecureAccountNudgeIfPresent()
        clickIfProbeVisible(notificationNudgeSkipButton)
        clickIfProbeVisible(protectYourAccountSkipButton)
        clickIfProbeVisible(notificationCloseButton)
        clickIfProbeVisible(mfaNudgeCloseButton)
        clickIfProbeVisible(postLoginDismissButton)
        clickIfProbeVisible(systemPermissionAllowButton)
        if (!isLoginScreenOpen()
            && probeVisible(HomeSignInLocators.signedOutHomeSignInIndicator)
            && probeVisible(touchOutside)
        ) {
            click(touchOutside)
        }
        if (probeVisible(welcomeNudgeGreeting) && probeVisible(confettiAnimationView)) {
            tapAboveWelcomeNudge()
        }
    }

    private val genericSkipOnNudge =
        By.xpath("//*[@text='Skip' or @text='SKIP']")

    @Step("Dismissing post-join notification and protect-account nudges")
    fun dismissPostJoinNudges(nudgeTimeoutSeconds: Long = Timeouts.NUDGE_ACTIVE_WAIT) {
        dismissNudgeSkipIfPresent(
            notificationNudgeSkipLocators + listOf(genericSkipOnNudge),
            "notification",
            nudgeTimeoutSeconds
        )
        dismissNudgeSkipIfPresent(
            protectYourAccountSkipLocators,
            "protect account",
            nudgeTimeoutSeconds
        )
        dismissWelcomeConfettiNudgeIfPresent()
        dismissCommonOverlaysQuick()
    }

    private fun dismissNudgeSkipIfPresent(
        locators: List<By>,
        label: String,
        timeoutSeconds: Long
    ) {
        val skipControl = firstProbeVisible(locators)
            ?: pollFirstProbeVisible(locators, timeoutSeconds)
        if (skipControl != null) {
            FrameworkLog.debug("Dismissing $label nudge via $skipControl")
            click(skipControl)
        }
    }

    @Step("Dismissing welcome confetti nudge if shown")
    private fun dismissWelcomeConfettiNudgeIfPresent() {
        if (!probeVisible(welcomeNudgeGreeting)) {
            return
        }
        if (probeVisible(confettiAnimationView)) {
            tapAboveWelcomeNudge()
        }
    }

    /** Tap above the welcome nudge (not on confetti) so Trips can appear underneath. */
    private fun tapAboveWelcomeNudge() {
        val size = driver.manage().window().size
        val x = size.width / 2
        val y = (size.height * 0.12).toInt()
        FrameworkLog.debug("Tapping above welcome nudge at ($x, $y)")
        driver.executeScript(
            "mobile: clickGesture",
            mapOf("x" to x, "y" to y)
        )
    }

    fun dismissPostLoginOverlays() {
        dismissCommonOverlaysQuick()
    }

    fun hasLoginErrorVisible(): Boolean {
        return probeVisible(loginErrorIndicator)
    }

    @Step("Preparing signed-out home screen")
    fun prepareSignedOutHome() {
        FrameworkLog.debug("Preparing signed-out home screen...")

        if (isLoginScreenOpen()) {
            return
        }

        if (!WaitUtils.tryWaitForVisible(driver, genericAppLoadedLocator, Timeouts.PROBE)) {
            val appReadyTimeout = if (Config.isBrowserStack) {
                Timeouts.APP_READY_BROWSERSTACK
            } else {
                minOf(Timeouts.SHORT, Timeouts.APP_READY_LOCAL)
            }
            waitForAppReady(timeoutSeconds = appReadyTimeout)
        }

        if (!isLoginScreenOpen() && !isSignedOutHomeDisplayed() && !isSignedIn()) {
            completeOnboardingIfNeeded()
        }

        if (isSignedIn()) {
            signOutIfSignedIn()
            dismissCommonOverlaysQuick()
        }

        openHomeSignInAndLoginScreen(timeoutSeconds = Timeouts.LOGIN_HOME_SIGN_IN)
    }

    fun isLoginScreenOpen(): Boolean {
        return isVisibleNow(loginEmailField)
            || isDisplayedOptional(loginEmailField, timeout = Timeouts.PROBE)
    }

    @Step("Waiting for app to be ready")
    fun waitForAppReady(
        timeoutSeconds: Long = if (Config.isBrowserStack) {
            Timeouts.APP_READY_BROWSERSTACK
        } else {
            Timeouts.APP_READY_LOCAL
        }
    ) {
        if (WaitUtils.tryWaitForVisible(driver, genericAppLoadedLocator, timeoutSeconds)) {
            FrameworkLog.debug("App UI detected.")
            return
        }

        val deadline = System.currentTimeMillis() + (timeoutSeconds * 1000)
        while (System.currentTimeMillis() < deadline) {
            dismissBlockingScreens()
            if (WaitUtils.tryWaitForVisible(driver, genericAppLoadedLocator, Timeouts.PROBE)) {
                FrameworkLog.debug("App UI detected.")
                return
            }
            Thread.sleep(Timeouts.POLL_INTERVAL_MS)
        }
    }

    @Step("Tap Sign In and open login screen within {timeoutSeconds}s")
    private fun openHomeSignInAndLoginScreen(timeoutSeconds: Long = Timeouts.LOGIN_HOME_SIGN_IN) {
        if (isLoginScreenOpen()) {
            return
        }

        FrameworkLog.debug("Waiting up to ${timeoutSeconds}s to tap Sign In and open login screen...")
        val deadline = System.currentTimeMillis() + (timeoutSeconds * 1000)

        while (System.currentTimeMillis() < deadline) {
            if (isLoginScreenOpen()) {
                FrameworkLog.debug("Login screen is open.")
                return
            }

            dismissCommonOverlaysQuick()

            if (tapFirstVisibleHomepageSignIn()) {
                waitForLoginScreenAfterNavigation()
                if (isLoginScreenOpen()) {
                    FrameworkLog.debug("Login screen opened after Sign In.")
                    return
                }
            }

            Thread.sleep(Timeouts.POLL_INTERVAL_MS)
        }

        Assert.assertTrue(
            isLoginScreenOpen(),
            "Login screen did not open within ${timeoutSeconds}s after tapping Sign In"
        )
    }

    private fun tapFirstVisibleHomepageSignIn(): Boolean {
        val locator = firstProbeVisible(HomeSignInLocators.homepageSignInButtons)
        if (locator != null) {
            FrameworkLog.debug("Tapping homepage Sign In: $locator")
            click(locator)
            return true
        }
        return false
    }

    private fun dismissBlockingScreens() {
        if (probeVisible(joinBonvoyHeader)) {
            FrameworkLog.debug("Dismissing Join Marriott Bonvoy screen")
            driver.navigate().back()
        }

        val debugBackButton = By.id("collapsable_header_back_button")
        if (probeVisible(debugBackButton)) {
            FrameworkLog.debug("Dismissing Debug Menu")
            click(debugBackButton)
        }
    }

    @Step("Reach signed-out guest home (Trips: skip / continue as guest)")
    fun reachSignedOutGuestHomeForTrips() {
        if (isGuestSearchReady()) {
            return
        }
        tapOnboardingSkipIfShown()
        if (!isGuestSearchReady()) {
            tapContinueAsGuestOnHome()
        }
        if (!isGuestSearchReady()) {
            completeOnboardingAsGuestIfNeeded()
        }
        dismissCommonOverlaysQuick()
        ensureGuestSearchReady()
    }

    fun isGuestSearchReady(): Boolean {
        if (isLoginScreenOpen()) {
            return false
        }
        return isAnyVisibleNow(guestHomeSearchLocators)
    }

    private fun ensureGuestSearchReady() {
        if (isGuestSearchReady()) {
            return
        }
        WaitUtils.tryWaitForAnyVisible(
            driver,
            guestHomeSearchLocators,
            Timeouts.GUEST_HOME_AFTER_CONTINUE
        )
        Assert.assertTrue(
            isGuestSearchReady(),
            "Guest home search was not ready (Where to? / signed-out search bar)"
        )
    }

    private fun ensureGuestHomeReady() {
        if (isReadyForGuestHome()) {
            return
        }
        ensureGuestSearchReady()
    }

    @Step("Completing onboarding if needed")
    fun completeOnboardingIfNeeded() {
        if (isLoginScreenOpen()) {
            return
        }

        if (tapFirstVisibleHomepageSignIn() && isLoginScreenOpen()) {
            FrameworkLog.debug("Login screen opened from onboarding Sign In")
            return
        }

        val onboardingTimeoutSeconds = if (Config.isBrowserStack) {
            Timeouts.ONBOARDING_GUEST_BROWSERSTACK
        } else {
            Timeouts.ONBOARDING_GUEST_LOCAL
        }
        val deadline = System.currentTimeMillis() + (onboardingTimeoutSeconds * 1000)
        var iteration = 0

        while (System.currentTimeMillis() < deadline) {
            if (isReadyForLoginFlow()) {
                FrameworkLog.debug("Reached home screen or login screen")
                return
            }

            if (iteration++ % 3 == 0) {
                dismissCommonOverlaysQuick()
                dismissBlockingScreens()
            }

            when {
                probeVisible(HomeSignInLocators.anySignInToTap) -> {
                    FrameworkLog.debug("Sign In visible — tapping Sign In (not Skip)")
                    tapFirstVisibleHomepageSignIn()
                    waitForLoginScreenAfterNavigation()
                    if (isLoginScreenOpen()) {
                        FrameworkLog.debug("Login screen opened after Sign In")
                        return
                    }
                }

                probeVisible(systemPermissionAllowButton) -> {
                    FrameworkLog.debug("Granting system permission")
                    click(systemPermissionAllowButton)
                }

                probeVisible(onboardingSkipButton) && !isVisibleNow(HomeSignInLocators.signInByText) -> {
                    FrameworkLog.debug("Clicking onboarding skip button")
                    click(onboardingSkipButton)
                }

                probeVisible(onboardingContinueAsGuestButton)
                    && !isVisibleNow(HomeSignInLocators.signInByText) -> {
                    FrameworkLog.debug("Clicking continue as guest button")
                    click(onboardingContinueAsGuestButton)
                    waitForGuestSearchAfterContinue()
                }

                probeVisible(onboardingNextOrDoneButton) -> {
                    FrameworkLog.debug("Clicking onboarding next / done")
                    click(onboardingNextOrDoneButton)
                }

                else -> {
                    if (!WaitUtils.tryWaitForVisible(driver, homeOrLoginReadyLocator, Timeouts.PROBE)) {
                        Thread.sleep(Timeouts.POLL_INTERVAL_MS)
                    }
                }
            }
        }

        if (isReadyForLoginFlow()) {
            return
        }

        Assert.fail(
            "Could not reach the home screen from onboarding (Timeout: ${onboardingTimeoutSeconds}s)"
        )
    }

    @Step("Completing onboarding as guest if needed")
    fun completeOnboardingAsGuestIfNeeded() {
        if (isGuestSearchReady()) {
            FrameworkLog.debug("Guest search is already available")
            return
        }

        val onboardingTimeoutSeconds = if (Config.isBrowserStack) {
            Timeouts.ONBOARDING_GUEST_BROWSERSTACK
        } else {
            Timeouts.ONBOARDING_GUEST_LOCAL
        }
        val deadline = System.currentTimeMillis() + (onboardingTimeoutSeconds * 1000)
        var iteration = 0

        while (System.currentTimeMillis() < deadline) {
            if (isGuestSearchReady()) {
                FrameworkLog.debug("Reached guest search on home")
                return
            }

            if (iteration++ % 3 == 0) {
                dismissCommonOverlaysQuick()
                dismissBlockingScreens()
            }

            when {
                probeVisible(homeContinueAsGuestButton) -> {
                    FrameworkLog.debug("Tapping Continue as Guest on Home")
                    click(homeContinueAsGuestButton)
                    waitForGuestHomeAfterNavigation()
                }

                probeVisible(onboardingContinueAsGuestButton) -> {
                    FrameworkLog.debug("Tapping Continue as Guest on onboarding")
                    click(onboardingContinueAsGuestButton)
                    waitForGuestHomeAfterNavigation()
                }

                probeVisible(systemPermissionAllowButton) -> {
                    FrameworkLog.debug("Granting system permission")
                    click(systemPermissionAllowButton)
                }

                probeVisible(onboardingSkipButton) -> {
                    FrameworkLog.debug("Clicking onboarding skip button")
                    click(onboardingSkipButton)
                }

                probeVisible(onboardingNextOrDoneButton) -> {
                    FrameworkLog.debug("Clicking onboarding next / done")
                    click(onboardingNextOrDoneButton)
                }

                isLoginScreenOpen() -> {
                    FrameworkLog.debug("Login screen opened during guest onboarding — navigating back")
                    driver.navigate().back()
                }

                else -> {
                    if (!WaitUtils.tryWaitForAnyVisible(driver, guestHomeSearchLocators, Timeouts.PROBE)) {
                        Thread.sleep(Timeouts.POLL_INTERVAL_MS)
                    }
                }
            }
        }

        if (isGuestSearchReady()) {
            return
        }

        Assert.fail(
            "Could not reach guest search home from onboarding (Timeout: ${onboardingTimeoutSeconds}s)"
        )
    }

    fun isSignedOutHomeSearchBarDisplayed(): Boolean {
        return isVisibleNow(signedOutHomeSearchBar)
            || isDisplayedOptional(signedOutHomeSearchBar, timeout = Timeouts.PROBE)
    }

    fun isReadyForGuestHome(): Boolean {
        if (isLoginScreenOpen()) {
            return false
        }
        return isAnyVisibleNow(guestHomeLocators)
    }

    @Step("Waiting for signed-out home search bar")
    fun waitForSignedOutHomeSearchBar(timeoutSeconds: Long = Timeouts.GUEST_HOME_AFTER_CONTINUE) {
        if (isGuestSearchReady()) {
            return
        }
        dismissCommonOverlaysQuick()
        if (WaitUtils.tryWaitForAnyVisible(driver, guestHomeSearchLocators, timeoutSeconds)) {
            return
        }
        Assert.fail(
            "Guest search entry was not displayed after wait (${timeoutSeconds}s). " +
                "Expected signed-out search bar or Where to? / hero search bar"
        )
    }

    @Step("Tapping Skip on onboarding when shown")
    fun tapOnboardingSkipIfShown() {
        if (!probeVisible(onboardingSkipButton)) {
            return
        }
        FrameworkLog.debug("Tapping onboarding Skip (onboarding_recipe_b_skip_text_view)")
        click(onboardingSkipButton)
        WaitUtils.tryWaitForAnyVisible(
            driver,
            listOf(homeContinueAsGuestButton, signedOutHomeSearchBar) + guestHomeLocators,
            Timeouts.PROBE
        )
    }

    @Step("Verifying signed-out Home tab is displayed")
    fun verifySignedOutHomeTabDisplayed() {
        Assert.assertTrue(
            isSignedOutHomeDisplayed() || isReadyForGuestHome(),
            "Signed-out Home tab was not displayed after onboarding"
        )
    }

    @Step("Tapping Continue as Guest on Home page")
    fun tapContinueAsGuestOnHome() {
        if (isGuestSearchReady()) {
            FrameworkLog.debug("Guest search already available — skipping Continue as Guest")
            return
        }

        when {
            probeVisible(homeContinueAsGuestButton) -> {
                FrameworkLog.debug("Tapping Continue as Guest on Home")
                click(homeContinueAsGuestButton)
            }
            probeVisible(onboardingContinueAsGuestButton) -> {
                FrameworkLog.debug("Home Continue as Guest not found — using onboarding control")
                click(onboardingContinueAsGuestButton)
            }
        }

        waitForGuestSearchAfterContinue()
    }

    @Step("Verifying guest home page is displayed")
    fun verifyGuestHomeDisplayed() {
        if (isGuestSearchReady()) {
            return
        }
        ensureGuestSearchReady()
    }

    @Step("Tapping home search bar (Where to?)")
    fun tapHomeWhereToSearch(): SearchPage {
        if (!isGuestSearchReady()) {
            WaitUtils.tryWaitForAnyVisible(
                driver,
                guestHomeSearchLocators,
                Timeouts.PROBE
            )
        }
        when {
            probeVisible(signedOutHomeSearchBar) -> click(signedOutHomeSearchBar)
            probeVisible(whereToSearchBar) -> click(whereToSearchBar)
            else -> click(homeSearchBar)
        }
        return SearchPage(driver)
    }

    private fun isReadyForLoginFlow(): Boolean {
        if (isLoginScreenOpen()) {
            return true
        }
        if (probeVisible(onboardingSkipButton) && probeVisible(HomeSignInLocators.signInByText)) {
            return false
        }
        return probeVisible(homeOrLoginReadyLocator)
            || probeVisible(HomeSignInLocators.signedOutHomeSignInIndicator)
            || probeVisible(bottomNavigation)
    }

    @Step("Signing out if already signed in")
    fun signOutIfSignedIn() {

        if (!isSignedIn()) {
            return
        }

        FrameworkLog.debug("User is already signed in - signing out before login test")
        openProfileMenu()

        scrollToSignOutMenuItem()
        
        // Retry click on Sign Out menu item if dialog doesn't appear
        repeat(3) {
            click(signOutMenuItem)
            if (probeVisible(signOutConfirmButton)) {
                click(signOutConfirmButton)
                completeOnboardingIfNeeded()
                dismissCommonOverlaysQuick()
                return
            }
            FrameworkLog.debug("Sign Out confirmation dialog did not appear, retrying click...")
        }

        Assert.fail("Sign Out confirmation dialog did not appear after clicking Sign Out menu item")
    }

    private fun scrollToSignOutMenuItem() {

        if (probeVisible(signOutMenuItem)) {
            return
        }

        repeat(5) {
            driver.executeScript(
                "mobile: scrollGesture",
                mapOf(
                    "left" to 100,
                    "top" to 400,
                    "width" to 800,
                    "height" to 1600,
                    "direction" to "down",
                    "percent" to 0.85
                )
            )

            if (probeVisible(signOutMenuItem)) {
                return
            }
        }

        Assert.fail("Sign Out menu item was not found in the profile menu")
    }

    @Step("Opening profile menu")
    private fun openProfileMenu() {

        click(memberInfoHeaderLegacy)

        if (probeVisible(profileHubUserName)) {
            return
        }

        click(accountTab)
        click(profileImage)

        Assert.assertTrue(
            waitForAnyVisible(listOf(profileHubUserName), timeout = Timeouts.BRIEF),
            "Profile menu did not open before sign out"
        )
    }

    fun isSignedIn(): Boolean {
        return probeVisible(memberInfoHeader)
    }

    fun isSignedOutHomeDisplayed(): Boolean {
        return probeVisible(HomeSignInLocators.signedOutHomeSignInIndicator)
            || probeVisible(HomeSignInLocators.signInByText)
    }

    private fun isOnboardingScreen(): Boolean {
        return probeVisible(onboardingSkipButton) || probeVisible(onboardingContinueAsGuestButton)
    }

    @Step("Waiting for landing page")
    fun waitForLandingPage(timeoutSeconds: Long = Timeouts.LANDING_PAGE): Boolean {
        val effectiveTimeout = if (Config.isBrowserStack) {
            maxOf(timeoutSeconds, Timeouts.LANDING_PAGE_BROWSERSTACK)
        } else {
            timeoutSeconds
        }
        val deadline = System.currentTimeMillis() + (effectiveTimeout * 1000)
        var iteration = 0

        while (System.currentTimeMillis() < deadline) {
            if (hasLoginErrorVisible()) {
                FrameworkLog.debug("Login error message detected on screen.")
                return false
            }

            if (isSignedInLandingPageReady()) {
                FrameworkLog.debug("Signed-in landing page is ready.")
                return true
            }

            if (iteration++ % 4 == 0 || isSecureAccountNudgeVisible()) {
                dismissPostLoginOverlays()
            }

            if (waitForAnyVisible(signedInLandingLocators, timeout = Timeouts.PROBE)) {
                if (isSignedInLandingPageReady()) {
                    return true
                }
            } else {
                Thread.sleep(Timeouts.POLL_INTERVAL_MS)
            }
        }

        FrameworkLog.debug(
            "Landing page wait timed out (${effectiveTimeout}s). " +
                "loginForm=${isLoginScreenOpen()} " +
                "loginError=${hasLoginErrorVisible()} " +
                "memberHeader=${isVisibleNow(memberInfoHeader)} " +
                "bottomNav=${isVisibleNow(bottomNavigation)} " +
                "searchBar=${isVisibleNow(homeSearchBar)} " +
                "accountTab=${isVisibleNow(accountTab)}"
        )
        return false
    }

    private fun isSignedInLandingPageReady(): Boolean {
        if (isLoginScreenOpen()) {
            return false
        }
        if (isSecureAccountNudgeVisible()) {
            return false
        }
        return isAnyVisibleNow(signedInLandingLocators)
    }

    fun isLandingPageDisplayed(): Boolean {
        dismissCommonOverlaysQuick()
        return isSignedInLandingPageReady()
    }

    @Step("Tapping Account tab")
    fun tapAccountTab() {
        click(accountTabLabel)
    }

    @Step("Sign in → Profile → Security → enable Enhanced Security")
    fun enableEnhancedSecurity() {
        dismissCommonOverlaysQuick()
        openProfileHub()
        openSecurityFromProfileHub()
        turnOnEnhancedSecurityIfNeeded()
        submitMfaIfPrompted()
    }

    @Step("Wait for signed-in Home tab")
    fun waitForSignedInHomeTab(timeout: Long = Timeouts.SHORT) {
        dismissCommonOverlaysQuick()
        Assert.assertTrue(
            isDisplayedOptional(homeTab, timeout = timeout),
            "Home tab was not displayed after sign-in"
        )
    }

    @Step("Open profile hub from Account tab")
    fun openProfileHubFromAccountTab() {
        tapAccountTab()
        click(profileImage)
        Assert.assertTrue(
            waitForAnyVisible(listOf(profileHubUserName), timeout = Timeouts.BRIEF),
            "Profile hub did not open after Account tab"
        )
    }

    @Step("Account tab → Profile → Security → Enhanced Security → Send code")
    fun enableEnhancedSecurityViaAccountTab() {
        dismissCommonOverlaysQuick()
        waitForSignedInHomeTab()
        openProfileHubFromAccountTab()
        openSecurityFromProfileHub()
        turnOnEnhancedSecurityIfNeeded()
        submitMfaIfPrompted()
    }

    @Step("Opening profile hub")
    fun openProfileHub() {
        openProfileMenu()
    }

    @Step("Opening Security from profile hub")
    private fun openSecurityFromProfileHub() {
        scrollToSecurityMenuItem()
        click(securityMenuItem)
    }

    private fun scrollToSecurityMenuItem() {
        if (probeVisible(securityMenuItem)) {
            return
        }

        repeat(5) {
            driver.executeScript(
                "mobile: scrollGesture",
                mapOf(
                    "left" to 100,
                    "top" to 400,
                    "width" to 800,
                    "height" to 1600,
                    "direction" to "down",
                    "percent" to 0.85
                )
            )

            if (probeVisible(securityMenuItem)) {
                return
            }
        }

        Assert.fail("Security menu item was not found in the profile hub")
    }

    @Step("Turning on Enhanced Security if it is off")
    private fun turnOnEnhancedSecurityIfNeeded() {
        scrollUntilVisible(enhancedSecuritySwitch, maxSwipes = 8)
        Assert.assertTrue(
            isDisplayedOptional(enhancedSecuritySwitch, timeout = Timeouts.DEFAULT),
            "Enhanced Security switch was not found on the Security screen"
        )

        val switchElement = WaitUtils.waitForElementVisible(driver, enhancedSecuritySwitch)
        if (switchElement.getAttribute("checked") != "true") {
            click(enhancedSecuritySwitch)
        }
    }

    @Step("Tap Send code when MFA prompt is shown")
    private fun submitMfaIfPrompted() {
        if (isDisplayedOptional(mfaSubmitButton, timeout = Timeouts.BRIEF)) {
            click(mfaSubmitButton)
        }
    }

    @Step("Tapping Book tab")
    fun tapBookTab(): SearchPage {
        click(bookTab)
        return SearchPage(driver)
    }

    @Step("Verifying landing page is displayed")
    fun verifyLandingPageDisplayed() {

        dismissCommonOverlaysQuick()

        Assert.assertTrue(
            isDisplayed(memberInfoHeader),
            "Signed-in member header was not displayed on the landing page"
        )

        Assert.assertTrue(
            isDisplayed(memberGreeting),
            "Member greeting was not displayed on the landing page"
        )

        Assert.assertTrue(
            isDisplayed(bottomNavigation),
            "Bottom navigation was not displayed on the landing page"
        )

        Assert.assertTrue(
            isDisplayed(homeSearchBar),
            "Home search bar was not displayed on the landing page"
        )

        Assert.assertFalse(
            probeVisible(HomeSignInLocators.signedOutHomeSignInIndicator),
            "Sign In button is still visible after login"
        )
    }

    private fun waitForLoginScreenAfterNavigation() {
        WaitUtils.tryWaitForVisible(driver, loginEmailField, Timeouts.BRIEF)
    }

    private fun waitForGuestSearchAfterContinue() {
        if (isGuestSearchReady()) {
            return
        }
        WaitUtils.tryWaitForAnyVisible(
            driver,
            guestHomeSearchLocators,
            Timeouts.GUEST_HOME_AFTER_CONTINUE
        )
    }

    private fun waitForGuestHomeAfterNavigation() {
        waitForGuestSearchAfterContinue()
    }
}
