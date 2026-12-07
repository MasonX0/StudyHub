// Назначение: Компонент интерфейса NotebookScaffold для блокнота.
package ru.sdevo09.notes.presentation.screen.shared

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.sdevo09.design_system.AshinaTheme

@Composable
internal fun NotebookScaffold(
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit,
    content: @Composable (Modifier) -> Unit,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AshinaTheme.colorScheme.background.secondary,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = header,
    ) { padding ->
        content(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding))
    }
}
