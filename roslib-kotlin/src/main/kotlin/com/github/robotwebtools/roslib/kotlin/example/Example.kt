package com.github.robotwebtools.roslib.kotlin.example

import com.github.robotwebtools.roslib.kotlin.*
import kotlinx.serialization.builtins.serializer

fun main() {
    val ros = Ros("ws://localhost:9090")

    ros.onConnection = {
        println("Connected to ROS.")
    }

    ros.onClose = {
        println("Connection to ROS closed.")
    }

    ros.onError = {
        println("Error connecting to ROS: ${it?.message}")
    }

    ros.connect()

    // Give some time for the connection to be established.
    // In a real application, you would wait for the onConnection callback.
    Thread.sleep(1000)

    if (!ros.isConnected) {
        println("Failed to connect to ROS. Exiting.")
        return
    }

    // Publishing a Topic
    val cmdVel = Topic(
        ros,
        "/cmd_vel",
        "geometry_msgs/Twist",
        Twist.serializer()
    )

    val twist = Twist(
        linear = Vector3(0.1, 0.2, 0.3),
        angular = Vector3(-0.1, -0.2, -0.3)
    )
    cmdVel.publish(twist)
    println("Published message to /cmd_vel")

    // Subscribing to a Topic
    val listener = Topic(
        ros,
        "/listener",
        "std_msgs/String",
        RosString.serializer()
    )

    listener.subscribe { message ->
        println("Received message on ${listener.name}: ${message.data}")
    }
    println("Subscribed to /listener")


    // Calling a service
    val addTwoIntsClient = Service(
        ros,
        "/add_two_ints",
        "rospy_tutorials/AddTwoInts",
        AddTwoIntsRequest.serializer(),
        AddTwoIntsResponse.serializer()
    )

    val request = AddTwoIntsRequest(a = 1, b = 2)
    addTwoIntsClient.callService(request) { response ->
        println("Result for service call on ${addTwoIntsClient.name}: ${response.sum}")
    }
    println("Called service /add_two_ints")

    // Advertising a Service
    val setBoolServer = Service(
        ros,
        "/set_bool",
        "std_srvs/SetBool",
        SetBoolRequest.serializer(),
        SetBoolResponse.serializer()
    )

    setBoolServer.advertise { req ->
        println("Received service request on ${setBoolServer.name}: ${req.data}")
        SetBoolResponse(success = true, message = "Set successfully")
    }
    println("Advertised service /set_bool")


    // Setting a param value
    val maxVelX = Param(
        ros,
        "max_vel_x",
        Double.serializer()
    )
    maxVelX.set(0.8) {
        println("Set param max_vel_x to 0.8")
    }

    // Getting a param value
    maxVelX.get { value ->
        println("Got param max_vel_x: $value")
    }

    // Keep the application running for a while to receive messages.
    Thread.sleep(5000)

    ros.disconnect()
}
