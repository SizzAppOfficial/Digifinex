package com.example.digifinex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.digifinex.navigation.Screen
import com.example.digifinex.presentation.home.HomeScreen
import com.example.digifinex.presentation.orderbook.OrderBookScreen
import com.example.digifinex.presentation.volumechart.VolumeChartScreen
import com.example.digifinex.ui.theme.DigifinexTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DigifinexTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = Screen.Home.route,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(Screen.Home.route) {
                        HomeScreen(
                            onQuestion1Click = { navController.navigate(Screen.OrderBook.route) },
                            onQuestion2Click = { navController.navigate(Screen.VolumeChart.route) }
                        )
                    }
                    composable(Screen.OrderBook.route) {
                        OrderBookScreen()
                    }
                    composable(Screen.VolumeChart.route) {
                        VolumeChartScreen(
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
