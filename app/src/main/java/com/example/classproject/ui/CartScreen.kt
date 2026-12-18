package com.example.classproject.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.classproject.data.CartItem
import com.example.classproject.data.Client
import com.example.classproject.data.Employee
import com.example.classproject.ui.components.AppCard
import com.example.classproject.ui.components.AppTopBar
import com.example.classproject.ui.components.EmptyState
import com.example.classproject.ui.components.QuantityStepper
import com.example.classproject.util.formatPrice

@Composable
fun CartScreen(
    cartViewModel: CartViewModel,
    checkoutViewModel: CheckoutViewModel,
    onBrowseProducts: () -> Unit,
    onPurchaseDone: () -> Unit
) {
    val cartItems by cartViewModel.items.collectAsState()
    val clients by checkoutViewModel.clients.collectAsState()
    val employees by checkoutViewModel.employees.collectAsState()
    val saving by checkoutViewModel.saving.collectAsState()
    val error by checkoutViewModel.error.collectAsState()
    var showCheckout by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val total = cartItems.sumOf { it.subTotal }
    val totalCount = cartItems.sumOf { it.quantity }
    val subtitle = when (totalCount) {
        0 -> "Aucun article"
        1 -> "1 article"
        else -> "$totalCount articles"
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            AppTopBar(
                title = "Panier",
                subtitle = subtitle,
                actions = {
                    if (cartItems.isNotEmpty()) {
                        TextButton(onClick = { showClearConfirm = true }) {
                            Text(
                                text = "Vider",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (cartItems.isEmpty()) {
                EmptyState(
                    icon = Icons.Outlined.ShoppingCart,
                    title = "Votre panier est vide",
                    subtitle = "Parcourez le catalogue et ajoutez des produits pour enregistrer un achat.",
                    actionLabel = "Voir les produits",
                    onAction = onBrowseProducts
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(cartItems, key = { it.product.productID ?: it.hashCode() }) { item ->
                        val id = item.product.productID ?: return@items
                        CartLine(
                            item = item,
                            onIncrease = { cartViewModel.increase(id) },
                            onDecrease = { cartViewModel.decrease(id) },
                            onRemove = { cartViewModel.remove(id) }
                        )
                    }
                }

                Column {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = "Total à payer",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatPrice(total),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Button(
                                onClick = {
                                    checkoutViewModel.loadOptions()
                                    showCheckout = true
                                },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Valider l'achat")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            shape = RoundedCornerShape(20.dp),
            title = { Text("Vider le panier ?") },
            text = {
                Text(
                    text = "Tous les articles ajoutés au panier seront retirés.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        cartViewModel.clear()
                        showClearConfirm = false
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) { Text("Vider") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Annuler") }
            }
        )
    }

    if (showCheckout) {
        CheckoutDialog(
            clients = clients,
            employees = employees,
            total = total,
            saving = saving,
            error = error,
            onDismiss = { showCheckout = false; checkoutViewModel.clearError() },
            onConfirm = { client, employee ->
                checkoutViewModel.checkout(client, employee, cartItems) {
                    showCheckout = false
                    cartViewModel.clear()
                    onPurchaseDone()
                }
            }
        )
    }
}

@Composable
fun CheckoutDialog(
    clients: List<Client>,
    employees: List<Employee>,
    total: Double,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onConfirm: (Client, Employee) -> Unit
) {
    var client by remember { mutableStateOf<Client?>(null) }
    var employee by remember { mutableStateOf<Employee?>(null) }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        shape = RoundedCornerShape(20.dp),
        title = { Text("Valider l'achat") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SelectField(
                    label = "Client",
                    placeholder = "Choisir un client",
                    emptyMessage = "Aucun client disponible",
                    options = clients,
                    selected = client,
                    display = { "${it.firstName ?: ""} ${it.laastName ?: ""}".trim() },
                    onSelect = { client = it }
                )
                SelectField(
                    label = "Employé",
                    placeholder = "Choisir un employé",
                    emptyMessage = "Aucun employé disponible",
                    options = employees,
                    selected = employee,
                    display = { "${it.firstName ?: ""} ${it.lastName ?: ""}".trim() },
                    onSelect = { employee = it }
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Montant total",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatPrice(total),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (saving) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                if (error != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                shape = RoundedCornerShape(12.dp),
                enabled = !saving && client != null && employee != null,
                onClick = { onConfirm(client!!, employee!!) }
            ) { Text(if (saving) "Enregistrement..." else "Confirmer") }
        },
        dismissButton = {
            TextButton(enabled = !saving, onClick = onDismiss) { Text("Annuler") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SelectField(
    label: String,
    placeholder: String,
    emptyMessage: String,
    options: List<T>,
    selected: T?,
    display: (T) -> String,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selected?.let(display) ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            if (options.isEmpty()) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = emptyMessage,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    onClick = { expanded = false },
                    enabled = false
                )
            } else {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(display(option)) },
                        onClick = {
                            onSelect(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CartLine(
    item: CartItem,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit
) {
    AppCard {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = item.product.name?.ifBlank { "Sans nom" } ?: "Sans nom",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${formatPrice(item.product.unitPrice ?: 0.0)} / unité",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Retirer du panier",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                QuantityStepper(
                    quantity = item.quantity,
                    onDecrease = onDecrease,
                    onIncrease = onIncrease
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = formatPrice(item.subTotal),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
