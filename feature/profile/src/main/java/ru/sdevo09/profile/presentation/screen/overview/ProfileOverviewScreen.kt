// Назначение: Маршрут обзора профиля с общей моделью графа.
package ru.sdevo09.profile.presentation.screen.overview

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.profile.R
import ru.sdevo09.profile.domain.model.Profile
import ru.sdevo09.profile.presentation.screen.overview.components.profilecontent.AccountDetails
import ru.sdevo09.profile.presentation.screen.overview.model.AccountIdentityState
import ru.sdevo09.profile.presentation.screen.overview.model.ProfileContentState
import ru.sdevo09.profile.presentation.shared.*
import ru.sdevo09.profile.presentation.shared.ProfileViewModel
import ru.sdevo09.profile.presentation.shared.components.profileheader.ProfileHeader
import ru.sdevo09.profile.presentation.shared.components.profileloadingcontent.ProfileLoadingContent
import ru.sdevo09.profile.presentation.shared.model.ProfileIntent
import ru.sdevo09.profile.presentation.shared.model.ProfilePage
import ru.sdevo09.profile.presentation.shared.model.ProfilePageLoad
import ru.sdevo09.profile.presentation.shared.model.ProfileState
import ru.sdevo09.profile.presentation.shared.utils.toHeaderState

@Composable
fun ProfileOverviewScreen(
    viewModel: ProfileViewModel,
    onOpenPage: (ProfilePage) -> Unit,
    onBack: () -> Unit,
    onNotes: () -> Unit,
    onSignOut: () -> Unit,
    onMock: (String) -> Unit,
    onMenuVisibility: (Boolean) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val content = state as? ProfileState.Content
    val send = viewModel::dispatch
    val header = ProfilePage.Profile.toHeaderState(LocalContext.current.resources)
    ProfileEffectHandler(viewModel.effects, send, onOpenPage, onBack, onNotes, onSignOut, onMock,
        onMenuVisibility, content?.overview?.profile) {
        Scaffold(
            containerColor = AshinaTheme.colorScheme.background.secondary,
            topBar = { ProfileHeader(header, send) },
        ) { innerPadding ->
            ProfileOverviewContent(innerPadding, state, onRefresh = {
                send(if (content == null) ProfileIntent.Navigation.Retry else ProfileIntent.Navigation.Refresh)
            }, onIntent = send)
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun ProfileOverviewContent(innerPadding: PaddingValues, state: ProfileState, onRefresh: () -> Unit, onIntent: (ProfileIntent) -> Unit) {
    val content = state as? ProfileState.Content
    val loading = state == ProfileState.Loading || content?.pageLoad == ProfilePageLoad.Loading
    val spacing = AshinaTheme.spacing
    PullToRefreshBox(isRefreshing = loading, onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize().padding(innerPadding).consumeWindowInsets(innerPadding)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = spacing.s500)
            .padding(bottom = spacing.s1200 + spacing.s1000)) {
            when {
                loading -> ProfileLoadingContent()
                content == null || content.pageLoad == ProfilePageLoad.Error -> PrimaryButton(
                    PrimaryButtonState(stringResource(R.string.profile_retry)), onIntent = onRefresh)

                else -> ProfileOverviewBody(content.overview.profile, onIntent)
            }
        }
    }
}

@Composable
private fun ProfileOverviewBody(profile: Profile, onIntent: (ProfileIntent) -> Unit) {
    AccountDetails(
        ProfileContentState(
            AccountIdentityState(profile.name.replace(' ', '\n'),
                stringResource(R.string.profile_student_subtitle, profile.group, profile.course),
                "", avatarUrl = profile.avatarUrl),
            profile.institute, profile.program, profile.studyForm, profile.email, profile.group, profile.course,
        ),
        onIntent,
    )
}
