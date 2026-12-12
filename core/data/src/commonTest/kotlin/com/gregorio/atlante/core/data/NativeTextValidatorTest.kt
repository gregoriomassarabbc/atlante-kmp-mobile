package com.gregorio.atlante.core.data

import com.gregorio.atlante.core.domain.InputField
import com.gregorio.atlante.core.domain.NormalizedText
import com.gregorio.atlante.core.domain.Result
import com.gregorio.atlante.core.domain.TextValidator
import com.gregorio.atlante.core.domain.ValidationError
import com.gregorio.atlante.core.domain.ValidationFailure
import kotlin.test.Test
import kotlin.test.assertEquals

class NativeTextValidatorTest {
    @Test
    fun nativeNfcComposesCanonicalSequencesAndIsIdempotent() {
        val normalizer = platformNfcNormalizer()
        listOf(
            "e\u0301" to "\u00E9",
            "\u1100\u1161" to "\uAC00",
            "\u212B" to "\u00C5"
        ).forEach { (input, expected) ->
            assertEquals(expected, normalizer.normalize(input))
            assertEquals(expected, normalizer.normalize(expected))
        }
    }

    @Test
    fun nativePipelineTrimsExactUnicodeWhitespaceWithoutRemovingZeroWidthSpace() {
        val whitespace = "\u0009\u000A\u000B\u000C\u000D\u0020\u0085\u00A0\u1680" +
            "\u2000\u2001\u2002\u2003\u2004\u2005\u2006\u2007\u2008\u2009\u200A" +
            "\u2028\u2029\u202F\u205F\u3000"
        val validator = TextValidator(platformNfcNormalizer())
        whitespace.filterNot { it == '\u000B' || it == '\u000C' }.forEach { char ->
            assertEquals(Result.Success(NormalizedText("x", 1)),
                validator.normalizeAndValidate(InputField.CARD_DESCRIPTION, "${char}x$char"))
        }
        assertEquals(Result.Success(NormalizedText("\u200Bx\u200B", 3)),
            validator.normalizeAndValidate(InputField.CARD_DESCRIPTION, "\u200Bx\u200B"))
    }

    @Test
    fun nativePipelinePreservesMultilineTextAndCountsCodePoints() {
        val validator = TextValidator(platformNfcNormalizer())
        listOf(
            " a\r\nb\rc " to NormalizedText("a\nb\nc", 5),
            "a\tb" to NormalizedText("a\tb", 3),
            "\uD83D\uDC4D" to NormalizedText("\uD83D\uDC4D", 1),
            "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67" to
                NormalizedText("\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67", 5),
            "\u770B\u677F" to NormalizedText("\u770B\u677F", 2),
            " \u3000\n " to NormalizedText("", 0)
        ).forEach { (input, expected) ->
            assertEquals(Result.Success(expected),
                validator.normalizeAndValidate(InputField.CARD_DESCRIPTION, input))
        }
    }

    @Test
    fun nativePipelineRejectsInvalidInputBeforeAcceptingTrimmedOrReplacedText() {
        val validator = TextValidator(platformNfcNormalizer())
        listOf("\u0000", "\u000B", "\u000C", "\uD83D", "\uDC4D").forEach { text ->
            assertEquals(Result.Error(ValidationError(InputField.CARD_DESCRIPTION, ValidationFailure.INVALID_CHARACTERS)),
                validator.normalizeAndValidate(InputField.CARD_DESCRIPTION, text))
        }
        assertEquals(Result.Error(ValidationError(InputField.BOARD_NAME, ValidationFailure.INVALID_CHARACTERS)),
            validator.normalizeAndValidate(InputField.BOARD_NAME, "\nName"))
    }

    @Test
    fun nativePipelineUsesComposedLengthAndPreservesPasswordSpaces() {
        val validator = TextValidator(platformNfcNormalizer())
        assertEquals(Result.Success(NormalizedText("\u00E9".repeat(100), 100)),
            validator.normalizeAndValidate(InputField.BOARD_NAME, "e\u0301".repeat(100)))
        assertEquals(Result.Error(ValidationError(InputField.BOARD_NAME, ValidationFailure.TOO_LONG)),
            validator.normalizeAndValidate(InputField.BOARD_NAME, "e\u0301".repeat(101)))
        assertEquals(Result.Success(NormalizedText(" \u00E9Secret Pass 1 ", 16)),
            validator.normalizeAndValidate(InputField.PASSWORD, " e\u0301Secret Pass 1 "))
    }
}
