// Назначение: Маршрут успеваемости с общей моделью графа.
package ru.sdevo09.profile.presentation.screen.performance

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.NumberFormat
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as DesignR
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.profile.R
import ru.sdevo09.profile.domain.model.AcademicPerformance
import ru.sdevo09.profile.presentation.screen.performance.components.featurerow.FeatureRow
import ru.sdevo09.profile.presentation.screen.performance.components.gradesummary.GradeSummary
import ru.sdevo09.profile.presentation.screen.performance.model.FeatureRowState
import ru.sdevo09.profile.presentation.screen.performance.model.GradeSummaryState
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
fun PerformanceScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val content = state as? ProfileState.Content
    val send = viewModel::dispatch
    val header = ProfilePage.Performance.toHeaderState(LocalContext.current.resources)
    Scaffold(
        containerColor = AshinaTheme.colorScheme.background.secondary,
        topBar = { ProfileHeader(header, onIntent = { onBack() }) },
    ) { innerPadding ->
        PerformanceContent(innerPadding, state, onRefresh = {
            send(if (content == null) ProfileIntent.Navigation.Retry else ProfileIntent.Navigation.Refresh)
        })
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun PerformanceContent(innerPadding: PaddingValues, state: ProfileState, onRefresh: () -> Unit) {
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

                else -> PerformanceBody(content.overview.profile.academicPerformance.lastOrNull())
            }
        }
    }
}

@Composable
private fun PerformanceBody(grade: AcademicPerformance?) {
    Column(verticalArrangement = Arrangement.spacedBy(AshinaTheme.spacing.s300)) {
        grade?.let {
            GradeSummary(GradeSummaryState(NumberFormat.getNumberInstance().format(it.score),
                stringResource(R.string.profile_grade_completed, it.completed)))
        }
        Text(stringResource(R.string.profile_by_subject), style = AshinaTheme.typography.title.emphasized,
            color = AshinaTheme.colorScheme.text.primary)
        grade?.disciplines.orEmpty().forEach { subject ->
            FeatureRow(FeatureRowState(subject, enabled = false, icon = DesignR.drawable.ic_studyhub_check), onIntent = {})
        }
    }
}
