package com.example.digifinex.domain.model

import java.math.BigDecimal

enum class PriceDirection { UP, DOWN }

data class OrderBook(
    val asks: List<OrderEntry>,
    val bids: List<OrderEntry>,
    val bestBidPrice: BigDecimal,
    val priceDirection: PriceDirection
)
