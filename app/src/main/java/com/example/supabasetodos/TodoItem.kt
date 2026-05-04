package com.example.supabasetodos

import kotlinx.serialization.Serializable

@Serializable
data class TodoItem(
    val id: Int,
    val name: String,
)

@Serializable
data class TodoInsert(
    val name: String,
)
