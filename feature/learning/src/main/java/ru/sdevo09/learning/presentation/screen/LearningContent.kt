package ru.sdevo09.learning.presentation.component

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeleton
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeletonState
import ru.sdevo09.learning.R
import ru.sdevo09.learning.presentation.component.learningsidemenu.component.settingscontent.SettingsContent
import ru.sdevo09.learning.presentation.component.learningsidemenu.component.settingscontent.SettingsContentState
import ru.sdevo09.learning.presentation.component.profile.component.gradesummary.GradeSummary
import ru.sdevo09.learning.presentation.component.profile.component.groupmember.GroupMemberRow
import ru.sdevo09.learning.presentation.component.featurerow.FeatureRow
import ru.sdevo09.learning.presentation.component.featurerow.FeatureRowState
import ru.sdevo09.learning.presentation.model.LearningIntent
import ru.sdevo09.learning.presentation.model.LearningPage
import ru.sdevo09.learning.presentation.model.LearningPageLoad
import ru.sdevo09.learning.presentation.model.LearningState
import ru.sdevo09.design_system.R as StudyStrings

@Composable
internal fun LearningContent(
    state: LearningState.Content,
    onIntent: (LearningIntent) -> Unit,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
) {
    val themeTypography = AshinaTheme.typography
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val resources = LocalContext.current.resources
    val display = remember(state, resources) { state.toDisplayState(resources) }

    BackHandler(enabled = display.handleBack) { onIntent(LearningIntent.Back) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(
                AshinaTheme.stroke.small,
                colors.other.borderDefault,
                RoundedCornerShape(20.dp),
            )
            .padding(spacing.s300),
        verticalArrangement = Arrangement.spacedBy(spacing.s300),
    ) {
        when (display.load) {
            LearningPageLoad.Loading ->
                if (state.pages.last() == LearningPage.Home) LearningHomeSkeleton()
                else LoadingSkeleton(LoadingSkeletonState(stringResource(StudyStrings.string.studyhub_common_loading)))

            LearningPageLoad.Error -> PrimaryButton(
                PrimaryButtonState(stringResource(R.string.learning_retry_load)),
                onIntent = { onIntent(LearningIntent.Retry) },
                modifier = Modifier.fillMaxWidth(),
            )

            LearningPageLoad.Ready -> {
                if (display.settings) SettingsContent(SettingsContentState(darkTheme), onThemeChange)
                display.hero?.let { hero ->
                    LearningHero(hero, onIntent = { onIntent(LearningIntent.Open(LearningPage.Profile)) })
                }
                display.quickActions.takeIf { it.isNotEmpty() }?.let { actions ->
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.s200)) {
                        actions.forEach { action ->
                            LearningAction(
                                LearningActionState(action.label, enabled = action.enabled, quick = true, icon = action.icon),
                                { onIntent(action.intent) },
                                Modifier.weight(1f),
                            )
                        }
                    }
                }
                display.grade?.let { GradeSummary(it) }
                display.section?.let {
                    Text(
                        it,
                        modifier = if (display.members.isNotEmpty()) Modifier.align(Alignment.CenterHorizontally) else Modifier,
                        style = themeTypography.title.emphasized,
                        color = colors.text.primary,
                    )
                }
                display.profile?.let { ProfileContent(it, onIntent) }
                if (display.members.isNotEmpty()) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .border(AshinaTheme.stroke.small, colors.other.borderDefault, RoundedCornerShape(20.dp)),
                        verticalArrangement = Arrangement.spacedBy(spacing.s300),
                    ) {
                        display.members.forEach { GroupMemberRow(it) }
                    }
                }
                display.actions.forEach { action ->
                    FeatureRow(
                        FeatureRowState(
                            label = action.label,
                            enabled = false,
                            icon = action.icon,
                        ),
                        onIntent = { onIntent(action.intent) },
                    )
                }
            }
        }
    }
}