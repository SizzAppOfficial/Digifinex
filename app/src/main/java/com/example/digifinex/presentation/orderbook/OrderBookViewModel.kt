package com.example.digifinex.presentation.orderbook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.digifinex.R
import com.example.digifinex.domain.model.OrderBook
import com.example.digifinex.domain.model.PriceDirection
import com.example.digifinex.domain.usecase.ObserveOrderBookUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject

@HiltViewModel
class OrderBookViewModel @Inject constructor(
    private val observeOrderBookUseCase: ObserveOrderBookUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<OrderBookUiState>(OrderBookUiState.Loading)
    val uiState: StateFlow<OrderBookUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeOrderBookUseCase()
                .catch { _uiState.value = OrderBookUiState.Error(R.string.order_book_error_connection) }
                .collect { _uiState.value = OrderBookUiState.Success(it.toDisplayState()) }
        }
    }

    private fun OrderBook.toDisplayState(): OrderBookDisplayState {
        val maxAskCumulative = asks.maxOfOrNull { it.cumulative } ?: BigDecimal.ONE
        val maxBidCumulative = bids.maxOfOrNull { it.cumulative } ?: BigDecimal.ONE

        val displayAsks = asks.map { entry ->
            DisplayEntry(
                price = entry.price.toPlainString(),
                amount = entry.amount.setScale(AMOUNT_SCALE, RoundingMode.HALF_UP).toPlainString(),
                cumulative = entry.cumulative.setScale(AMOUNT_SCALE, RoundingMode.HALF_UP).toPlainString(),
                depthBarRatio = entry.cumulative
                    .divide(maxAskCumulative, 4, RoundingMode.HALF_UP)
                    .toFloat().coerceIn(0f, 1f)
            )
        }

        val displayBids = bids.map { entry ->
            DisplayEntry(
                price = entry.price.toPlainString(),
                amount = entry.amount.setScale(AMOUNT_SCALE, RoundingMode.HALF_UP).toPlainString(),
                cumulative = entry.cumulative.setScale(AMOUNT_SCALE, RoundingMode.HALF_UP).toPlainString(),
                depthBarRatio = entry.cumulative
                    .divide(maxBidCumulative, 4, RoundingMode.HALF_UP)
                    .toFloat().coerceIn(0f, 1f)
            )
        }

        val convertedPrice = bestBidPrice
            .multiply(BigDecimal(USD_RATE))
            .setScale(2, RoundingMode.HALF_UP)
            .toPlainString()

        val totalBid = bids.sumOf { it.amount }
        val totalAsk = asks.sumOf { it.amount }
        val total = totalBid + totalAsk

        val bidRatioFloat = if (total > BigDecimal.ZERO) {
            totalBid.divide(total, 4, RoundingMode.HALF_UP).toFloat().coerceIn(0f, 1f)
        } else 0.5f
        val askRatioFloat = 1f - bidRatioFloat

        return OrderBookDisplayState(
            asks = displayAsks,
            bids = displayBids,
            currentPrice = bestBidPrice.toPlainString(),
            convertedPrice = convertedPrice,
            priceDirection = priceDirection,
            bidRatioPercent = "%.2f".format(bidRatioFloat * 100),
            askRatioPercent = "%.2f".format(askRatioFloat * 100),
            bidRatioWeight = bidRatioFloat,
            askRatioWeight = askRatioFloat
        )
    }

    companion object {
        private const val USD_RATE = 1.001
        private const val AMOUNT_SCALE = 5
    }
}
