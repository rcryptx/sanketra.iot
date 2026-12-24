package com.sanketra.app.data.wearable

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID

/**
 * Versioned, fixed-length wearable SOS frame.
 *
 * Frame layout (30 bytes, big-endian):
 * magic[2] | version[1] | source[1] | flags[1] | reserved[1] |
 * event UUID[16] | device timestamp UTC epoch-ms[8]
 *
 * This codec validates framing only. BLE link security and device authentication
 * are separate requirements and must be enforced before accepting real events.
 */
data class WearableSosPacket(
    val source: Source,
    val eventId: UUID,
    val deviceTimestampEpochMs: Long,
    val flags: Int = 0
) {
    enum class Source(val wireValue: Int) {
        PHYSICAL_BUTTON(1),
        GESTURE(2),
        CUSTOM_PATTERN(3);

        companion object {
            fun fromWire(value: Int): Source? = entries.firstOrNull { it.wireValue == value }
        }
    }

    fun encode(): ByteArray {
        require(deviceTimestampEpochMs > 0) { "Timestamp must be a positive UTC epoch-millisecond value." }
        require(flags in 0..0xFF) { "Flags must fit in one byte." }
        val buffer = ByteBuffer.allocate(FRAME_LENGTH).order(ByteOrder.BIG_ENDIAN)
        buffer.put(MAGIC_0)
        buffer.put(MAGIC_1)
        buffer.put(PROTOCOL_VERSION.toByte())
        buffer.put(source.wireValue.toByte())
        buffer.put(flags.toByte())
        buffer.put(0)
        buffer.putLong(eventId.mostSignificantBits)
        buffer.putLong(eventId.leastSignificantBits)
        buffer.putLong(deviceTimestampEpochMs)
        return buffer.array()
    }

    companion object {
        const val FRAME_LENGTH = 30
        const val PROTOCOL_VERSION = 1
        private const val MAGIC_0: Byte = 0x53
        private const val MAGIC_1: Byte = 0x4B

        fun decode(frame: ByteArray): WearableSosPacket {
            require(frame.size == FRAME_LENGTH) { "Invalid frame length: expected $FRAME_LENGTH bytes." }
            val buffer = ByteBuffer.wrap(frame).order(ByteOrder.BIG_ENDIAN)
            require(buffer.get() == MAGIC_0 && buffer.get() == MAGIC_1) { "Invalid SANKETRA frame marker." }
            val version = buffer.get().toInt() and 0xFF
            require(version == PROTOCOL_VERSION) { "Unsupported wearable protocol version: $version." }
            val sourceValue = buffer.get().toInt() and 0xFF
            val source = Source.fromWire(sourceValue)
                ?: throw IllegalArgumentException("Unknown SOS source: $sourceValue.")
            val flags = buffer.get().toInt() and 0xFF
            require(buffer.get().toInt() == 0) { "Reserved byte must be zero in protocol v1." }
            val eventId = UUID(buffer.long, buffer.long)
            val timestamp = buffer.long
            require(timestamp > 0) { "Invalid device timestamp." }
            return WearableSosPacket(source, eventId, timestamp, flags)
        }
    }
}


/** Reserved v1 GATT identifiers shared by firmware and Android. */
object WearableGattContract {
    val SERVICE_UUID: UUID = UUID.fromString("7b6a0001-8f2d-4a7e-9c31-5a6b7c8d9000")
    val SOS_EVENT_UUID: UUID = UUID.fromString("7b6a0002-8f2d-4a7e-9c31-5a6b7c8d9000")
    val DEVICE_INFO_UUID: UUID = UUID.fromString("7b6a0003-8f2d-4a7e-9c31-5a6b7c8d9000")
    val CONTROL_UUID: UUID = UUID.fromString("7b6a0004-8f2d-4a7e-9c31-5a6b7c8d9000")
}
