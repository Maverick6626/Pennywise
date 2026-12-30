package com.example.pennywise.data.entity

data class CategoryWithTotal(
    val categoryId: Long,
    val categoryName: String,
    val categoryColor: Int,
    val totalAmount: Double
)
