package ru.sdevo09.learning.presentation.component

import android.content.res.Resources
import ru.sdevo09.learning.R
import java.text.NumberFormat
import ru.sdevo09.design_system.R as DesignR
import ru.sdevo09.learning.presentation.component.profile.component.accountidentity.AccountIdentityState
import ru.sdevo09.learning.presentation.component.profile.component.gradesummary.GradeSummaryState
import ru.sdevo09.learning.presentation.component.profile.component.groupmember.GroupMemberRowState
import ru.sdevo09.learning.presentation.model.LearningIntent
import ru.sdevo09.learning.presentation.model.LearningPage
import ru.sdevo09.learning.presentation.model.LearningPageLoad
import ru.sdevo09.learning.presentation.model.LearningState

internal data class LearningDisplayState(
    val title: String,
    val settings: Boolean = false,
    val topAction: LearningDisplayAction,
    val handleBack: Boolean,
    val load: LearningPageLoad,
    val hero: LearningHeroState? = null,
    val quickActions: List<LearningDisplayAction> = emptyList(),
    val section: String? = null,
    val profile: ProfileContentState? = null,
    val grade: GradeSummaryState? = null,
    val members: List<GroupMemberRowState> = emptyList(),
    val actions: List<LearningDisplayAction> = emptyList(),
)

internal data class LearningDisplayAction(
    val label: String,
    val intent: LearningIntent,
    val enabled: Boolean = true,
    val icon: Int? = null,
)

/** Заголовок и верхнее действие без построения всего display (для topBar). */
internal fun LearningState.Content.toHeaderState(resources: Resources): LearningHeaderState {
    val page = pages.last()
    val course = learning.courses.orEmpty().firstOrNull { it.id == courseId }
    val home = page == LearningPage.Home
    val title = if (page == LearningPage.Course) course?.title ?: resources.getString(page.title)
    else resources.getString(page.title)
    return LearningHeaderState(
        title = title,
        action = if (home) LearningIntent.ShowMenu else LearningIntent.Back,
        isMenu = home,
    )
}

internal fun LearningState.Content.toDisplayState(resources: Resources): LearningDisplayState {
    val page = pages.last()
    val profile = learning.profile
    val course = learning.courses.orEmpty().firstOrNull { it.id == courseId }
    val home = page == LearningPage.Home
    val display = LearningDisplayState(
        title = if (page == LearningPage.Course) course?.title ?: resources.getString(page.title) else resources.getString(page.title),
        topAction = if (home) LearningDisplayAction("☰", LearningIntent.ShowMenu)
        else LearningDisplayAction(resources.getString(R.string.learning_back), LearningIntent.Back),
        handleBack = pages.size > 1,
        load = pageLoad,
    )
    return when (page) {
        LearningPage.Settings -> display.copy(settings = true)
        LearningPage.Home -> display.copy(
            hero = LearningHeroState(profile.group, profile.course, profile.weeklyTasks, profile.totalTasks, profile.semesterProgress?.coerceIn(0f, 1f)),
            quickActions = listOf(
                LearningDisplayAction(resources.getString(R.string.learning_submit), LearningIntent.Placeholder(resources.getString(R.string.learning_submit)), enabled = false, icon = DesignR.drawable.lol),
                LearningDisplayAction(resources.getString(R.string.learning_notes), LearningIntent.OpenNotes, icon = DesignR.drawable.ic_studyhub_learning_menu_exact)
            ),
            section = resources.getString(R.string.learning_section),
            actions = listOf(
                LearningDisplayAction(resources.getString(R.string.learning_subjects), LearningIntent.Open(LearningPage.Courses), enabled = false, icon = DesignR.drawable.ic_studyhub_list_menu),
                LearningDisplayAction(resources.getString(R.string.learning_tests), LearningIntent.Placeholder(resources.getString(R.string.learning_tests)), enabled = false, icon = DesignR.drawable.ic_studyhub_calendar_check),
                LearningDisplayAction(resources.getString(R.string.learning_materials), LearningIntent.Open(LearningPage.Materials), enabled = false, icon = DesignR.drawable.ic_studyhub_archive_compact),
            ),
        )
        LearningPage.Profile -> display.copy(
            profile = ProfileContentState(
                AccountIdentityState(profile.name.replace(' ', '\n'),
                    resources.getString(R.string.learning_student_subtitle, profile.group, profile.course), ""),
                profile.institute, profile.program, profile.studyForm, profile.email, profile.group, profile.course,
            ),
        )
        LearningPage.Performance -> display.copy(
            section = resources.getString(R.string.learning_by_subject),
            actions = profile.academicPerformance.lastOrNull()?.disciplines.orEmpty().map {
                LearningDisplayAction(it, LearningIntent.Placeholder(it), enabled = false, icon = DesignR.drawable.ic_studyhub_check)
            },
            grade = profile.academicPerformance.lastOrNull()?.let { grade ->
                GradeSummaryState(NumberFormat.getNumberInstance().format(grade.score), resources.getString(R.string.learning_grade_completed, grade.completed))
            },
        )
        LearningPage.Group -> display.copy(section = profile.group, members = learning.classmates.orEmpty().map { GroupMemberRowState(it.name, it.birthDate, it.role) })
        LearningPage.Courses -> display.copy(actions = learning.courses.orEmpty().map {
            LearningDisplayAction(it.title, LearningIntent.Open(LearningPage.Course, it.id))
        })
        LearningPage.Materials -> display.copy(actions = learning.courses.orEmpty().flatMap { item ->
            item.resources.map { LearningDisplayAction(it, LearningIntent.Placeholder(it)) }
        })
        LearningPage.Course -> display.copy(actions = course?.let { item ->
            (listOf(item.teacher) + item.resources).map { LearningDisplayAction(it, LearningIntent.Placeholder(it)) }
        }.orEmpty())
    }
}