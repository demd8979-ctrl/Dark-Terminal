package com.example.config

import com.example.BuildConfig

object AppConfigDefaults {
    val appVersionName: String = BuildConfig.VERSION_NAME
    val appVersionCode: Int = BuildConfig.VERSION_CODE

    // Central configurable metadata defaults.
    // Leave URLs empty unless supplied by the project owner or configured in the Admin Panel.
    const val DEFAULT_DEVELOPER_NAME = "Dark Terminal Team"
    const val DEFAULT_SAFETY_BANNER = "Learn Ethical Hacking with Dark Terminal."
    const val DEFAULT_ADMIN_PIN = "2026"

    fun isValidHttpsUrl(url: String): Boolean {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return false
        return trimmed.startsWith("https://") && trimmed.length > 10 && !trimmed.contains(" ")
    }

    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        return trimmed.contains("@") && trimmed.contains(".") && !trimmed.contains(" ")
    }
}
