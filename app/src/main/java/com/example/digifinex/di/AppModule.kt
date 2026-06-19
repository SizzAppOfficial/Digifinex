package com.example.digifinex.di

import com.example.digifinex.data.repository.OrderBookRepositoryImpl
import com.example.digifinex.data.repository.VolumeChartRepositoryImpl
import com.example.digifinex.domain.repository.OrderBookRepository
import com.example.digifinex.domain.repository.VolumeChartRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindOrderBookRepository(
        impl: OrderBookRepositoryImpl
    ): OrderBookRepository

    @Binds
    @Singleton
    abstract fun bindVolumeChartRepository(
        impl: VolumeChartRepositoryImpl
    ): VolumeChartRepository

    companion object {
        @Provides
        @Singleton
        fun provideOkHttpClient(): OkHttpClient =
            OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(0, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build()
    }
}
