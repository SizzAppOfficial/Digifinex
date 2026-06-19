package com.example.digifinex.domain.usecase

import com.example.digifinex.domain.model.VolumeDataSet
import com.example.digifinex.domain.repository.VolumeChartRepository
import javax.inject.Inject

class GetVolumeDataUseCase @Inject constructor(
    private val repository: VolumeChartRepository
) {
    suspend operator fun invoke(): List<VolumeDataSet> = repository.getAllDataSets()
}
