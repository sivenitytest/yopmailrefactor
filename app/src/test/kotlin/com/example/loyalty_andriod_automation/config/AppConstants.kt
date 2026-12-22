package com.example.loyalty_andriod_automation.config

object AppConstants {

    val appPackage: String get() = Config.appPackage
    val splashActivity: String get() = Config.appActivity
    val mainActivity: String get() = Config.mainActivity

    fun resourceId(id: String): String = "${Config.appPackage}:id/$id"

    /** Suffix shared by all app variants (mrt_tst, mrt_stg1, mrt_prod, etc.). */
    fun resourceIdSuffix(id: String): String = ":id/$id"

    fun xpathByResourceId(id: String): String =
        "//*[contains(@resource-id, '${resourceIdSuffix(id)}')]"

    object Text {
        const val ACCOUNT = "Account"
        const val PROMOTIONS_OFFERS = "Promotions & Offers"
        const val JOIN_MARRIOTT_BONVOY = "Join Marriott Bonvoy"
        const val SIGN_OUT = "Sign Out"
        const val WELCOME_GREETING_PREFIX = "Welcome, "
    }
}
