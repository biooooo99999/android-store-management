package com.example.classproject.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.classproject.data.Client
import com.example.classproject.ui.components.AppCard
import com.example.classproject.ui.components.AppTopBar
import com.example.classproject.ui.components.ConfirmDeleteDialog
import com.example.classproject.ui.components.EmptyState
import com.example.classproject.ui.components.ErrorState
import com.example.classproject.ui.components.InitialsAvatar
import com.example.classproject.ui.components.LoadingState
import com.example.classproject.ui.components.SearchBarField

@Composable
fun ClientScreen(viewModel: ClientViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    val message by viewModel.message.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var clientToDelete by remember { mutableStateOf<Client?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    val subtitle = when (val s = state) {
        is UiState.Success -> {
            val count = s.data.size
            if (count <= 1) "$count client enregistré" else "$count clients enregistrés"
        }
        else -> "Répertoire"
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            AppTopBar(
                title = "Clients",
                subtitle = subtitle,
                onRefresh = { viewModel.loadClients() }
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
                Icon(Icons.Default.Add, contentDescription = "Ajouter un client")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val s = state) {
                is UiState.Loading -> LoadingState("Chargement des clients...")
                is UiState.Error -> ErrorState(
                    message = s.message,
                    onRetry = { viewModel.loadClients() }
                )
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        EmptyState(
                            icon = Icons.Outlined.Person,
                            title = "Aucun client",
                            subtitle = "Ajoutez vos clients pour les associer facilement aux achats.",
                            actionLabel = "Nouveau client",
                            onAction = { showAddDialog = true }
                        )
                    } else {
                        val filtered = remember(s.data, searchQuery) {
                            val q = searchQuery.trim()
                            if (q.isEmpty()) s.data
                            else s.data.filter {
                                val fullName = "${it.firstName ?: ""} ${it.laastName ?: ""}"
                                fullName.contains(q, ignoreCase = true) ||
                                    (it.phoneNbr?.contains(q, ignoreCase = true) == true)
                            }
                        }

                        SearchBarField(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Rechercher un client...",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )

                        if (filtered.isEmpty()) {
                            EmptyState(
                                icon = Icons.Outlined.Person,
                                title = "Aucun résultat",
                                subtitle = "Aucun client ne correspond à « $searchQuery »."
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
                                    key = { it.clientID ?: it.hashCode() }
                                ) { client ->
                                    ClientCard(
                                        client = client,
                                        onDelete = { clientToDelete = client }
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
        AddClientDialog(
            onDismiss = { showAddDialog = false },
            onSave = { firstName, lastName, phone ->
                viewModel.addClient(
                    Client(firstName = firstName, laastName = lastName, phoneNbr = phone)
                )
                showAddDialog = false
            }
        )
    }

    clientToDelete?.let { client ->
        val fullName = "${client.firstName ?: ""} ${client.laastName ?: ""}".trim().ifEmpty { "ce client" }
        ConfirmDeleteDialog(
            title = "Supprimer le client",
            itemLabel = fullName,
            onDismiss = { clientToDelete = null },
            onConfirm = {
                client.clientID?.let { viewModel.deleteClient(it) }
                clientToDelete = null
            }
        )
    }
}

@Composable
fun ClientCard(client: Client, onDelete: () -> Unit) {
    val fullName = "${client.firstName ?: ""} ${client.laastName ?: ""}".trim().ifEmpty { "Client sans nom" }

    AppCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InitialsAvatar(
                text = fullName,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = fullName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!client.phoneNbr.isNullOrBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = client.phoneNbr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (!client.clientID.isNullOrBlank()) {
                    Text(
                        text = "ID : ${client.clientID}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
    }
}

@Composable
fun AddClientDialog(
    onDismiss: () -> Unit,
    onSave: (firstName: String, lastName: String, phone: String) -> Unit
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Nouveau client") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it; showError = false },
                    label = { Text("Prénom") },
                    singleLine = true,
                    isError = showError && firstName.isBlank(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it; showError = false },
                    label = { Text("Nom") },
                    singleLine = true,
                    isError = showError && lastName.isBlank(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; showError = false },
                    label = { Text("Téléphone") },
                    singleLine = true,
                    isError = showError && phone.isBlank(),
                    supportingText = if (showError) {
                        { Text("Tous les champs sont obligatoires") }
                    } else null,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                shape = RoundedCornerShape(12.dp),
                onClick = {
                    if (firstName.isBlank() || lastName.isBlank() || phone.isBlank()) {
                        showError = true
                    } else {
                        onSave(firstName.trim(), lastName.trim(), phone.trim())
                    }
                }
            ) { Text("Enregistrer") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
