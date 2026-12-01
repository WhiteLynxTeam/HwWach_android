package ed.maevski.hwwach.ui.navflow.mainflow.employees

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ed.maevski.hwwach.domain.DomainResult
import ed.maevski.hwwach.domain.irepositories.IOrgRepository
import ed.maevski.hwwach.domain.models.Employee
import ed.maevski.hwwach.domain.models.EmployeeDetails
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EmployeesState(
    val employees: List<Employee> = emptyList(),
    val loading: Boolean = true,
    val loadError: String? = null,
    val saving: Boolean = false,
    val saveError: String? = null,
)

@HiltViewModel
class EmployeesViewModel @Inject constructor(
    private val repository: IOrgRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(EmployeesState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch { load() }
    }

    fun refresh() {
        if (_state.value.loading || _state.value.saving) return
        _state.value = _state.value.copy(loading = true, loadError = null)
        viewModelScope.launch { load() }
    }

    private suspend fun load() {
        _state.value = when (val result = repository.getEmployeeDirectory()) {
            is DomainResult.Success -> EmployeesState(employees = result.data, loading = false)
            else -> EmployeesState(loading = false, loadError = result.message("Не удалось загрузить сотрудников"))
        }
    }

    fun clearSaveError() {
        _state.value = _state.value.copy(saveError = null)
    }

    fun saveEmployee(id: String?, details: EmployeeDetails, onSaved: () -> Unit) =
        save(onSaved) { repository.saveEmployee(id, details) }

    fun grantAccess(id: String, login: String, password: String, onSaved: () -> Unit) =
        save(onSaved) { repository.grantEmployeeAccess(id, login, password) }

    private fun save(onSaved: () -> Unit, request: suspend () -> DomainResult<Unit>) {
        if (_state.value.loading || _state.value.saving || _state.value.loadError != null) return
        _state.value = _state.value.copy(saving = true, saveError = null)
        viewModelScope.launch {
            when (val result = request()) {
                is DomainResult.Success -> {
                    _state.value = _state.value.copy(loading = true, saving = false)
                    onSaved()
                    load()
                }
                else -> _state.value = _state.value.copy(
                    saving = false,
                    saveError = result.message("Не удалось сохранить. Обновите список перед повторной попыткой."),
                )
            }
        }
    }

    private fun DomainResult<*>.message(fallback: String): String = when (this) {
        is DomainResult.ValidationError -> message
        DomainResult.UnauthorizedError -> "Войдите в приложение снова"
        else -> fallback
    }
}
