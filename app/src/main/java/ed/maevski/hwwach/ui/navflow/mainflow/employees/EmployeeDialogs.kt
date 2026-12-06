package ed.maevski.hwwach.ui.navflow.mainflow.employees

import androidx.compose.ui.res.stringResource
import ed.maevski.hwwach.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import ed.maevski.hwwach.domain.models.Employee
import ed.maevski.hwwach.domain.models.EmployeeDetails

@Composable
internal fun EmployeeEditor(
    employee: Employee?,
    state: EmployeesState,
    onClose: () -> Unit,
    onSave: (EmployeeDetails) -> Unit,
) {
    var details by remember(employee) { mutableStateOf(employee?.details ?: EmployeeDetails()) }
    val valid = details.lastName.trim().length >= 2 && details.firstName.trim().length >= 2
    EmployeeDialog(
        title = if (employee == null) stringResource(R.string.ui_new_employee) else stringResource(R.string.ui_employee_details),
        confirmText = stringResource(R.string.ui_save),
        state = state,
        valid = valid,
        onClose = onClose,
        onConfirm = { onSave(details) },
    ) {
        EmployeeField(stringResource(R.string.ui_last_name), details.lastName, 50, !state.saving) { details = details.copy(lastName = it) }
        EmployeeField(stringResource(R.string.ui_first_name), details.firstName, 50, !state.saving) { details = details.copy(firstName = it) }
        EmployeeField(stringResource(R.string.ui_middle_name), details.middleName, 50, !state.saving) { details = details.copy(middleName = it) }
        EmployeeField(stringResource(R.string.ui_job_title), details.position, 100, !state.saving) { details = details.copy(position = it) }
        EmployeeField(stringResource(R.string.ui_phone), details.phone, 16, !state.saving, KeyboardType.Phone) { details = details.copy(phone = it) }
    }
}

@Composable
internal fun EmployeeAccessDialog(
    employee: Employee,
    state: EmployeesState,
    onClose: () -> Unit,
    onGrant: (String, String) -> Unit,
) {
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    EmployeeDialog(
        title = stringResource(R.string.ui_grant_access),
        confirmText = stringResource(R.string.ui_grant_access),
        state = state,
        valid = login.trim().length >= 3 && password.isNotBlank() && password.encodeToByteArray().size <= 72,
        onClose = onClose,
        onConfirm = { onGrant(login, password) },
    ) {
        Text(employee.fullName)
        EmployeeField(stringResource(R.string.ui_username), login, 255, !state.saving) { login = it }
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(R.string.ui_temp_password)) },
            enabled = !state.saving,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = password.encodeToByteArray().size > 72,
        )
        Text("Передайте сотруднику логин и временный пароль. При первом входе приложение попросит сменить пароль.")
    }
}

@Composable
private fun EmployeeDialog(
    title: String,
    confirmText: String,
    state: EmployeesState,
    valid: Boolean,
    onClose: () -> Unit,
    onConfirm: () -> Unit,
    content: @Composable () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!state.saving) onClose() },
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                content()
                if (state.saving) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                state.saveError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(enabled = valid && !state.saving, onClick = onConfirm) { Text(confirmText) }
        },
        dismissButton = {
            TextButton(enabled = !state.saving, onClick = onClose) { Text(stringResource(R.string.ui_cancel)) }
        },
    )
}

@Composable
private fun EmployeeField(
    label: String,
    value: String,
    maxLength: Int,
    enabled: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { if (it.length <= maxLength) onChange(it) },
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
    )
}
