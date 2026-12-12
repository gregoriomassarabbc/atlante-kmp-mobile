package com.gregorio.atlante.core.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.uuid.Uuid

class CardTest {
    @Test
    fun suppliedLabelsCannotMutateSnapshot() {
        val labels = mutableSetOf(id(3), id(4))
        val card = card(id(1), labels)

        labels.clear()

        assertEquals(setOf(id(3), id(4)), card.labelIds)
    }

    @Test
    fun returnedLabelsCannotMutateSnapshot() {
        val card = card(id(1), setOf(id(3), id(4)))

        (card.labelIds as? MutableSet<Uuid>)?.clear()

        assertEquals(setOf(id(3), id(4)), card.labelIds)
    }

    @Test
    fun reusedDisplayIdDoesNotMergeDifferentCardIdentities() {
        val previous = card(id(1), emptySet())
        val current = card(id(2), emptySet())
        val byIdentity = listOf(previous, current).associateBy { it.id }

        assertEquals(2, byIdentity.size)
        assertEquals("CRD-4", byIdentity.getValue(id(1)).displayId)
        assertEquals("CRD-4", byIdentity.getValue(id(2)).displayId)
    }

    private fun card(id: Uuid, labelIds: Set<Uuid>) = Card(
        id = id,
        boardId = id(10),
        columnId = id(11),
        title = "Card",
        description = "",
        position = 0,
        number = 4L,
        displayId = "CRD-4",
        labelIds = labelIds,
        createdAt = Instant.parse("2026-01-01T00:00:00Z"),
        updatedAt = Instant.parse("2026-01-01T00:00:00Z")
    )

    private fun id(value: Long) = Uuid.fromLongs(0L, value)
}
