package ru.sdevo09.design_system.component.atom.datecell
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.Row

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme

@Composable
fun DateCell(state: DateCellState, onIntent: (DateCellIntent) -> Unit, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val shapes = AshinaTheme.shape
    val themeSpacing = AshinaTheme.spacing
    val themeStroke = AshinaTheme.stroke
    val display = state.toDateCellDisplayState(colors)
    val typography = AshinaTheme.typography
    val shape = RoundedCornerShape(shapes.medium)
    val outline = display.outline?.let { Modifier.border(themeStroke.small, it, shape) } ?: Modifier
    Column(
        modifier.width(44.dp).clip(shape)
            .background(display.background)
            .then(outline)
            .selectable(selected = display.selected, role = Role.Tab, onClick = { onIntent(DateCellIntent.Click) })
            .padding(vertical = themeSpacing.s200),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(display.weekday, color = display.weekdayColor,
            style = typography.label.regular)
        Text(display.day, color = display.dayColor,
            style = typography.title.emphasized)
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun DateCellPreview() {
    AshinaTheme(isDarkTheme = false) {
        Row {
            DateCell(DateCellState(stringResource(StudyLocale.string.studyhub_ui_preview_monday), "16", DateCellAppearance.Filled), {})
            DateCell(DateCellState(stringResource(StudyLocale.string.studyhub_ui_preview_tuesday), "17", DateCellAppearance.Outlined), {})
            DateCell(DateCellState(stringResource(StudyLocale.string.studyhub_ui_preview_wednesday), "18", DateCellAppearance.Plain), {})
        }
    }
}
