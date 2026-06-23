package com.fantastic5.catnip.data.mapper

import com.fantastic5.catnip.data.model.Category
import com.fantastic5.catnip.remote.dto.CategoryDto

fun CategoryDto.toCategory(): Category {
    return Category(
        categoryId = categoryId,
        userId = userId,
        name = name,
        amount = amount
    )
}

fun Category.toDto(): CategoryDto {
    return CategoryDto(
        categoryId = categoryId,
        userId = userId,
        name = name,
        amount = amount
    )
}