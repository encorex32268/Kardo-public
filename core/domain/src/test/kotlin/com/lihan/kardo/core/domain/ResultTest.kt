package com.lihan.kardo.core.domain

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import kotlin.test.Test

class ResultTest {

    @Test
    fun `map transforms data on Success and skips on Error`() {
        val success: Result<Int, DataError.Local> = Result.Success(21)
        val mappedSuccess = success.map { it * 2 }
        assertThat(mappedSuccess).isInstanceOf<Result.Success<Int>>()
        assertThat((mappedSuccess as Result.Success).data).isEqualTo(42)

        val failure: Result<Int, DataError.Local> = Result.Error(DataError.Local.NOT_FOUND)
        var mapCalled = false
        val mappedFailure = failure.map {
            mapCalled = true
            it * 2
        }
        assertThat(mapCalled).isEqualTo(false)
        assertThat(mappedFailure).isEqualTo(Result.Error(DataError.Local.NOT_FOUND))
    }

    @Test
    fun `onSuccess runs only on Success and returns original Result`() {
        var captured: String? = null
        val success: Result<String, DataError.Local> = Result.Success("kardo")
        val returned = success.onSuccess { captured = it }
        assertThat(captured).isEqualTo("kardo")
        assertThat(returned).isEqualTo(success)

        var errorCallbackInvoked = false
        val failure: Result<String, DataError.Local> = Result.Error(DataError.Local.DISK_FULL)
        val returnedFailure = failure.onSuccess { errorCallbackInvoked = true }
        assertThat(errorCallbackInvoked).isEqualTo(false)
        assertThat(returnedFailure).isEqualTo(failure)
    }

    @Test
    fun `onFailure runs only on Error and returns original Result`() {
        var capturedError: DataError.Local? = null
        val failure: Result<String, DataError.Local> = Result.Error(DataError.Local.UNKNOWN)
        val returnedFailure = failure.onFailure { capturedError = it }
        assertThat(capturedError).isEqualTo(DataError.Local.UNKNOWN)
        assertThat(returnedFailure).isEqualTo(failure)

        var successCallbackInvoked = false
        val success: Result<String, DataError.Local> = Result.Success("ok")
        val returnedSuccess = success.onFailure { successCallbackInvoked = true }
        assertThat(successCallbackInvoked).isEqualTo(false)
        assertThat(returnedSuccess).isEqualTo(success)
    }

    @Test
    fun `asEmptyResult converts Success to Unit and preserves Error`() {
        val success: Result<Int, DataError.Network> = Result.Success(123)
        assertThat(success.asEmptyResult()).isEqualTo(Result.Success(Unit))

        val failure: Result<Int, DataError.Network> = Result.Error(DataError.Network.NO_INTERNET)
        assertThat(failure.asEmptyResult()).isEqualTo(Result.Error(DataError.Network.NO_INTERNET))
    }
}
