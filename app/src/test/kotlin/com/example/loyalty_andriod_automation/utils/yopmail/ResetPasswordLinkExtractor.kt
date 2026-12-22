package com.example.loyalty_andriod_automation.utils.yopmail

import com.example.loyalty_andriod_automation.testdata.TestData

object ResetPasswordLinkExtractor {

    private val htmlTagPattern = Regex("<[^>]+>")

        fun extract(rawBody: String): String {
            val pattern = TestData.ResetPassword.resetLinkPattern
            val candidates = listOf(
                rawBody,
                rawBody.decodeHtmlEntities(),
                rawBody.replace(htmlTagPattern, " ")
            )
            for (text in candidates) {
                val match = pattern.find(text)
                if (match != null) {
                    val url = match.groupValues.getOrNull(1)?.takeIf { it.isNotBlank() } ?: match.value
                    return url.trim().trimEnd('.', ',', ';', ')')
                }
            }
            error(
                "Reset password link not found in message body (pattern=${TestData.ResetPassword.resetLinkRegexSource}). " +
                    "Body preview: ${rawBody.take(500)}"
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
