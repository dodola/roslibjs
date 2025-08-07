package com.github.robotwebtools.roslib.kotlin

import kotlinx.serialization.KSerializer

class Topic<T>(
    private val ros: Ros,
    val name: String,
    private val messageType: String,
    private val serializer: KSerializer<T>
) {
    private var isAdvertised = false
    private var isSubscribed = false

    fun advertise() {
        if (isAdvertised) {
            return
        }
        val advertiseMessage = Advertise(
            id = "advertise:$name:${ros.getNextId()}",
            topic = name,
            type = messageType
        )
        val jsonMessage = rosJson.encodeToString(Advertise.serializer(), advertiseMessage)
        ros.send(jsonMessage)
        isAdvertised = true
    }

    fun unadvertise() {
        if (!isAdvertised) {
            return
        }
        val unadvertiseMessage = Unadvertise(
            id = "unadvertise:$name:${ros.getNextId()}",
            topic = name
        )
        val jsonMessage = rosJson.encodeToString(Unadvertise.serializer(), unadvertiseMessage)
        ros.send(jsonMessage)
        isAdvertised = false
    }

    fun publish(message: T) {
        if (!isAdvertised) {
            advertise()
        }
        val publishMessage = Publish(
            id = "publish:$name:${ros.getNextId()}",
            topic = name,
            msg = message
        )
        val jsonMessage = rosJson.encodeToString(Publish.serializer(serializer), publishMessage)
        ros.send(jsonMessage)
    }

    fun subscribe(callback: (T) -> Unit) {
        if (isSubscribed) {
            return
        }
        ros.addMessageCallback(name) { jsonElement ->
            val message = rosJson.decodeFromJsonElement(serializer, jsonElement)
            callback.invoke(message)
        }

        val subscribeMessage = Subscribe(
            id = "subscribe:$name:${ros.getNextId()}",
            topic = name,
            type = messageType
        )
        val jsonMessage = rosJson.encodeToString(Subscribe.serializer(), subscribeMessage)
        ros.send(jsonMessage)
        isSubscribed = true
    }

    fun unsubscribe() {
        if (!isSubscribed) {
            return
        }
        ros.removeMessageCallback(name)
        val unsubscribeMessage = Unsubscribe(
            id = "unsubscribe:$name:${ros.getNextId()}",
            topic = name
        )
        val jsonMessage = rosJson.encodeToString(Unsubscribe.serializer(), unsubscribeMessage)
        ros.send(jsonMessage)
        isSubscribed = false
    }
}
