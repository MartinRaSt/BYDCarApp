package com.byd.charging.util

import com.byd.charging.data.ChargingSession
import com.byd.charging.data.ChargingType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Remembered values for a new record: taken from the latest record of the same type. */
class FormDefaultsTest {

    private fun rec(
        id: Long,
        type: ChargingType,
        date: String,
        start: String = "10:00",
        power: Double = 0.0,
        odometer: Double = 0.0,
        garageStart: Double = 0.0,
        garageEnd: Double = 0.0,
        mainStart: Double = 0.0,
        mainEnd: Double = 0.0
    ) = ChargingSession(
        id = id, date = date, startTime = start, endTime = start, powerKw = power,
        startMeterKwh = 0.0, chargedKwh = 5.0, mainMeterKwh = mainStart, chargingType = type.name,
        mainMeterEndKwh = mainEnd, garageMeterStartKwh = garageStart, garageMeterEndKwh = garageEnd,
        odometer = odometer
    )

    private val history = listOf(
        rec(1, ChargingType.PUBLIC, "2026-12-01", power = 6.6, odometer = 1000.0),
        rec(2, ChargingType.HOME_GRID, "2026-12-05", power = 1.9, odometer = 1100.0),
        rec(3, ChargingType.GARAGE, "2026-12-03", garageStart = 100.0, garageEnd = 112.5,
            mainStart = 5000.0, mainEnd = 5012.0),
        rec(4, ChargingType.GARAGE, "2026-11-20", garageStart = 80.0, garageEnd = 100.0),
        // same day as id 2 but later time: the latest record overall, without odometer
        rec(5, ChargingType.HOME_GRID, "2026-12-05", start = "18:00", power = 2.2)
    )

    @Test
    fun `each type remembers its own power`() {
        assertEquals(6.6, FormDefaults.latestOfType(history, ChargingType.PUBLIC)!!.powerKw, 0.0)
        assertEquals(2.2, FormDefaults.latestOfType(history, ChargingType.HOME_GRID)!!.powerKw, 0.0)
    }

    @Test
    fun `unused type has no remembered values`() {
        assertNull(FormDefaults.latestOfType(history, ChargingType.HOME_FVE))
    }

    @Test
    fun `garage meters start at the end of the latest garage charging`() {
        val lastGarage = FormDefaults.latestOfType(history, ChargingType.GARAGE)!!
        assertEquals(3L, lastGarage.id)
        assertEquals(112.5, FormDefaults.nextGarageMeter(lastGarage)!!, 0.0)
        assertEquals(5012.0, FormDefaults.nextMainMeter(lastGarage)!!, 0.0)
    }

    @Test
    fun `missing end reading falls back to start, missing both gives null`() {
        assertEquals(80.0, FormDefaults.nextGarageMeter(rec(9, ChargingType.GARAGE, "2026-01-01", garageStart = 80.0))!!, 0.0)
        assertNull(FormDefaults.nextGarageMeter(rec(9, ChargingType.GARAGE, "2026-01-01")))
    }

    @Test
    fun `latest uses date and time, odometer is the highest entered`() {
        assertEquals(5L, FormDefaults.latest(history)!!.id)
        assertEquals(1100.0, FormDefaults.odometer(history)!!, 0.0)
        assertNull(FormDefaults.odometer(emptyList()))
        assertNull(FormDefaults.latest(emptyList()))
    }
}
