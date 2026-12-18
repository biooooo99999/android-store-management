package com.example.classproject.data

data class CartItem(val product: Product, val quantity: Int) {
    val subTotal: Double get() = (product.unitPrice ?: 0.0) * quantity
}