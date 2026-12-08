// Назначение: Компонент интерфейса AuthHeader для авторизации.
package ru.sdevo09.auth.presentation.shared.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import ru.sdevo09.auth.R
import ru.sdevo09.auth.presentation.shared.model.AuthDisplayState
import ru.sdevo09.auth.presentation.shared.model.AuthIntent
import ru.sdevo09.auth.presentation.shared.model.AuthStep
import ru.sdevo09.auth.presentation.shared.model.AuthUiState
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as StudyStrings
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.state.InteractionState

@Composable
internal fun AuthHeader(state: AuthUiState, display: AuthDisplayState, onIntent: (AuthIntent) -> Unit, onLanguageChange: (String) -> Unit) {
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val shapes = AshinaTheme.shape
    val themeTypography = AshinaTheme.typography
    val back = { onIntent(AuthIntent.Navigation.Back) }
    Column(Modifier.fillMaxWidth().padding(horizontal = spacing.s500)
        .padding(top = if (display.back) spacing.s500 else spacing.s0)) {
        if (display.avatar != null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.s300, Alignment.End),
                verticalAlignment = Alignment.CenterVertically) {
                ActionIcon(
                    ActionIconState(StudyStrings.drawable.ic_studyhub_auth_info, stringResource(R.string.auth_about)),
                    onIntent = { onIntent(AuthIntent.Navigation.ShowInformation) },
                )
                val languageMenu = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                Box(Modifier.size(44.dp).background(colors.other.accentTint, RoundedCornerShape(shapes.medium))
                    .clickable(role = Role.Button) { languageMenu.value = true },
                    contentAlignment = Alignment.Center) {
                    androidx.compose.material3.DropdownMenu(languageMenu.value, { languageMenu.value = false }) {
                        listOf("ru" to "Русский", "en" to "English").forEach { (tag, label) ->
                            androidx.compose.material3.DropdownMenuItem(text = { Text(label) }, onClick = {
                                languageMenu.value = false
                                onLanguageChange(tag)
                            })
                        }
                    }
                    Image(painterResource(StudyStrings.drawable.ic_studyhub_auth_language),
                        contentDescription = stringResource(R.string.auth_language),
                        modifier = Modifier.size(spacing.s600), colorFilter = ColorFilter.tint(colors.icon.primary))
                }
            }
        }
        if (display.back) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.s300),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ActionIcon(
                    ActionIconState(StudyStrings.drawable.ic_studyhub_back, stringResource(R.string.auth_back),
                        interaction = if (display.loading) InteractionState.Disabled else InteractionState.Default),
                    onIntent = { back() },
                )
                val title = when (state.form.step) {
                    AuthStep.Email, AuthStep.Code -> stringResource(R.string.auth_restore_access)
                    AuthStep.Reset, AuthStep.Success -> stringResource(R.string.auth_change_password)
                    AuthStep.Login -> display.title
                }
                Text(title, style = themeTypography.title.emphasized, color = colors.text.primary)
            }
        }
    }
}
