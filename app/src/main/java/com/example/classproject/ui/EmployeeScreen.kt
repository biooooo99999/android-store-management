package com.example.classproject.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.AccountBox
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.classproject.data.Employee
import com.example.classproject.ui.components.AppCard
import com.example.classproject.ui.components.AppTopBar
import com.example.classproject.ui.components.ConfirmDeleteDialog
import com.example.classproject.ui.components.EmptyState
import com.example.classproject.ui.components.ErrorState
import com.example.classproject.ui.components.InitialsAvatar
import com.example.classproject.ui.components.LoadingState
import com.example.classproject.ui.components.SearchBarField

@Composable
fun EmployeeScreen(viewModel: EmployeeViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    val message by viewModel.message.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var employeeToDelete by remember { mutableStateOf<Employee?>(null) }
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
            if (count <= 1) "$count employé" else "$count employés"
        }
        else -> "Équipe"
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            AppTopBar(
                title = "Employés",
                subtitle = subtitle,
                onRefresh = { viewModel.loadEmployees() }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter un employé")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val s = state) {
                is UiState.Loading -> LoadingState("Chargement des employés...")
                is UiState.Error -> ErrorState(
                    message = s.message,
                    onRetry = { viewModel.loadEmployees() }
                )
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        EmptyState(
                            icon = Icons.Outlined.AccountBox,
                            title = "Aucun employé",
                            subtitle = "Ajoutez les membres de votre équipe pour suivre les ventes.",
                            actionLabel = "Nouvel employé",
                            onAction = { showAddDialog = true }
                        )
                    } else {
                        val filtered = remember(s.data, searchQuery) {
                            val q = searchQuery.trim()
                            if (q.isEmpty()) s.data
                            else s.data.filter {
                                val fullName = "${it.firstName ?: ""} ${it.lastName ?: ""}"
                                fullName.contains(q, ignoreCase = true) ||
                                    (it.employeeNbr?.contains(q, ignoreCase = true) == true)
                            }
                        }

                        SearchBarField(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Rechercher un employé...",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )

                        if (filtered.isEmpty()) {
                            EmptyState(
                                icon = Icons.Outlined.AccountBox,
                                title = "Aucun résultat",
                                subtitle = "Aucun employé ne correspond à « $searchQuery »."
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
                                    key = { it.employeeID ?: it.hashCode() }
                                ) { employee ->
                                    EmployeeCard(
                                        employee = employee,
                                        onDelete = { employeeToDelete = employee }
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
        AddEmployeeDialog(
            onDismiss = { showAddDialog = false },
            onSave = { number, firstName, lastName ->
                viewModel.addEmployee(
                    Employee(employeeNbr = number, firstName = firstName, lastName = lastName)
                )
                showAddDialog = false
            }
        )
    }

    employeeToDelete?.let { employee ->
        val fullName = "${employee.firstName ?: ""} ${employee.lastName ?: ""}".trim().ifEmpty { "cet employé" }
        ConfirmDeleteDialog(
            title = "Supprimer l'employé",
            itemLabel = fullName,
            onDismiss = { employeeToDelete = null },
            onConfirm = {
                employee.employeeID?.let { viewModel.deleteEmployee(it) }
                employeeToDelete = null
            }
        )
    }
}

@Composable
fun EmployeeCard(employee: Employee, onDelete: () -> Unit) {
    val fullName = "${employee.firstName ?: ""} ${employee.lastName ?: ""}".trim().ifEmpty { "Employé sans nom" }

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
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = fullName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "N° ${employee.employeeNbr?.ifBlank { "-" } ?: "-"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    if (!employee.employeeID.isNullOrBlank()) {
                        Text(
                            text = "ID : ${employee.employeeID}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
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
fun AddEmployeeDialog(
    onDismiss: () -> Unit,
    onSave: (employeeNbr: String, firstName: String, lastName: String) -> Unit
) {
    var number by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Nouvel employé") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = number,
                    onValueChange = { number = it; showError = false },
                    label = { Text("Numéro d'employé") },
                    singleLine = true,
                    isError = showError && number.isBlank(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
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
                    supportingText = if (showError) {
                        { Text("Tous les champs sont obligatoires") }
                    } else null,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                shape = RoundedCornerShape(12.dp),
                onClick = {
                    if (number.isBlank() || firstName.isBlank() || lastName.isBlank()) {
                        showError = true
                    } else {
                        onSave(number.trim(), firstName.trim(), lastName.trim())
                    }
                }
            ) { Text("Enregistrer") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
