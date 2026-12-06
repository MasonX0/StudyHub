package ru.sdevo09.profile.presentation.screen

import ru.sdevo09.design_system.gesture.horizontalSwipe

import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.component.organism.notice.NoticeDialog
import ru.sdevo09.design_system.component.organism.notice.NoticeDialogState
import ru.sdevo09.design_system.R as StudyStrings

import androidx.compose.ui.res.stringResource

import ru.sdevo09.profile.R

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
import ru.sdevo09.profile.presentation.component.profilesidemenu.ProfileSideMenuIntent
import ru.sdevo09.profile.presentation.component.profilesidemenu.ProfileSideMenuState
import ru.sdevo09.profile.presentation.component.profilesidemenu.ProfileSideMenu
import ru.sdevo09.profile.presentation.model.ProfileEffect
import ru.sdevo09.profile.presentation.model.ProfileIntent
import ru.sdevo09.profile.presentation.model.ProfilePage

@Composable
internal fun ProfileEffectHandler(effects: Flow<ProfileEffect>, onIntent: (ProfileIntent) -> Unit,
    onNotes: () -> Unit, onSignOut: () -> Unit, onMock: (String) -> Unit, onMenuVisibility: (Boolean) -> Unit, profile: ru.sdevo09.profile.domain.model.Profile?, content: @Composable () -> Unit) {
    var menu by remember { mutableStateOf<ProfileSideMenuState?>(null) }
    var notice by remember { mutableStateOf<ProfileEffect.Notice?>(null) }
    EffectHandler(effects) { effect ->
        when (effect) {
            is ProfileEffect.ShowMenu -> menu = ProfileSideMenuState(effect.profileName, profile?.avatarUrl)
            ProfileEffect.DismissMenu -> { menu = null; notice = null }
            ProfileEffect.OpenNotes -> onNotes()
            ProfileEffect.SignOut -> onSignOut()
            is ProfileEffect.OpenPlaceholder -> onMock(effect.title)
            is ProfileEffect.Notice -> { menu = null; notice = effect }
        }
    }
    val drawer = rememberDrawerState(DrawerValue.Closed)

    DisposableEffect(drawer.currentValue) {
        onMenuVisibility(drawer.currentValue == DrawerValue.Open)
        onDispose { onMenuVisibility(false) }
    }
    LaunchedEffect(menu) {
        if (menu == null) drawer.close() else {
            drawer.open()
            snapshotFlow { drawer.currentValue }.collect { value ->
                if (value == DrawerValue.Closed) onIntent(ProfileIntent.Menu.DismissMenu)
            }
        }
    }
    ModalNavigationDrawer(drawerState = drawer, modifier = Modifier.horizontalSwipe(profile != null && !drawer.isOpen, edgeOnly = true) { onIntent(ProfileIntent.Menu.ShowMenu) }, gesturesEnabled = drawer.isOpen, drawerContent = {
        (profile?.let { ProfileSideMenuState(it.name, it.avatarUrl) } ?: menu)?.let { state ->
            androidx.compose.material3.ModalDrawerSheet(modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth(.84f)) {
                ProfileSideMenu(state, onIntent = { event ->
                    onIntent(
                        when (event) {
                            ProfileSideMenuIntent.Dismiss -> ProfileIntent.Menu.DismissMenu
                            ProfileSideMenuIntent.Profile -> ProfileIntent.Menu.DismissMenu
                            ProfileSideMenuIntent.SignOut -> ProfileIntent.Navigation.SignOut
                            ProfileSideMenuIntent.Settings -> ProfileIntent.Navigation.OpenPage(ProfilePage.Settings)
                            ProfileSideMenuIntent.Feedback -> ProfileIntent.Menu.ShowFeedback
                            ProfileSideMenuIntent.Information -> ProfileIntent.Menu.ShowInformation
                        }
                    )
                })
            }
        }
    }, content = content)
    LaunchedEffect(drawer.currentValue) {
        if (drawer.currentValue == DrawerValue.Open && menu == null) onIntent(ProfileIntent.Menu.ShowMenu)
    }
    BackHandler(drawer.isOpen) { onIntent(ProfileIntent.Menu.DismissMenu) }
    notice?.let { value ->
        val dismiss = { onIntent(ProfileIntent.Menu.DismissMenu) }
        if (value.title == R.string.profile_feedback) {
            val context = LocalContext.current
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val copyLabel = stringResource(R.string.profile_copy_username)
            AlertDialog(onDismissRequest = dismiss, title = { Text(stringResource(value.title)) },
                confirmButton = { TextButton(onClick = dismiss) { Text(stringResource(R.string.profile_ok)) } },
                text = { Column {
                val contacts = listOf(R.string.profile_backend to "@quandale7dingle", R.string.profile_frontend to "@masonrb")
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
                stringResource(R.string.profile_ok)), onIntent = dismiss)
        }
    }
}
