package com.example.clientbook.model

data class Client(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    val type: ClientType,
    val categoryId: Int,
    val notes: String
)
