package com.github.robotwebtools.roslib.kotlin

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Base class for all rosbridge protocol messages.
 * The 'op' field is used as a class discriminator.
 */
@Serializable
sealed class RosMessage

// Messages sent from the client to rosbridge

@Serializable
@SerialName("advertise")
data class Advertise(
    val op: String = "advertise",
    val id: String,
    val topic: String,
    val type: String,
    val latch: Boolean = false,
    val queue_size: Int = 100
) : RosMessage()

@Serializable
@SerialName("unadvertise")
data class Unadvertise(
    val op: String = "unadvertise",
    val id: String,
    val topic: String
) : RosMessage()

@Serializable
@SerialName("publish")
data class Publish<T>(
    val op: String = "publish",
    val id: String,
    val topic: String,
    val msg: T,
    val latch: Boolean = false
) : RosMessage()

@Serializable
@SerialName("subscribe")
data class Subscribe(
    val op: String = "subscribe",
    val id: String,
    val topic: String,
    val type: String,
    val compression: String = "none",
    val throttle_rate: Int = 0,
    val queue_length: Int = 0
) : RosMessage()

@Serializable
@SerialName("unsubscribe")
data class Unsubscribe(
    val op: String = "unsubscribe",
    val id: String,
    val topic: String
) : RosMessage()

@Serializable
@SerialName("call_service")
data class CallService<T>(
    val op: String = "call_service",
    val id: String,
    val service: String,
    val args: T? = null,
    @SerialName("fragment_size") val fragmentSize: Int? = null,
    val compression: String? = null
) : RosMessage()

@Serializable
@SerialName("advertise_service")
data class AdvertiseService(
    val op: String = "advertise_service",
    val type: String,
    val service: String
) : RosMessage()

@Serializable
@SerialName("unadvertise_service")
data class UnadvertiseService(
    val op: String = "unadvertise_service",
    val service: String
) : RosMessage()

// Messages received from rosbridge

@Serializable
@SerialName("service_response")
data class ServiceResponse<T>(
    val op: String = "service_response",
    val id: String,
    val service: String,
    val values: T? = null,
    val result: Boolean
) : RosMessage()

@Serializable
@SerialName("status")
data class Status(
    val op: String = "status",
    val id: String? = null,
    val level: String,
    val msg: String
) : RosMessage()

// Data classes for rosapi parameter services

@Serializable
data class GetParamRequest(val name: String)

@Serializable
data class GetParamResponse(val value: String)

@Serializable
data class SetParamRequest(val name: String, val value: String)

@Serializable
class SetParamResponse // Empty response

@Serializable
data class DeleteParamRequest(val name: String)

@Serializable
class DeleteParamResponse // Empty response
