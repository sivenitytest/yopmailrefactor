package com.example.loyalty_andriod_automation.tests

import com.example.loyalty_andriod_automation.base.BaseTest
import com.example.loyalty_andriod_automation.helpers.YopmailChromeHelper
import com.example.loyalty_andriod_automation.pages.LoginPage
import com.example.loyalty_andriod_automation.pages.NewPasswordPage
import com.example.loyalty_andriod_automation.pages.ResetPasswordPage
import com.example.loyalty_andriod_automation.testdata.TestData
import com.example.loyalty_andriod_automation.utils.StepLog
import org.testng.annotations.Test

class ResetPasswordTest : BaseTest() {

    @Test(
        groups = ["regression"],
        description = "Sign In → Reset Password → Yopmail link → Change Password screen"
    )
    fun resetPasswordFromSignIn() {
        val loginPage = LoginPage(driver)
        val resetPasswordPage = ResetPasswordPage(driver)

        StepLog.step("Open Sign In screen")
        loginPage.openLoginScreenImmediately()

        StepLog.step("Need Help Signing In → Reset Password")
        resetPasswordPage.openResetPasswordForm()

        StepLog.step("Enter email or member number, first name, last name, and tap Submit")
        resetPasswordPage.fillResetPasswordForm(
            email = TestData.ResetPassword.email,
            firstName = TestData.ResetPassword.firstName,
            lastName = TestData.ResetPassword.lastName
        )

        StepLog.step("Verify reset password request submitted")
        resetPasswordPage.verifyResetPasswordRequestSubmitted()

        StepLog.step("Open Yopmail in Chrome, read reset link, and open Change Password screen")
        YopmailChromeHelper(driver).waitForResetPasswordLinkAndOpen(TestData.ResetPassword.email)

        val newPasswordPage = NewPasswordPage(driver)
        val newPassword = TestData.ResetPassword.newPassword
        StepLog.step(
            "Fill new / confirm password from testdata.properties (resetPassword.newPassword) and tap Submit"
        )
        newPasswordPage.waitForNewPasswordForm()
        newPasswordPage.setNewPasswordAndSubmit(
            newPassword = newPassword,
            confirmPassword = TestData.ResetPassword.confirmPassword
        )

        StepLog.step("Verify new password was accepted")
        newPasswordPage.verifyPasswordResetSuccessful()
    }
}
