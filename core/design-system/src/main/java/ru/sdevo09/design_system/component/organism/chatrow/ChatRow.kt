package ru.sdevo09.design_system.component.organism.chatrow

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.avatar.Avatar
import ru.sdevo09.design_system.component.atom.avatar.AvatarState
import ru.sdevo09.design_system.component.atom.iconbutton.IconButton

@Composable
fun ChatRow(
    state: ChatRowState,
    modifier: Modifier = Modifier,
    onClick:()->Unit={},
    onClickRight:()->Unit={},

    ){
    val colors = AshinaTheme.colorScheme
    val shape = AshinaTheme.shape
    val typography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing
    Row(
        modifier= modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(shape.high))
            .background(colors.background.secondary)
            .padding(spacing.s400),
        horizontalArrangement = Arrangement.spacedBy(spacing.s200),
        verticalAlignment = Alignment.CenterVertically)
    {

        Avatar(state= AvatarState(state.avatar), onClick = onClick)
        Column(modifier=Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(spacing.s100)) {

            Row(modifier=Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    text = state.name,
                    style = typography.body.emphasized,
                    color = colors.text.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                Text(
                    text = state.lastMessageTime,
                    style = typography.label.emphasized, //todo
                    color = colors.other.noteLow,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }}

        Text(
            text = state.lastMessage,
            style = typography.label.regular, //todo
            color = colors.text.secondary ,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        }
        IconButton(size = 24.dp,
            onClick =onClickRight )

    }}

@Preview(showBackground = true)
@Composable
fun ChatRowPreview() {
    AshinaTheme(
    ) {
        Column (modifier = Modifier.fillMaxWidth().padding(15.dp), verticalArrangement =Arrangement.spacedBy(30.dp)) {
            ChatRow(mockMenuRowState[0])
        }
    }
}
