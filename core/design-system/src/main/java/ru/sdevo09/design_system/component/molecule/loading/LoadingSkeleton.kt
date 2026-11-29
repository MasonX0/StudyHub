package ru.sdevo09.design_system.component.molecule.loading

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R

@Composable
fun LoadingSkeleton(state: LoadingSkeletonState, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val shapes = AshinaTheme.shape
    val spacing = AshinaTheme.spacing
    val shape = RoundedCornerShape(shapes.medium)
    Column(modifier.fillMaxWidth().semantics { contentDescription = state.label },
        verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
        repeat(state.rows) {
            Box(Modifier.fillMaxWidth().height(spacing.s1200).background(colors.background.tertiary, shape))
        }
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun LoadingSkeletonPreview() {
    AshinaTheme { LoadingSkeleton(LoadingSkeletonState(stringResource(R.string.studyhub_common_loading))) }
}
