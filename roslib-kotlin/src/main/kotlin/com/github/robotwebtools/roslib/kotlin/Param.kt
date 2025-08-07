package com.github.robotwebtools.roslib.kotlin

import kotlinx.serialization.KSerializer

class Param<T>(
    private val ros: Ros,
    val name: String,
    private val serializer: KSerializer<T>
) {
    private val getParamService: Service<GetParamRequest, GetParamResponse>
    private val setParamService: Service<SetParamRequest, SetParamResponse>
    private val deleteParamService: Service<DeleteParamRequest, DeleteParamResponse>

    init {
        getParamService = Service(
            ros,
            "/rosapi/get_param",
            "rosapi/GetParam",
            GetParamRequest.serializer(),
            GetParamResponse.serializer()
        )

        setParamService = Service(
            ros,
            "/rosapi/set_param",
            "rosapi/SetParam",
            SetParamRequest.serializer(),
            SetParamResponse.serializer()
        )

        deleteParamService = Service(
            ros,
            "/rosapi/delete_param",
            "rosapi/DeleteParam",
            DeleteParamRequest.serializer(),
            DeleteParamResponse.serializer()
        )
    }

    fun get(callback: (T) -> Unit) {
        val request = GetParamRequest(name = name)
        getParamService.callService(request) { response ->
            // The response.value is a JSON string that needs to be decoded.
            val value = rosJson.decodeFromString(serializer, response.value)
            callback.invoke(value)
        }
    }

    fun set(value: T, callback: (() -> Unit)? = null) {
        val jsonValue = rosJson.encodeToString(serializer, value)
        val request = SetParamRequest(name = name, value = jsonValue)
        setParamService.callService(request) {
            // Response is empty.
            callback?.invoke()
        }
    }

    fun delete(callback: (() -> Unit)? = null) {
        val request = DeleteParamRequest(name = name)
        deleteParamService.callService(request) {
            // Response is empty.
            callback?.invoke()
        }
    }
}
