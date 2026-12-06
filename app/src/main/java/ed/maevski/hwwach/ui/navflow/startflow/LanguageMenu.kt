package ed.maevski.hwwach.ui.navflow.startflow

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ed.maevski.hwwach.R
import ed.maevski.hwwach.common.AppLanguage

@Composable
internal fun LanguageMenu(modifier: Modifier = Modifier) {
    val activity = LocalActivity.current ?: return
    val current = AppLanguage.current(activity)
    var expanded by remember { mutableStateOf(false) }

    Box(modifier) {
        OutlinedButton(onClick = { expanded = true }) {
            Icon(Icons.Default.Language, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.ui_language))
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Default.ExpandMore, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            AppLanguage.entries.forEach { language ->
                val isSelected = language == current
                DropdownMenuItem(
                    text = {
                        Text(
                            when (language) {
                                AppLanguage.SYSTEM -> stringResource(R.string.ui_language_system)
                                AppLanguage.RUSSIAN -> "Русский"
                                AppLanguage.ENGLISH -> "English"
                            }
                        )
                    },
                    onClick = {
                        expanded = false
                        AppLanguage.apply(activity, language)
                    },
                    modifier = Modifier.semantics { selected = isSelected },
                    trailingIcon = {
                        if (isSelected) Icon(Icons.Default.Check, contentDescription = null)
                    },
                )
            }
        }
    }
}
