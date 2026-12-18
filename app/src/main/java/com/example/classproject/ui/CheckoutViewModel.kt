package com.example.classproject.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.classproject.data.*
import com.example.classproject.util.displayDate
import com.example.classproject.util.nowForServer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CheckoutViewModel : ViewModel() {

    private val _clients = MutableStateFlow<List<Client>>(emptyList())
    val clients: StateFlow<List<Client>> = _clients
    private val _employees = MutableStateFlow<List<Employee>>(emptyList())
    val employees: StateFlow<List<Employee>> = _employees
    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
    private val _summary = MutableStateFlow<PurchaseSummary?>(null)
    val summary: StateFlow<PurchaseSummary?> = _summary

    fun clearError() { _error.value = null }

    // Charge les listes déroulantes
    fun loadOptions() {
        viewModelScope.launch {
            try {
                _clients.value = RetrofitClient.api.getClients()
                _employees.value = RetrofitClient.api.getEmployees()
                _error.value = null
            } catch (e: Exception) {
                Log.e("CheckoutViewModel", "Error loading options", e)
                _error.value = "Impossible de charger les clients et employés"
            }
        }
    }

    fun checkout(client: Client, employee: Employee, items: List<CartItem>, onSuccess: () -> Unit) {
        val clientID = client.clientID ?: return
        val employeeID = employee.employeeID ?: return
        viewModelScope.launch {
            _saving.value = true
            _error.value = null
            try {
                val api = RetrofitClient.api
                val total = items.sumOf { it.subTotal }
                val date = nowForServer()

                // a) enregistrer l'achat
                val r = api.addPurchase(
                    Purchase(
                        purchaseDate = date,
                        total = total,
                        client = Client(clientID = clientID),
                        employee = Employee(employeeID = employeeID)
                    )
                )
                if (!r.isSuccessful) {
                    _error.value = "L'achat n'a pas été enregistré"
                    return@launch
                }

                // b) retrouver son numéro : le plus récent de ce client
                val created = api.getPurchasesByClient(clientID)
                    .filter { it.purchaseID != null }
                    .maxWithOrNull(compareBy({ it.purchaseID!!.length }, { it.purchaseID!! }))
                val purchaseID = created?.purchaseID
                if (purchaseID == null) {
                    _error.value = "Achat créé, mais numéro introuvable"
                    return@launch
                }

                // c) enregistrer chaque ligne du panier
                for (item in items) {
                    val productID = item.product.productID ?: continue
                    val d = api.addPurchaseDetails(
                        PurchaseDetails(
                            quantity = item.quantity,
                            unitPrice = item.product.unitPrice,
                            subTotal = item.subTotal,
                            purchase = Purchase(purchaseID = purchaseID),
                            product = Product(productID = productID)
                        )
                    )
                    if (!d.isSuccessful) {
                        _error.value = "Achat $purchaseID créé, mais la ligne « ${item.product.name} » a échoué"
                        return@launch
                    }
                }

                _summary.value = PurchaseSummary(
                    purchaseID = purchaseID,
                    date = displayDate(date),
                    clientName = "${client.firstName ?: ""} ${client.laastName ?: ""}".trim(),
                    employeeName = "${employee.firstName ?: ""} ${employee.lastName ?: ""}".trim(),
                    lines = items,
                    total = total
                )
                onSuccess()
            } catch (e: Exception) {
                Log.e("CheckoutViewModel", "Error during checkout", e)
                _error.value = "Échec de connexion au serveur"
            } finally {
                _saving.value = false
            }
        }
    }
}