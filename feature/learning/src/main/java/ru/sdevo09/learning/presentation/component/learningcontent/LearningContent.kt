package ru.sdevo09.learning.presentation.component
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeleton
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeletonState
import ru.sdevo09.design_system.R as StudyStrings

import androidx.compose.ui.res.stringResource

import ru.sdevo09.learning.R

import androidx.compose.ui.platform.LocalContext

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as DesignResources
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.state.InteractionState
import ru.sdevo09.learning.presentation.component.settingscontent.SettingsContent
import ru.sdevo09.learning.presentation.component.settingscontent.SettingsContentState
import ru.sdevo09.learning.presentation.component.gradesummary.GradeSummary
import ru.sdevo09.learning.presentation.component.groupmember.GroupMemberRow
import ru.sdevo09.learning.presentation.model.LearningIntent
import ru.sdevo09.learning.presentation.model.LearningPage
import ru.sdevo09.learning.presentation.model.LearningPageLoad
import ru.sdevo09.learning.presentation.model.LearningState

@Composable
internal fun LearningContent(
    state: LearningState.Content,
    onIntent: (LearningIntent) -> Unit,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
) {
    val themeTypography = AshinaTheme.typography
    val display = state.toDisplayState(LocalContext.current.resources)
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    BackHandler(enabled = display.handleBack) { onIntent(LearningIntent.Back) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(if (display.profile == null) spacing.s300 else spacing.s0)) {
        Row(Modifier.fillMaxWidth().then(if (display.profile != null) Modifier.height(68.dp) else Modifier), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.s300)) {
            val menu = display.topAction.intent == LearningIntent.ShowMenu
            val icon = if (menu) DesignResources.drawable.ic_studyhub_learning_menu_exact else DesignResources.drawable.ic_studyhub_back
            val enabled = !menu || display.load == LearningPageLoad.Ready
            ActionIcon(ActionIconState(icon, stringResource(if (menu) R.string.learning_menu else R.string.learning_back),
                interaction = if (enabled) InteractionState.Default else InteractionState.Disabled),
                onIntent = { onIntent(display.topAction.intent) })
            Text(display.title, style = if (display.profile != null) themeTypography.title.emphasized else themeTypography.headline.emphasized, color = colors.text.primary)
        }
        when (display.load) {
            LearningPageLoad.Loading -> if (state.pages.last() == LearningPage.Home) LearningHomeSkeleton() else LoadingSkeleton(LoadingSkeletonState(stringResource(StudyStrings.string.studyhub_common_loading)))
            LearningPageLoad.Error -> PrimaryButton(PrimaryButtonState(stringResource(R.string.learning_retry_load)),
                onIntent = { onIntent(LearningIntent.Retry) }, modifier = Modifier.fillMaxWidth())
            LearningPageLoad.Ready -> {
                if (display.settings) SettingsContent(SettingsContentState(darkTheme), onThemeChange)
                display.hero?.let { hero -> LearningHero(hero, onIntent = { onIntent(LearningIntent.Open(LearningPage.Profile)) }) }
                display.quickActions.takeIf { it.isNotEmpty() }?.let { actions ->
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.s200)) {
                        actions.forEach { action ->
                            LearningAction(LearningActionState(action.label, enabled = action.enabled, quick = true, icon = action.icon), { onIntent(action.intent) }, Modifier.weight(1f))
                        }
                    }
                }
                display.grade?.let { GradeSummary(it) }
                display.section?.let { Text(it, modifier = if (display.members.isNotEmpty()) Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally) else Modifier, style = themeTypography.title.emphasized, color = colors.text.primary) }
                display.profile?.let { ProfileContent(it, onIntent) }
                if (display.members.isNotEmpty()) {
                    Column(Modifier.fillMaxWidth().border(AshinaTheme.stroke.small, colors.other.borderDefault, androidx.compose.foundation.shape.RoundedCornerShape(20.dp)), verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
                        display.members.forEach { GroupMemberRow(it) }
                    }
                }
                display.actions.forEach { action ->
                    LearningAction(LearningActionState(action.label, action.enabled, icon = action.icon), onIntent = { onIntent(action.intent) })
                }
            }
        }
    }
}
