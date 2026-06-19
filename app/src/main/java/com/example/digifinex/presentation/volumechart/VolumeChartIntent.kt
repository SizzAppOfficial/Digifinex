package com.example.digifinex.presentation.volumechart

sealed class VolumeChartIntent {
    object LoadData : VolumeChartIntent()
    object StartAutoRefresh : VolumeChartIntent()
    object StopAutoRefresh : VolumeChartIntent()
    object NextDataSet : VolumeChartIntent()
}
