package com.sanketra.app.data.wearable

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.util.UUID

class WearableSosPacketTest {
    @Test
    fun roundTripsEverySupportedSource() {
        WearableSosPacket.Source.entries.forEach { source ->
            val original = WearableSosPacket(
                source = source,
                eventId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000"),
                deviceTimestampEpochMs = 1_798_123_456_789L,
                flags = 3
            )
            assertEquals(original, WearableSosPacket.decode(original.encode()))
        }
    }

    @Test
    fun rejectsWrongLength() {
        assertThrows(IllegalArgumentException::class.java) { WearableSosPacket.decode(ByteArray(12)) }
    }

    @Test
    fun rejectsWrongMagic() {
        val frame = sample().encode().also { it[0] = 0 }
        assertThrows(IllegalArgumentException::class.java) { WearableSosPacket.decode(frame) }
    }

    @Test
    fun rejectsUnsupportedVersion() {
        val frame = sample().encode().also { it[2] = 2 }
        assertThrows(IllegalArgumentException::class.java) { WearableSosPacket.decode(frame) }
    }

    @Test
    fun rejectsUnknownSource() {
        val frame = sample().encode().also { it[3] = 99 }
        assertThrows(IllegalArgumentException::class.java) { WearableSosPacket.decode(frame) }
    }

    @Test
    fun rejectsNonZeroReservedByte() {
        val frame = sample().encode().also { it[5] = 1 }
        assertThrows(IllegalArgumentException::class.java) { WearableSosPacket.decode(frame) }
    }

    @Test
    fun rejectsInvalidTimestamp() {
        val frame = sample().encode()
        for (i in 22 until 30) frame[i] = 0
        assertThrows(IllegalArgumentException::class.java) { WearableSosPacket.decode(frame) }
    }

    private fun sample() = WearableSosPacket(
        source = WearableSosPacket.Source.PHYSICAL_BUTTON,
        eventId = UUID.randomUUID(),
        deviceTimestampEpochMs = 1_798_123_456_789L
    )
}
