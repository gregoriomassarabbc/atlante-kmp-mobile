package com.gregorio.atlante.core.domain

import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class ResultTest {
    @Test
    fun mapsSuccessValue() {
        val result: Result<Int, ValidationError> = Result.Success(4)

        assertEquals(Result.Success("value=4"), result.map { "value=$it" })
    }

    @Test
    fun mappingErrorPreservesErrorWithoutCallingTransform() {
        val error = ValidationError(InputField.BOARD_NAME, ValidationFailure.TOO_LONG)
        val result: Result<Int, ValidationError> = Result.Error(error)

        val mapped = result.map { error("Must not transform an error") }

        assertEquals(Result.Error(error), mapped)
    }

    @Test
    fun callbacksRunOnlyMatchingBranchAndRetainResult() {
        val error = ValidationError(InputField.CARD_TITLE, ValidationFailure.TOO_SHORT)
        val success: Result<Int, ValidationError> = Result.Success(7)
        val failure: Result<Int, ValidationError> = Result.Error(error)
        val observed = mutableListOf<String>()

        assertSame(success, success.onSuccess { observed += "success:$it" }
            .onFailure { error("Wrong callback") })
        assertSame(failure, failure.onSuccess { error("Wrong callback") }
            .onFailure { observed += "failure:${it.field}" })
        assertEquals(listOf("success:7", "failure:CARD_TITLE"), observed)
    }

    @Test
    fun cancellationFromTransformAndCallbackPropagatesUnchanged() {
        val cancellation = CancellationException("test cancellation")
        val result: Result<Int, ValidationError> = Result.Success(7)

        assertSame(cancellation, assertFailsWith<CancellationException> {
            result.map { throw cancellation }
        })
        assertSame(cancellation, assertFailsWith<CancellationException> {
            result.onSuccess { throw cancellation }
        })
    }
}
