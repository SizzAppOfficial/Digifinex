package com.example.digifinex.data.repository

import android.util.Log
import com.example.digifinex.data.remote.DigifinexWebSocketManager
import com.example.digifinex.domain.model.OrderBook
import com.example.digifinex.domain.model.OrderEntry
import com.example.digifinex.domain.model.PriceDirection
import com.example.digifinex.domain.repository.OrderBookRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.retryWhen
import java.math.BigDecimal
import java.util.TreeMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderBookRepositoryImpl @Inject constructor(
    private val webSocketManager: DigifinexWebSocketManager
) : OrderBookRepository {

    override fun observeOrderBook(): Flow<OrderBook> = flow {
        val asks = TreeMap<BigDecimal, BigDecimal>()
        val bids = TreeMap<BigDecimal, BigDecimal>(compareByDescending { it })
        var previousBestBid: BigDecimal? = null
        var lastDirection: PriceDirection = PriceDirection.DOWN

        webSocketManager.depthUpdates().collect { update ->
            if (update.isSnapshot) {
                asks.clear()
                bids.clear()
            }

            for (entry in update.data.asks) {
                if (entry.size < 2) continue
                val price = entry[0].toBigDecimalOrNull() ?: continue
                val amount = entry[1].toBigDecimalOrNull() ?: continue
                if (amount.compareTo(BigDecimal.ZERO) == 0) asks.remove(price)
                else asks[price] = amount
            }

            for (entry in update.data.bids) {
                if (entry.size < 2) continue
                val price = entry[0].toBigDecimalOrNull() ?: continue
                val amount = entry[1].toBigDecimalOrNull() ?: continue
                if (amount.compareTo(BigDecimal.ZERO) == 0) bids.remove(price)
                else bids[price] = amount
            }

            if (asks.isEmpty() || bids.isEmpty()) return@collect

            val topAsks = asks.entries.take(10)
            val topBids = bids.entries.take(10)

            val bestBid = bids.firstKey()
            val direction = when {
                previousBestBid == null -> PriceDirection.DOWN
                bestBid > previousBestBid!! -> PriceDirection.UP
                bestBid < previousBestBid!! -> PriceDirection.DOWN
                else -> lastDirection
            }
            previousBestBid = bestBid
            lastDirection = direction

            emit(
                OrderBook(
                    asks = buildAskEntries(topAsks),
                    bids = buildBidEntries(topBids),
                    bestBidPrice = bestBid,
                    priceDirection = direction
                )
            )
        }
    }.retryWhen { cause, attempt ->
        Log.d(TAG, "Reconnecting in 3s (attempt $attempt): ${cause.message}")
        delay(RECONNECT_DELAY_MS)
        true
    }

    // Cumulate from best ask (lowest) upward, then reverse for display (highest at top)
    private fun buildAskEntries(entries: List<Map.Entry<BigDecimal, BigDecimal>>): List<OrderEntry> {
        var cumulative = BigDecimal.ZERO
        return entries
            .map { (price, amount) ->
                cumulative += amount
                OrderEntry(price = price, amount = amount, cumulative = cumulative)
            }
            .reversed()
    }

    // Cumulate from best bid (highest) downward
    private fun buildBidEntries(entries: List<Map.Entry<BigDecimal, BigDecimal>>): List<OrderEntry> {
        var cumulative = BigDecimal.ZERO
        return entries.map { (price, amount) ->
            cumulative += amount
            OrderEntry(price = price, amount = amount, cumulative = cumulative)
        }
    }

    companion object {
        private const val TAG = "OrderBookRepo"
        private const val RECONNECT_DELAY_MS = 3_000L
    }
}
