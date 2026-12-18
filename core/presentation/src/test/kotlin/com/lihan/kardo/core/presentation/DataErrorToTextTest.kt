package com.lihan.kardo.core.presentation

import assertk.assertThat
import assertk.assertions.isInstanceOf
import assertk.assertions.isNotEqualTo
import com.lihan.kardo.core.domain.DataError
import kotlin.test.Test

class DataErrorToTextTest {

    @Test
    fun `all DataError Network values map to non-zero StringResource`() {
        DataError.Network.entries.forEach { error ->
            val uiText = error.toUiText()
            assertThat(uiText).isInstanceOf<UiText.StringResource>()
            assertThat((uiText as UiText.StringResource).id).isNotEqualTo(0)
        }
    }

    @Test
    fun `all DataError Local values map to non-zero StringResource`() {
        DataError.Local.entries.forEach { error ->
            val uiText = error.toUiText()
            assertThat(uiText).isInstanceOf<UiText.StringResource>()
            assertThat((uiText as UiText.StringResource).id).isNotEqualTo(0)
        }
    }
}
