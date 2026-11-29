@file:Suppress("MagicNumber")

package ru.sdevo09.design_system.core.tokens

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ru.sdevo09.design_system.R // Убедитесь, что путь к R правильный для вашего модуля

object TypographyTokens {

    object Weight {
        val regular = FontWeight.Normal
        val medium = FontWeight.Medium
        val emphasized = FontWeight.Bold
    }

    object Tracking {
        val none = 0.sp
    }

    object Size {
        val display = 32.sp
        val headline = 24.sp
        val title = 18.sp
        val body = 14.sp
        val label = 12.sp
    }

    object LineHeight {
        val display = 40.sp
        val headline = 32.sp
        val title = 24.sp
        val body = 20.sp
        val label = 16.sp
    }
}