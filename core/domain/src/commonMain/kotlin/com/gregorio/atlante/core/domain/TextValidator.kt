package com.gregorio.atlante.core.domain

fun interface NfcNormalizer {
    fun normalize(text: String): String
}

data class NormalizedText(val text: String, val codePointCount: Int)

class TextValidator(private val nfcNormalizer: NfcNormalizer) {
    fun normalizeAndValidate(field: InputField, text: String): Result<NormalizedText, ValidationError> {
        if (!hasValidCharacters(field, text)) {
            return Result.Error(ValidationError(field, ValidationFailure.INVALID_CHARACTERS))
        }
        val lineNormalized = if (field == InputField.PASSWORD) text
        else text.replace("\r\n", "\n").replace('\r', '\n')
        val composed = nfcNormalizer.normalize(lineNormalized)
        val normalized = if (field == InputField.PASSWORD) composed else composed.trim(::isUnicodeWhitespace)

        if (field == InputField.BOARD_KEY) {
            return validateNormalizedBoardKey(normalized).map { NormalizedText(it, it.length) }
        }
        var count = 0
        var index = 0
        while (index < normalized.length) {
            index += if (normalized[index].isHighSurrogate()) 2 else 1
            count++
        }
        return validateFieldLength(field, count).map { NormalizedText(normalized, count) }
    }

    private fun hasValidCharacters(field: InputField, text: String): Boolean {
        var index = 0
        while (index < text.length) {
            val char = text[index]
            if (char.isHighSurrogate()) {
                if (index + 1 >= text.length || !text[index + 1].isLowSurrogate()) return false
                index += 2
                continue
            }
            if (char.isLowSurrogate()) return false
            if (field == InputField.PASSWORD && (char.code <= 0x1F || char.code in 0x7F..0x9F)) {
                return false
            }
            if (char.code <= 0x1F &&
                !(field == InputField.CARD_DESCRIPTION && (char == '\t' || char == '\n' || char == '\r'))
            ) {
                return false
            }
            index++
        }
        return true
    }

    private fun isUnicodeWhitespace(char: Char): Boolean =
        char.code in 0x09..0x0D || char.code in 0x2000..0x200A ||
            char.code in setOf(0x20, 0x85, 0xA0, 0x1680, 0x2028, 0x2029, 0x202F, 0x205F, 0x3000)
}
