// Назначение: Компонент интерфейса ProfileLoadingContent для профиля.
package ru.sdevo09.profile.presentation.shared.components.profileloadingcontent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R

@Composable
internal fun ProfileLoadingContent() {
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val shapes = AshinaTheme.shape

    // Используем medium скругление из темы, как в ScheduleLoadingList
    val cardShape = RoundedCornerShape(shapes.medium)
    val card = Modifier.clip(cardShape).background(colors.background.tertiary)
    val label = stringResource(R.string.studyhub_common_loading)

    Column(
        Modifier.fillMaxWidth().semantics { contentDescription = label },
        verticalArrangement = Arrangement.spacedBy(spacing.s300),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().height(290.dp).then(card)) {
            SkeletonMark(Modifier.offset(40.dp, 15.dp).size(70.dp), cardShape)
            SkeletonMark(Modifier.offset(125.dp, 15.dp).size(112.dp, 16.dp), cardShape)
            SkeletonMark(Modifier.offset(125.dp, 43.dp).size(112.dp, 16.dp), cardShape)
            SkeletonMark(Modifier.offset(125.dp, 71.dp).size(112.dp, 16.dp), cardShape)
            SkeletonMark(Modifier.align(Alignment.TopCenter).offset(y = 109.dp).size(175.dp, 16.dp), cardShape)
            SkeletonMark(Modifier.align(Alignment.TopCenter).offset(y = 147.dp).size(100.dp, 16.dp), cardShape)
            SkeletonMark(Modifier.offset(10.dp, 197.dp).size(260.dp, 16.dp), cardShape)
            SkeletonMark(Modifier.offset(10.dp, 227.dp).size(260.dp, 16.dp), cardShape)
            SkeletonMark(Modifier.offset(10.dp, 257.dp).size(260.dp, 16.dp), cardShape)
        }
//        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
//            repeat(2) {
//                Box(Modifier.widthIn(max = 129.dp).weight(1f, fill = false).fillMaxWidth().height(45.dp).then(card),
//                    contentAlignment = Alignment.Center) {
//                    SkeletonMark(Modifier.size(60.dp, 13.dp), cardShape)
//                }
//            }
//        }
        SkeletonMark(Modifier.size(180.dp, 13.dp), cardShape)
        repeat(3) {
            Column(Modifier.fillMaxWidth().then(card).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
                SkeletonMark(Modifier.size(112.dp, 10.dp), cardShape)
                SkeletonMark(Modifier.size(180.dp, 13.dp), cardShape)
            }
        }
    }
}

@Composable
private fun SkeletonMark(modifier: Modifier, shape: RoundedCornerShape) {
    // Изменен цвет на colors.other.surfacePressed, как в ScheduleLoadingList
    Spacer(
        modifier.background(
            AshinaTheme.colorScheme.other.surfacePressed,
            shape
        )
    )
}

@Preview(showBackground = true, widthDp = 350)
@Composable
private fun ProfileLoadingContentPreview() {
    AshinaTheme(isDarkTheme = false) {
        ProfileLoadingContent()
    }
}
