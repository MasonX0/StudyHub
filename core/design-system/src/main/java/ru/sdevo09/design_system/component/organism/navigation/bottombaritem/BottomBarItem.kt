package ru.sdevo09.design_system.component.organism.navigation.bottombaritem

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme

@Composable
internal fun BottomBarItem(
    state: BottomBarItemDisplayState,
    onIntent: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val themeTypography = AshinaTheme.typography
    Column(
        modifier.selectable(selected = state.selected, enabled = state.enabled, role = Role.Tab, onClick = onIntent),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
            Image(painterResource(state.destination.icon),
                contentDescription = if (state.label == null) stringResource(state.destination.label) else null,
                colorFilter = ColorFilter.tint(state.iconTint), modifier = Modifier.size(state.iconSize))
        }
        state.label?.let {
            Text(stringResource(it), color = state.labelColor, style = themeTypography.body.emphasized,
                maxLines = 1, softWrap = false)
        }
    }
}
