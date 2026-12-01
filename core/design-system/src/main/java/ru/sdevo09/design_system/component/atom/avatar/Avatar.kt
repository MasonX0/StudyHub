package ru.sdevo09.design_system.component.atom.avatar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme

@Composable
fun Avatar(
    state: AvatarState,
    modifier: Modifier = Modifier,
    rounded: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val themeTypography = AshinaTheme.typography
    val colors = AshinaTheme.colorScheme
    val shape = AshinaTheme.shape

    val avatarShape = if (rounded) RoundedCornerShape(shape.full) else RoundedCornerShape(12.dp)

    Box(
        modifier = modifier.size(44.dp)
            .clip(avatarShape)
            .background(colors.other.accentSubtle)
            .then(if (onClick == null) Modifier else Modifier.clickable(onClick = onClick)),
        contentAlignment = Alignment.Center,
    ) {
        if (state.initials != null) Text(
            state.initials,
            style = themeTypography.title.emphasized,
            color = colors.other.accentPrimary,
        ) else Image(
            painter = painterResource(state.avatar),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AvatarPreview() {
    AshinaTheme {
        Row {
            Avatar(mockAvatarState)
            Spacer(Modifier.width(8.dp))
            Avatar(mockAvatarState, rounded = false)
        }
    }
}