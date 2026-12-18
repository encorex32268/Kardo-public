package com.lihan.kardo.feature.widget

import com.lihan.kardo.feature.barcode.domain.model.BarcodeItem
import kotlin.math.max

/**
 * Responsive layout parameters derived from the widget's current [DpSize].
 */
data class WidgetLayoutConfig(
    val showBarcodeText: Boolean,
    val isCompactSlot: Boolean,
    val slotSizeDp: Int,
    val paginationWidthDp: Int,
    val slotGapDp: Int,
    val paginationGapDp: Int,
    val dividerGapDp: Int,
    val maxVisibleSlots: Int,
    val barcodeAvailableWidthDp: Float,
    val barcodeHeightDp: Int
) {
    companion object {
        const val TEXT_VISIBILITY_HEIGHT_THRESHOLD_DP = 140f
        const val TALL_BARCODE_HEIGHT_THRESHOLD_DP = 200f
        const val STANDARD_BARCODE_HEIGHT_DP = 40
        const val TALL_BARCODE_HEIGHT_DP = 40
        const val COMPACT_WIDTH_THRESHOLD_DP = 240f
        const val COMPACT_SLOT_SIZE_DP = 36
        const val STANDARD_SLOT_SIZE_DP = 48
        const val COMPACT_PAGINATION_WIDTH_DP = 30
        const val STANDARD_PAGINATION_WIDTH_DP = 36
        const val COMPACT_SLOT_GAP_DP = 6
        const val STANDARD_SLOT_GAP_DP = 8
        const val COMPACT_PAGINATION_GAP_DP = 4
        const val STANDARD_PAGINATION_GAP_DP = 6
        const val COMPACT_DIVIDER_GAP_DP = 3
        const val STANDARD_DIVIDER_GAP_DP = 6
        const val DIVIDER_WIDTH_DP = 1
        private const val HORIZONTAL_PADDING_RESERVE_DP = 24f
        private const val BARCODE_HORIZONTAL_INSET_DP = 54f
        private const val MIN_VISIBLE_SLOTS = 1
        private const val MAX_VISIBLE_SLOTS = 6

        fun fromSize(
            widthDp: Float,
            heightDp: Float,
            hasPinnedCarrier: Boolean = false
        ): WidgetLayoutConfig {
            val showBarcodeText = heightDp >= TEXT_VISIBILITY_HEIGHT_THRESHOLD_DP
            val isCompactSlot =
                heightDp < TEXT_VISIBILITY_HEIGHT_THRESHOLD_DP || widthDp < COMPACT_WIDTH_THRESHOLD_DP
            val slotSizeDp = if (isCompactSlot) COMPACT_SLOT_SIZE_DP else STANDARD_SLOT_SIZE_DP
            val paginationWidthDp =
                if (isCompactSlot) COMPACT_PAGINATION_WIDTH_DP else STANDARD_PAGINATION_WIDTH_DP
            val slotGapDp = if (isCompactSlot) COMPACT_SLOT_GAP_DP else STANDARD_SLOT_GAP_DP
            val paginationGapDp =
                if (isCompactSlot) COMPACT_PAGINATION_GAP_DP else STANDARD_PAGINATION_GAP_DP
            val dividerGapDp =
                if (isCompactSlot) COMPACT_DIVIDER_GAP_DP else STANDARD_DIVIDER_GAP_DP

            val dividerBlockDp = dividerGapDp * 2 + DIVIDER_WIDTH_DP
            val pinnedCarrierReserve = if (hasPinnedCarrier) slotSizeDp + dividerBlockDp else 0
            val paginationReserve = paginationWidthDp + paginationGapDp
            val availableWidth =
                (widthDp - HORIZONTAL_PADDING_RESERVE_DP - pinnedCarrierReserve - paginationReserve)
                    .coerceAtLeast(0f)
            val slotWithGap = slotSizeDp + slotGapDp
            val computedSlots = ((availableWidth + slotGapDp) / slotWithGap).toInt()
            val barcodeAvailableWidthDp = (widthDp - BARCODE_HORIZONTAL_INSET_DP).coerceAtLeast(1f)
            val barcodeHeightDp = if (heightDp >= TALL_BARCODE_HEIGHT_THRESHOLD_DP) {
                TALL_BARCODE_HEIGHT_DP
            } else {
                STANDARD_BARCODE_HEIGHT_DP
            }
            return WidgetLayoutConfig(
                showBarcodeText = showBarcodeText,
                isCompactSlot = isCompactSlot,
                slotSizeDp = slotSizeDp,
                paginationWidthDp = paginationWidthDp,
                slotGapDp = slotGapDp,
                paginationGapDp = paginationGapDp,
                dividerGapDp = dividerGapDp,
                maxVisibleSlots = computedSlots.coerceIn(MIN_VISIBLE_SLOTS, MAX_VISIBLE_SLOTS),
                barcodeAvailableWidthDp = barcodeAvailableWidthDp,
                barcodeHeightDp = barcodeHeightDp
            )
        }
    }
}

/**
 * Resolved widget UI state including active barcode fallback, optional pinned carrier,
 * and current page slice for the middle strip.
 */
data class WidgetResolvedState(
    val activeItem: BarcodeItem?,
    val pinnedCarrier: BarcodeItem?,
    val visibleItems: List<BarcodeItem>,
    val currentPage: Int,
    val totalPages: Int,
    val hasPrevPage: Boolean,
    val hasNextPage: Boolean
)

/**
 * Pure state resolver for selecting the active barcode and paginating bottom slots.
 */
object WidgetStateResolver {
    fun resolve(
        items: List<BarcodeItem>,
        savedSelectedId: String?,
        savedPageIndex: Int,
        maxVisibleSlots: Int
    ): WidgetResolvedState {
        if (items.isEmpty()) {
            return WidgetResolvedState(
                activeItem = null,
                pinnedCarrier = null,
                visibleItems = emptyList(),
                currentPage = 0,
                totalPages = 0,
                hasPrevPage = false,
                hasNextPage = false
            )
        }

        val activeItem = items.firstOrNull { it.id == savedSelectedId } ?: items.first()
        val pinnedCarrier = items.firstOrNull { it.isCarrier }
        val paginatedItems = if (pinnedCarrier != null) {
            items.filterNot { it.id == pinnedCarrier.id }
        } else {
            items
        }

        if (paginatedItems.isEmpty()) {
            return WidgetResolvedState(
                activeItem = activeItem,
                pinnedCarrier = pinnedCarrier,
                visibleItems = emptyList(),
                currentPage = 0,
                totalPages = 0,
                hasPrevPage = false,
                hasNextPage = false
            )
        }

        val pageSize = max(1, maxVisibleSlots)
        val totalPages = (paginatedItems.size + pageSize - 1) / pageSize
        val clampedPage = savedPageIndex.coerceIn(0, totalPages - 1)
        val startIndex = clampedPage * pageSize
        val endIndex = minOf(startIndex + pageSize, paginatedItems.size)

        return WidgetResolvedState(
            activeItem = activeItem,
            pinnedCarrier = pinnedCarrier,
            visibleItems = paginatedItems.subList(startIndex, endIndex),
            currentPage = clampedPage,
            totalPages = totalPages,
            hasPrevPage = clampedPage > 0,
            hasNextPage = clampedPage < totalPages - 1
        )
    }
}
