package com.lihan.kardo.feature.widget

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.lihan.kardo.feature.barcode.domain.model.BarcodeIconKey
import com.lihan.kardo.feature.barcode.domain.model.BarcodeItem
import com.lihan.kardo.feature.barcode.domain.model.BarcodeToneKey
import kotlin.test.Test

class WidgetStateResolverTest {

    @Test
    fun `empty items returns null activeItem and zero pages`() {
        val resolved = WidgetStateResolver.resolve(
            items = emptyList(),
            savedSelectedId = "missing",
            savedPageIndex = 2,
            maxVisibleSlots = 4
        )

        assertThat(resolved.activeItem).isNull()
        assertThat(resolved.pinnedCarrier).isNull()
        assertThat(resolved.visibleItems).isEmpty()
        assertThat(resolved.currentPage).isEqualTo(0)
        assertThat(resolved.totalPages).isEqualTo(0)
        assertThat(resolved.hasPrevPage).isFalse()
        assertThat(resolved.hasNextPage).isFalse()
    }

    @Test
    fun `invalid or deleted savedSelectedId falls back to first item`() {
        val items = sampleItems(3)
        val resolved = WidgetStateResolver.resolve(
            items = items,
            savedSelectedId = "deleted-id",
            savedPageIndex = 0,
            maxVisibleSlots = 4
        )

        assertThat(resolved.activeItem).isEqualTo(items.first())
    }

    @Test
    fun `valid savedSelectedId is preserved`() {
        val items = sampleItems(3)
        val resolved = WidgetStateResolver.resolve(
            items = items,
            savedSelectedId = "id-2",
            savedPageIndex = 0,
            maxVisibleSlots = 4
        )

        assertThat(resolved.activeItem).isEqualTo(items[1])
    }

    @Test
    fun `exact boundary items fitting single page has no prev or next`() {
        val items = sampleItems(4)
        val resolved = WidgetStateResolver.resolve(
            items = items,
            savedSelectedId = "id-1",
            savedPageIndex = 0,
            maxVisibleSlots = 3
        )

        assertThat(resolved.pinnedCarrier).isEqualTo(items[0])
        assertThat(resolved.visibleItems).containsExactly(items[1], items[2], items[3])
        assertThat(resolved.totalPages).isEqualTo(1)
        assertThat(resolved.hasPrevPage).isFalse()
        assertThat(resolved.hasNextPage).isFalse()
    }

    @Test
    fun `multi-page slicing clamps negative and out-of-bounds page indices`() {
        val items = sampleItems(8)

        val negativePage = WidgetStateResolver.resolve(
            items = items,
            savedSelectedId = "id-1",
            savedPageIndex = -3,
            maxVisibleSlots = 3
        )
        assertThat(negativePage.pinnedCarrier).isEqualTo(items[0])
        assertThat(negativePage.currentPage).isEqualTo(0)
        assertThat(negativePage.totalPages).isEqualTo(3)
        assertThat(negativePage.visibleItems).containsExactly(items[1], items[2], items[3])
        assertThat(negativePage.hasPrevPage).isFalse()
        assertThat(negativePage.hasNextPage).isTrue()

        val middlePage = WidgetStateResolver.resolve(
            items = items,
            savedSelectedId = "id-1",
            savedPageIndex = 1,
            maxVisibleSlots = 3
        )
        assertThat(middlePage.visibleItems).containsExactly(items[4], items[5], items[6])
        assertThat(middlePage.hasPrevPage).isTrue()
        assertThat(middlePage.hasNextPage).isTrue()

        val overflowPage = WidgetStateResolver.resolve(
            items = items,
            savedSelectedId = "id-1",
            savedPageIndex = 99,
            maxVisibleSlots = 3
        )
        assertThat(overflowPage.currentPage).isEqualTo(2)
        assertThat(overflowPage.visibleItems).containsExactly(items[7])
        assertThat(overflowPage.hasPrevPage).isTrue()
        assertThat(overflowPage.hasNextPage).isFalse()
    }

