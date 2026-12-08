// Назначение: Экран восстановления доступа использует общее состояние графа авторизации.
package ru.sdevo09.auth.presentation.screen.recovery

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.sdevo09.auth.presentation.shared.AuthFormScreen
import ru.sdevo09.auth.presentation.viewmodel.AuthViewModel

@Composable
fun RecoveryScreen(viewModel: AuthViewModel, onLanguageChange: (String) -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AuthFormScreen(state, viewModel::dispatch, viewModel.effects, onLanguageChange)
}
