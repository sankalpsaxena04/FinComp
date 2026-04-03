package com.sandev.fincomp.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Transactions : Screen("transactions")
    object Insights : Screen("insights")
    object AddEditTransaction : Screen("add_edit_transaction?id={id}") {
        fun passId(id: Long? = null): String {
            return "add_edit_transaction?id=$id"
        }
    }
}
