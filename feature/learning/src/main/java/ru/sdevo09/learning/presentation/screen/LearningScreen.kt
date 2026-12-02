package ru.sdevo09.learning.presentation.screen

import androidx.compose.foundation.layout.Arrangement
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
import ru.sdevo09.learning.R
import ru.sdevo09.learning.presentation.component.LearningContent
import ru.sdevo09.learning.presentation.component.LearningHeader
import ru.sdevo09.learning.presentation.component.LearningHeaderState
import ru.sdevo09.learning.presentation.component.LearningHomeSkeleton
import ru.sdevo09.learning.presentation.component.toHeaderState
import ru.sdevo09.learning.presentation.model.LearningIntent
import ru.sdevo09.learning.presentation.model.LearningPage
import ru.sdevo09.learning.presentation.model.LearningState
import ru.sdevo09.learning.presentation.viewmodel.LearningViewModel

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun LearningScreen(
    viewModel: LearningViewModel,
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

    val content = current as? LearningState.Content
    val isProfile = content?.pages?.lastOrNull() == LearningPage.Profile

    val header = remember(current, resources) {
        when (current) {
            LearningState.Loading -> LearningHeaderState(title = "", action = LearningIntent.Back, isMenu = false)
            LearningState.Error -> LearningHeaderState(title = "", action = LearningIntent.Back, isMenu = false)
            is LearningState.Content -> current.toHeaderState(resources)
        }
    }

    LearningEffectHandler(viewModel.effects, send, onNotes, onSignOut, onMock, onMenuVisibility) {
        androidx.compose.material3.pulltorefresh.PullToRefreshBox(isRefreshing = current == LearningState.Loading || content?.pageLoad == ru.sdevo09.learning.presentation.model.LearningPageLoad.Loading, onRefresh = { viewModel.refresh() }) {
            Scaffold(containerColor = colors.background.secondary,
                topBar = { LearningHeader(header, onIntent = send) },
            ) { innerPadding ->
                Column(
                    Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            start = spacing.s500,
                            top = if (isProfile) spacing.s0 else spacing.s500,
                            end = spacing.s500,
                            bottom = if (isProfile) spacing.s300 else spacing.s1200 + spacing.s1000,
                        ),
                    verticalArrangement = Arrangement.spacedBy(spacing.s300),
                ) {
                    when (current) {
                        LearningState.Loading -> {
                            Text(stringResource(R.string.learning_title), style = themeTypography.headline.emphasized, color = colors.text.primary)
                            LearningHomeSkeleton()
                        }
                        LearningState.Error -> {
                            Text(stringResource(R.string.learning_error), color = colors.text.primary, style = themeTypography.body.regular)
                            PrimaryButton(
                                PrimaryButtonState(stringResource(R.string.learning_retry)),
                                onIntent = { send(LearningIntent.Retry) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        is LearningState.Content -> ScreenSlide(
                            current,
                            depth = { it.pages.size },
                            screenKey = { it.pages.last() },
                            modifier = Modifier.fillMaxWidth(),
                        ) { page -> LearningContent(page, send, darkTheme, onThemeChange) }
                    }
                }
            }
    }
    }
}