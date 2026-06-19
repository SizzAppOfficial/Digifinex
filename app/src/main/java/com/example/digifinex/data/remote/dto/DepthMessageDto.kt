package com.example.digifinex.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement

@Serializable
data class DepthMessageDto(
    val method: String,
    val params: JsonArray? = null,
    val id: JsonElement? = null
)

@Serializable
data class DepthDataDto(
    val asks: List<List<String>> = emptyList(),
    val bids: List<List<String>> = emptyList()
)
