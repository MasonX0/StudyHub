package ru.sdevo09.learning.presentation.viewmodel

import ru.sdevo09.learning.R

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import ru.sdevo09.learning.presentation.model.LearningEffect
import ru.sdevo09.learning.domain.model.Learning
import ru.sdevo09.learning.presentation.model.LearningPageLoad
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.sdevo09.learning.domain.repository.LearningRepository
import ru.sdevo09.learning.presentation.model.LearningIntent
import ru.sdevo09.learning.presentation.model.LearningPage
import ru.sdevo09.learning.presentation.model.LearningState

class LearningViewModel(private val repository: LearningRepository) : ViewModel() {
    private val state = MutableStateFlow<LearningState>(LearningState.Loading)
    val uiState = state.asStateFlow()
    private val effectChannel = Channel<LearningEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()
    private var pageJob: Job? = null
    init { load() }

    fun dispatch(intent: LearningIntent) {
        val content = state.value as? LearningState.Content
        when (intent) {
            LearningIntent.Retry -> when {
                state.value == LearningState.Error -> load()
                content?.pageLoad == LearningPageLoad.Error -> loadPage(content)
                else -> Unit
            }
            LearningIntent.Back -> content?.let {
                pageJob?.cancel()
                state.value = it.copy(pageLoad = LearningPageLoad.Ready, pages = it.pages.dropLast(1).ifEmpty {
                    listOf(LearningPage.Home)
                })
            }
            LearningIntent.ShowMenu -> if (content?.pageLoad == LearningPageLoad.Ready) {
                effectChannel.trySend(LearningEffect.ShowMenu(content.learning.profile.name))
            }
            LearningIntent.ShowFeedback -> effectChannel.trySend(
                LearningEffect.Notice(R.string.learning_feedback, R.string.learning_contacts))
            LearningIntent.ShowInformation -> effectChannel.trySend(
                LearningEffect.Notice(R.string.learning_about, R.string.learning_about_message))
            LearningIntent.DismissMenu -> effectChannel.trySend(LearningEffect.DismissMenu)
            LearningIntent.OpenNotes -> effectChannel.trySend(LearningEffect.OpenNotes)
            LearningIntent.SignOut -> {
                effectChannel.trySend(LearningEffect.DismissMenu)
                effectChannel.trySend(LearningEffect.SignOut)
            }
            is LearningIntent.Placeholder -> {
                effectChannel.trySend(LearningEffect.DismissMenu)
                effectChannel.trySend(LearningEffect.OpenPlaceholder(intent.title))
            }
            is LearningIntent.Open -> content?.let {
                effectChannel.trySend(LearningEffect.DismissMenu)
                loadPage(it.copy(pages = it.pages + intent.page, courseId = intent.courseId))
            }
        }
    }
    fun refresh() {
        val current = state.value as? LearningState.Content ?: return
        if (current.pageLoad == LearningPageLoad.Loading) return
        pageJob?.cancel()
        state.value = current.copy(pageLoad = LearningPageLoad.Loading)
        pageJob = viewModelScope.launch {
            try {
                val learning = Learning(repository.profile())
                val page = current.pages.last()
                val updated = when (page) {
                    LearningPage.Group -> learning.copy(classmates = repository.group())
                    LearningPage.Course, LearningPage.Materials, LearningPage.Courses -> learning.copy(courses = repository.courses())
                    else -> learning
                }
                state.value = current.copy(learning = updated, pageLoad = LearningPageLoad.Ready)
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { state.value = current.copy(pageLoad = LearningPageLoad.Error) }
        }
    }

    private fun loadPage(content: LearningState.Content) {
        pageJob?.cancel()
        val page = content.pages.last()
        val shouldLoadGroup = page == LearningPage.Group && content.learning.classmates == null
        val shouldLoadCourses = page in setOf(LearningPage.Courses, LearningPage.Materials, LearningPage.Course) &&
            content.learning.courses == null
        if (!shouldLoadGroup && !shouldLoadCourses) {
            state.value = content.copy(pageLoad = LearningPageLoad.Ready)
            return
        }
        state.value = content.copy(pageLoad = LearningPageLoad.Loading)
        pageJob = viewModelScope.launch {
            state.value = try {
                val data = if (shouldLoadGroup) content.learning.copy(classmates = repository.group())
                    else content.learning.copy(courses = repository.courses())
                content.copy(learning = data, pageLoad = LearningPageLoad.Ready)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                content.copy(pageLoad = LearningPageLoad.Error)
            }
        }
    }

    private fun load() {
        state.value = LearningState.Loading
        viewModelScope.launch {
            state.value = try {
                LearningState.Content(Learning(repository.profile()))
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                LearningState.Error
            }
        }
    }
}
