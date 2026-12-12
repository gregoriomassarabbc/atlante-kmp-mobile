package com.gregorio.atlante.core.domain

fun validateFieldLength(field: InputField, codePointCount: Int): Result<Unit, ValidationError> {
    val bounds = when (field) {
        InputField.BOARD_NAME -> 1..100
        InputField.BOARD_KEY -> 2..5
        InputField.COLUMN_NAME, InputField.LABEL_NAME -> 1..30
        InputField.CARD_TITLE -> 1..200
        InputField.CARD_DESCRIPTION -> 0..10_000
        InputField.EMAIL -> 1..254
        InputField.PASSWORD -> 12..128
    }
    return when {
        codePointCount < bounds.first -> Result.Error(ValidationError(field, ValidationFailure.TOO_SHORT))
        codePointCount > bounds.last -> Result.Error(ValidationError(field, ValidationFailure.TOO_LONG))
        else -> Result.Success(Unit)
    }
}

fun validateNormalizedBoardKey(normalizedText: String): Result<String, ValidationError> {
    if (normalizedText.any { it !in 'A'..'Z' && it !in 'a'..'z' }) {
        return Result.Error(ValidationError(InputField.BOARD_KEY, ValidationFailure.INVALID_FORMAT))
    }
    return validateFieldLength(InputField.BOARD_KEY, normalizedText.length).map {
        buildString(normalizedText.length) {
            normalizedText.forEach { append(if (it in 'a'..'z') it - ('a' - 'A') else it) }
        }
    }
}
