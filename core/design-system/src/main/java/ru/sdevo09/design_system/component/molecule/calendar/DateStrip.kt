package ru.sdevo09.design_system.component.molecule.calendar
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.design_system.component.atom.datecell.DateCellState
import ru.sdevo09.design_system.component.atom.datecell.DateCellAppearance

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.datecell.DateCell

@Composable
fun DateStrip(state: DateStripState, onIntent: (DateStripIntent) -> Unit, modifier: Modifier = Modifier) {
    val shapes = AshinaTheme.shape
    val themeStroke = AshinaTheme.stroke
    val colors = AshinaTheme.colorScheme
    val shape = RoundedCornerShape(shapes.medium)
    val spacing = AshinaTheme.spacing
    LazyRow(
        modifier.height(67.dp).clip(shape).background(colors.background.primary)
            .border(themeStroke.small, colors.other.dateOutline, shape).selectableGroup(),
        contentPadding = PaddingValues(spacing.s100),
        horizontalArrangement = Arrangement.spacedBy(spacing.s100),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(state.entries, key = { it.key }) { entry ->
            DateCell(entry.cell, onIntent = { onIntent(DateStripIntent.Select(entry.key)) })
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun DateStripPreview() {
    AshinaTheme(isDarkTheme = false) {
        DateStrip(DateStripState(listOf(
            DateStripEntry("16", DateCellState(stringResource(StudyLocale.string.studyhub_ui_preview_monday), "16", DateCellAppearance.Filled)),
            DateStripEntry("17", DateCellState(stringResource(StudyLocale.string.studyhub_ui_preview_tuesday), "17", DateCellAppearance.Outlined)),
            DateStripEntry("18", DateCellState(stringResource(StudyLocale.string.studyhub_ui_preview_wednesday), "18", DateCellAppearance.Plain)),
        )), onIntent = {})
    }
}