    @Test
    fun `single carrier with members pins carrier and preserves activeItem when selected`() {
        val items = sampleItems(4)
        val resolved = WidgetStateResolver.resolve(
            items = items,
            savedSelectedId = "id-1",
            savedPageIndex = 1,
            maxVisibleSlots = 2
        )

        assertThat(resolved.pinnedCarrier).isEqualTo(items[0])
        assertThat(resolved.activeItem).isEqualTo(items[0])
        assertThat(resolved.visibleItems).containsExactly(items[3])
        assertThat(resolved.totalPages).isEqualTo(2)
        assertThat(resolved.hasPrevPage).isTrue()
        assertThat(resolved.hasNextPage).isFalse()
    }

    @Test
    fun `multiple carriers pin only the first carrier and paginate remaining carriers`() {
        val items = listOf(
            BarcodeItem(
                id = "c1",
                title = "載具 1",
                code = "/AAA1111",
                icon = BarcodeIconKey.INVOICE,
                tone = BarcodeToneKey.YELLOW,
                isSelectedForWidget = true,
                createdAtEpochMillis = 1000L
            ),
            BarcodeItem(
                id = "c2",
                title = "載具 2",
                code = "/BBB2222",
                icon = BarcodeIconKey.INVOICE,
                tone = BarcodeToneKey.CORAL,
                isSelectedForWidget = true,
                createdAtEpochMillis = 2000L
            ),
            BarcodeItem(
                id = "m1",
                title = "會員 1",
                code = "MEM0001",
                icon = BarcodeIconKey.SEVEN_ELEVEN,
                tone = BarcodeToneKey.MINT,
                isSelectedForWidget = true,
                createdAtEpochMillis = 3000L
            )
        )

        val resolved = WidgetStateResolver.resolve(
            items = items,
            savedSelectedId = "c2",
            savedPageIndex = 0,
            maxVisibleSlots = 4
        )

        assertThat(resolved.pinnedCarrier).isEqualTo(items[0])
        assertThat(resolved.activeItem).isEqualTo(items[1])
        assertThat(resolved.visibleItems).containsExactly(items[1], items[2])
        assertThat(resolved.totalPages).isEqualTo(1)
    }

    @Test
    fun `no carriers sets pinnedCarrier to null and paginates all items`() {
        val items = listOf(
            BarcodeItem(
                id = "m1",
                title = "會員 1",
                code = "MEM0001",
                icon = BarcodeIconKey.SEVEN_ELEVEN,
                tone = BarcodeToneKey.YELLOW,
                isSelectedForWidget = true,
                createdAtEpochMillis = 1000L
            ),
            BarcodeItem(
                id = "m2",
                title = "會員 2",
                code = "MEM0002",
                icon = BarcodeIconKey.FAMILY_MART,
                tone = BarcodeToneKey.MINT,
                isSelectedForWidget = true,
                createdAtEpochMillis = 2000L
            )
        )

        val resolved = WidgetStateResolver.resolve(
            items = items,
            savedSelectedId = "m2",
            savedPageIndex = 0,
            maxVisibleSlots = 1
        )

        assertThat(resolved.pinnedCarrier).isNull()
        assertThat(resolved.activeItem).isEqualTo(items[1])
        assertThat(resolved.visibleItems).containsExactly(items[0])
        assertThat(resolved.totalPages).isEqualTo(2)
        assertThat(resolved.hasNextPage).isTrue()
    }

    @Test
    fun `single carrier only leaves visibleItems empty and zero pages`() {
        val items = sampleItems(1)
        val resolved = WidgetStateResolver.resolve(
            items = items,
            savedSelectedId = "id-1",
            savedPageIndex = 0,
            maxVisibleSlots = 4
        )

        assertThat(resolved.pinnedCarrier).isEqualTo(items[0])
        assertThat(resolved.activeItem).isEqualTo(items[0])
        assertThat(resolved.visibleItems).isEmpty()
        assertThat(resolved.totalPages).isEqualTo(0)
        assertThat(resolved.hasPrevPage).isFalse()
        assertThat(resolved.hasNextPage).isFalse()
    }

