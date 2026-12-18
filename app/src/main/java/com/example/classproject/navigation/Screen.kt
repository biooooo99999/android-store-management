package com.example.classproject.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.AccountBox
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Products : Screen("products", "Produits", Icons.Filled.Home, Icons.Outlined.Home)
    object Clients : Screen("clients", "Clients", Icons.Filled.Person, Icons.Outlined.Person)
    object Employees : Screen("employees", "Employés", Icons.Filled.AccountBox, Icons.Outlined.AccountBox)
    object Cart : Screen("cart", "Panier", Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart)

    companion object {
        val bottomItems = listOf(Products, Clients, Employees, Cart)
    }
}
