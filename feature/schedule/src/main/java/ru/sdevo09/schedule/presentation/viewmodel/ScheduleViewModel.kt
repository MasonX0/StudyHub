package ru.sdevo09.schedule.presentation.viewmodel

import ru.sdevo09.schedule.presentation.model.GroupSearchStatus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import ru.sdevo09.schedule.domain.repository.ScheduleRepository
import ru.sdevo09.schedule.domain.repository.LessonNotesReader
import ru.sdevo09.schedule.presentation.model.LessonDetailsState
import ru.sdevo09.schedule.presentation.model.LessonSubgroupUi
import ru.sdevo09.schedule.presentation.model.ScheduleLessons
import ru.sdevo09.schedule.presentation.model.ScheduleItemState
import ru.sdevo09.schedule.presentation.model.ScheduleToolsMode

/** Загружает расписание выбранной группы и даты, обрабатывает поиск и выбор занятия. */
class ScheduleViewModel(
    private val scheduleRepository: ScheduleRepository,
    private val userId: String,
    private val lessonNotes: LessonNotesReader,
) : ViewModel() {
    private val state = MutableStateFlow<ScheduleItemState>(ScheduleItemState.Loading)
    val schedule = state.asStateFlow()
    private val tools = MutableStateFlow(ScheduleToolsMode.Closed)
    val toolsMode = tools.asStateFlow()
    private val effectChannel = Channel<ScheduleEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()
    private var detailsJob: Job? = null
    private var scheduleJob: Job? = null
    private var groupName: String? = null
    private var date: LocalDate? = null

    init {
        loadSchedule()
        viewModelScope.launch {
            while (true) {
                delay(15_000)
                updateContent { it.withActiveLesson() }
            }
        }
    }

    fun dispatch(intent: ScheduleIntent) {
        when (intent) {
            is ScheduleIntent.Calendar -> handleCalendar(intent)
            is ScheduleIntent.Tools -> handleTools(intent)
            is ScheduleIntent.Lesson -> handleLesson(intent)
        }
    }

    private fun handleCalendar(intent: ScheduleIntent.Calendar) {
        when (intent) {
            ScheduleIntent.Calendar.CycleDemoActiveLesson -> updateContent { content ->
                if (!content.isOwnGroup) content else {
                    val lessons = content.schedule.distinctBy { listOf(it.date, it.dayOfWeek, it.time, it.discipline, it.type) }
                    val current = lessons.indexOfFirst { it.id == content.demoActiveLessonId }
                    content.copy(demoActiveLessonId = lessons.getOrNull(current + 1)?.id).withActiveLesson()
                }
            }
            is ScheduleIntent.Calendar.SelectDate -> {
                date = intent.date
                loadSchedule()
            }
            ScheduleIntent.Calendar.Retry -> if (state.value != ScheduleItemState.Loading) loadSchedule()
            is ScheduleIntent.Calendar.SelectDay -> {
                val today = LocalDate.now()
                date = intent.day?.let { today.plusDays((it.value - today.dayOfWeek.value).toLong()) }
                loadSchedule()
            }
        }
    }

    private var groupSearchJob: Job? = null

    /** Debounces directory lookups and discards superseded results. */
    private fun searchGroups(query: String) {
        groupSearchJob?.cancel()
        val status = if (query.isBlank()) GroupSearchStatus.Idle else GroupSearchStatus.Loading
        updateContent { it.copy(query = query, groupSuggestions = emptyList(), groupSearchStatus = status) }
        if (query.isBlank()) return
        groupSearchJob = viewModelScope.launch {
            delay(250)
            val matches = try {
                scheduleRepository.searchGroups(query.trim())
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                updateContent { if (it.query == query) it.copy(groupSearchStatus = GroupSearchStatus.Failed) else it }
                return@launch
            }
            updateContent {
                if (it.query == query) it.copy(groupSuggestions = matches, groupSearchStatus = GroupSearchStatus.Complete) else it
            }
        }
    }

    private fun handleTools(intent: ScheduleIntent.Tools) {
        when (intent) {
            ScheduleIntent.Tools.CreateNote -> {
                tools.value = ScheduleToolsMode.Closed
                effectChannel.trySend(ScheduleEffect.OpenNoteEditor(null))
            }
            ScheduleIntent.Tools.ShowChanges -> {
                val changes = (state.value as? ScheduleItemState.ScheduleContent)?.changeSummaries.orEmpty()
                if (changes.isNotEmpty()) effectChannel.trySend(ScheduleEffect.ShowChanges(changes))
            }
            ScheduleIntent.Tools.ToggleTools -> {
                tools.value = if (tools.value == ScheduleToolsMode.Closed) ScheduleToolsMode.Expanded else ScheduleToolsMode.Closed
                searchGroups("")
            }
            ScheduleIntent.Tools.ShowSearch -> tools.value = ScheduleToolsMode.Search
            ScheduleIntent.Tools.ShowDates -> {
                tools.value = ScheduleToolsMode.Dates
                searchGroups("")
            }
            is ScheduleIntent.Tools.Search -> searchGroups(intent.query)
            is ScheduleIntent.Tools.FindGroup -> if (intent.groupName.isNotBlank()) {
                tools.value = ScheduleToolsMode.Closed
                groupName = intent.groupName.trim()
                loadSchedule()
            }
            ScheduleIntent.Tools.OpenOwnGroup -> {
                groupName = null
                date = null
                loadSchedule()
            }
        }
    }

    private fun handleLesson(intent: ScheduleIntent.Lesson) {
        when (intent) {
            is ScheduleIntent.Lesson.OpenLesson -> {
                selectLesson(intent.id)
                effectChannel.trySend(ScheduleEffect.ShowLessonDetails(intent.id))
            }
            is ScheduleIntent.Lesson.OpenTeacher -> {
                selectLesson(null)
                effectChannel.trySend(ScheduleEffect.DismissLessonDetails)
                effectChannel.trySend(ScheduleEffect.OpenTeacher(intent.name))
            }
            is ScheduleIntent.Lesson.OpenLessonNote -> {
                val current = state.value as? ScheduleItemState.ScheduleContent ?: return
                val details = current.lessonDetails as? LessonDetailsState.Content ?: return
                if (!current.isOwnGroup || details.notes.none { it.id == intent.noteId }) return
                selectLesson(null)
                effectChannel.trySend(ScheduleEffect.DismissLessonDetails)
                effectChannel.trySend(ScheduleEffect.OpenLessonNote(intent.noteId))
            }
            is ScheduleIntent.Lesson.CheckInDemo -> updateContent { content ->
                if (!content.isOwnGroup) content else content.copy(lessons = ScheduleLessons(content.schedule.map { lesson ->
                    if (lesson.id == intent.id && lesson.checkedIn == ru.sdevo09.schedule.domain.model.CheckedIn.NEED_TO_CHECK) {
                        lesson.copy(checkedIn = ru.sdevo09.schedule.domain.model.CheckedIn.CHECKED_IN)
                    } else lesson
                }))
            }
            is ScheduleIntent.Lesson.RetryLesson -> selectLesson(intent.id)
            is ScheduleIntent.Lesson.AddNote -> {
                val current = state.value as? ScheduleItemState.ScheduleContent ?: return
                if (!current.isOwnGroup || current.selectedLessonId != intent.id ||
                    current.lessonDetails !is LessonDetailsState.Content) return
                selectLesson(null)
                effectChannel.trySend(ScheduleEffect.DismissLessonDetails)
                effectChannel.trySend(ScheduleEffect.OpenNoteEditor(intent.id))
            }
            ScheduleIntent.Lesson.CloseLesson -> {
                selectLesson(null)
                effectChannel.trySend(ScheduleEffect.DismissLessonDetails)
            }
        }
    }

    private fun updateContent(transform: (ScheduleItemState.ScheduleContent) -> ScheduleItemState.ScheduleContent) {
        state.update { current -> if (current is ScheduleItemState.ScheduleContent) transform(current) else current }
    }

    private fun ScheduleItemState.ScheduleContent.withActiveLesson(): ScheduleItemState.ScheduleContent =
        copy(activeLessonId = if (isOwnGroup) {
            demoActiveLessonId ?: schedule.activeLessonId(LocalDateTime.now(), selectedDate)
        } else null)

    private fun selectLesson(id: String?) {
        detailsJob?.cancel()
        updateContent {
            it.copy(selectedLessonId = id, lessonDetails = id?.let { LessonDetailsState.Loading })
        }
        if (id == null) return
        val ownGroup = (state.value as? ScheduleItemState.ScheduleContent)?.isOwnGroup == true
        detailsJob = viewModelScope.launch {
            val details = try {
                val result = withTimeout(10_000) { scheduleRepository.getLessonDetails(id) }
                LessonDetailsState.Content(result.subgroups.map { LessonSubgroupUi(it.number, it.teacher, it.room) })
            } catch (_: TimeoutCancellationException) {
                LessonDetailsState.Error
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                LessonDetailsState.Error
            }
            updateContent { if (it.selectedLessonId == id) it.copy(lessonDetails = details) else it }
            if (details is LessonDetailsState.Content && ownGroup) {
                val withNotes = try {
                    val notes = withTimeout(10_000) { lessonNotes.listForLesson(id) }
                    details.copy(notes = notes)
                } catch (_: TimeoutCancellationException) {
                    details.copy(notesFailed = true)
                } catch (exception: CancellationException) {
                    throw exception
                } catch (_: Exception) {
                    details.copy(notesFailed = true)
                }
                updateContent { if (it.selectedLessonId == id) it.copy(lessonDetails = withNotes) else it }
            }
        }
    }

    private fun loadSchedule() {
        scheduleJob?.cancel()
        detailsJob?.cancel()
        val requestedGroup = groupName
        val requestedDate = date
        state.value = ScheduleItemState.Loading
        scheduleJob = viewModelScope.launch {
            state.value = try {
                val result = withTimeout(10_000) {
                    if (requestedGroup == null) scheduleRepository.getSchedule(userId, requestedDate)
                    else scheduleRepository.getGroupSchedule(requestedGroup, requestedDate)
                }
                ScheduleItemState.ScheduleContent(
                    groupId = result.groupId,
                    weekNumber = result.weekNumber,
                    title = result.title,
                    lessons = ScheduleLessons(result.schedule.map { it.toUiModel() }),
                    selectedDate = requestedDate,
                    selectedDay = requestedDate?.dayOfWeek,
                    isOwnGroup = requestedGroup == null,
                    changesById = result.changes.associate { it.id to it.summary },
                    changeSummaries = if (requestedGroup == null) {
                        val now = System.currentTimeMillis()
                        result.changes.filter { it.changedAt in (now - 7 * 86_400_000L)..now }
                            .sortedByDescending { it.changedAt }.map { it.summary }
                    } else emptyList(),
                ).withActiveLesson()
            } catch (_: TimeoutCancellationException) {
                ScheduleItemState.Error(isOwnGroup = requestedGroup == null)   // ← вот так
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                ScheduleItemState.Error(isOwnGroup = requestedGroup == null)   // ← и так
            }
        }
    }
}
