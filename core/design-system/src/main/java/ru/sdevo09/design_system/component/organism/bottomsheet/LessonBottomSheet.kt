package ru.sdevo09.design_system.component.organism.bottomsheet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.component.atom.botton.Botton
import ru.sdevo09.design_system.component.atom.noteMiniRow.NoteMiniRow
import ru.sdevo09.design_system.component.atom.noteMiniRow.toMiniRowState
import ru.sdevo09.design_system.component.atom.prioritychip.Priority
import ru.sdevo09.domain.model.Note
import ru.sdevo09.domain.model.Priority
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonBottomSheet(
    state: BottomSheetState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onClickRight: () -> Unit = {},
    showBottomSheet: Boolean = false,
    onDismiss: () -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState()

    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = AshinaTheme.colorScheme.background.secondary,
            modifier = modifier
        ) {

            LessonBottomSheetContent(state = state, onClick = onClick, onClose = onDismiss)
        }
    }
}


@Composable
fun LessonBottomSheetContent(
    state: BottomSheetState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onClose: () -> Unit = {}
) {
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(spacing.s500),
        verticalArrangement = Arrangement.spacedBy(spacing.s300)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "О паре",
                style = typography.title.emphasized,
                color = colors.text.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                painter = painterResource(R.drawable.i24_archive),
                contentDescription = "Закрыть",
                tint = colors.icon.tertiary,
                modifier = Modifier
                    .size(16.dp)
                    .clickable(onClick = onClose)
            )
        }

        Text(
            text = state.name,
            style = typography.headline.emphasized,
            color = colors.text.primary
        )
        Text(
            text = state.description,
            style = typography.label.regular,
            color = colors.text.secondary
        )

        InfoRow(label = "Аудитория", value = state.location)
        InfoRow(label = "Формат", value = state.format)
        InfoRow(label = "Преподаватель", value = state.teacher)

        Column(verticalArrangement = Arrangement.spacedBy(spacing.s200)) {
            for (note in state.notes) {
                val noteState = note.toMiniRowState()
                NoteMiniRow(state = noteState)
            }
        }

        Spacer(modifier = Modifier.height(spacing.s100))

        Botton("Добавить заметку", true)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.s200)
        ) {
            Botton("Связаться", true, modifier = Modifier.weight(1f))
            Botton("Поделиться", true, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = typography.body.regular,
            color = colors.text.secondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = typography.label.emphasized,
            color = colors.text.primary
        )
    }
}



@Preview(showBackground = true, heightDp = 1000)
@Composable
fun BottomSheetContentPreview() {
    AshinaTheme {
        LessonBottomSheetContent(
            state = mockBottomSheetState[0],
            onClose = {}
        )
    }
}


private val currentDate = Date()
private val mockBottomSheetState = listOf(
    BottomSheetState(
        name = "Дифференциальные уравнения",
        description = "Пн, 16 ноября • 10:40–12:10 • 12 неделя",
        location = "312 • корпус 1",
        format = "Практика • подгруппа 1",
        group = "подгруппа 1",
        teacher = "Иванова М. А.",
        lastMess = "",
        notes = listOf(
            Note(
                "note_1",
                "user_1",
                "Важно",
                "\uD83D\uDD8B\uFE0F",
                "Подготовка к практике — сохранено",
                currentDate,
                currentDate,
                Priority.HARD,
                null
            ),
            Note("note_2", "user_1", "Не забыть", "\uD83D\uDD8B\uFE0F", "Взять тетрадь с практикой", currentDate, currentDate, Priority.MEDIUM, null),
            Note("note_3", "user_1", "Для себя", "\uD83D\uDD8B\uFE0F", "Спросить про метод Эйлера", currentDate, currentDate, Priority.LOW, null)
        )
    )
)