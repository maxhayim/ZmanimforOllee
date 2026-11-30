package com.maxhayim.zmanimforollee

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.OffsetDateTime

class BleMessageTest {

    @Test
    fun `digits zero-pad the hour, no leading zero dropped like a 12-hour clock would`() {
        val time = OffsetDateTime.parse("2026-10-23T06:53:00-04:00")
        assertEquals("0653", BleMessage.digits(time))
    }

    @Test
    fun `digits use 12-hour, not 24-hour, for afternoon times`() {
        val time = OffsetDateTime.parse("2026-10-23T18:08:00-04:00")
        assertEquals("0608", BleMessage.digits(time))
    }

    @Test
    fun `noon and midnight both render as 12`() {
        assertEquals("1200", BleMessage.digits(OffsetDateTime.parse("2026-10-23T12:00:00-04:00")))
        assertEquals("1200", BleMessage.digits(OffsetDateTime.parse("2026-10-23T00:00:00-04:00")))
    }

    @Test
    fun `forZman prefixes urgent and PM flags before the digits`() {
        val zman = Zman("Candle lighting", OffsetDateTime.parse("2026-10-23T18:08:00-04:00"))
        assertEquals("1" + "1" + "0608", BleMessage.forZman(zman, urgent = true))
        assertEquals("0" + "1" + "0608", BleMessage.forZman(zman, urgent = false))
    }

    @Test
    fun `forZman's PM flag is 0 before noon`() {
        val zman = Zman("Alot HaShachar", OffsetDateTime.parse("2026-10-23T06:53:00-04:00"))
        assertEquals("0" + "0" + "0653", BleMessage.forZman(zman, urgent = false))
    }

    @Test
    fun `displayText is human-readable, for the app UI only`() {
        assertEquals("6:53 AM", BleMessage.displayText(OffsetDateTime.parse("2026-10-23T06:53:00-04:00")))
        assertEquals("6:08 PM", BleMessage.displayText(OffsetDateTime.parse("2026-10-23T18:08:00-04:00")))
        assertEquals("12:00 PM", BleMessage.displayText(OffsetDateTime.parse("2026-10-23T12:00:00-04:00")))
        assertEquals("12:00 AM", BleMessage.displayText(OffsetDateTime.parse("2026-10-23T00:00:00-04:00")))
    }
}
