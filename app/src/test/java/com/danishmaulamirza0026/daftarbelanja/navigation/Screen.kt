package com.danishmaulamirza0026.daftarbelanja.navigation

const val KEY_ID_ITEM = "idItem"
sealed class Screen(val route: String) {
    data object Home : Screen("mainScreen")
    data object FormBaru : Screen("detailScreen")
    data object FormUbah : Screen("detailScreen/{$KEY_ID_ITEM}") {
        fun withId(id: Long) = "detailScreen/$id"
    }
}