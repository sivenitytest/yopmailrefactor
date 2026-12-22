package com.example.loyalty_andriod_automation.pages

import org.openqa.selenium.By

/**
 * Sign In controls on onboarding and signed-out home (mrt_tst, mrt_stg1, mrt_prod, etc.).
 */
object HomeSignInLocators {

    private const val SIGN_IN_OR_JOIN_ID = "home_signed_out_state_signin_or_join_button"
    private const val SIGN_IN_SECONDARY_ID = "home_signed_out_secondary_button"

    val signInOrJoinButton: By =
        By.xpath("//*[contains(@resource-id, '$SIGN_IN_OR_JOIN_ID')]")

    val signInSecondaryButton: By =
        By.xpath("//*[contains(@resource-id, '$SIGN_IN_SECONDARY_ID')]")

    /**
     * Onboarding carousel ("Join Now" / "Sign In") and home layouts — label match, not "Join".
     */
    val signInByText: By =
        By.xpath(
            "//*[(@text='Sign In' or @text='SIGN IN' or @text='Sign in') " +
                "and not(contains(@text, 'Join'))]"
        )

    /** Prefer label first (onboarding screen), then home resource-ids. */
    val homepageSignInButtons: List<By> =
        listOf(signInByText, signInOrJoinButton, signInSecondaryButton)

    /** Signed-out home detection (resource-id only — not onboarding label). */
    val signedOutHomeSignInIndicator: By = By.xpath(
        "//*[contains(@resource-id, '$SIGN_IN_OR_JOIN_ID') " +
            "or contains(@resource-id, '$SIGN_IN_SECONDARY_ID')]"
    )

    /** Any Sign In control to tap (onboarding or home). */
    val anySignInToTap: By = By.xpath(
        "//*[contains(@resource-id, '$SIGN_IN_OR_JOIN_ID') " +
            "or contains(@resource-id, '$SIGN_IN_SECONDARY_ID') " +
            "or (@text='Sign In' or @text='SIGN IN' or @text='Sign in')]"
    )
}
