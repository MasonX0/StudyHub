package ru.sdevo09.design_system.component.organism.sheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.draghandle.DragHandle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AshinaSheet(
    state: AshinaSheetState,
    onIntent: (AshinaSheetIntent) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shapes = AshinaTheme.shape
    if (!state.visible) return
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val deviceRadius = shapes.device
    val sheet = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { state.dismissible || it != SheetValue.Hidden },
    )
    ModalBottomSheet(
        onDismissRequest = { if (state.dismissible) onIntent(AshinaSheetIntent.Dismiss) },
        modifier = modifier,
        sheetState = sheet,
        shape = RoundedCornerShape(topStart = deviceRadius, topEnd = deviceRadius),
        containerColor = colors.background.secondary,
        contentColor = colors.text.primary,
        tonalElevation = spacing.s0,
        scrimColor = colors.other.scrim.copy(alpha = .22f),
        dragHandle = {
            Box(
                Modifier.fillMaxWidth().padding(top = spacing.s500, bottom = spacing.s300),
                contentAlignment = Alignment.Center,
            ) { DragHandle() }
        },
    ) {
        Column(
            Modifier.fillMaxWidth().padding(start = spacing.s500, end = spacing.s500, bottom = spacing.s500),
            verticalArrangement = Arrangement.spacedBy(spacing.s300),
            content = content,
        )
    }
}
