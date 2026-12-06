package ed.maevski.hwwach.ui.navflow.mainflow.employees

import androidx.compose.ui.res.stringResource
import ed.maevski.hwwach.R
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ed.maevski.hwwach.domain.models.Employee

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeesScreen(onBack: () -> Unit, viewModel: EmployeesViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var editing by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Employee?>(null) }
    var granting by remember { mutableStateOf<Employee?>(null) }

    BackHandler(enabled = state.saving) {}
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.ui_employees)) },
                navigationIcon = {
                    IconButton(enabled = !state.saving, onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.ui_back))
                    }
                },
                actions = {
                    IconButton(enabled = !state.loading && !state.saving, onClick = viewModel::refresh) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.ui_refresh_list))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when {
                state.loading -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                state.loadError != null -> {
                    Text(state.loadError.orEmpty(), color = MaterialTheme.colorScheme.error)
                    OutlinedButton(onClick = viewModel::refresh) { Text(stringResource(R.string.ui_retry)) }
                }
                else -> {
                    Button(enabled = !state.saving, onClick = {
                        viewModel.clearSaveError()
                        selected = null
                        editing = true
                    }) { Text(stringResource(R.string.ui_add_employee)) }
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text(stringResource(R.string.ui_name_or_job_title)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    val search = query.trim()
                    val visible = state.employees.filter {
                        it.fullName.contains(search, ignoreCase = true) ||
                            it.details.position.contains(search, ignoreCase = true)
                    }
                    if (visible.isEmpty()) {
                        Text(if (state.employees.isEmpty()) stringResource(R.string.ui_no_employees) else stringResource(R.string.ui_no_employee_matches))
                    }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(visible, key = { it.id }) { employee ->
                            EmployeeRow(
                                employee = employee,
                                enabled = !state.saving,
                                onEdit = {
                                    viewModel.clearSaveError()
                                    selected = employee
                                    editing = true
                                },
                                onGrant = {
                                    viewModel.clearSaveError()
                                    granting = employee
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (editing) {
        EmployeeEditor(
            employee = selected,
            state = state,
            onClose = { editing = false },
            onSave = { details -> viewModel.saveEmployee(selected?.id, details) { editing = false } },
        )
    }

    granting?.let { employee ->
        EmployeeAccessDialog(
            employee = employee,
            state = state,
            onClose = { granting = null },
            onGrant = { login, password ->
                viewModel.grantAccess(employee.id, login, password) { granting = null }
            },
        )
    }
}

@Composable
private fun EmployeeRow(employee: Employee, enabled: Boolean, onEdit: () -> Unit, onGrant: () -> Unit) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(employee.fullName, style = MaterialTheme.typography.titleMedium)
            if (employee.details.position.isNotBlank()) Text(employee.details.position)
            val access = when {
                employee.login == null -> stringResource(R.string.ui_access_not_granted)
                employee.accountActive -> "Учётная запись активна · ${employee.login}"
                else -> "Вход отключён · ${employee.login}"
            }
            Text(access, style = MaterialTheme.typography.bodyMedium)
            TextButton(enabled = enabled, onClick = onEdit) { Text(stringResource(R.string.ui_edit)) }
            if (employee.login == null) {
                TextButton(enabled = enabled, onClick = onGrant) { Text(stringResource(R.string.ui_grant_access)) }
            }
        }
    }
}
