package com.gregorio.atlante.core.domain

enum class InputField {
    BOARD_NAME, BOARD_KEY, COLUMN_NAME, CARD_TITLE, CARD_DESCRIPTION, LABEL_NAME, EMAIL, PASSWORD
}

enum class ValidationFailure {
    INVALID_CHARACTERS, INVALID_FORMAT, TOO_SHORT, TOO_LONG
}

data class ValidationError(
    val field: InputField,
    val failure: ValidationFailure
) : DomainError
