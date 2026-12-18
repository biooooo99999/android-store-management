package com.example.classproject.ui

import androidx.lifecycle.ViewModel
import com.example.classproject.data.CartItem
import com.example.classproject.data.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class CartViewModel : ViewModel() {

    private val _items = MutableStateFlow<List<CartItem>>(emptyList())
    val items: StateFlow<List<CartItem>> = _items

    // Ajoute un produit, ou augmente sa quantité s'il est déjà dans le panier
    fun addProduct(product: Product) {
        val id = product.productID ?: return
        _items.update { list ->
            if (list.any { it.product.productID == id }) {
                list.map { if (it.product.productID == id) it.copy(quantity = it.quantity + 1) else it }
            } else {
                list + CartItem(product, 1)
            }
        }
    }

    fun increase(productID: String) = _items.update { list ->
        list.map { if (it.product.productID == productID) it.copy(quantity = it.quantity + 1) else it }
    }

    // Diminue la quantité ; à 0, la ligne disparaît
    fun decrease(productID: String) = _items.update { list ->
        list.mapNotNull {
            when {
                it.product.productID != productID -> it
                it.quantity > 1 -> it.copy(quantity = it.quantity - 1)
                else -> null
            }
        }
    }

    fun remove(productID: String) = _items.update { list ->
        list.filter { it.product.productID != productID }
    }

    fun clear() { _items.value = emptyList() }
}