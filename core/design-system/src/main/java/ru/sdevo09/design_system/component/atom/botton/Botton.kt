package ru.sdevo09.design_system.component.atom.botton
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme

@Composable
fun Botton(
    text :String,
    isSelected : Boolean,
    modifier: Modifier = Modifier,
    onClick:()->Unit={}
){
    val colors = AshinaTheme.colorScheme
    val shape = AshinaTheme.shape
    val typography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing

    Row(
        modifier= modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(shape.medium))
            .background(if (isSelected) colors.other.accentPrimary else colors.other.accentSubtle)
            .clickable(onClick=onClick)
            .padding(vertical = spacing.s400),
        verticalAlignment = Alignment.CenterVertically){
        Text(
            text = text,
            modifier=Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = typography.body.emphasized,
            color = if(isSelected) colors.other.accentOnAccent else colors.other.accentPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun BottonPreview() {
    AshinaTheme(
    ) {
        Column (modifier = Modifier.fillMaxWidth().padding(15.dp), verticalArrangement =Arrangement.spacedBy(30.dp)) {
            Botton(stringResource(StudyLocale.string.studyhub_common_add_note),true)
            Botton(stringResource(StudyLocale.string.studyhub_common_add_note),false)
        }
    }
}
