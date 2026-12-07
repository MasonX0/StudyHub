// Назначение: Показывает данные аккаунта и действия обзора профиля.
package ru.sdevo09.profile.presentation.screen.overview.components.profilecontent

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
import ru.sdevo09.profile.R
import ru.sdevo09.profile.presentation.screen.overview.components.accountidentity.AccountIdentity
import ru.sdevo09.profile.presentation.screen.overview.components.profileaction.ProfileAction
import ru.sdevo09.profile.presentation.screen.overview.components.profileinforow.ProfileInfoRow
import ru.sdevo09.profile.presentation.screen.overview.model.AccountIdentityState
import ru.sdevo09.profile.presentation.screen.overview.model.ProfileContentState
import ru.sdevo09.profile.presentation.shared.model.ProfileIntent
import ru.sdevo09.profile.presentation.shared.model.ProfilePage

@Composable
internal fun AccountDetails(state: ProfileContentState, onIntent: (ProfileIntent) -> Unit, modifier: Modifier = Modifier) {
    val spacing = AshinaTheme.spacing
    val typography = AshinaTheme.typography
    val colors = AshinaTheme.colorScheme
    val stroke = AshinaTheme.stroke
    val shapes = AshinaTheme.shape
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
        val picker = androidx.activity.compose.rememberLauncherForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()
        ) { uri -> uri?.let { onIntent(ProfileIntent.ChangeAvatar(it.toString())) } }
        AccountIdentity(state.identity, onChangeAvatar = {
            picker.launch(androidx.activity.result.PickVisualMediaRequest(
                androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly))
        })
        Text(stringResource(R.string.profile_academic), style = typography.title.emphasized, color = colors.text.primary)
        ProfileInfoRow(stringResource(R.string.profile_institute), state.institute, emphasized = true)
        ProfileInfoRow(stringResource(R.string.profile_program), state.program, emphasized = true)
        ProfileInfoRow(stringResource(R.string.profile_study_form), state.studyForm, emphasized = true)
        Box(Modifier.fillMaxWidth().height(3.dp), contentAlignment = Alignment.Center) {
            EditorActionSurface(Modifier.width(150.dp))
        }
        ProfileAction(
            stringResource(R.string.profile_notes),          // добавьте строку
            stringResource(R.string.profile_notes_hint),     // добавьте строку
            DesignR.drawable.ic_studyhub_profile_menu_exact,              // добавьте иконку
            showArrow = true,
            onIntent = { onIntent(ProfileIntent.Navigation.OpenNotes) },
        )
        ProfileAction(
            stringResource(R.string.profile_performance),
            stringResource(R.string.profile_performance_hint),
            DesignR.drawable.ic_studyhub_check,
            showArrow = false,
            onIntent = { onIntent(ProfileIntent.Navigation.OpenPage(ProfilePage.Performance)) },
        )

        ProfileAction(
            stringResource(R.string.profile_group),
            stringResource(R.string.profile_group_hint),
            DesignR.drawable.ic_studyhub_person,
            showArrow = false,
            onIntent = { onIntent(ProfileIntent.Navigation.OpenPage(ProfilePage.Group)) },
        )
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
private fun AccountDetailsPreview() {
    AshinaTheme {
        AccountDetails(ProfileContentState(
            AccountIdentityState(stringResource(R.string.profile_preview_name), "", ""),
            null, null, null, null, stringResource(R.string.profile_preview_group), 3,
        ), {})
    }
}
