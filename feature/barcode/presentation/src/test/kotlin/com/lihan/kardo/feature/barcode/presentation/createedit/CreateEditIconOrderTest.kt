package com.lihan.kardo.feature.barcode.presentation.createedit

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.lihan.kardo.core.designsystem.icon.KardoCardIcon
import kotlin.test.Test

class CreateEditIconOrderTest {

    @Test
    fun `when Invoice is selected, default declaration order is preserved`() {
        val ordered = orderCardIcons(selectedIcon = KardoCardIcon.Invoice)

        assertThat(ordered.first()).isEqualTo(KardoCardIcon.Invoice)
        assertThat(ordered).isEqualTo(KardoCardIcon.entries)
    }

    @Test
    fun `when default quick-pick icon is selected, Invoice stays first and selected is second`() {
        val ordered = orderCardIcons(selectedIcon = KardoCardIcon.PxMart)

        assertThat(ordered[0]).isEqualTo(KardoCardIcon.Invoice)
        assertThat(ordered[1]).isEqualTo(KardoCardIcon.PxMart)
        assertThat(ordered.take(5)).containsExactly(
            KardoCardIcon.Invoice,
            KardoCardIcon.PxMart,
            KardoCardIcon.SevenEleven,
            KardoCardIcon.FamilyMart,
            KardoCardIcon.Coffee
        )
    }

    @Test
    fun `when expanded icon is selected, Invoice stays first and selected appears in quick-pick second`() {
        val ordered = orderCardIcons(selectedIcon = KardoCardIcon.Dumbbell)

        assertThat(ordered[0]).isEqualTo(KardoCardIcon.Invoice)
        assertThat(ordered[1]).isEqualTo(KardoCardIcon.Dumbbell)
        assertThat(ordered.size).isEqualTo(KardoCardIcon.entries.size)
        assertThat(ordered.take(QUICK_PICK_ICON_COUNT).contains(KardoCardIcon.Dumbbell)).isEqualTo(true)
    }

    @Test
    fun `deduplicates repeated icons in input list`() {
        val ordered = orderCardIcons(
            selectedIcon = KardoCardIcon.Coffee,
            allIcons = listOf(
                KardoCardIcon.Coffee,
                KardoCardIcon.Invoice,
                KardoCardIcon.Coffee,
                KardoCardIcon.Fuel
            )
        )

        assertThat(ordered).containsExactly(
            KardoCardIcon.Invoice,
            KardoCardIcon.Coffee,
            KardoCardIcon.Fuel
        )
    }
}
