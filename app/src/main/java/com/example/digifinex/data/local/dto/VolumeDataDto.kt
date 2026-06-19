package com.example.digifinex.data.local.dto

import kotlinx.serialization.Serializable

@Serializable
data class VolumeDataDto(
    val datasets: List<List<Int>>
)
