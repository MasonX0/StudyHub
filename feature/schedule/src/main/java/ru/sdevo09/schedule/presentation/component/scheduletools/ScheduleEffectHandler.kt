package ru.sdevo09.schedule.presentation.component.scheduletools
import androidx.compose.ui.platform.LocalContext
import ru.sdevo09.schedule.R as FeatureStrings
import androidx.compose.ui.res.stringResource

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.molecule.sheetheader.SheetCloseHeader
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheet
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheetState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.flow.Flow
import ru.sdevo09.design_system.effect.EffectHandler
import ru.sdevo09.schedule.presentation.component.lessondetailssheet.LessonDetailsSheet
import ru.sdevo09.schedule.presentation.component.lessondetailssheet.toLessonSheetState
import ru.sdevo09.schedule.presentation.model.ScheduleItemState
import ru.sdevo09.schedule.presentation.viewmodel.ScheduleEffect
import ru.sdevo09.schedule.presentation.viewmodel.ScheduleIntent

@Composable
internal fun ScheduleEffectHandler(
    effects: Flow<ScheduleEffect>,
    state: ScheduleItemState,
    onIntent: (ScheduleIntent) -> Unit,
    onAddNote: (String?) -> Unit,
    onOpenTeacher: (String) -> Unit,
    onOpenNote: (String) -> Unit,
) {
    var sheetId by rememberSaveable { mutableStateOf<String?>(null) }
    var summaries by rememberSaveable { mutableStateOf<ArrayList<String>?>(null) }
    EffectHandler(effects) { effect ->
        when (effect) {
            is ScheduleEffect.ShowChanges -> summaries = ArrayList(effect.summaries)
            is ScheduleEffect.ShowLessonDetails -> sheetId = effect.lessonId
            ScheduleEffect.DismissLessonDetails -> sheetId = null
            is ScheduleEffect.OpenTeacher -> onOpenTeacher(effect.name)
            is ScheduleEffect.OpenLessonNote -> onOpenNote(effect.noteId)
            is ScheduleEffect.OpenNoteEditor -> onAddNote(effect.lessonId)
        }
    }
    summaries?.let { changes ->
        val colors = AshinaTheme.colorScheme
        val typography = AshinaTheme.typography
        AshinaSheet(AshinaSheetState(true), onIntent = { summaries = null }) {
            SheetCloseHeader(stringResource(FeatureStrings.string.schedule_changes_title), onIntent = { summaries = null })
            changes.forEach { summary ->
                Text(summary, style = typography.body.regular, color = colors.text.primary)
            }
        }
    }
    state.toLessonSheetState(LocalContext.current.resources, sheetId)?.let {
        LessonDetailsSheet(
            it,
            onIntent
        )
    }
}
