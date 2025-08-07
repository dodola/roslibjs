package com.github.robotwebtools.roslib.kotlin

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.*
import okio.ByteString
import java.util.concurrent.atomic.AtomicLong

class Ros(private val url: String) {

    private var client: OkHttpClient = OkHttpClient()
    private var webSocket: WebSocket? = null
    private val idCounter = AtomicLong(0)
    private val messageCallbacks = mutableMapOf<String, (JsonElement) -> Unit>()
    private val serviceCallbacks = mutableMapOf<String, (JsonElement) -> Unit>()
    private val advertisedServices = mutableMapOf<String, (String, JsonElement) -> Unit>()

    var isConnected: Boolean = false
        private set

    var onConnection: (() -> Unit)? = null
    var onClose: (() -> Unit)? = null
    var onError: ((Throwable?) -> Unit)? = null

    fun addMessageCallback(topic: String, callback: (JsonElement) -> Unit) {
        messageCallbacks[topic] = callback
    }

    fun removeMessageCallback(topic: String) {
        messageCallbacks.remove(topic)
    }

    fun addServiceCallback(id: String, callback: (JsonElement) -> Unit) {
        serviceCallbacks[id] = callback
    }

    fun removeServiceCallback(id: String) {
        serviceCallbacks.remove(id)
    }

    fun addAdvertisedService(serviceName: String, callback: (String, JsonElement) -> Unit) {
        advertisedServices[serviceName] = callback
    }

    fun removeAdvertisedService(serviceName: String) {
        advertisedServices.remove(serviceName)
    }

    fun connect() {
        val request = Request.Builder().url(url).build()
        webSocket = client.newWebSocket(request, RosWebSocketListener())
    }

    fun disconnect() {
        webSocket?.close(1000, "Normal closure")
    }

    fun send(message: String) {
        if (isConnected) {
            webSocket?.send(message)
        } else {
            println("Warning: Trying to send a message but not connected.")
        }
    }

    fun getNextId(): String {
        return idCounter.incrementAndGet().toString()
    }

    private inner class RosWebSocketListener : WebSocketListener() {
        override fun onOpen(webSocket: WebSocket, response: Response) {
            isConnected = true
            println("Connection opened")
            onConnection?.invoke()
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            try {
                val jsonObject = rosJson.parseToJsonElement(text).jsonObject
                when (jsonObject["op"]?.jsonPrimitive?.content) {
                    "publish" -> {
                        val topic = jsonObject["topic"]?.jsonPrimitive?.content
                        if (topic != null) {
                            val callback = messageCallbacks[topic]
                            val msg = jsonObject["msg"]
                            if (callback != null && msg != null) {
                                callback.invoke(msg)
                            }
                        }
                    }
                    "service_response" -> {
                        val id = jsonObject["id"]?.jsonPrimitive?.content
                        if (id != null) {
                            val callback = serviceCallbacks[id]
                            val values = jsonObject["values"]
                            if (callback != null && values != null) {
                                callback.invoke(values)
                            }
                        }
                    }
                    "call_service" -> {
                        val service = jsonObject["service"]?.jsonPrimitive?.content
                        if (service != null) {
                            val callback = advertisedServices[service]
                            val id = jsonObject["id"]?.jsonPrimitive?.content
                            val args = jsonObject["args"]
                            if (callback != null && id != null && args != null) {
                                callback.invoke(id, args)
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                println("Error parsing message: $text")
                onError?.invoke(e)
            }
        }

        override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
            println("Received binary message")
        }

        override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
            println("Connection closing: $code / $reason")
            webSocket.close(1000, null)
        }

        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
            isConnected = false
            println("Connection closed: $code / $reason")
            onClose?.invoke()
        }

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            isConnected = false
            println("Connection failure: ${t.message}")
            onError?.invoke(t)
        }
    }
}
