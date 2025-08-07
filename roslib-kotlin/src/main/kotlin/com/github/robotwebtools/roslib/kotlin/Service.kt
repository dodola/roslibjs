package com.github.robotwebtools.roslib.kotlin

import kotlinx.serialization.KSerializer

class Service<T, R>(
    private val ros: Ros,
    val name: String,
    private val serviceType: String,
    private val requestSerializer: KSerializer<T>,
    private val responseSerializer: KSerializer<R>
) {
    private var isAdvertised = false

    fun callService(request: T, callback: (R) -> Unit) {
        val id = "call_service:$name:${ros.getNextId()}"
        ros.addServiceCallback(id) { jsonElement ->
            val response = rosJson.decodeFromJsonElement(responseSerializer, jsonElement)
            callback.invoke(response)
            ros.removeServiceCallback(id)
        }

        val callServiceMessage = CallService(
            id = id,
            service = name,
            args = request
        )
        val jsonMessage = rosJson.encodeToString(CallService.serializer(requestSerializer), callServiceMessage)
        ros.send(jsonMessage)
    }

    fun advertise(callback: (T) -> R) {
        if (isAdvertised) {
            return
        }

        ros.addAdvertisedService(name) { id, requestElement ->
            val request = rosJson.decodeFromJsonElement(requestSerializer, requestElement)
            val responseData = callback.invoke(request)
            val responseMessage = ServiceResponse(
                op = "service_response",
                id = id,
                service = name,
                values = responseData,
                result = true // Assuming success, error handling can be added later
            )
            val jsonMessage = rosJson.encodeToString(ServiceResponse.serializer(responseSerializer), responseMessage)
            ros.send(jsonMessage)
        }

        val advertiseServiceMessage = AdvertiseService(
            service = name,
            type = serviceType
        )
        val jsonMessage = rosJson.encodeToString(AdvertiseService.serializer(), advertiseServiceMessage)
        ros.send(jsonMessage)
        isAdvertised = true
    }

    fun unadvertise() {
        if (!isAdvertised) {
            return
        }
        ros.removeAdvertisedService(name)
        val unadvertiseServiceMessage = UnadvertiseService(
            service = name
        )
        val jsonMessage = rosJson.encodeToString(UnadvertiseService.serializer(), unadvertiseServiceMessage)
        ros.send(jsonMessage)
        isAdvertised = false
    }
}
