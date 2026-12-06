package ed.maevski.hwwach.ui.navflow.startflow.orgregscreen

import androidx.compose.ui.res.stringResource
import ed.maevski.hwwach.R
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ed.maevski.hwwach.ui.navflow.startflow.FormError
import ed.maevski.hwwach.ui.navflow.startflow.FormFieldSpacer
import ed.maevski.hwwach.ui.navflow.startflow.FormHint
import ed.maevski.hwwach.ui.navflow.startflow.FormPrimaryButton
import ed.maevski.hwwach.ui.navflow.startflow.FormSectionTitle
import ed.maevski.hwwach.ui.navflow.startflow.LoginTextField
import ed.maevski.hwwach.ui.navflow.startflow.StartFormLayout
import ed.maevski.hwwach.ui.navflow.startflow.TextFieldType
import ed.maevski.hwwach.ui.theme.Blue800

// Тот же вид, что у «Регистрации» (StartFormLayout): заголовок, поля через 20dp, кнопка, ссылка на вход
@Composable
fun OrgRegScreen(
    modifier: Modifier = Modifier,
    state: OrgRegState,
    onAction: (OrgRegAction) -> Unit,
) {
    val input = { field: OrgRegField -> { value: String -> onAction(OrgRegAction.Input(field, value)) } }

    StartFormLayout(
        modifier = modifier,
        title = stringResource(R.string.ui_org_registration),
        subtitle = when (state.step) {
            OrgRegStep.EMAIL -> stringResource(R.string.ui_org_registration_step_1)
            OrgRegStep.CODE -> stringResource(R.string.ui_org_registration_step_2)
            OrgRegStep.DETAILS -> stringResource(R.string.ui_org_registration_step_3)
        },
        onBack = { onAction(OrgRegAction.OnBackClicked) }
    ) {
        when (state.step) {
            OrgRegStep.EMAIL -> {
                FormHint(stringResource(R.string.ui_org_registrant_admin))
                FormFieldSpacer()
                LoginTextField(value = state.name, placeholderText = stringResource(R.string.ui_org_name), onValueChange = input(OrgRegField.NAME))
                FormFieldSpacer()
                LoginTextField(value = state.email, placeholderText = stringResource(R.string.ui_email), type = TextFieldType.LOGIN, onValueChange = input(OrgRegField.EMAIL))
            }

            OrgRegStep.CODE -> {
                if (state.infoMessage.isNotBlank()) {
                    FormHint(state.infoMessage)
                    FormFieldSpacer()
                }
                LoginTextField(value = state.code, placeholderText = stringResource(R.string.ui_six_digits), onValueChange = input(OrgRegField.CODE))
                TextButton(onClick = { onAction(OrgRegAction.OnResendClicked) }) {
                    Text(text = stringResource(R.string.ui_resend_code), color = Blue800, fontSize = 14.sp)
                }
            }

            OrgRegStep.DETAILS -> {
                FormHint("${state.name} · ${state.email}")
                FormFieldSpacer()
                LoginTextField(value = state.shortName, placeholderText = stringResource(R.string.ui_short_name_optional), onValueChange = input(OrgRegField.SHORT_NAME))
                FormFieldSpacer()
                LoginTextField(value = state.address, placeholderText = stringResource(R.string.ui_address_optional), onValueChange = input(OrgRegField.ADDRESS))
                FormFieldSpacer()
                LoginTextField(value = state.directorName, placeholderText = stringResource(R.string.ui_director_optional), onValueChange = input(OrgRegField.DIRECTOR))
                FormFieldSpacer()
                LoginTextField(value = state.ownerName, placeholderText = stringResource(R.string.ui_owner_optional), onValueChange = input(OrgRegField.OWNER))

                Spacer(modifier = Modifier.height(24.dp))
                FormSectionTitle(stringResource(R.string.ui_org_admin_you))
                FormFieldSpacer()
                LoginTextField(value = state.lastName, placeholderText = stringResource(R.string.ui_last_name), onValueChange = input(OrgRegField.LAST_NAME))
                FormFieldSpacer()
                LoginTextField(value = state.firstName, placeholderText = stringResource(R.string.ui_first_name), onValueChange = input(OrgRegField.FIRST_NAME))
                FormFieldSpacer()
                LoginTextField(value = state.middleName, placeholderText = stringResource(R.string.ui_middle_name_optional), onValueChange = input(OrgRegField.MIDDLE_NAME))
                FormFieldSpacer()
                LoginTextField(value = state.position, placeholderText = stringResource(R.string.ui_job_title_optional), onValueChange = input(OrgRegField.POSITION))
                FormFieldSpacer()
                LoginTextField(value = state.password, placeholderText = stringResource(R.string.ui_password), type = TextFieldType.PASSWORD, onValueChange = input(OrgRegField.PASSWORD))
                Spacer(modifier = Modifier.height(8.dp))
                FormHint("Логин — почта ${state.email}. Если за 14 дней в организации ничего не появится, она удалится.")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        FormPrimaryButton(
            text = when (state.step) {
                OrgRegStep.EMAIL -> stringResource(R.string.ui_get_code)
                OrgRegStep.CODE -> stringResource(R.string.ui_confirm)
                OrgRegStep.DETAILS -> stringResource(R.string.ui_create_org)
            },
            isLoading = state.isLoading,
            onClick = { onAction(OrgRegAction.OnNextClicked) }
        )

        FormError(state.errorMessage)

        Spacer(modifier = Modifier.height(16.dp))

        // Ссылка на авторизацию — как на экране «Регистрация»
        TextButton(onClick = { onAction(OrgRegAction.OnAuthClicked) }) {
            Text(
                text = stringResource(R.string.ui_auth_title),
                fontSize = 14.sp,
                color = Color(0xFF3D5AFE)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OrgRegScreenPreview() {
    OrgRegScreen(state = OrgRegState(), onAction = {})
}
