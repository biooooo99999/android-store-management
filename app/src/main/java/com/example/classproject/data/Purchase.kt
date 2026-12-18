package com.example.classproject.data

data class Purchase(
    val purchaseID: String? = null,
    val purchaseDate: String? = null,
    val total: Double? = null,
    val client: Client? = null,
    val employee: Employee? = null
)

data class PurchaseDetails(
    val quantity: Int? = null,
    val unitPrice: Double? = null,
    val subTotal: Double? = null,
    val purchase: Purchase? = null,
    val product: Product? = null
)

// Résumé affiché après l'achat
data class PurchaseSummary(
    val purchaseID: String,
    val date: String,
    val clientName: String,
    val employeeName: String,
    val lines: List<CartItem>,
    val total: Double
)