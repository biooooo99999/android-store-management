package com.example.classproject.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.classproject.data.Product
import com.example.classproject.data.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProductViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<ProductUiState>(ProductUiState.Loading)
    val uiState: StateFlow<ProductUiState> = _uiState

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    init {
        loadProducts()
    }

    fun loadProducts(showLoading: Boolean = true) {
        if (showLoading) _uiState.value = ProductUiState.Loading
        viewModelScope.launch {
            try {
                val products = RetrofitClient.api.getProducts()
                _uiState.value = ProductUiState.Success(products)
            } catch (e: Exception) {
                Log.e("ProductViewModel", "Error loading products", e)
                _uiState.value = ProductUiState.Error("Échec de connexion au serveur")
            }
        }
    }

    fun addProduct(product: Product) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.addProduct(product)
                if (response.isSuccessful) {
                    _message.value = "Produit enregistré"
                    loadProducts(showLoading = false)
                } else {
                    _message.value = "Le produit n'a pas été ajouté"
                }
            } catch (e: Exception) {
                Log.e("ProductViewModel", "Error adding product", e)
                _message.value = "Échec de connexion au serveur"
            }
        }
    }

    fun deleteProduct(productID: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.deleteProduct(productID)
                if (response.isSuccessful) {
                    _message.value = "Produit supprimé"
                    loadProducts(showLoading = false)
                } else {
                    _message.value = "Le produit n'a pas été supprimé"
                }
            } catch (e: Exception) {
                Log.e("ProductViewModel", "Error deleting product", e)
                _message.value = "Échec de connexion au serveur"
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
