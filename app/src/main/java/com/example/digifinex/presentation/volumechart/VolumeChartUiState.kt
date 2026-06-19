package com.example.digifinex.presentation.volumechart

sealed class VolumeChartUiState {
    object Loading : VolumeChartUiState()

    // allDataSets lives in ViewModel; only the mutable indices travel in state.
    data class Success(
        val currentIndex: Int,
        val animationTrigger: Int
    ) : VolumeChartUiState()

    data class Error(val message: String) : VolumeChartUiState()
}
