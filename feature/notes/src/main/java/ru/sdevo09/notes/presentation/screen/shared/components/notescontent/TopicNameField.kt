// Назначение: Преобразование данных для интерфейса TopicNameField для блокнота.
package ru.sdevo09.notes.presentation.screen.shared.components.notescontent

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.component.molecule.textinput.TextInput
import ru.sdevo09.design_system.component.molecule.textinput.TextInputState

/** Edits the name of a topic in either the notebook or channel list. */
@Composable
fun TopicNameField(value: String, onChange: (String) -> Unit) {
    TextInput(TextInputState(stringResource(R.string.studyhub_common_name), value, singleLine = true), onIntent = onChange)
}
