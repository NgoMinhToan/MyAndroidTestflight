package dev.minhtoan.mytestflight.navigation

/**
 * `testflight://apps/<appId>`. The id rule mirrors the server's, so a link can never smuggle a
 * path or another host into the API request the detail screen makes.
 */
private val APP_LINK = Regex(
    "^testflight://apps/([a-z0-9][a-z0-9._-]{0,63})/?(?:[?#].*)?$",
    RegexOption.IGNORE_CASE,
)

/**
 * The app a deep link points at, or `null` when the link should only bring MyTestflight to the
 * front (`testflight://`, an unknown path, or a malformed id).
 */
fun deepLinkAppId(link: String?): String? =
    link?.let(APP_LINK::find)?.groupValues?.get(1)
