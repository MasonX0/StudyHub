package ru.sdevo09.design_system.component.molecule.menurow

import androidx.annotation.DrawableRes
import ru.sdevo09.design_system.R

data class MenuRowState(
    val text :String,
    val description :String,
    @DrawableRes val iconLeft: Int = R.drawable.i24_archive,
    @DrawableRes val iconRight: Int = R.drawable.i24_archive,
)
