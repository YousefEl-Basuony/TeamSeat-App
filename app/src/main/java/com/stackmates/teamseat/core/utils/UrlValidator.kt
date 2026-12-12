package com.stackmates.teamseat.core.utils

/**
 * أداة التحقق الصارم من صحة الروابط (GitHub, Google Drive, LinkedIn, إلخ)
 * ترفض النصوص العشوائية وتتحقق من وجود نطاق (Domain Extension) مثل .com / .org / .io
 */
object UrlValidator {

    const val INVALID_URL_ERROR = "يرجى إدخال رابط صحيح يحتوي على نطاق مثل .com"

    private val URL_REGEX = Regex(
        pattern = "^(?:https?://)?(?:www\\.)?[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)*\\.[A-Za-z]{2,12}(?::\\d{1,5})?(?:/[^\\s]*)?$",
        option = RegexOption.IGNORE_CASE
    )

    fun isValidUrl(raw: String, allowBlank: Boolean = true): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return allowBlank
        if (trimmed.contains(" ")) return false
        return URL_REGEX.matches(trimmed)
    }

    fun normalizeUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        return if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    fun validateOrError(raw: String, allowBlank: Boolean = true): String? {
        return if (isValidUrl(raw, allowBlank)) null else INVALID_URL_ERROR
    }
}
