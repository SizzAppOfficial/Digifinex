package com.example.digifinex.presentation.orderbook

sealed class OrderBookUiState {
    data object Loading : OrderBookUiState()
    data class Success(val displayState: OrderBookDisplayState) : OrderBookUiState()
    data class Error(val messageResId: Int) : OrderBookUiState()
}
