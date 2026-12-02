package ru.sdevo09.learning.presentation.screen
import ru.sdevo09.design_system.component.organism.notice.NoticeDialog
import ru.sdevo09.design_system.component.organism.notice.NoticeDialogState
import ru.sdevo09.design_system.R as StudyStrings

import androidx.compose.ui.res.stringResource

import ru.sdevo09.learning.R

import androidx.compose.runtime.*
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import androidx.compose.material3.Text
import androidx.compose.ui.platform.LocalContext
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import ru.sdevo09.design_system.AshinaTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.Column
import kotlinx.coroutines.flow.Flow
import ru.sdevo09.design_system.effect.EffectHandler
import ru.sdevo09.learning.presentation.component.LearningSideMenuIntent
import ru.sdevo09.learning.presentation.component.LearningSideMenuState
import ru.sdevo09.learning.presentation.component.learningsidemenu.LearningSideMenu
import ru.sdevo09.learning.presentation.model.LearningEffect
import ru.sdevo09.learning.presentation.model.LearningIntent
import ru.sdevo09.learning.presentation.model.LearningPage

@Composable
internal fun LearningEffectHandler(effects: Flow<LearningEffect>, onIntent: (LearningIntent) -> Unit,
    onNotes: () -> Unit, onSignOut: () -> Unit, onMock: (String) -> Unit, onMenuVisibility: (Boolean) -> Unit, content: @Composable () -> Unit) {
    var menu by remember { mutableStateOf<LearningSideMenuState?>(null) }
    var notice by remember { mutableStateOf<LearningEffect.Notice?>(null) }
    EffectHandler(effects) { effect ->
        when (effect) {
            is LearningEffect.ShowMenu -> menu = LearningSideMenuState(effect.profileName)
            LearningEffect.DismissMenu -> { menu = null; notice = null }
            LearningEffect.OpenNotes -> onNotes()
            LearningEffect.SignOut -> onSignOut()
            is LearningEffect.OpenPlaceholder -> onMock(effect.title)
            is LearningEffect.Notice -> { menu = null; notice = effect }
        }
    }
    val drawer = rememberDrawerState(DrawerValue.Closed)
    var lastMenu by remember { mutableStateOf<LearningSideMenuState?>(null) }
    DisposableEffect(menu) {
        onMenuVisibility(menu != null)
        onDispose { onMenuVisibility(false) }
    }
    LaunchedEffect(menu) {
        if (menu == null) drawer.close() else {
            lastMenu = menu
            drawer.open()
            snapshotFlow { drawer.currentValue }.collect { value ->
                if (value == DrawerValue.Closed) onIntent(LearningIntent.DismissMenu)
            }
        }
    }
    ModalNavigationDrawer(drawerState = drawer, gesturesEnabled = menu != null, drawerContent = {
        lastMenu?.let { state ->
            LearningSideMenu(state, onIntent = { event ->
                onIntent(
                    when (event) {
                        LearningSideMenuIntent.Dismiss -> LearningIntent.DismissMenu
                        LearningSideMenuIntent.Profile -> LearningIntent.Open(LearningPage.Profile)
                        LearningSideMenuIntent.SignOut -> LearningIntent.SignOut
                        LearningSideMenuIntent.Settings -> LearningIntent.Open(LearningPage.Settings)
                        LearningSideMenuIntent.Feedback -> LearningIntent.ShowFeedback
                        LearningSideMenuIntent.Information -> LearningIntent.ShowInformation
                    }
                )
            })
    }
    }, content = content)
    BackHandler(menu != null) { onIntent(LearningIntent.DismissMenu) }
    notice?.let { value ->
        val dismiss = { onIntent(LearningIntent.DismissMenu) }
        if (value.title == R.string.learning_feedback) {
            val context = LocalContext.current
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val copyLabel = stringResource(R.string.learning_copy_username)
            AlertDialog(onDismissRequest = dismiss, title = { Text(stringResource(value.title)) },
                confirmButton = { TextButton(onClick = dismiss) { Text(stringResource(R.string.learning_ok)) } },
                text = { Column {
                val contacts = listOf(R.string.learning_backend to "@quandale7dingle", R.string.learning_frontend to "@masonrb")
                contacts.forEach { (role, username) ->
                    val colors = AshinaTheme.colorScheme
                    val typography = AshinaTheme.typography
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(username, Modifier.weight(1f), style = typography.body.emphasized, color = colors.text.primary)
                        Text(stringResource(role), style = typography.label.regular, color = colors.text.secondary)
                        ActionIcon(ActionIconState(StudyStrings.drawable.ic_studyhub_copy, copyLabel),
                            onIntent = { clipboard.setPrimaryClip(ClipData.newPlainText(copyLabel, username)) })
                    }
                }
            } })
        } else {
            NoticeDialog(NoticeDialogState(stringResource(value.title), stringResource(value.message),
                stringResource(R.string.learning_ok)), onIntent = dismiss)
        }
    }
}
