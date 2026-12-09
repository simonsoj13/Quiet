package com.quiet.app.data

/**
 * Quiet's philosophy is encoded here.
 * We deliberately avoid complex rule builders.
 * Instead we use a small number of clear categories + strong defaults + simple learning.
 */

enum class QuietLevel {
    URGENT,     // Always show + sound/vibrate (calls, alarms, important people)
    NORMAL,     // Show, but respect quiet hours
    QUIET,      // Held in Quiet summary, no interrupt
    SILENT      // Completely suppressed
}

/**
 * Strong defaults that work for most people out of the box.
 * These are the opposite of "empty rules that force the user to configure everything".
 */
object DefaultRules {

    // Packages that should almost always be URGENT
    private val urgentPackages = listOf(
        "com.android.phone",
        "com.android.server.telecom",
        "com.google.android.dialer",
        "com.samsung.android.dialer",
        "com.whatsapp",
        "org.telegram.messenger",
        "com.google.android.apps.messaging",
        "com.samsung.android.messaging",
        "com.android.mms"
    )

    // Packages that are almost always noise for most people
    private val silentByDefault = listOf(
        "com.facebook.katana",
        "com.instagram.android",
        "com.twitter.android",
        "com.zhiliaoapp.musically",      // TikTok
        "com.ss.android.ugc.aweme",
        "com.linkedin.android",
        "com.snapchat.android",
        "com.reddit.frontpage",
        "com.pinterest",
        "com.google.android.youtube",
        "com.spotify.music"
    )

    fun getDefaultLevel(packageName: String): QuietLevel {
        return when {
            urgentPackages.any { packageName.contains(it, ignoreCase = true) } -> QuietLevel.URGENT
            silentByDefault.any { packageName.contains(it, ignoreCase = true) } -> QuietLevel.SILENT
            else -> QuietLevel.NORMAL
        }
    }
}
