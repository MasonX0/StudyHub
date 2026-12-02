package ru.sdevo09.design_system.component.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState

@Composable fun PlaceholderScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AshinaTheme.colorScheme
    val themeSpacing = AshinaTheme.spacing
    val themeTypography = AshinaTheme.typography

    Column(modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = themeSpacing.s200),
            horizontalArrangement = Arrangement.spacedBy(themeSpacing.s200),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ActionIcon(
                ActionIconState(
                    R.drawable.ic_studyhub_back,
                    stringResource(R.string.studyhub_common_back),
                ),
                onIntent = { onBack() },
            )
            Text(
                "Назад",
                Modifier.weight(1f),
                color = colors.text.primary,
                style = themeTypography.title.regular,
            )
        }

        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 60.dp)
                    .align(Alignment.TopCenter)
                    .padding(horizontal = themeSpacing.s400), // 40.dp по бокам
            ) {
                Image(
                    painter = painterResource(R.drawable.mock4),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(3f / 4)   // всегда 4:3, высота считается от ширины
                        .clip(RoundedCornerShape(40.dp)),
                )

                Spacer(Modifier.height(themeSpacing.s400)) // отступ между картинкой и подписью

                Text(
                    "В разработке",
                    color = colors.text.primary,
                    style = themeTypography.headline.emphasized,
                )
            }
        }
    }
}
@Preview(widthDp = 350, showBackground = true)
@Composable
private fun PlaceholderScreenPreview() {
    AshinaTheme {
        PlaceholderScreen(
            onBack = {},
        )
    }
}