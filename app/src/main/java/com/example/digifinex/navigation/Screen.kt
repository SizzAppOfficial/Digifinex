package com.example.digifinex.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object OrderBook : Screen("order_book")
    data object VolumeChart : Screen("volume_chart")
}
