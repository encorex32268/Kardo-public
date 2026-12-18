package com.lihan.kardo.feature.barcode.presentation.navigation

import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

/**
 * Supported deep-link destinations for Kardo.
 */
sealed interface KardoDeepLink {
    data class Barcode(
        val barcodeId: String,
        val boostBrightness: Boolean
    ) : KardoDeepLink

    data object List : KardoDeepLink

    companion object {
        const val SCHEME = "kardo"
        const val HOST_BARCODE = "barcode"
        const val HOST_LIST = "list"
        const val QUERY_BOOST_BRIGHTNESS = "boostBrightness"

        fun parse(uriString: String?): KardoDeepLink? {
            if (uriString.isNullOrBlank()) return null
            val uri = runCatching { URI(uriString.trim()) }.getOrNull() ?: return null
            if (!uri.scheme.equals(SCHEME, ignoreCase = true)) return null

            return when (uri.host?.lowercase()) {
                HOST_LIST -> List
                HOST_BARCODE -> {
                    val rawSegment = uri.rawPath
                        ?.trim('/')
                        ?.substringBefore('/')
                        ?.takeIf { it.isNotBlank() }
                        ?: return null
                    val barcodeId = runCatching {
                        URLDecoder.decode(rawSegment, StandardCharsets.UTF_8.name())
                    }.getOrNull()?.takeIf { it.isNotBlank() } ?: return null

                    val boostBrightness = uri.rawQuery
                        ?.split('&')
                        ?.mapNotNull { param ->
                            val idx = param.indexOf('=')
                            if (idx <= 0) null else param.substring(0, idx) to param.substring(idx + 1)
                        }
                        ?.firstOrNull { (key, _) -> key == QUERY_BOOST_BRIGHTNESS }
                        ?.second
                        ?.equals("true", ignoreCase = true)
                        ?: false

                    Barcode(barcodeId = barcodeId, boostBrightness = boostBrightness)
                }

                else -> null
            }
        }
    }
}
