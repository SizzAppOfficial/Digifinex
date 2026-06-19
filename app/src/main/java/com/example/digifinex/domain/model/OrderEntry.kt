package com.example.digifinex.domain.model

import java.math.BigDecimal

data class OrderEntry(
    val price: BigDecimal,
    val amount: BigDecimal,
    val cumulative: BigDecimal
)
