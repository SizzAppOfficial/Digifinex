package com.example.digifinex.domain.repository

import com.example.digifinex.domain.model.OrderBook
import kotlinx.coroutines.flow.Flow

interface OrderBookRepository {
    fun observeOrderBook(): Flow<OrderBook>
}
