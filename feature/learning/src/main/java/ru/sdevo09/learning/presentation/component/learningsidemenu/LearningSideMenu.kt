package ru.sdevo09.learning.presentation.component.learningsidemenu

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as DesignR
import ru.sdevo09.learning.R
import ru.sdevo09.learning.presentation.component.LearningSideMenuIntent
import ru.sdevo09.learning.presentation.component.LearningSideMenuState
import ru.sdevo09.learning.presentation.component.toDisplay

@Composable
internal fun LearningSideMenu(state: LearningSideMenuState, onIntent: (LearningSideMenuIntent) -> Unit,
                              modifier: Modifier = Modifier) {
    val (name, actions) = state.toDisplay()
    val colors = AshinaTheme.colorScheme
    val shapes = AshinaTheme.shape
    val spacing = AshinaTheme.spacing
    val typography = AshinaTheme.typography
    Column(
        modifier.fillMaxHeight().fillMaxWidth(.82f)
            .background(colors.background.secondary).safeDrawingPadding()
            .verticalScroll(rememberScrollState()).padding(spacing.s500),
            verticalArrangement = Arrangement.spacedBy(spacing.s200),
        ) {
        Image(painterResource(R.drawable.learning_drawer_brand), null,
            Modifier.align(Alignment.CenterHorizontally).size(100.dp).clip(CircleShape), contentScale = ContentScale.Crop)
        Text(stringResource(R.string.learning_brand), Modifier.align(Alignment.CenterHorizontally), style = typography.display.emphasized,
            color = colors.other.accentPrimary)
        Row(Modifier.fillMaxWidth().padding(vertical = spacing.s400), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.s300)) {
            Image(painterResource(R.drawable.learning_drawer_profile), null, Modifier.size(60.dp)
                .clip(RoundedCornerShape(shapes.medium)).clickable(role = Role.Button) { onIntent(
                    LearningSideMenuIntent.Profile) },
                contentScale = ContentScale.Crop)
            Text(name, modifier = Modifier.weight(1f), style = typography.title.emphasized, color = colors.text.primary)
            Box(Modifier.size(44.dp).clickable(role = Role.Button) { onIntent(
                LearningSideMenuIntent.SignOut) },
                contentAlignment = Alignment.Center) {
                Image(painterResource(DesignR.drawable.ic_studyhub_learning_drawer_logout), stringResource(R.string.learning_sign_out), Modifier.size(16.dp),
                    colorFilter = ColorFilter.tint(colors.icon.secondary))
            }
        }
        actions.forEach { action ->
            Row(Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(shapes.small))
                .background(colors.other.noteLowBackground).clickable(role = Role.Button) { onIntent(action.intent) }
                .padding(horizontal = spacing.s300), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.s300)) {
                Image(painterResource(action.icon), null, Modifier.size(20.dp),
                    colorFilter = ColorFilter.tint(colors.icon.primary))
                Text(stringResource(action.label), style = typography.body.emphasized, color = colors.text.primary)
            }
        }
    }
}
@Preview(widthDp = 350, heightDp = 700, showBackground = true)
@Composable
private fun LearningSideMenuPreview() {
    AshinaTheme {
        LearningSideMenu(
            LearningSideMenuState(profileName = "Иван Иванов"),
            onIntent = {},
        )
    }
}
