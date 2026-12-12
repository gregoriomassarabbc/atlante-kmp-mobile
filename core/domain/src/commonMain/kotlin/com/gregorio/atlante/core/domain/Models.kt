package com.gregorio.atlante.core.domain

import kotlin.time.Instant
import kotlin.uuid.Uuid

data class Board(
    val id: Uuid,
    val ownerId: Uuid,
    val name: String,
    val key: String,
    val createdAt: Instant,
    val updatedAt: Instant
)

data class Column(
    val id: Uuid,
    val boardId: Uuid,
    val name: String,
    val position: Int,
    val createdAt: Instant,
    val updatedAt: Instant
)

data class Label(
    val id: Uuid,
    val ownerId: Uuid,
    val name: String,
    val color: LabelColor,
    val createdAt: Instant,
    val updatedAt: Instant
)

enum class LabelColor {
    Amber, Blue, Brown, Cyan, Emerald, Fuchsia, Green, Indigo, Lime, Olive,
    Orange, Pink, Purple, Red, Rose, Sky, Slate, Teal, Violet, Yellow
}

data class User(
    val id: Uuid,
    val email: String
)
