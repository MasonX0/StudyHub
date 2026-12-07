// Назначение: Загружает данные профиля и состав группы для общей модели графа.
package ru.sdevo09.profile.presentation.shared

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import ru.sdevo09.profile.R
import ru.sdevo09.profile.domain.model.ProfileOverview
import ru.sdevo09.profile.domain.repository.ProfileRepository
import ru.sdevo09.profile.presentation.shared.model.ProfileEffect
import ru.sdevo09.profile.presentation.shared.model.ProfileIntent
import ru.sdevo09.profile.presentation.shared.model.ProfilePageLoad
import ru.sdevo09.profile.presentation.shared.model.ProfileState

/** Загружает страницы профиля и обрабатывает действия бокового меню. */
class ProfileViewModel(private val repository: ProfileRepository) : ViewModel() {
    private val state = MutableStateFlow<ProfileState>(ProfileState.Loading)
    val uiState = state.asStateFlow()
    private val effectChannel = Channel<ProfileEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()
    private var avatarUpload: Job? = null
    private var pageJob: Job? = null
    init { load() }

    fun dispatch(intent: ProfileIntent) {
        val content = state.value as? ProfileState.Content
        when (intent) {
            is ProfileIntent.ChangeAvatar -> if (content != null && avatarUpload?.isActive != true) {
                avatarUpload = viewModelScope.launch {
                    try {
                        repository.changeAvatar(intent.uri)
                        val updated = repository.profile()
                        val latest = state.value as? ProfileState.Content ?: return@launch
                        state.value = latest.copy(overview = latest.overview.copy(profile = updated))
                    } catch (cancelled: CancellationException) { throw cancelled }
                    catch (_: Exception) { effectChannel.trySend(ProfileEffect.Notice(R.string.profile_title, R.string.profile_avatar_failed)) }
                }
            }
            is ProfileIntent.Navigation -> handleNavigation(intent, content)
            is ProfileIntent.Menu -> handleMenu(intent, content)
        }
    }

    private fun handleNavigation(intent: ProfileIntent.Navigation, content: ProfileState.Content?) {
        when (intent) {
            ProfileIntent.Navigation.Retry -> when {
                state.value == ProfileState.Error -> load()
                content?.pageLoad == ProfilePageLoad.Error -> refresh()
                else -> Unit
            }
            ProfileIntent.Navigation.Back -> effectChannel.trySend(ProfileEffect.NavigateBack)
            ProfileIntent.Navigation.Refresh -> refresh()
            ProfileIntent.Navigation.LoadGroup -> if (content?.overview?.classmates == null) loadGroup()
            ProfileIntent.Navigation.RefreshGroup -> loadGroup()
            ProfileIntent.Navigation.OpenNotes -> effectChannel.trySend(ProfileEffect.OpenNotes)
            ProfileIntent.Navigation.SignOut -> {
                effectChannel.trySend(ProfileEffect.DismissMenu)
                effectChannel.trySend(ProfileEffect.SignOut)
            }
            is ProfileIntent.Navigation.OpenPlaceholder -> {
                effectChannel.trySend(ProfileEffect.DismissMenu)
                effectChannel.trySend(ProfileEffect.OpenPlaceholder(intent.title))
            }
            is ProfileIntent.Navigation.OpenPage -> content?.let {
                effectChannel.trySend(ProfileEffect.DismissMenu)
                effectChannel.trySend(ProfileEffect.Navigate(intent.page))
            }
        }
    }

    private fun handleMenu(intent: ProfileIntent.Menu, content: ProfileState.Content?) {
        when (intent) {
            ProfileIntent.Menu.ShowMenu -> if (content?.pageLoad == ProfilePageLoad.Ready) {
                effectChannel.trySend(ProfileEffect.ShowMenu(content.overview.profile.name))
            }
            ProfileIntent.Menu.ShowFeedback -> effectChannel.trySend(
                ProfileEffect.Notice(R.string.profile_feedback, R.string.profile_contacts))
            ProfileIntent.Menu.ShowInformation -> effectChannel.trySend(
                ProfileEffect.Notice(R.string.profile_about, R.string.profile_about_message))
            ProfileIntent.Menu.DismissMenu -> effectChannel.trySend(ProfileEffect.DismissMenu)
        }
    }
    private fun refresh() {
        val current = state.value as? ProfileState.Content ?: return
        if (current.pageLoad == ProfilePageLoad.Loading) return
        pageJob?.cancel()
        state.value = current.copy(pageLoad = ProfilePageLoad.Loading)
        pageJob = viewModelScope.launch {
            try {
                val profile = repository.profile()
                val latest = state.value as? ProfileState.Content ?: return@launch
                state.value = latest.copy(overview = latest.overview.copy(profile = profile), pageLoad = ProfilePageLoad.Ready)
            } catch (error: CancellationException) { throw error }
            catch (_: Exception) {
                val latest = state.value as? ProfileState.Content ?: return@launch
                state.value = latest.copy(pageLoad = ProfilePageLoad.Error)
            }
        }
    }

    private fun loadGroup() {
        val content = state.value as? ProfileState.Content ?: return
        if (content.groupLoad == ProfilePageLoad.Loading) return
        state.value = content.copy(groupLoad = ProfilePageLoad.Loading)
        viewModelScope.launch {
            try {
                val members = repository.group()
                val latest = state.value as? ProfileState.Content ?: return@launch
                state.value = latest.copy(overview = latest.overview.copy(classmates = members), groupLoad = ProfilePageLoad.Ready)
            } catch (error: CancellationException) { throw error }
            catch (_: Exception) {
                val latest = state.value as? ProfileState.Content ?: return@launch
                state.value = latest.copy(groupLoad = ProfilePageLoad.Error)
            }
        }
    }

    private fun load() {
        state.value = ProfileState.Loading
        viewModelScope.launch {
            state.value = try {
                ProfileState.Content(ProfileOverview(repository.profile()))
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                ProfileState.Error
            }
        }
    }
}