    @Test
    fun `layout config switches text visibility and compact slot at thresholds`() {
        val compact = WidgetLayoutConfig.fromSize(widthDp = 250f, heightDp = 139.9f)
        assertThat(compact.showBarcodeText).isFalse()
        assertThat(compact.isCompactSlot).isTrue()
        assertThat(compact.slotSizeDp).isEqualTo(WidgetLayoutConfig.COMPACT_SLOT_SIZE_DP)
        assertThat(compact.maxVisibleSlots).isEqualTo(4)
        assertThat(compact.barcodeAvailableWidthDp).isEqualTo(196f)
        assertThat(compact.barcodeHeightDp).isEqualTo(WidgetLayoutConfig.STANDARD_BARCODE_HEIGHT_DP)

        val standard = WidgetLayoutConfig.fromSize(widthDp = 360f, heightDp = 140f)
        assertThat(standard.showBarcodeText).isTrue()
        assertThat(standard.isCompactSlot).isFalse()
        assertThat(standard.slotSizeDp).isEqualTo(WidgetLayoutConfig.STANDARD_SLOT_SIZE_DP)
        assertThat(standard.maxVisibleSlots).isEqualTo(5)
        assertThat(standard.barcodeAvailableWidthDp).isEqualTo(306f)
        assertThat(standard.barcodeHeightDp).isEqualTo(WidgetLayoutConfig.STANDARD_BARCODE_HEIGHT_DP)

        val tall = WidgetLayoutConfig.fromSize(widthDp = 488f, heightDp = 200f)
        assertThat(tall.barcodeAvailableWidthDp).isEqualTo(434f)
        assertThat(tall.barcodeHeightDp).isEqualTo(WidgetLayoutConfig.TALL_BARCODE_HEIGHT_DP)

        val standardWithCarrier = WidgetLayoutConfig.fromSize(
            widthDp = 360f,
            heightDp = 180f,
            hasPinnedCarrier = true
        )
        assertThat(standardWithCarrier.maxVisibleSlots).isEqualTo(4)

        val narrowTall = WidgetLayoutConfig.fromSize(
            widthDp = 180f,
            heightDp = 180f,
            hasPinnedCarrier = true
        )
        assertThat(narrowTall.showBarcodeText).isTrue()
        assertThat(narrowTall.isCompactSlot).isTrue()
        assertThat(narrowTall.maxVisibleSlots).isEqualTo(2)
    }

    @Test
    fun `ultra-wide widget caps maxVisibleSlots at 6 to stay under Glance child limit`() {
        val ultraWide = WidgetLayoutConfig.fromSize(
            widthDp = 1200f,
            heightDp = 200f,
            hasPinnedCarrier = true
        )
        assertThat(ultraWide.maxVisibleSlots).isEqualTo(6)
    }

    @Test
    fun `worst-case bottom strip width never exceeds widget width`() {
        val widths = listOf(180f, 200f, 220f, 239f, 240f, 250f, 300f, 360f, 420f)
        val heights = listOf(110f, 180f)
        val carrierFlags = listOf(false, true)

        carrierFlags.forEach { hasPinnedCarrier ->
            heights.forEach { heightDp ->
                widths.forEach { widthDp ->
                    val config = WidgetLayoutConfig.fromSize(
                        widthDp = widthDp,
                        heightDp = heightDp,
                        hasPinnedCarrier = hasPinnedCarrier
                    )
                    val dividerBlock = config.dividerGapDp * 2 + WidgetLayoutConfig.DIVIDER_WIDTH_DP
                    val pinnedCarrierWidth = if (hasPinnedCarrier) config.slotSizeDp + dividerBlock else 0
                    val paginationWidth = config.paginationWidthDp + config.paginationGapDp
                    val middleSlotsWidth = config.maxVisibleSlots * config.slotSizeDp +
                        (config.maxVisibleSlots - 1) * config.slotGapDp
                    val worstCaseWidth = 22f + pinnedCarrierWidth + paginationWidth + middleSlotsWidth

                    assertThat(worstCaseWidth <= widthDp).isTrue()
                }
            }
        }
    }

    private fun sampleItems(count: Int): List<BarcodeItem> {
        return (1..count).map { index ->
            BarcodeItem(
                id = "id-$index",
                title = "Card $index",
                code = if (index == 1) "/7K9P2M8" else "CODE$index",
                icon = BarcodeIconKey.INVOICE,
                tone = BarcodeToneKey.YELLOW,
                isSelectedForWidget = true,
                createdAtEpochMillis = index * 1000L
            )
        }
    }
}
