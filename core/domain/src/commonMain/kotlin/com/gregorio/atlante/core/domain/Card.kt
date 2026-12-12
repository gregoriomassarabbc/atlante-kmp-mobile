package com.gregorio.atlante.core.domain

import kotlin.time.Instant
import kotlin.uuid.Uuid

class Card(
    val id: Uuid,
    val boardId: Uuid,
    val columnId: Uuid,
    val title: String,
    val description: String,
    val position: Int,
    val number: Long,
    val displayId: String,
    labelIds: Set<Uuid>,
    val createdAt: Instant,
    val updatedAt: Instant
) {
    private val storedLabelIds = labelIds.toSet()

    val labelIds: Set<Uuid>
        get() = storedLabelIds.toSet()
}
