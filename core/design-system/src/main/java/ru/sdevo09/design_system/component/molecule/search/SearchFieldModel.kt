package ru.sdevo09.design_system.component.molecule.search



data class SearchFieldState(val query: String, val hint: String, val enabled: Boolean = true, val showClose: Boolean = false)

sealed interface SearchFieldIntent {
    data class Change(val query: String) : SearchFieldIntent
    data object Submit : SearchFieldIntent
    data object Close : SearchFieldIntent
}
