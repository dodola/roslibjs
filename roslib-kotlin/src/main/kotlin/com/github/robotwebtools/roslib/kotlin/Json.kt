package com.github.robotwebtools.roslib.kotlin

import kotlinx.serialization.json.Json

/**
 * A configured instance of kotlinx.serialization.Json for rosbridge protocol.
 *
 * This instance is configured to handle the 'op' field as a class discriminator
 * for the sealed class RosMessage. It also ignores unknown keys, as rosbridge
 * might send extra fields.
 */
val rosJson = Json {
    classDiscriminator = "op"
    ignoreUnknownKeys = true
    coerceInputValues = true
    encodeDefaults = true
}
