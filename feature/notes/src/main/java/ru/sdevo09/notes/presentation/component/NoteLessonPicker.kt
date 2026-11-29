package ru.sdevo09.notes.presentation.component
import ru.sdevo09.notes.R as FeatureStrings
import ru.sdevo09.design_system.R as StudyStrings
import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.Arrangement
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
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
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
    var selected by remember(date) { mutableStateOf<NoteLessonOption?>(null) }
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing

    LaunchedEffect(date, load) {
        try {
            lessons = load(date)
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            failed = true
        }
    }
    SheetCloseHeader(stringResource(FeatureStrings.string.notes_choose_lesson), onIntent = onClose)
    Row(horizontalArrangement = Arrangement.spacedBy(spacing.s200)) {
        Pill(PillState("‹"), onIntent = { date = date.minusDays(1) })
        Text(date.toString(), color = colors.text.primary, style = typography.body.regular)
        Pill(PillState("›"), onIntent = { date = date.plusDays(1) })
    }
    val options = lessons
    val message = when {
        failed -> stringResource(FeatureStrings.string.notes_lesson_failed)
        options == null -> stringResource(StudyStrings.string.studyhub_common_loading)
        options.isEmpty() -> stringResource(FeatureStrings.string.notes_no_lessons)
        else -> null
    }
    message?.let { Text(it, color = colors.text.secondary, style = typography.body.regular) }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(spacing.s200)) {
        items(options.orEmpty(), key = { it.id }) { option ->
            NoteBlockRow(option.label, onIntent = { selected = option })
        }
    }
    selected?.let { option ->
        PrimaryButton(PrimaryButtonState(stringResource(FeatureStrings.string.notes_attach_lesson, option.label)),
            onIntent = { onConfirm(option.id) }, modifier = Modifier.fillMaxWidth())
    }
    if (attached) {
        Pill(PillState(stringResource(FeatureStrings.string.notes_detach_lesson)), onIntent = { onConfirm(null) })
    }
}
