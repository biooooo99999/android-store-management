package com.example.classproject.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.classproject.data.Employee
import com.example.classproject.data.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class EmployeeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Employee>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Employee>>> = _uiState

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    init { loadEmployees() }

    fun loadEmployees(showLoading: Boolean = true) {
        if (showLoading) _uiState.value = UiState.Loading
        viewModelScope.launch {
            try {
                _uiState.value = UiState.Success(RetrofitClient.api.getEmployees())
            } catch (e: Exception) {
                Log.e("EmployeeViewModel", "Error loading employees", e)
                _uiState.value = UiState.Error("Échec de connexion au serveur")
            }
        }
    }

    fun addEmployee(employee: Employee) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.addEmployee(employee)
                if (response.isSuccessful) {
                    _message.value = "Employé enregistré"
                    loadEmployees(showLoading = false)
                } else {
                    _message.value = "L'employé n'a pas été enregistré"
                }
            } catch (e: Exception) {
                Log.e("EmployeeViewModel", "Error adding employee", e)
                _message.value = "Échec de connexion au serveur"
            }
        }
    }

    fun deleteEmployee(employeeID: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.deleteEmployee(employeeID)
                if (response.isSuccessful) {
                    _message.value = "Employé supprimé"
                    loadEmployees(showLoading = false)
                } else {
                    _message.value = "L'employé n'a pas été supprimé"
                }
            } catch (e: Exception) {
                Log.e("EmployeeViewModel", "Error deleting employee", e)
                _message.value = "Échec de connexion au serveur"
            }
        }
    }

    fun clearMessage() { _message.value = null }
}