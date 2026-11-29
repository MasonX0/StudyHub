package ru.sdevo09.learning.presentation.screen

import androidx.compose.ui.res.stringResource

import ru.sdevo09.learning.R

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.design_system.component.organism.navigation.ScreenSlide
import ru.sdevo09.learning.presentation.component.LearningHomeSkeleton
import ru.sdevo09.learning.presentation.component.LearningContent
import ru.sdevo09.learning.presentation.component.LearningEffectHandler
import ru.sdevo09.learning.presentation.model.LearningIntent
import ru.sdevo09.learning.presentation.model.LearningState
import ru.sdevo09.learning.presentation.viewmodel.LearningViewModel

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
    val shapes = AshinaTheme.shape
    val themeTypography = AshinaTheme.typography
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val current = state
    val isProfile = (current as? LearningState.Content)?.pages?.lastOrNull() == ru.sdevo09.learning.presentation.model.LearningPage.Profile
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val send = viewModel::dispatch
    LearningEffectHandler(viewModel.effects, send, onNotes, onSignOut, onMock, onMenuVisibility) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = spacing.s500, top = if (isProfile) spacing.s0 else spacing.s500, end = spacing.s500, bottom = if (isProfile) spacing.s300 else spacing.s1200 + spacing.s1000),
        verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
        when (current) {
            LearningState.Loading -> {
                Text(stringResource(R.string.learning_title), style = themeTypography.headline.emphasized, color = colors.text.primary)
                LearningHomeSkeleton()
            }
            LearningState.Error -> {
                Text(stringResource(R.string.learning_error), color = colors.text.primary, style = themeTypography.body.regular)
                PrimaryButton(PrimaryButtonState(stringResource(R.string.learning_retry)), onIntent = { send(LearningIntent.Retry) },
                    modifier = Modifier.fillMaxWidth())
            }
            is LearningState.Content -> ScreenSlide(current, depth = { it.pages.size }, screenKey = { it.pages.last() },
                modifier = Modifier.fillMaxWidth()) { page -> LearningContent(page, send, darkTheme, onThemeChange) }
        }
    }
    }
}
