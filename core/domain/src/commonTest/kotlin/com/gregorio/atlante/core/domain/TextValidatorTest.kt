package com.gregorio.atlante.core.domain

import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class TextValidatorTest {
    @Test
    fun lineEndingsConvertBeforeNfcAndWhitespaceTrimsAfterward() {
        var received = ""
        val validator = TextValidator(NfcNormalizer {
            received = it
            " \u3000\u00E9\nb\u00A0"
        })

        assertEquals(Result.Success(NormalizedText("\u00E9\nb", 3)),
            validator.normalizeAndValidate(InputField.CARD_DESCRIPTION, " \u3000e\u0301\r\nb\r\u00A0"))
        assertEquals(" \u3000e\u0301\nb\n\u00A0", received)
    }

    @Test
    fun rawProhibitedControlsCannotDisappearDuringTrimming() {
        val validator = TextValidator(NfcNormalizer { error("Must reject before NFC") })
        listOf("\tName", "Name\n", "\rName", "Name\u0000", "\u000BName").forEach { text ->
            assertEquals(Result.Error(ValidationError(InputField.BOARD_NAME, ValidationFailure.INVALID_CHARACTERS)),
                validator.normalizeAndValidate(InputField.BOARD_NAME, text))
        }
        assertEquals(Result.Error(ValidationError(InputField.CARD_DESCRIPTION, ValidationFailure.INVALID_CHARACTERS)),
            validator.normalizeAndValidate(InputField.CARD_DESCRIPTION, "\u0000"))
    }

    @Test
    fun malformedSurrogatesNeverReachNfc() {
        val validator = TextValidator(NfcNormalizer { error("Must reject before NFC") })
        listOf("\uD83D", "\uDC4D", "\uD83Dx", "x\uDC4D").forEach { text ->
            assertEquals(Result.Error(ValidationError(InputField.CARD_TITLE, ValidationFailure.INVALID_CHARACTERS)),
                validator.normalizeAndValidate(InputField.CARD_TITLE, text))
        }
    }

    @Test
    fun passwordNormalizesWithoutTrimmingAndRejectsControls() {
        val validator = TextValidator(NfcNormalizer { it.replace("e\u0301", "\u00E9") })
        assertEquals(Result.Success(NormalizedText(" \u00E9Secret Pass 1 ", 16)),
            validator.normalizeAndValidate(InputField.PASSWORD, " e\u0301Secret Pass 1 "))
        listOf("\t", "\n", "\r", "\u0000", "\u007F", "\u0085").forEach { control ->
            assertEquals(Result.Error(ValidationError(InputField.PASSWORD, ValidationFailure.INVALID_CHARACTERS)),
                validator.normalizeAndValidate(InputField.PASSWORD, "Secret Pass 1$control"))
        }
    }

    @Test
    fun countsCodePointsRatherThanUtf16OrGraphemes() {
        val validator = TextValidator(NfcNormalizer { it })
        listOf(
            "\uD83D\uDC4D" to 1,
            "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67" to 5,
            "\u770B\u677F" to 2,
            "a\nb" to 3
        ).forEach { (text, count) ->
            assertEquals(Result.Success(NormalizedText(text, count)),
                validator.normalizeAndValidate(InputField.CARD_DESCRIPTION, text))
        }
    }

    @Test
    fun lengthUsesNormalizedTextWithoutTruncating() {
        val validator = TextValidator(NfcNormalizer { it.replace("e\u0301", "\u00E9") })
        val decomposed = "e\u0301".repeat(100)
        assertEquals(Result.Success(NormalizedText("\u00E9".repeat(100), 100)),
            validator.normalizeAndValidate(InputField.BOARD_NAME, " $decomposed "))
        assertEquals(Result.Error(ValidationError(InputField.BOARD_NAME, ValidationFailure.TOO_LONG)),
            validator.normalizeAndValidate(InputField.BOARD_NAME, "$decomposed\u00E9"))
        assertEquals(Result.Error(ValidationError(InputField.BOARD_NAME, ValidationFailure.TOO_SHORT)),
            validator.normalizeAndValidate(InputField.BOARD_NAME, " \u3000\u00A0"))
    }

    @Test
    fun boardKeyUsesSharedTextPipelineBeforeAsciiRules() {
        val validator = TextValidator(NfcNormalizer { it })
        assertEquals(Result.Success(NormalizedText("CRD", 3)),
            validator.normalizeAndValidate(InputField.BOARD_KEY, "\u3000crd "))
        assertEquals(Result.Error(ValidationError(InputField.BOARD_KEY, ValidationFailure.INVALID_FORMAT)),
            validator.normalizeAndValidate(InputField.BOARD_KEY, "c\u0131"))
    }

    @Test
    fun adapterCancellationPropagatesUnchanged() {
        val cancellation = CancellationException("test cancellation")
        val validator = TextValidator(NfcNormalizer { throw cancellation })
        assertSame(cancellation, assertFailsWith<CancellationException> {
            validator.normalizeAndValidate(InputField.BOARD_NAME, "Name")
        })
    }
}
