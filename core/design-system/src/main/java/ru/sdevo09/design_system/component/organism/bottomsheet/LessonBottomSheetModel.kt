package ru.sdevo09.design_system.component.organism.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.prioritychip.Priority






data class BottomSheetState(
    val name: String,
    val description: String,
    val location: String,
    val format: String,
    val group: String,
    val teacher: String,
    val lastMess: String,
    val notes: List<Note> = emptyList()
)


