package com.fantastic5.catnip.data.model

data class Category(
    val categoryId: String = "",
    val userId: String,
    val name: String,
    val amount: Double
)