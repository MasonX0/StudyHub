package ru.sdevo09.profile.presentation.component.profileavatar

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage

/** Показывает фото профиля или локальную заглушку, пока фото недоступно. */
@Composable
internal fun ProfileAvatar(url: String?, @DrawableRes placeholder: Int, modifier: Modifier = Modifier) {
    val image = painterResource(placeholder)
    AsyncImage(
        model = url?.takeIf { it.isNotBlank() },
        contentDescription = null,
        modifier = modifier,
        placeholder = image,
        fallback = image,
        error = image,
        contentScale = ContentScale.Crop,
    )
}
