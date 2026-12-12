package com.byd.charging.util

import com.byd.charging.data.ChargingSession
import com.byd.charging.data.ChargingType

/**
 * Values pre-filled into the form of a new record.
 *
 * Everything is derived from the records already in the database, so this feature
 * needs no schema change and no stored settings: the "remembered" value of a type
 * is simply the value of the latest record of that type.
 */
object FormDefaults {

    /** Latest record overall, in the order used by all calculations (date, time, id). */
    fun latest(sessions: List<ChargingSession>): ChargingSession? =
        sessions.maxWithOrNull(EvCalc.CHRONOLOGICAL)

    /** Latest record of the given type, or null when the type was never used. */
    fun latestOfType(sessions: List<ChargingSession>, type: ChargingType): ChargingSession? =
        latest(sessions.filter { it.type == type })

    /** Highest odometer reading entered so far, or null when none was entered. */
    fun odometer(sessions: List<ChargingSession>): Double? =
        sessions.maxOfOrNull { it.odometer }?.takeIf { it > 0.0 }

    /** Main meter start of the next record = end reading of [last] (start when end is missing). */
    fun nextMainMeter(last: ChargingSession): Double? =
        (if (last.mainMeterEndKwh > 0.0) last.mainMeterEndKwh else last.mainMeterKwh).takeIf { it > 0.0 }

    /** Garage meter start of the next record = end reading of [last] (start when end is missing). */
    fun nextGarageMeter(last: ChargingSession): Double? =
        (if (last.garageMeterEndKwh > 0.0) last.garageMeterEndKwh else last.garageMeterStartKwh).takeIf { it > 0.0 }
}
