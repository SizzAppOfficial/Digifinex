package com.example.digifinex.data.local

import android.content.Context
import com.example.digifinex.data.local.dto.VolumeDataDto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VolumeDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    suspend fun loadAllDataSets(): VolumeDataDto = withContext(Dispatchers.IO) {
        context.assets.open("volume_data.json").use { stream ->
            Json.decodeFromString(stream.bufferedReader().readText())
        }
    }
}
