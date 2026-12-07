package ru.sdevo09.studyhub

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.organism.navigation.bottombar.BottomBarDestination
import ru.sdevo09.studyhub.navigation.main.SignedInNavigation

class SignedInTabsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun swipesClicksAndBackSelectTheExpectedTab() {
        compose.setContent {
            AshinaTheme(isDarkTheme = false) {
                SignedInNavigation("pager-test", false, {}, {})
            }
        }

        fun tab(destination: BottomBarDestination): SemanticsNodeInteraction {
            val label = compose.activity.getString(destination.label)
            return compose.onNode(isSelectable() and (hasText(label) or hasContentDescription(label)))
        }

        tab(BottomBarDestination.Schedule).assertIsSelected()
        compose.onRoot().performTouchInput { swipeLeft() }
        tab(BottomBarDestination.Chats).assertIsSelected()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        tab(BottomBarDestination.Schedule).assertIsSelected()
        compose.onRoot().performTouchInput { swipeRight() }
        tab(BottomBarDestination.Profile).assertIsSelected()
        tab(BottomBarDestination.Chats).performClick()
        tab(BottomBarDestination.Chats).assertIsSelected()
    }
}
