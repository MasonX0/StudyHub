// Назначение: Компонент интерфейса NoteBlockPicker для блокнота.
package ru.sdevo09.notes.presentation.screen.noteeditor.components.blockpicker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.design_system.component.molecule.sheetheader.SheetCloseHeader
import ru.sdevo09.notes.presentation.screen.noteeditor.utils.toChoices
import ru.sdevo09.notes.presentation.screen.shared.model.NoteBlockPickerIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NoteBlockPickerState

@Composable
internal fun NoteBlockPicker(
    state: NoteBlockPickerState,
    onIntent: (NoteBlockPickerIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val type = AshinaTheme.typography
    val shape = AshinaTheme.shape
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
        SheetCloseHeader(stringResource(StudyLocale.string.studyhub_common_add_block), onIntent = { onIntent(NoteBlockPickerIntent.Close) },
            modifier = Modifier.padding(bottom = spacing.s200))
        state.toChoices(LocalContext.current.resources, colors).forEach { row ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 60.dp).clip(RoundedCornerShape(shape.small))
                    .background(row.background)
                    .clickable(enabled = row.action != null, role = Role.Button) { row.action?.let(onIntent) }
                    .padding(horizontal = spacing.s400, vertical = spacing.s200),
                horizontalArrangement = Arrangement.spacedBy(spacing.s300),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(44.dp).background(row.iconBackground, RoundedCornerShape(shape.medium)),
                    contentAlignment = Alignment.Center) {
                    Icon(painterResource(row.icon), null, Modifier.size(24.dp), tint = row.foreground)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.s100)) {
                    Text(row.title, color = row.foreground, style = type.body.emphasized)
                    row.subtitle?.let { Text(it, color = row.foreground, style = type.label.regular) }
                }
                row.action?.let {
                    Icon(painterResource(R.drawable.ic_studyhub_search_result_forward), null,
                        Modifier.size(24.dp), tint = row.foreground)
                }
            }
        }
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun NoteBlockPickerPreview() {
    AshinaTheme { NoteBlockPicker(NoteBlockPickerState(), onIntent = {}) }
}
