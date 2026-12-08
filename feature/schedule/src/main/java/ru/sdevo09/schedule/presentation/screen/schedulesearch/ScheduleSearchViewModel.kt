// Назначение: Хранит запрос поиска и отменяет устаревшие обращения к справочнику групп.
package ru.sdevo09.schedule.presentation.screen.schedulesearch

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import ru.sdevo09.schedule.domain.repository.ScheduleRepository
import ru.sdevo09.schedule.presentation.screen.schedulesearch.model.ScheduleSearchEffect
import ru.sdevo09.schedule.presentation.screen.schedulesearch.model.ScheduleSearchState
import ru.sdevo09.schedule.presentation.shared.model.GroupSearchStatus
import ru.sdevo09.schedule.presentation.shared.model.ScheduleIntent

class ScheduleSearchViewModel(private val repository: ScheduleRepository, private val saved: SavedStateHandle) : ViewModel() {
    private val state = MutableStateFlow(ScheduleSearchState(saved["query"] ?: ""))
    val uiState = state.asStateFlow()
    private val events = Channel<ScheduleSearchEffect>(Channel.BUFFERED)
    val effects = events.receiveAsFlow()
    private var job: Job? = null

    init { search(state.value.query) }

    fun dispatch(intent: ScheduleIntent) {
        when (intent) {
            is ScheduleIntent.Tools.Search -> search(intent.query)
            ScheduleIntent.Tools.ToggleTools -> events.trySend(ScheduleSearchEffect.Back)
            is ScheduleIntent.Tools.FindGroup, is ScheduleIntent.Lesson.OpenLesson,
            is ScheduleIntent.Lesson.CheckInDemo -> events.trySend(ScheduleSearchEffect.Select(intent))
            else -> Unit
        }
    }

    private fun search(query: String) {
        job?.cancel()
        saved["query"] = query
        state.value = ScheduleSearchState(query)
        if (query.isBlank()) return
        state.value = ScheduleSearchState(query, status = GroupSearchStatus.Loading)
        job = viewModelScope.launch {
            delay(250)
            state.value = try {
                ScheduleSearchState(query, repository.searchGroups(query.trim()), GroupSearchStatus.Complete)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                ScheduleSearchState(query, status = GroupSearchStatus.Failed)
            }
        }
    }
}
