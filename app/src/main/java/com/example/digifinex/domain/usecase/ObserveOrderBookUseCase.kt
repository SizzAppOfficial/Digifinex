package com.example.digifinex.domain.usecase

import com.example.digifinex.domain.model.OrderBook
import com.example.digifinex.domain.repository.OrderBookRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveOrderBookUseCase @Inject constructor(
    private val repository: OrderBookRepository
) {
    operator fun invoke(): Flow<OrderBook> = repository.observeOrderBook()
}
