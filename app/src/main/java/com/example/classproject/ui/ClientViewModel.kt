package com.example.classproject.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.classproject.data.Client
import com.example.classproject.data.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ClientViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Client>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Client>>> = _uiState

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    init { loadClients() }

    fun loadClients(showLoading: Boolean = true) {
        if (showLoading) _uiState.value = UiState.Loading
        viewModelScope.launch {
            try {
                _uiState.value = UiState.Success(RetrofitClient.api.getClients())
            } catch (e: Exception) {
                Log.e("ClientViewModel", "Error loading clients", e)
                _uiState.value = UiState.Error("Échec de connexion au serveur")
            }
        }
    }

    fun addClient(client: Client) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.addClient(client)
                if (response.isSuccessful) {
                    _message.value = "Client enregistré"
                    loadClients(showLoading = false)
                } else {
                    _message.value = "Le client n'a pas été enregistré"
                }
            } catch (e: Exception) {
                Log.e("ClientViewModel", "Error adding client", e)
                _message.value = "Échec de connexion au serveur"
            }
        }
    }

    fun deleteClient(clientID: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.deleteClient(clientID)
                if (response.isSuccessful) {
                    _message.value = "Client supprimé"
                    loadClients(showLoading = false)
                } else {
                    _message.value = "Le client n'a pas été supprimé"
                }
            } catch (e: Exception) {
                Log.e("ClientViewModel", "Error deleting client", e)
                _message.value = "Échec de connexion au serveur"
            }
        }
    }

    fun clearMessage() { _message.value = null }
}