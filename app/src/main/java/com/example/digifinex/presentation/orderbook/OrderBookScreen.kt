package com.example.digifinex.presentation.orderbook

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.digifinex.R
import com.example.digifinex.domain.model.PriceDirection

private val BgColor = Color(0xFF111722)
private val AskColor = Color(0xFF00BFA5)
private val BidColor = Color(0xFFE84855)
private val AskBgColor = Color(0x2200BFA5)
private val BidBgColor = Color(0x22E84855)
private val HeaderColor = Color(0xFF8A9BB0)
private val PriceRowHeight = 22.dp

@Composable
fun OrderBookScreen(
    modifier: Modifier = Modifier,
    viewModel: OrderBookViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BgColor),
        contentAlignment = Alignment.Center
    ) {
        when (val state = uiState) {
            is OrderBookUiState.Loading -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = BidColor
            )
            is OrderBookUiState.Error -> Text(
                text = stringResource(state.messageResId),
                color = AskColor,
                modifier = Modifier.align(Alignment.Center)
            )
            is OrderBookUiState.Success -> OrderBookContent(state.displayState)
        }
    }
}

@Composable
private fun OrderBookContent(state: OrderBookDisplayState) {
    Column(modifier = Modifier.fillMaxWidth()) {
        HeaderRow()
        state.asks.forEach { entry ->
            DepthRow(entry = entry, textColor = AskColor, barColor = AskBgColor)
        }
        CurrentPriceRow(state)
        state.bids.forEach { entry ->
            DepthRow(entry = entry, textColor = BidColor, barColor = BidBgColor)
        }
        BidAskRatioBar(state)
    }
}

@Composable
private fun HeaderRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = stringResource(R.string.order_book_header_price),
            color = HeaderColor,
            fontSize = 11.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = stringResource(R.string.order_book_header_amount),
            color = HeaderColor,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = stringResource(R.string.order_book_header_total),
            color = HeaderColor,
            fontSize = 11.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun DepthRow(entry: DisplayEntry, textColor: Color, barColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(PriceRowHeight)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(entry.depthBarRatio)
                .height(PriceRowHeight)
                .background(barColor)
                .align(Alignment.CenterEnd)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .align(Alignment.Center)
        ) {
            Text(
                text = entry.price,
                color = textColor,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = entry.amount,
                color = textColor,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = entry.cumulative,
                color = textColor,
                fontSize = 12.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CurrentPriceRow(state: OrderBookDisplayState) {
    val arrow = if (state.priceDirection == PriceDirection.UP) "↑" else "↓"
    val rowColor = if (state.priceDirection == PriceDirection.UP) BidColor else AskColor

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$arrow ${state.currentPrice}",
            color = rowColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "  ${stringResource(R.string.order_book_converted_price, state.convertedPrice)}",
            color = rowColor,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun BidAskRatioBar(state: OrderBookDisplayState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(state.bidRatioWeight)
                .fillMaxSize()
                .background(BidColor),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "${stringResource(R.string.order_book_buy_label)}  ${state.bidRatioPercent}%",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
        }
        Box(
            modifier = Modifier
                .weight(state.askRatioWeight)
                .fillMaxSize()
                .background(AskColor),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = "${state.askRatioPercent}%  ${stringResource(R.string.order_book_sell_label)}",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
        }
    }
}
