package com.example.digifinex.domain.repository

import com.example.digifinex.domain.model.VolumeDataSet

interface VolumeChartRepository {
    suspend fun getAllDataSets(): List<VolumeDataSet>
}
