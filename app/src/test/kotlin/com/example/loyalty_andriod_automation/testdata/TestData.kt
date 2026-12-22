package com.example.loyalty_andriod_automation.testdata

import com.example.loyalty_andriod_automation.config.Config

data class User(
    val email: String,
    val password: String,
    val firstName: String = "",
    val lastName: String = ""
)

data class JoinUser(
    val firstName: String,
    val lastName: String,
    val email: String,
    val password: String,
    val zipCode: String = ""
)

object TestData {

    object Login {
        val email: String get() = Config.get("login.email")
        /** Valid email for Guest Information and other forms (sign-in may use member ID / phone). */
        val contactEmail: String get() = Config.get("login.contactEmail", email)
        val password: String get() = Config.get("login.password")

        fun user(): User = User(email = email, password = password)
    }

    object ResetPassword {
        val email: String get() = Config.get("resetPassword.email", Login.email)
        val firstName: String get() = Config.get("resetPassword.firstName", Join.firstName)
        val lastName: String get() = Config.get("resetPassword.lastName", Join.lastName)
        /** Must be set in `testdata.properties` as `resetPassword.newPassword` (used for New + Confirm). */
        val newPassword: String get() = Config.get("resetPassword.newPassword")
        val confirmPassword: String get() = newPassword
        val pollIntervalSeconds: Long get() = Config.getLong(
            "resetPassword.poll.intervalSeconds",
            Otp.pollIntervalSeconds
        )
        val pollMaxSeconds: Long get() = Config.getLong(
            "resetPassword.poll.maxSeconds",
            Otp.pollMaxSeconds
        )
        val resetLinkRegexSource: String get() = Config.get(
            "resetPassword.link.regex",
            "(https://[^\"'\\s<>]*newPasswordForm\\.mi\\?resetToken=[^\"'\\s<>]+)"
        )
        val resetLinkPattern: Regex get() = Regex(resetLinkRegexSource)
        val yopmailLatestMailTextContains: String get() = Config.get(
            "resetPassword.yopmail.latestMail.textContains",
            "Your Password Request Has Been Received"
        )
        val yopmailSenderContains: String get() = Config.get(
            "resetPassword.yopmail.senderContains",
            "online.account@marriottdev.com"
        )
    }

    object Otp {
        val yopmailDomain: String get() = Config.get("yopmail.domain", "yopmail.com")
        val chromePackage: String get() = Config.get("chrome.package", "com.android.chrome")
        val pollIntervalSeconds: Long get() = Config.getLong("otp.poll.intervalSeconds", 4L)
        val pollMaxSeconds: Long get() = Config.getLong("otp.poll.maxSeconds", 90L)
        val codeRegexSource: String get() = Config.get(
            "otp.regex",
            "(?i)(?:code|verification)[^0-9]{0,30}(\\d{6})"
        )
        val codePattern: Regex get() = Regex(codeRegexSource)
        val yopmailLatestMailTextContains: String get() = Config.get(
            "otp.yopmail.latestMail.textContains",
            "Your Temporary Code Request"
        )
        val yopmailSenderContains: String get() = Config.get(
            "otp.yopmail.senderContains",
            "online.account@marriottdev.com"
        )
    }

    object Join {
        val firstName: String get() = Config.get("join.firstName", "Test")
        val lastName: String get() = Config.get("join.lastName", "User")
        val password: String get() = Config.get("join.password", "Password123!")
        val zipCode: String get() = Config.get("join.zipCode", "20010")
        val emailDomain: String get() = Config.get("join.email.domain", "example.com")

        fun uniqueEmail(): String = "testuser${System.currentTimeMillis()}@$emailDomain"

        fun newUser(): JoinUser = JoinUser(
            firstName = firstName,
            lastName = lastName,
            email = uniqueEmail(),
            password = password,
            zipCode = zipCode
        )
    }

    object Book {
        val destinationQuery: String get() = Config.get("book.destinationQuery", "New York")
        val destinationSelection: String get() =
            Config.get("book.destinationSelection", "New York, NY, USA")

        object Payment {
            val cardNumber: String get() = Config.get("book.payment.cardNumber", "5454545454545454")
            val nameOnCard: String get() = Config.get("book.payment.nameOnCard", "Test")
            val expiration: String get() = Config.get("book.payment.expiration", "12/28")
            val cvv: String get() = Config.get("book.payment.cvv", "122")
            val zipPostalCode: String get() = Config.get("book.payment.zipPostalCode", "20010")
        }

        object Guest {
            val firstName: String get() = Config.get("book.guest.firstName", "Testuser")
            val lastName: String get() = Config.get("book.guest.lastName", "Test")
            val phone: String get() = Config.get("book.guest.phone", "9090909090")
            val streetAddress: String get() = Config.get("book.guest.streetAddress", "Test")
            val city: String get() = Config.get("book.guest.city", "Anchorage")
            val state: String get() = Config.get("book.guest.state", "Alaska")
            val zipCode: String get() = Config.get("book.guest.zipCode", "20010")
            val email: String get() = Config.get("book.guest.email", "testguestbook01@yopmail.com")
        }
    }

    object Trips {
        val propertyName: String get() = Config.get(
            "trips.propertyName",
            "Residence Inn by Marriott New York Manhattan/Times Square"
        )

        val signInEmail: String get() = Config.get(
            "trips.signIn.email",
            "testguestbook0@yopmail.com"
        )

        val signInPassword: String get() = Config.get(
            "trips.signIn.password",
            "Marriott1"
        )

        fun newGuestBookingDetails(): GuestBookingDetails {
            val guest = Book.Guest
            return GuestBookingDetails(
                email = guest.email,
                firstName = guest.firstName,
                lastName = guest.lastName,
                phone = guest.phone,
                streetAddress = guest.streetAddress,
                city = guest.city,
                state = guest.state,
                zipCode = guest.zipCode
            )
        }

        fun existingMemberGuestBookingDetails(): GuestBookingDetails {
            val guest = Book.Guest
            return GuestBookingDetails(
                email = guest.email,
                firstName = guest.firstName,
                lastName = guest.lastName,
                phone = guest.phone,
                streetAddress = guest.streetAddress,
                city = guest.city,
                state = guest.state,
                zipCode = guest.zipCode
            )
        }
    }
}
