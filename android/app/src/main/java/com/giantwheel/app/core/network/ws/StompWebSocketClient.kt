package com.giantwheel.app.core.network.ws

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.UUID
import java.util.concurrent.TimeUnit

class StompWebSocketClient(
    private val listener: Listener
) {

    interface Listener {
        fun onConnected() {}
        fun onMessage(destination: String, body: String) {}
        fun onError(message: String) {}
        fun onDisconnected() {}
    }

    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    @Volatile
    private var webSocket: WebSocket? = null

    @Volatile
    private var connected = false

    fun connect(
        url: String,
        headers: Map<String, String> = emptyMap()
    ) {
        val request = Request.Builder().url(url).build()

        webSocket = client.newWebSocket(
            request,
            object : WebSocketListener() {

                override fun onOpen(webSocket: WebSocket, response: Response) {
                    val connectHeaders = mutableMapOf(
                        "accept-version" to "1.2,1.1,1.0",
                        "heart-beat" to "0,0"
                    )
                    connectHeaders.putAll(headers)
                    sendFrame("CONNECT", connectHeaders)
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    text.split('\u0000').forEach { frame ->
                        if (frame.isNotBlank()) handleFrame(frame)
                    }
                }

                override fun onFailure(
                    webSocket: WebSocket,
                    t: Throwable,
                    response: Response?
                ) {
                    connected = false
                    listener.onError(t.message ?: "WebSocket connection failed")
                }

                override fun onClosed(
                    webSocket: WebSocket,
                    code: Int,
                    reason: String
                ) {
                    connected = false
                    this@StompWebSocketClient.webSocket = null
                    listener.onDisconnected()
                }
            }
        )
    }

    private fun handleFrame(rawFrame: String) {
        val separator = rawFrame.indexOf("\n\n")
        if (separator == -1) return

        val headerPart = rawFrame.substring(0, separator)
        val body = rawFrame.substring(separator + 2)
        val lines = headerPart.split("\n")
        val command = lines.firstOrNull()?.trim() ?: return
        val headers = mutableMapOf<String, String>()

        lines.drop(1).forEach { line ->
            val colon = line.indexOf(':')
            if (colon > 0) {
                headers[line.substring(0, colon)] =
                    line.substring(colon + 1)
            }
        }

        when (command) {
            "CONNECTED" -> {
                connected = true
                listener.onConnected()
            }
            "MESSAGE" -> listener.onMessage(
                headers["destination"] ?: "",
                body
            )
            "ERROR" -> listener.onError(
                body.ifBlank { "STOMP server error" }
            )
        }
    }

    fun subscribe(
        destination: String,
        id: String = UUID.randomUUID().toString()
    ): Boolean {
        if (!connected) return false

        return sendFrame(
            "SUBSCRIBE",
            mapOf(
                "id" to id,
                "destination" to destination,
                "ack" to "auto"
            )
        )
    }

    fun sendMessage(
        destination: String,
        body: String,
        headers: Map<String, String> = emptyMap()
    ): Boolean {
        if (!connected) return false

        val messageHeaders = mutableMapOf(
            "destination" to destination,
            "content-type" to "application/json"
        )
        messageHeaders.putAll(headers)

        return sendFrame("SEND", messageHeaders, body)
    }

    private fun sendFrame(
        command: String,
        headers: Map<String, String>,
        body: String = ""
    ): Boolean {
        val frame = buildString {
            append(command)
            append('\n')
            headers.forEach { (key, value) ->
                append(key)
                append(':')
                append(value)
                append('\n')
            }
            append('\n')
            append(body)
            append('\u0000')
        }

        return webSocket?.send(frame) ?: false
    }

    fun disconnect() {
        if (connected) {
            sendFrame(
                "DISCONNECT",
                mapOf("receipt" to UUID.randomUUID().toString())
            )
        }

        connected = false
        webSocket?.close(1000, "Client disconnected")
        webSocket = null
    }

    fun isConnected(): Boolean = connected
}
