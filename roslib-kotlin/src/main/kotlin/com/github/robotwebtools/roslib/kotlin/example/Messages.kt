package com.github.robotwebtools.roslib.kotlin.example

import kotlinx.serialization.Serializable

// std_msgs/String
@Serializable
data class RosString(val data: String)

// geometry_msgs/Vector3
@Serializable
data class Vector3(val x: Double, val y: Double, val z: Double)

// geometry_msgs/Twist
@Serializable
data class Twist(val linear: Vector3, val angular: Vector3)

// rospy_tutorials/AddTwoInts
@Serializable
data class AddTwoIntsRequest(val a: Long, val b: Long)

@Serializable
data class AddTwoIntsResponse(val sum: Long)

// std_srvs/SetBool
@Serializable
data class SetBoolRequest(val data: Boolean)

@Serializable
data class SetBoolResponse(val success: Boolean, val message: String)
