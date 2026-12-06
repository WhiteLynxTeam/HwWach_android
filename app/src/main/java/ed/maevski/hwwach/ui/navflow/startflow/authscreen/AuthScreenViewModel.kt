package ed.maevski.hwwach.ui.navflow.startflow.authscreen

import android.content.Context
import ed.maevski.hwwach.common.AppLanguage
import dagger.hilt.android.qualifiers.ApplicationContext
import ed.maevski.hwwach.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ed.maevski.hwwach.domain.DomainResult
import ed.maevski.hwwach.domain.irepositories.IOrgRepository
import ed.maevski.hwwach.domain.models.OrgNumber
import ed.maevski.hwwach.domain.usecases.settings.WakeUpServersUseCase
import ed.maevski.hwwach.domain.usecases.user.CheckRegistrationUseCase
import ed.maevski.hwwach.domain.usecases.user.LoginWithProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import ed.maevski.hwwach.common.deeplink.PendingOrgNumber
import kotlinx.coroutines.flow.filterNotNull

@HiltViewModel
class AuthScreenViewModel @Inject constructor(
    private val loginWithProfileUseCase: LoginWithProfileUseCase,
    private val checkRegistrationUseCase: CheckRegistrationUseCase,
    private val wakeUpServersUseCase: WakeUpServersUseCase,
    private val orgRepository: IOrgRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthScreenState())
    val state: StateFlow<AuthScreenState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<AuthScreenEvent>()
    val events: SharedFlow<AuthScreenEvent> = _events.asSharedFlow()

    init {
        // Экран входа может открыться спустя долгое время после старта (после выхода из аккаунта
        // или протухшего токена) — серверы к этому моменту могли снова уснуть.
        // Сразу после сплэша серверы только что ответили — репозиторий в течение минуты запросов не шлёт.
        viewModelScope.launch { wakeUpServersUseCase() }

        // Организация последнего входа (9.2): номер подставляется, вместо поля — название
        viewModelScope.launch {
            orgRepository.lastOrganization.first()?.let { (number, name) ->
                _state.update { it.copy(orgNumber = number, rememberedOrgName = name.ifBlank { OrgNumber.format(number) }) }
            }
            // Ссылка-приглашение важнее запомненной организации: её номер — в поле, как введённый
            PendingOrgNumber.number.filterNotNull().collect {
                val number = PendingOrgNumber.consume() ?: return@collect
                _state.update { s -> s.copy(orgNumber = number, rememberedOrgName = null, errorMessage = "") }
            }
        }

        // Проверяем статус регистрации при инициализации ViewModel
        viewModelScope.launch {
            val regStatus = checkRegistrationUseCase()
            if (regStatus is DomainResult.Success && regStatus.data.uuid != null) {
                val statusMessage = "Логин: ${regStatus.data.login} ${regStatus.data.status?.toDisplayString()}"
                _state.update {
                    it.copy(
                        registrationStatusMessage = statusMessage,
                        registrationStatus = regStatus.data.status
                    )
                }
            }
        }
    }

    fun handleAction(action: AuthScreenAction) {
        when (action) {
            AuthScreenAction.OnBackClicked -> {
                viewModelScope.launch {
                    _events.emit(AuthScreenEvent.Exit)
                }
            }

            is AuthScreenAction.InputLogin -> {
                _state.update { it.copy(login = action.login) }
            }

            is AuthScreenAction.InputPassword -> {
                _state.update { it.copy(password = action.password) }
            }

            is AuthScreenAction.InputOrgNumber -> {
                _state.update { it.copy(orgNumber = OrgNumber.digits(action.number), errorMessage = "") }
            }

            AuthScreenAction.OnChangeOrgClicked -> {
                _state.update { it.copy(orgNumber = "", rememberedOrgName = null) }
            }

            AuthScreenAction.OnAuthClicked -> onAuthClicked()
            AuthScreenAction.OnRegClicked -> onRegClicked()
            AuthScreenAction.OnOrgRegClicked -> {
                viewModelScope.launch {
                    _events.emit(AuthScreenEvent.NavigateToOrgReg)
                }
            }
            AuthScreenAction.OnForgotPasswordClicked -> onForgotPasswordClicked()
            is AuthScreenAction.OnPrivacyPolicyChecked -> {
                _state.update { it.copy(isPrivacyPolicyAccepted = action.checked) }
            }
            AuthScreenAction.OnPrivacyPolicyClicked -> {
                viewModelScope.launch {
                    _events.emit(AuthScreenEvent.NavigateToPrivacyPolicy)
                }
            }
        }
    }

    private fun onForgotPasswordClicked() {
        viewModelScope.launch {
            _events.emit(AuthScreenEvent.NavigateToForgotPassword)
        }
    }

    private fun onRegClicked() {
        viewModelScope.launch {
            _events.emit(AuthScreenEvent.NavigateToReg)
        }
    }


    private fun onAuthClicked() {
        viewModelScope.launch {
            //= защита от race condition, пользователь может ввести логин между проверкой и запросом
            //= поэтому работаем с currentState
            val currentState = _state.value

            //= проверка на то, если пользователь нажал авторизацию до ввода логина и пароля
            if (currentState.login.isBlank() || currentState.password.isBlank()) {
                _state.update { it.copy(errorMessage = AppLanguage.localize(context).getString(R.string.ui_fill_all)) }
                return@launch
            }

            // Номер набран с опечаткой — контрольная цифра не сходится, на сервер не идём
            val orgNumber = currentState.orgNumber.takeIf { it.isNotBlank() }
            if (orgNumber != null && !OrgNumber.isValid(orgNumber)) {
                _state.update { it.copy(errorMessage = AppLanguage.localize(context).getString(R.string.ui_invalid_org)) }
                return@launch
            }

            _state.update { it.copy(isLoading = true, errorMessage = "") }

            val result = loginWithProfileUseCase(
                login = currentState.login,
                password = currentState.password,
                organizationNumber = orgNumber,
            )

            println("AuthScreenViewModel result=$result")

            when (result) {
                is DomainResult.Success<*> -> {
                    println("AuthScreenViewModel DomainResult.Success<*>")

                    _events.emit(AuthScreenEvent.NavigateToMain)
                }
                is DomainResult.UnauthorizedError -> {
                    println("AuthScreenViewModel DomainResult.UnauthorizedError")

                    _state.update { 
                        it.copy(
                            isLoading = false,
                            errorMessage = AppLanguage.localize(context).getString(R.string.ui_invalid_credentials)
                        ) 
                    }
                }
                is DomainResult.ServerError -> {
                    println("AuthScreenViewModel DomainResult.ServerError code=${result.code}")
                    if (result.code == 412) {
                        _state.update { it.copy(isLoading = false, errorMessage = "") }
                        _events.emit(AuthScreenEvent.NavigateToChangeTempPassword(
                            login = currentState.login,
                            tempPassword = currentState.password,
                            organizationNumber = orgNumber,
                        ))
                    } else if (result.code == 409) {
                        // Такой логин есть в нескольких организациях (9.2)
                        _state.update {
                            it.copy(
                                isLoading = false,
                                isOrgNumberRequired = true,
                                rememberedOrgName = null,
                                errorMessage = AppLanguage.localize(context).getString(R.string.ui_ambiguous_username)
                            )
                        }
                    } else {
                        _state.update { 
                            it.copy(
                                isLoading = false,
                                errorMessage = AppLanguage.localize(context).getString(R.string.ui_auth_server_error_code, result.code)
                            ) 
                        }
                    }
                }
                else -> {
                    println("AuthScreenViewModel DomainResult - else")

                    _state.update { 
                        it.copy(
                            isLoading = false,
                            errorMessage = AppLanguage.localize(context).getString(R.string.ui_auth_server_error)
                        ) 
                    }
                }
            }
        }
    }
}

