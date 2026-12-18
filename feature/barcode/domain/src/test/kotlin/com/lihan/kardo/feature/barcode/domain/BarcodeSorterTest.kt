package com.lihan.kardo.feature.barcode.domain

import assertk.assertThat
import assertk.assertions.containsExactly
import com.lihan.kardo.feature.barcode.domain.model.BarcodeIconKey
import com.lihan.kardo.feature.barcode.domain.model.BarcodeItem
import com.lihan.kardo.feature.barcode.domain.model.BarcodeToneKey
import kotlin.test.Test

class BarcodeSorterTest {

    private fun item(
        id: String,
        code: String,
        createdAt: Long
    ) = BarcodeItem(
        id = id,
        title = id,
        code = code,
        icon = BarcodeIconKey.INVOICE,
        tone = BarcodeToneKey.YELLOW,
        isSelectedForWidget = true,
        createdAtEpochMillis = createdAt
    )

    @Test
    fun `carriers sort before non-carriers regardless of creation timestamp`() {
        val memberOld = item(id = "m1", code = "OP100", createdAt = 100L)
        val carrierNew = item(id = "c1", code = "/7K9P2M8", createdAt = 500L)
        val memberNew = item(id = "m2", code = "FM200", createdAt = 300L)
        val carrierOld = item(id = "c2", code = "/AB12345", createdAt = 200L)

        val sorted = BarcodeSorter.sort(listOf(memberOld, carrierNew, memberNew, carrierOld))

        assertThat(sorted.map { it.id }).containsExactly("c2", "c1", "m1", "m2")
    }
}
