package ed.maevski.hwwach.ui.navflow.startflow.changetemppasswordscreen

import androidx.compose.ui.res.stringResource
import ed.maevski.hwwach.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ed.maevski.hwwach.ui.navflow.startflow.LoginTextField
import ed.maevski.hwwach.ui.navflow.startflow.TextFieldType
import ed.maevski.hwwach.ui.theme.Blue800
import ed.maevski.hwwach.ui.theme.Gray250
import ed.maevski.hwwach.ui.theme.Gray700
import ed.maevski.hwwach.ui.theme.Gray800
import ed.maevski.hwwach.ui.theme.Red500
import ed.maevski.hwwach.ui.theme.White

@Composable
fun ChangeTempPasswordScreen(
    modifier: Modifier = Modifier,
    state: ChangeTempPasswordState,
    onAction: (ChangeTempPasswordAction) -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Gray250)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        modifier = Modifier.padding(bottom = 4.dp),
                        text = stringResource(R.string.ui_temp_password_change),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Gray800
                    )
                    Text(
                        text = stringResource(R.string.ui_set_new_password),
                        fontSize = 16.sp,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Gray700,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Spacer(modifier = Modifier.height(30.dp))
            
            LoginTextField(
                value = state.login,
                placeholderText = stringResource(R.string.ui_username),
                type = TextFieldType.LOGIN,
                onValueChange = { onAction(ChangeTempPasswordAction.InputLogin(it.replace(" ", ""))) }
            )
            Spacer(modifier = Modifier.height(12.dp))

            LoginTextField(
                value = state.oldPassword,
                placeholderText = stringResource(R.string.ui_temp_password),
                onValueChange = { onAction(ChangeTempPasswordAction.InputOldPassword(it)) },
                type = TextFieldType.PASSWORD
            )
            Spacer(modifier = Modifier.height(12.dp))

            LoginTextField(
                value = state.newPassword,
                placeholderText = stringResource(R.string.ui_new_password),
                onValueChange = { onAction(ChangeTempPasswordAction.InputNewPassword(it)) },
                type = TextFieldType.PASSWORD
            )
            Spacer(modifier = Modifier.height(20.dp))

            Button(
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .fillMaxWidth()
                    .height(56.dp),
                onClick = {
                    onAction(ChangeTempPasswordAction.OnSubmitClicked)
                },
                shape = RoundedCornerShape(36.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gray800,
                    disabledContainerColor = Gray800,
                    contentColor = White,
                    disabledContentColor = White,
                ),
                enabled = !state.isLoading,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                    }
                    Text(
                        text = stringResource(R.string.ui_change_password),
                        fontSize = 16.sp,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            state.successMessage?.let { successMessage ->
                Text(
                    modifier = Modifier
                        .padding(top = 8.dp, bottom = 8.dp)
                        .fillMaxWidth(),
                    text = successMessage,
                    fontSize = 14.sp,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF4CAF50),
                    textAlign = TextAlign.Center
                )
            }

            state.errorMessage?.let { errorMessage ->
                Text(
                    modifier = Modifier
                        .padding(top = 8.dp, bottom = 8.dp)
                        .fillMaxWidth(),
                    text = errorMessage,
                    fontSize = 14.sp,
                    style = MaterialTheme.typography.bodySmall,
                    color = Red500,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = { onAction(ChangeTempPasswordAction.OnBackClicked) }) {
                Text(
                    text = stringResource(R.string.ui_back_to_sign_in),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Blue800,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ChangeTempPasswordScreenPreview() {
    ChangeTempPasswordScreen(
        state = ChangeTempPasswordState(login = "test_user", oldPassword = "tempPassword"),
        onAction = {}
    )
}
