package com.lihan.kardo.feature.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.math.max

/**
 * Renders 1D barcode modules onto an `RGB_565` bitmap with pure white background and
 * `#18181B` bars, bounded by target widget dimensions and Android 17 memory limits.
 */
object BarcodeBitmapRenderer {
    private val DEFAULT_MAX_WIDTH_DP = WidgetBitmapUtils.BARCODE_MAX_DISPLAY_WIDTH_DP.toInt()
    private const val DEFAULT_MAX_HEIGHT_DP = 72
    private const val BAR_INK_COLOR = 0xFF18181B.toInt()

    fun render(
        context: Context,
        modules: BooleanArray,
        maxWidthDp: Int = DEFAULT_MAX_WIDTH_DP,
        maxHeightDp: Int = DEFAULT_MAX_HEIGHT_DP,
        distinctImageCount: Int = 1
    ): Bitmap? {
        if (modules.isEmpty() || maxWidthDp <= 0 || maxHeightDp <= 0) return null

        val renderWidthDp = WidgetBitmapUtils.calculateBarcodeRenderWidthDp(
            moduleCount = modules.size,
            maxWidthDp = maxWidthDp
        )
        if (renderWidthDp <= 0) return null

        val totalModules = modules.size + WidgetBitmapUtils.BARCODE_QUIET_ZONE_MODULES * 2
        val density = context.resources.displayMetrics.density.coerceAtLeast(1f)
        val targetWidthPx = max(1, (renderWidthDp * density).toInt())
        val targetHeightPx = max(1, (maxHeightDp * density).toInt())
        val memoryCapBytes = WidgetBitmapUtils.calculateWidgetMemoryCapBytes(context)

        val spec = WidgetBitmapUtils.calculateBarcodeBitmapSpec(
            moduleCount = totalModules,
            targetWidthPx = targetWidthPx,
            targetHeightPx = targetHeightPx,
            maxMemoryCapBytes = memoryCapBytes,
            distinctImageCount = distinctImageCount
        ) ?: return null

        val bitmap = Bitmap.createBitmap(spec.widthPx, spec.heightPx, Bitmap.Config.RGB_565)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val paint = Paint().apply {
            color = BAR_INK_COLOR
            style = Paint.Style.FILL
            isAntiAlias = false
        }

        val moduleWidth = spec.widthPx.toFloat() / totalModules.toFloat()
        val height = spec.heightPx.toFloat()
        var index = 0
        while (index < modules.size) {
            if (modules[index]) {
                val start = index
                while (index < modules.size && modules[index]) {
                    index++
                }
                val left = (WidgetBitmapUtils.BARCODE_QUIET_ZONE_MODULES + start) * moduleWidth
                val right = (WidgetBitmapUtils.BARCODE_QUIET_ZONE_MODULES + index) * moduleWidth
                canvas.drawRect(left, 0f, right, height, paint)
            } else {
                index++
            }
        }

        return bitmap
    }
}
