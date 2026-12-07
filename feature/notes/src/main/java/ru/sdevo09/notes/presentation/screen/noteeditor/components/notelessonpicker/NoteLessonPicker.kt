// Назначение: Компонент интерфейса NoteLessonPicker для блокнота.
package ru.sdevo09.notes.presentation.screen.noteeditor.components.notelessonpicker

import androidx.compose.foundation.layout.padding

import ru.sdevo09.design_system.component.molecule.calendar.DateStrip
import ru.sdevo09.design_system.component.molecule.calendar.DateStripEntry
import ru.sdevo09.design_system.component.molecule.calendar.DateStripIntent
import ru.sdevo09.design_system.component.molecule.calendar.DateStripState
import ru.sdevo09.design_system.component.atom.datecell.DateCellAppearance
import ru.sdevo09.design_system.component.atom.datecell.DateCellState

import ru.sdevo09.notes.R as FeatureStrings
import ru.sdevo09.design_system.R as StudyStrings
import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.pill.Pill
import ru.sdevo09.design_system.component.atom.pill.PillState
import ru.sdevo09.design_system.component.molecule.sheetheader.SheetCloseHeader
import ru.sdevo09.notes.domain.model.NoteLessonOption

@Composable
internal fun NoteLessonPicker(
    load: suspend (LocalDate) -> List<NoteLessonOption>,
    attached: Boolean,
    onClose: () -> Unit,
    onConfirm: (String?) -> Unit,
) {
    var date by remember { mutableStateOf(LocalDate.now()) }
    var lessons by remember(date) { mutableStateOf<List<NoteLessonOption>?>(null) }
    var failed by remember(date) { mutableStateOf(false) }
    var retry by remember(date) { mutableStateOf(0) }
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing

    LaunchedEffect(date, load, retry) {
        failed = false
        try {
            lessons = load(date)
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            failed = true
        }
    }
    SheetCloseHeader(stringResource(FeatureStrings.string.notes_choose_lesson), onIntent = onClose)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Pill(PillState("‹"), onIntent = { date = date.minusWeeks(1) })
        Text(date.format(java.time.format.DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.LONG).withLocale(androidx.compose.ui.platform.LocalConfiguration.current.locales[0])), color = colors.text.primary, style = typography.body.regular)
        Pill(PillState("›"), onIntent = { date = date.plusWeeks(1) })
    }
    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
    val monday = date.with(java.time.DayOfWeek.MONDAY)
    DateStrip(DateStripState((0L..6L).map { offset ->
        val day = monday.plusDays(offset)
        DateStripEntry(day.toString(), DateCellState(
            day.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, locale), day.dayOfMonth.toString(),
            if (day == date) DateCellAppearance.Filled else DateCellAppearance.Plain))
    }), onIntent = { if (it is DateStripIntent.Select) date = LocalDate.parse(it.key) })
    val options = lessons
    val message = when {
        failed -> stringResource(FeatureStrings.string.notes_lesson_failed)
        options == null -> stringResource(StudyStrings.string.studyhub_common_loading)
        options.isEmpty() -> stringResource(FeatureStrings.string.notes_no_lessons)
        else -> null
    }
    message?.let { Text(it, color = colors.text.secondary, style = typography.body.regular) }
    if (failed) Pill(PillState(stringResource(StudyStrings.string.studyhub_common_retry)), onIntent = { retry++ })
    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(spacing.s200)) {
        items(options.orEmpty(), key = { it.id }) { option ->
            androidx.compose.material3.Surface(
                onClick = { onConfirm(option.id) }, modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(AshinaTheme.shape.medium),
                color = colors.background.primary,
            ) {
                androidx.compose.foundation.layout.Column(Modifier.padding(spacing.s300)) {
                    Text(option.label, style = typography.body.emphasized, color = colors.text.primary)
                    if (option.details.isNotEmpty()) Text(option.details, style = typography.label.regular, color = colors.text.secondary)
                }
            }
        }
    }
    if (attached) {
        Pill(PillState(stringResource(FeatureStrings.string.notes_detach_lesson)), onIntent = { onConfirm(null) })
    }
}
