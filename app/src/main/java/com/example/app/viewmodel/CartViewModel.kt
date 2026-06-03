package com.example.app.viewmodel

import androidx.lifecycle.ViewModel
import com.example.app.model.CartItem
import com.example.app.model.Dish
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CartViewModel : ViewModel() {

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    fun addToCart(dish: Dish) {
        val current = _cartItems.value.toMutableList()
        val existing = current.find { it.dish.id == dish.id }
        if (existing != null) {
            existing.quantity++
            _cartItems.value = current.toList()
        } else {
            _cartItems.value = current + CartItem(dish)
        }
    }

    fun removeFromCart(dish: Dish) {
        val current = _cartItems.value.toMutableList()
        val existing = current.find { it.dish.id == dish.id }
        if (existing != null) {
            if (existing.quantity > 1) {
                existing.quantity--
                _cartItems.value = current.toList()
            } else {
                _cartItems.value = current - existing
            }
        }
    }

    fun getTotalPrice(): Double {
        return _cartItems.value.sumOf { it.dish.price * it.quantity }
    }

    fun getTotalCount(): Int {
        return _cartItems.value.sumOf { it.quantity }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }
}