package com.example.classproject.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.classproject.data.Product
import com.example.classproject.ui.components.AppCard
import com.example.classproject.ui.components.AppTopBar
import com.example.classproject.ui.components.ConfirmDeleteDialog
import com.example.classproject.ui.components.EmptyState
import com.example.classproject.ui.components.ErrorState
import com.example.classproject.ui.components.InitialsAvatar
import com.example.classproject.ui.components.LoadingState
import com.example.classproject.ui.components.QuantityStepper
import com.example.classproject.ui.components.SearchBarField
import com.example.classproject.util.formatPrice

@Composable
fun ProductScreen(
    viewModel: ProductViewModel = viewModel(),
    cartViewModel: CartViewModel
) {
    val state by viewModel.uiState.collectAsState()
    val message by viewModel.message.collectAsState()
    val cartItems by cartViewModel.items.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    val cartQuantities = remember(cartItems) {
        cartItems.associate { it.product.productID to it.quantity }
    }

    val subtitle = when (val s = state) {
        is ProductUiState.Success -> {
            val count = s.products.size
            if (count <= 1) "$count article" else "$count articles"
        }
        else -> "Catalogue"
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            AppTopBar(
                title = "Produits",
                subtitle = subtitle,
                onRefresh = { viewModel.loadProducts() }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter un produit")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val s = state) {
                is ProductUiState.Loading -> LoadingState("Chargement des produits...")
                is ProductUiState.Error -> ErrorState(
                    message = s.message,
                    onRetry = { viewModel.loadProducts() }
                )
                is ProductUiState.Success -> {
                    if (s.products.isEmpty()) {
                        EmptyState(
                            icon = Icons.Outlined.Home,
                            title = "Aucun produit",
                            subtitle = "Ajoutez votre premier produit pour commencer à enregistrer des achats.",
                            actionLabel = "Nouveau produit",
                            onAction = { showAddDialog = true }
                        )
                    } else {
                        val filtered = remember(s.products, searchQuery) {
                            val q = searchQuery.trim()
                            if (q.isEmpty()) s.products
                            else s.products.filter {
                                (it.name?.contains(q, ignoreCase = true) == true) ||
                                    (it.description?.contains(q, ignoreCase = true) == true)
                            }
                        }

                        SearchBarField(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Rechercher un produit...",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )

                        if (filtered.isEmpty()) {
                            EmptyState(
                                icon = Icons.Outlined.Home,
                                title = "Aucun résultat",
                                subtitle = "Aucun produit ne correspond à « $searchQuery »."
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 2.dp,
                                    bottom = 88.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = filtered,
                                    key = { it.productID ?: it.hashCode() }
                                ) { product ->
                                    val qty = product.productID?.let { cartQuantities[it] } ?: 0
                                    ProductCard(
                                        product = product,
                                        quantityInCart = qty,
                                        onDelete = { productToDelete = product },
                                        onAddToCart = { cartViewModel.addProduct(product) },
                                        onIncrease = { product.productID?.let { cartViewModel.increase(it) } },
                                        onDecrease = { product.productID?.let { cartViewModel.decrease(it) } }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddProductDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, description, price ->
                viewModel.addProduct(
                    Product(name = name, description = description, unitPrice = price)
                )
                showAddDialog = false
            }
        )
    }

    productToDelete?.let { product ->
        ConfirmDeleteDialog(
            title = "Supprimer le produit",
            itemLabel = product.name?.ifBlank { "Sans nom" } ?: "Sans nom",
            onDismiss = { productToDelete = null },
            onConfirm = {
                product.productID?.let { id ->
                    viewModel.deleteProduct(id)
                    cartViewModel.remove(id)
                }
                productToDelete = null
            }
        )
    }
}

@Composable
fun ProductCard(
    product: Product,
    quantityInCart: Int,
    onDelete: () -> Unit,
    onAddToCart: () -> Unit,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit
) {
    val name = product.name?.ifBlank { "Sans nom" } ?: "Sans nom"
    val description = product.description?.trim().orEmpty()

    AppCard {
        Column(Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InitialsAvatar(
                    text = name,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (description.isNotEmpty()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Supprimer",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Spacer(Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = formatPrice(product.unitPrice ?: 0.0),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                if (quantityInCart > 0) {
                    QuantityStepper(
                        quantity = quantityInCart,
                        onDecrease = onDecrease,
                        onIncrease = onIncrease
                    )
                } else {
                    FilledTonalButton(
                        onClick = onAddToCart,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Ajouter")
                    }
                }
            }
        }
    }
}

@Composable
fun AddProductDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, description: String, price: Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }
    var priceError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Nouveau produit") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; nameError = false },
                    label = { Text("Nom du produit") },
                    singleLine = true,
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text("Le nom est obligatoire") }
                    } else null,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optionnel)") },
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it; priceError = false },
                    label = { Text("Prix unitaire") },
                    suffix = { Text("FCFA") },
                    singleLine = true,
                    isError = priceError,
                    supportingText = if (priceError) {
                        { Text("Entrez un montant valide") }
                    } else null,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                shape = RoundedCornerShape(12.dp),
                onClick = {
                    val price = priceText.replace(',', '.').toDoubleOrNull()
                    val invalidName = name.isBlank()
                    val invalidPrice = price == null || price < 0.0
                    if (invalidName || invalidPrice) {
                        nameError = invalidName
                        priceError = invalidPrice
                    } else {
                        onSave(name.trim(), description.trim(), price)
                    }
                }
            ) { Text("Enregistrer") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
