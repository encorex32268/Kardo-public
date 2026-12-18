package com.lihan.kardo.feature.widget

import android.content.Context
import android.os.Build
import android.view.WindowManager
import kotlin.math.max

/**
 * Utilities for estimating Android 17 (API 37) RemoteViews bitmap memory caps and
 * computing memory-safe dimensions for 1D barcode bitmaps.
 */
object WidgetBitmapUtils {
    const val BYTES_PER_PIXEL_RGB_565 = 2L
    const val BARCODE_QUIET_ZONE_MODULES = 0
    const val BARCODE_MAX_MODULE_WIDTH_DP = 2.4f
    const val BARCODE_MAX_DISPLAY_WIDTH_DP = 298f
    private const val REMOTE_VIEWS_CAP_MULTIPLIER = 6L

    /**
     * Computes the target bitmap width in dp for rendering a 1D barcode with quiet zones,
     * capped at [maxWidthDp] so expanded widgets do not over-stretch bar spacing.
     */
    fun calculateBarcodeRenderWidthDp(
        moduleCount: Int,
        maxWidthDp: Int = BARCODE_MAX_DISPLAY_WIDTH_DP.toInt()
    ): Int {
        if (moduleCount <= 0 || maxWidthDp <= 0) return 0
        val totalModules = moduleCount + BARCODE_QUIET_ZONE_MODULES * 2
        val idealWidthDp = kotlin.math.ceil(totalModules * BARCODE_MAX_MODULE_WIDTH_DP).toInt()
        return minOf(maxWidthDp, idealWidthDp).coerceAtLeast(1)
    }

    /**
     * Computes the display width in dp for a 1D barcode inside [availableWidthDp],
     * keeping bar density bounded by [BARCODE_MAX_MODULE_WIDTH_DP] and [maxWidthDp].
     */
    fun calculateBarcodeDisplayWidthDp(
        availableWidthDp: Float,
        moduleCount: Int,
        maxWidthDp: Float = BARCODE_MAX_DISPLAY_WIDTH_DP
    ): Float {
        if (availableWidthDp <= 0f || maxWidthDp <= 0f) return 0f
        if (moduleCount <= 0) return minOf(availableWidthDp, maxWidthDp)
        val totalModules = moduleCount + BARCODE_QUIET_ZONE_MODULES * 2
        val idealWidthDp = totalModules * BARCODE_MAX_MODULE_WIDTH_DP
        return minOf(availableWidthDp, idealWidthDp, maxWidthDp)
    }

    /**
     * Pure calculation of the estimated RemoteViews bitmap memory cap (`6 * width * height`).
     */
    fun calculateMemoryCapBytes(widthPx: Int, heightPx: Int): Long {
        if (widthPx <= 0 || heightPx <= 0) return 0L
        return REMOTE_VIEWS_CAP_MULTIPLIER * widthPx.toLong() * heightPx.toLong()
    }

    /**
     * Estimates the system RemoteViews bitmap memory cap for [context].
     * Calling WindowManager from a non-UI widget context may log a nonfatal StrictMode
     * violation on API 30+, which is expected until a public widget cap API exists.
     */
    fun calculateWidgetMemoryCapBytes(context: Context): Long {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds =
                context.getSystemService(WindowManager::class.java)?.currentWindowMetrics?.bounds
            if (bounds != null && bounds.width() > 0 && bounds.height() > 0) {
                return calculateMemoryCapBytes(bounds.width(), bounds.height())
            }
        }
        val dm = context.resources.displayMetrics
        return calculateMemoryCapBytes(dm.widthPixels, dm.heightPixels)
    }

    /**
     * Computes memory-safe pixel dimensions for an `RGB_565` barcode bitmap bounded by
     * [targetWidthPx] x [targetHeightPx] and [maxMemoryCapBytes] / [distinctImageCount].
     */
    fun calculateBarcodeBitmapSpec(
        moduleCount: Int,
        targetWidthPx: Int,
        targetHeightPx: Int,
        maxMemoryCapBytes: Long,
        distinctImageCount: Int = 1
    ): BarcodeBitmapSpec? {
        if (moduleCount <= 0 || targetWidthPx <= 0 || targetHeightPx <= 0 || maxMemoryCapBytes <= 0L) {
            return null
        }

        val perImageCapBytes = maxMemoryCapBytes / max(1, distinctImageCount)
        if (perImageCapBytes < BYTES_PER_PIXEL_RGB_565) {
            return null
        }

        var widthPx = if (targetWidthPx >= moduleCount) {
            val moduleScale = targetWidthPx / moduleCount
            max(moduleCount, moduleScale * moduleCount)
        } else {
            targetWidthPx
        }
        var heightPx = targetHeightPx

        while (widthPx.toLong() * heightPx.toLong() * BYTES_PER_PIXEL_RGB_565 > perImageCapBytes) {
            if (widthPx == 1 && heightPx == 1) {
                return null
            }
            if (heightPx > 1 && (heightPx >= widthPx || widthPx == 1)) {
                heightPx = max(1, heightPx / 2)
            } else {
                widthPx = max(1, widthPx / 2)
            }
        }

        val estimatedBytes = widthPx.toLong() * heightPx.toLong() * BYTES_PER_PIXEL_RGB_565
        if (estimatedBytes > perImageCapBytes) {
            return null
        }

        return BarcodeBitmapSpec(
            widthPx = widthPx,
            heightPx = heightPx,
            estimatedBytes = estimatedBytes
        )
    }
}

data class BarcodeBitmapSpec(
    val widthPx: Int,
    val heightPx: Int,
    val estimatedBytes: Long
)
