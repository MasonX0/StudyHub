package ru.sdevo09.profile.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.design_system.component.organism.navigation.ScreenSlide
import ru.sdevo09.profile.R
import ru.sdevo09.profile.presentation.component.profilepagecontent.ProfilePageContent
import ru.sdevo09.profile.presentation.component.profileheader.ProfileHeader
import ru.sdevo09.profile.presentation.component.profileheader.ProfileHeaderState
import ru.sdevo09.profile.presentation.component.profileloadingcontent.ProfileLoadingContent
import ru.sdevo09.profile.presentation.component.profilepagecontent.toHeaderState
import ru.sdevo09.profile.presentation.model.ProfileIntent
import ru.sdevo09.profile.presentation.model.ProfilePage
import ru.sdevo09.profile.presentation.model.ProfileState
import ru.sdevo09.profile.presentation.viewmodel.ProfileViewModel

/** Displays the profile and its drawer, settings and notebook entry. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onNotes: () -> Unit,
    onSignOut: () -> Unit,
    onMock: (String) -> Unit,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onMenuVisibility: (Boolean) -> Unit = {},
) {
    val themeTypography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val resources = LocalContext.current.resources

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val current = state
    val send = viewModel::dispatch

    val content = current as? ProfileState.Content
    val isProfile = content?.pages?.lastOrNull() == ProfilePage.Profile

    val header = remember(current, resources) {
        when (current) {
            ProfileState.Loading -> ProfileHeaderState(title = "", action = ProfileIntent.Navigation.Back, isMenu = false)
            ProfileState.Error -> ProfileHeaderState(title = "", action = ProfileIntent.Navigation.Back, isMenu = false)
            is ProfileState.Content -> current.toHeaderState(resources)
        }
    }

    ProfileEffectHandler(viewModel.effects, send, onNotes, onSignOut, onMock, onMenuVisibility, content?.overview?.profile?.takeIf { isProfile }) {
        androidx.compose.material3.pulltorefresh.PullToRefreshBox(isRefreshing = current == ProfileState.Loading || content?.pageLoad == ru.sdevo09.profile.presentation.model.ProfilePageLoad.Loading, onRefresh = { viewModel.refresh() }) {
            Scaffold(containerColor = colors.background.secondary,
                topBar = { ProfileHeader(header, onIntent = send) },
            ) { innerPadding ->
                Column(
                    Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            start = spacing.s500,
                            top = if (current is ProfileState.Content) spacing.s0 else spacing.s500,
                            end = spacing.s500,
                            bottom = spacing.s1200 + spacing.s1000,
                        ),
                    verticalArrangement = Arrangement.spacedBy(spacing.s300),
                ) {
                    when (current) {
                        ProfileState.Loading -> {
                            Text(stringResource(R.string.profile_title), style = themeTypography.headline.emphasized, color = colors.text.primary)
                            ProfileLoadingContent()
                        }
                        ProfileState.Error -> {
                            Text(stringResource(R.string.profile_error), color = colors.text.primary, style = themeTypography.body.regular)
                            PrimaryButton(
                                PrimaryButtonState(stringResource(R.string.profile_retry)),
                                onIntent = { send(ProfileIntent.Navigation.Retry) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        is ProfileState.Content -> ScreenSlide(
                            current,
                            depth = { it.pages.size },
                            screenKey = { it.pages.last() },
                            modifier = Modifier.fillMaxWidth(),
                        ) { page ->
                            val topPadding = if (page.pages.last() == ProfilePage.Profile) spacing.s0 else spacing.s500
                            Box(Modifier.padding(top = topPadding)) {
                                ProfilePageContent(page, send, darkTheme, onThemeChange)
                            }
                        }
                    }
                }
            }
    }
    }
}