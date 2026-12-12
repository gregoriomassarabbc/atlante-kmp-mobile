package com.gregorio.atlante.core.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class FieldRulesTest {
    @Test
    fun fieldLengthsAcceptExactBoundsAndRejectOutside() {
        listOf(
            Triple(InputField.BOARD_NAME, 1, 100),
            Triple(InputField.BOARD_KEY, 2, 5),
            Triple(InputField.COLUMN_NAME, 1, 30),
            Triple(InputField.CARD_TITLE, 1, 200),
            Triple(InputField.CARD_DESCRIPTION, 0, 10_000),
            Triple(InputField.LABEL_NAME, 1, 30),
            Triple(InputField.EMAIL, 1, 254),
            Triple(InputField.PASSWORD, 12, 128)
        ).forEach { (field, minimum, maximum) ->
            assertEquals(Result.Success(Unit), validateFieldLength(field, minimum), "$field minimum")
            assertEquals(Result.Success(Unit), validateFieldLength(field, maximum), "$field maximum")
            assertEquals(Result.Error(ValidationError(field, ValidationFailure.TOO_SHORT)),
                validateFieldLength(field, minimum - 1), "$field below minimum")
            assertEquals(Result.Error(ValidationError(field, ValidationFailure.TOO_LONG)),
                validateFieldLength(field, maximum + 1), "$field above maximum")
        }
    }

    @Test
    fun boardKeysNormalizeLowercaseAsciiAndRespectLengthBounds() {
        assertEquals(Result.Success("CRD"), validateNormalizedBoardKey("crd"))
        assertEquals(Result.Success("AB"), validateNormalizedBoardKey("aB"))
        assertEquals(Result.Success("ABCDE"), validateNormalizedBoardKey("abcde"))
        assertEquals(Result.Error(ValidationError(InputField.BOARD_KEY, ValidationFailure.TOO_SHORT)),
            validateNormalizedBoardKey("a"))
        assertEquals(Result.Error(ValidationError(InputField.BOARD_KEY, ValidationFailure.TOO_LONG)),
            validateNormalizedBoardKey("abcdef"))
    }

    @Test
    fun boardKeysRejectAnythingOtherThanAsciiLetters() {
        listOf("CR1", "A-B", "\u00C4B", "\u00DFB", "\u0131B", "A B").forEach { key ->
            assertEquals(Result.Error(ValidationError(InputField.BOARD_KEY, ValidationFailure.INVALID_FORMAT)),
                validateNormalizedBoardKey(key), "Invalid key")
        }
    }
}
