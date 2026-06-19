package com.example.digifinex.presentation.orderbook

import com.example.digifinex.domain.model.PriceDirection

data class DisplayEntry(
    val price: String,
    val amount: String,
    val cumulative: String,
    val depthBarRatio: Float
)

data class OrderBookDisplayState(
    val asks: List<DisplayEntry>,
    val bids: List<DisplayEntry>,
    val currentPrice: String,
    val convertedPrice: String,
    val priceDirection: PriceDirection,
    val bidRatioPercent: String,
    val askRatioPercent: String,
    val bidRatioWeight: Float,
    val askRatioWeight: Float
)
