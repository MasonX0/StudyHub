package ru.sdevo09.design_system.component.atom.iconbutton

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R

@Composable
fun IconButton(
    @DrawableRes icon: Int = R.drawable.i24_archive,
    modifier: Modifier = Modifier,
    onClick: ()->Unit ={}
){
    val colors = AshinaTheme.colorScheme
    val shape = AshinaTheme.shape

    Box(
        modifier = modifier
            .size(44.dp)
            .clip(RoundedCornerShape(shape.medium))
            .background(colors.other.accentSubtle)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    )
    {

        Icon(painterResource(icon),
            null,
            tint = colors.other.accentPrimary,
            modifier = Modifier.size(24.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun IconButtonPreview() {
    AshinaTheme(
    ) {
        IconButton()}
}