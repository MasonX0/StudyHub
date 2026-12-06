package ru.sdevo09.profile.presentation.component.profilepagecontent

import ru.sdevo09.profile.presentation.component.profilecontent.ProfileContentState
import ru.sdevo09.profile.presentation.component.profileheader.ProfileHeaderState
import android.content.res.Resources
import ru.sdevo09.profile.R
import java.text.NumberFormat
import ru.sdevo09.design_system.R as DesignR
import ru.sdevo09.profile.presentation.component.profile.component.accountidentity.AccountIdentityState
import ru.sdevo09.profile.presentation.component.profile.component.gradesummary.GradeSummaryState
import ru.sdevo09.profile.presentation.component.profile.component.groupmember.GroupMemberRowState
import ru.sdevo09.profile.presentation.model.ProfileIntent
import ru.sdevo09.profile.presentation.model.ProfilePage
import ru.sdevo09.profile.presentation.model.ProfileState

/** Заголовок и верхнее действие без построения всего display (для topBar). */
internal fun ProfileState.Content.toHeaderState(resources: Resources): ProfileHeaderState {
    val page = pages.last()
    val course = overview.courses.orEmpty().firstOrNull { it.id == courseId }
    val home = page == ProfilePage.Profile
    val title = if (page == ProfilePage.Course) course?.title ?: resources.getString(page.title)
    else resources.getString(page.title)
    return ProfileHeaderState(
        title = title,
        action = if (home) ProfileIntent.Menu.ShowMenu else ProfileIntent.Navigation.Back,
        isMenu = home,
    )
}

internal fun ProfileState.Content.toDisplayState(resources: Resources): ProfileDisplayState {
    val page = pages.last()
    val profile = overview.profile
    val course = overview.courses.orEmpty().firstOrNull { it.id == courseId }
    val home = page == ProfilePage.Profile
    val display = ProfileDisplayState(
        title = if (page == ProfilePage.Course) course?.title ?: resources.getString(page.title) else resources.getString(page.title),
        topAction = if (home) ProfileDisplayAction("☰", ProfileIntent.Menu.ShowMenu)
        else ProfileDisplayAction(resources.getString(R.string.profile_back), ProfileIntent.Navigation.Back),
        handleBack = pages.size > 1,
        load = pageLoad,
    )
    return when (page) {
        ProfilePage.Settings -> display.copy(settings = true)
        ProfilePage.Profile -> display.copy(
            actions = listOf(ProfileDisplayAction(resources.getString(R.string.profile_notes), ProfileIntent.Navigation.OpenNotes,
                icon = DesignR.drawable.ic_studyhub_note_block_add)),
            profile = ProfileContentState(
                AccountIdentityState(profile.name.replace(' ', '\n'),
                    resources.getString(R.string.profile_student_subtitle, profile.group, profile.course), "", avatarUrl = profile.avatarUrl),
                profile.institute, profile.program, profile.studyForm, profile.email, profile.group, profile.course,
            ),
        )
        ProfilePage.Performance -> display.copy(
            section = resources.getString(R.string.profile_by_subject),
            actions = profile.academicPerformance.lastOrNull()?.disciplines.orEmpty().map {
                ProfileDisplayAction(it, ProfileIntent.Navigation.OpenPlaceholder(it), enabled = false, icon = DesignR.drawable.ic_studyhub_check)
            },
            grade = profile.academicPerformance.lastOrNull()?.let { grade ->
                GradeSummaryState(NumberFormat.getNumberInstance().format(grade.score), resources.getString(R.string.profile_grade_completed, grade.completed))
            },
        )
        ProfilePage.Group -> display.copy(section = profile.group, members = overview.classmates.orEmpty().map { GroupMemberRowState(it.name, it.birthDate, it.role, it.avatarUrl) })
        ProfilePage.Courses -> display.copy(actions = overview.courses.orEmpty().map {
            ProfileDisplayAction(it.title, ProfileIntent.Navigation.OpenPage(ProfilePage.Course, it.id))
        })
        ProfilePage.Materials -> display.copy(actions = overview.courses.orEmpty().flatMap { item ->
            item.resources.map { ProfileDisplayAction(it, ProfileIntent.Navigation.OpenPlaceholder(it)) }
        })
        ProfilePage.Course -> display.copy(actions = course?.let { item ->
            (listOf(item.teacher) + item.resources).map { ProfileDisplayAction(it, ProfileIntent.Navigation.OpenPlaceholder(it)) }
        }.orEmpty())
    }
}