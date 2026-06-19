package com.example.digifinex.data.remote

import android.util.Log
import com.example.digifinex.data.remote.dto.DepthDataDto
import com.example.digifinex.data.remote.dto.DepthMessageDto
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import java.io.ByteArrayInputStream
import java.util.zip.Inflater
import java.util.zip.InflaterInputStream
import javax.inject.Inject
import javax.inject.Singleton

data class DepthUpdate(
    val isSnapshot: Boolean,
    val data: DepthDataDto,
    val symbol: String
)

@Singleton
class DigifinexWebSocketManager @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    private val json = Json { ignoreUnknownKeys = true }

    fun depthUpdates(): Flow<DepthUpdate> = callbackFlow {
        val request = Request.Builder().url(WS_URL).build()

        val ws = okHttpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d(TAG, "WebSocket connected")
                webSocket.send(SUBSCRIBE_MESSAGE)
            }

            override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
                val text = decompress(bytes.toByteArray()) ?: return
                parseMessage(text)?.let { trySend(it) }
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                parseMessage(text)?.let { trySend(it) }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e(TAG, "WebSocket failure: ${t.message}")
                close(t)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket closed: $reason")
                // Close with exception so retryWhen in the repository layer triggers reconnection,
                // whether the close is server-initiated or due to a network drop.
                close(Exception("WebSocket closed: $reason (code=$code)"))
            }
        })

        awaitClose {
            Log.d(TAG, "Cancelling WebSocket")
            ws.cancel()
        }
    }

    private fun parseMessage(text: String): DepthUpdate? {
        return try {
            val dto = json.decodeFromString<DepthMessageDto>(text)
            if (dto.method != "depth.update") return null
            val params = dto.params ?: return null
            if (params.size < 3) return null

            val isSnapshot = params[0].jsonPrimitive.boolean
            val dataElement = params[1].jsonObject
            val symbol = params[2].jsonPrimitive.content

            val asks = (dataElement["asks"] as? JsonArray)?.map { entry ->
                entry.jsonArray.map { it.jsonPrimitive.content }
            } ?: emptyList()

            val bids = (dataElement["bids"] as? JsonArray)?.map { entry ->
                entry.jsonArray.map { it.jsonPrimitive.content }
            } ?: emptyList()

            DepthUpdate(
                isSnapshot = isSnapshot,
                data = DepthDataDto(asks = asks, bids = bids),
                symbol = symbol
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse message: ${e.message}")
            null
        }
    }

    private fun decompress(data: ByteArray): String? {
        for (nowrap in listOf(true, false)) {
            val inflater = Inflater(nowrap)
            try {
                return InflaterInputStream(ByteArrayInputStream(data), inflater)
                    .use { it.readBytes() }
                    .toString(Charsets.UTF_8)
            } catch (_: Exception) {
            } finally {
                inflater.end()
            }
        }
        Log.e(TAG, "Decompression failed")
        return null
    }

    companion object {
        private const val TAG = "DigifinexWS"
        private const val WS_URL = "wss://openapi.digifinex.com/ws/v1/"
        private const val SUBSCRIBE_MESSAGE =
            """{"method":"depth.subscribe","id":1,"params":["BTC_USDT"]}"""
    }
}
