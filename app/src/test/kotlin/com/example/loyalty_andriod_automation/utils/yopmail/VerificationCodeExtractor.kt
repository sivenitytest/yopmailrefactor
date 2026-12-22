package com.example.loyalty_andriod_automation.utils.yopmail

import com.example.loyalty_andriod_automation.testdata.TestData

object VerificationCodeExtractor {

    private val htmlTagPattern = Regex("<[^>]+>")

    fun extract(rawBody: String): String {
        val pattern = TestData.Otp.codePattern
        val candidates = listOf(
            rawBody,
            rawBody.decodeHtmlEntities(),
            rawBody.replace(htmlTagPattern, " ")
        )
        for (text in candidates) {
            val match = pattern.find(text)
            if (match != null && match.groupValues.size > 1) {
                return match.groupValues[1]
            }
        }
        error(
            "Verification code not found in message body (pattern=${TestData.Otp.codeRegexSource}). " +
                "Body preview: ${rawBody.take(400)}"
        )
    }

    private fun String.decodeHtmlEntities(): String =
        replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&#(\\d+);".toRegex()) { m ->
                m.groupValues[1].toIntOrNull()?.toChar()?.toString() ?: m.value
            }
}
