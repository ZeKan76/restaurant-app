package com.example.app.model

data class Category(
    val id: Int,
    val name: String,
    val icon: String
)

data class Dish(
    val id: Int,
    val name: String,
    val description: String,
    val price: Double,
    val categoryId: Int
)

data class CartItem(
    val dish: Dish,
    var quantity: Int = 1
)