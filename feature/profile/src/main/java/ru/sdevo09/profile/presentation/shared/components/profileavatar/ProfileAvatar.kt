// Назначение: Компонент интерфейса ProfileAvatar для профиля.
package ru.sdevo09.profile.presentation.shared.components.profileavatar

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import coil.compose.AsyncImage

/** Показывает фото профиля или локальную заглушку, пока фото недоступно. */
@Composable
internal fun ProfileAvatar(url: String?, @DrawableRes placeholder: Int, modifier: Modifier = Modifier) {
    var failed by remember(url) { mutableStateOf(false) }
    AsyncImage(
        model = url?.takeIf { it.isNotBlank() && !failed } ?: placeholder,
        contentDescription = null,
        modifier = modifier,
        onError = { failed = true },
        contentScale = ContentScale.Crop,
    )
}
