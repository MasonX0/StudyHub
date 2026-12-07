// Назначение: Глобальная панель настроек получает тему и обратные вызовы без ViewModel.
package ru.sdevo09.profile.presentation.screen.settings

import androidx.compose.runtime.Composable
import ru.sdevo09.profile.presentation.screen.settings.components.settingscontent.SettingsContent
import ru.sdevo09.profile.presentation.screen.settings.model.SettingsContentState

@Composable
fun SettingsScreen(darkTheme: Boolean, onThemeChange: (Boolean) -> Unit, onBack: () -> Unit) {
    androidx.compose.material3.ModalDrawerSheet {
        ru.sdevo09.design_system.component.molecule.navigation.BackTitleBar(
            ru.sdevo09.design_system.component.molecule.navigation.BackTitleBarState(
                androidx.compose.ui.res.stringResource(ru.sdevo09.profile.R.string.profile_settings)),
            onIntent = { onBack() },
        )
        SettingsContent(SettingsContentState(darkTheme), onThemeChange)
    }
}
