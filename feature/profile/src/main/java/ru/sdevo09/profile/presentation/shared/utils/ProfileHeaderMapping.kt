// Назначение: Заголовок и кнопка навигации для маршрута профиля.
package ru.sdevo09.profile.presentation.shared.utils

import android.content.res.Resources
import ru.sdevo09.profile.presentation.shared.model.ProfileHeaderState
import ru.sdevo09.profile.presentation.shared.model.ProfileIntent
import ru.sdevo09.profile.presentation.shared.model.ProfilePage

/** Заголовок и верхнее действие без построения всего display (для topBar). */
internal fun ProfilePage.toHeaderState(resources: Resources): ProfileHeaderState {
    val page = this
    val home = page == ProfilePage.Profile
    return ProfileHeaderState(
        title = resources.getString(page.title),
        action = if (home) ProfileIntent.Menu.ShowMenu else ProfileIntent.Navigation.Back,
        isMenu = home,
    )
}
