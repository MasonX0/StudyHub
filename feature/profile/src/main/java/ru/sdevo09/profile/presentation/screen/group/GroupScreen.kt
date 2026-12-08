// Назначение: Маршрут списка группы с общей моделью графа.
package ru.sdevo09.profile.presentation.screen.group

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import ru.sdevo09.profile.presentation.screen.group.components.groupmember.GroupMemberRow
import ru.sdevo09.profile.presentation.screen.group.model.GroupMemberRowState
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
fun GroupScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val content = state as? ProfileState.Content
    val send = viewModel::dispatch
    val header = ProfilePage.Group.toHeaderState(LocalContext.current.resources)
    LaunchedEffect(viewModel, content != null) {
        if (content != null) send(ProfileIntent.Navigation.LoadGroup)
    }
    Scaffold(
        containerColor = AshinaTheme.colorScheme.background.secondary,
        topBar = { ProfileHeader(header, onIntent = { onBack() }) },
    ) { innerPadding ->
        GroupContent(innerPadding, state, onRefresh = {
            send(if (content == null) ProfileIntent.Navigation.Retry else ProfileIntent.Navigation.RefreshGroup)
        })
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun GroupContent(innerPadding: PaddingValues, state: ProfileState, onRefresh: () -> Unit) {
    val content = state as? ProfileState.Content
    val loading = state == ProfileState.Loading || content?.groupLoad == ProfilePageLoad.Loading
    val spacing = AshinaTheme.spacing
    PullToRefreshBox(isRefreshing = loading, onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize().padding(innerPadding).consumeWindowInsets(innerPadding)) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(spacing.s500),
            verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
            when {
                loading -> item { ProfileLoadingContent() }
                content == null || content.groupLoad == ProfilePageLoad.Error -> item {
                    PrimaryButton(PrimaryButtonState(stringResource(R.string.profile_retry)), onIntent = onRefresh)
                }
                else -> {
                    item { Text(content.overview.profile.group, style = AshinaTheme.typography.title.emphasized) }
                    items(content.overview.classmates.orEmpty()) { member ->
                        GroupMemberRow(GroupMemberRowState(member.name, member.birthDate, member.role, member.avatarUrl))
                    }
                }
            }
        }
    }
}
