package ru.sdevo09.learning.presentation.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as DesignR
import ru.sdevo09.design_system.component.atom.divider.EditorActionSurface
import ru.sdevo09.learning.R
import ru.sdevo09.learning.presentation.component.profile.component.accountidentity.AccountIdentity
import ru.sdevo09.learning.presentation.component.profile.component.accountidentity.AccountIdentityState
import ru.sdevo09.learning.presentation.model.LearningIntent
import ru.sdevo09.learning.presentation.model.LearningPage

@Composable
internal fun ProfileContent(state: ProfileContentState, onIntent: (LearningIntent) -> Unit, modifier: Modifier = Modifier) {
    val spacing = AshinaTheme.spacing
    val typography = AshinaTheme.typography
    val colors = AshinaTheme.colorScheme
    val stroke = AshinaTheme.stroke
    val shapes = AshinaTheme.shape
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
        AccountIdentity(state.identity)
        Text(stringResource(R.string.profile_academic), style = typography.title.emphasized, color = colors.text.primary)
        ProfileInfoRow(stringResource(R.string.profile_institute), state.institute, emphasized = true)
        ProfileInfoRow(stringResource(R.string.profile_program), state.program, emphasized = true)
        ProfileInfoRow(stringResource(R.string.profile_study_form), state.studyForm, emphasized = true)
        Box(Modifier.fillMaxWidth().height(3.dp), contentAlignment = Alignment.Center) {
            EditorActionSurface(Modifier.width(150.dp))
        }
        ProfileAction(stringResource(R.string.learning_performance), stringResource(R.string.profile_performance_hint),
            DesignR.drawable.ic_studyhub_check, showArrow = true, onIntent = { onIntent(LearningIntent.Open(LearningPage.Performance)) })
        ProfileAction(stringResource(R.string.learning_group), stringResource(R.string.profile_group_hint),
            DesignR.drawable.ic_studyhub_person, showArrow = false, onIntent = { onIntent(LearningIntent.Open(LearningPage.Group)) })
        Text(stringResource(R.string.profile_account), style = typography.title.emphasized, color = colors.text.primary)
        Column(Modifier.fillMaxWidth().border(stroke.small, colors.other.strongOutline, RoundedCornerShape(shapes.high))
            .padding(9.dp), verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
            ProfileInfoRow(stringResource(R.string.profile_email), state.email)
            ProfileInfoRow(stringResource(R.string.profile_group_label), state.group)
            ProfileInfoRow(stringResource(R.string.profile_role), stringResource(R.string.profile_student_role, state.course))
            Text(stringResource(R.string.profile_account_hint), style = typography.label.regular, color = colors.text.secondary)
        }
    }
}

@Preview(showBackground = true, widthDp = 350)
@Composable
private fun ProfileContentPreview() {
    AshinaTheme {
        ProfileContent(ProfileContentState(
            AccountIdentityState(stringResource(R.string.learning_preview_name), "", ""),
            null, null, null, null, stringResource(R.string.learning_preview_group), 3,
        ), {})
    }
}