package com.maxhayim.zmanimforollee

import java.time.OffsetDateTime

/**
 * Builds the text this app writes to the watch's Forge RX characteristic. See
 * watchface/zmanim.js's header comment for the protocol this must match:
 * byte 0 is '1' (urgent) or '0' (routine), byte 1 is '1' (PM) or '0' (AM), the rest is
 * zero-padded 12-hour "HHMM" digits - no colon or letter suffix, since the watch lights
 * those with its own Ollee.drawColon/drawPM indicators (Forge Beta 2 or later).
 *
 * The watch is a 7-segment LCD, not pixels (docs/design-notes.md's "Watch display" section) -
 * favor digits over letters, so this always sends a time, never a zman name.
 */
object BleMessage {

    fun forZman(zman: Zman, urgent: Boolean): String {
        val flag = if (urgent) '1' else '0'
        val pm = if (zman.time.hour < 12) '0' else '1'
        return "$flag$pm${digits(zman.time)}"
    }

    /** "0653", "1208" - zero-padded 12-hour digits, sent to the watch. */
    fun digits(time: OffsetDateTime): String {
        val hour24 = time.hour
        val hour12 = if (hour24 % 12 == 0) 12 else hour24 % 12
        return "${hour12.toString().padStart(2, '0')}${time.minute.toString().padStart(2, '0')}"
    }

    /** "6:53 AM", "12:08 PM" - for the app's own status UI, never sent to the watch. */
    fun displayText(time: OffsetDateTime): String {
        val hour24 = time.hour
        val hour12 = if (hour24 % 12 == 0) 12 else hour24 % 12
        val suffix = if (hour24 < 12) "AM" else "PM"
        return "$hour12:${time.minute.toString().padStart(2, '0')} $suffix"
    }
}
