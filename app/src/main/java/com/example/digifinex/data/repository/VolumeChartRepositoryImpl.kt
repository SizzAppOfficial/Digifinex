package com.example.digifinex.data.repository

import com.example.digifinex.data.local.VolumeDataSource
import com.example.digifinex.domain.model.VolumeDataSet
import com.example.digifinex.domain.repository.VolumeChartRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VolumeChartRepositoryImpl @Inject constructor(
    private val dataSource: VolumeDataSource
) : VolumeChartRepository {

    override suspend fun getAllDataSets(): List<VolumeDataSet> =
        dataSource.loadAllDataSets().datasets.map { VolumeDataSet(it) }
}
