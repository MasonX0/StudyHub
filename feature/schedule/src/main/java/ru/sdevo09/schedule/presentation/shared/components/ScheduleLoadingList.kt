// Назначение: Компонент интерфейса ScheduleLoadingList для расписания.
package ru.sdevo09.schedule.presentation.shared.components
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale
import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.molecule.loading.CardSkeleton

@Composable
internal fun ScheduleLoadingList(modifier: Modifier = Modifier) {
    val shapes = AshinaTheme.shape
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val shape = RoundedCornerShape(shapes.medium)
    val loadingLabel = stringResource(StudyLocale.string.studyhub_common_schedule_loading)
    LazyColumn(modifier.fillMaxWidth().semantics { contentDescription = loadingLabel },
        contentPadding = PaddingValues(spacing.s500),
        verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
        item { CardSkeleton(loadingLabel) }
        items(5) {
            Column(Modifier.fillMaxWidth().height(104.dp).background(colors.background.tertiary, shape)
                .padding(spacing.s400), verticalArrangement = Arrangement.spacedBy(spacing.s200)) {
                Box(Modifier.fillMaxWidth(.40f).height(12.dp).background(colors.other.surfacePressed, shape))
                Box(Modifier.fillMaxWidth(.82f).height(14.dp).background(colors.other.surfacePressed, shape))
                Box(Modifier.fillMaxWidth(.56f).height(10.dp).background(colors.other.surfacePressed, shape))
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 350)
@Composable
private fun ScheduleLoadingListPreview() {
    AshinaTheme(isDarkTheme = false) {
        ScheduleLoadingList()
    }
}
