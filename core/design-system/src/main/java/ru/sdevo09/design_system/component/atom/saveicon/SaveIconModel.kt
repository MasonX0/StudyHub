package ru.sdevo09.design_system.component.atom.saveicon

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color

import androidx.annotation.DrawableRes
import ru.sdevo09.design_system.R

data class SaveIconState(val status: SaveIconStatus, val enabled: Boolean)

enum class SaveIconStatus(@param:DrawableRes val icon: Int, val description: Int) {
    Ready(R.drawable.ic_studyhub_save_ready, R.string.studyhub_common_save),
    Loading(R.drawable.ic_studyhub_save_loading, R.string.studyhub_common_saving),
    Saved(R.drawable.ic_studyhub_save_saved, R.string.studyhub_common_saved),
    Error(R.drawable.ic_studyhub_save_error, R.string.studyhub_common_retry_save),
}

enum class SaveIconIntent { Save }

internal data class SaveIconDisplayState(
    val icon: Int,
    val description: Int,
    val enabled: Boolean,
    val tint: Color,
    val background: Color,
)
