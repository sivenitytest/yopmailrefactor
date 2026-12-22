package com.example.loyalty_andriod_automation.config

object Timeouts {
    const val DEFAULT = 10L
    const val SHORT = 5L
    const val BRIEF = 3L
    const val QUICK = 2L
    const val PROBE = 1L
    const val OVERLAY = 1L

    /** FluentWait / WebDriverWait polling interval */
    const val WAIT_POLL_MS = 10L

    /** Max time to tap homepage Sign In and show the login form (prepare-login step). */
    const val LOGIN_HOME_SIGN_IN = 5L
    const val LOGIN_SCREEN = 5L
    const val JOIN_PAGE = 5L
    const val ACCOUNT_PAGE = 10L
    const val PROMOTION_PAGE = 10L
    const val PROFILE_MENU = 10L

    const val APP_READY = 80L
    const val APP_READY_LOCAL = 5L
    const val APP_READY_BROWSERSTACK = 1L
    const val ONBOARDING = 10L
    const val ONBOARDING_GUEST_LOCAL = 1L
    const val ONBOARDING_GUEST_BROWSERSTACK = 1L
    const val GUEST_HOME = 8L
    /** Max wait for home search UI right after Continue as Guest (any search entry locator). */
    const val GUEST_HOME_AFTER_CONTINUE = 4L
    const val LANDING_PAGE = 5L
    const val LANDING_PAGE_BROWSERSTACK = 5L
    /** Max time to poll for a post-login nudge before giving up (per nudge type). */
    const val NUDGE_ACTIVE_WAIT = 5L
    const val PAYMENT_SAVE = 15L

    const val APP_RECOVERY_INTERVAL_MS = 20_000L
    const val POLL_INTERVAL_MS = 300L
}
