package com.byd.charging.util

import com.byd.charging.data.ChargingSession
import com.byd.charging.data.ChargingType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** Testy hledani duplicitnich zaznamu - hlavne vice cerpani v jeden den. */
class DuplicateCheckTest {

    private fun rec(
        id: Long = 0,
        type: ChargingType = ChargingType.HOME_GRID,
        start: String = "00:00",
        meter: Double = 0.0,
        garage: Double = 0.0,
        date: String = "2026-09-30"
    ) = ChargingSession(
        id = id, date = date, startTime = start, endTime = start, powerKw = 0.0,
        startMeterKwh = meter, chargedKwh = 10.0, mainMeterKwh = 0.0, chargingType = type.name,
        garageMeterStartKwh = garage
    )

    @Test
    fun `benzin a elektrina v jeden den nejsou duplicita`() {
        val gas = rec(id = 1, type = ChargingType.GASOLINE, start = "10:00")
        val ev = rec(type = ChargingType.HOME_GRID, start = "10:05")
        assertNull(DuplicateCheck.find(ev, listOf(gas)))
    }

    @Test
    fun `dva zaznamy bez casu nejsou duplicita`() {
        val a = rec(id = 1)
        val b = rec()
        assertFalse(DuplicateCheck.isDuplicate(a, b))
    }

    @Test
    fun `stejny typ a blizky cas je duplicita`() {
        val a = rec(id = 1, start = "10:00")
        val b = rec(start = "09:50")
        assertSame(a, DuplicateCheck.find(b, listOf(a)))
    }

    @Test
    fun `stejny typ a vzdaleny cas neni duplicita`() {
        assertFalse(DuplicateCheck.isDuplicate(rec(id = 1, start = "08:00"), rec(start = "18:00")))
    }

    @Test
    fun `shodny stav elektromeru je duplicita i bez casu`() {
        assertTrue(DuplicateCheck.isDuplicate(rec(id = 1, meter = 1234.5), rec(meter = 1234.5)))
    }

    @Test
    fun `shodny elektromer u jineho typu neni duplicita`() {
        val a = rec(id = 1, type = ChargingType.GASOLINE, meter = 1234.5)
        assertFalse(DuplicateCheck.isDuplicate(a, rec(meter = 1234.5)))
    }

    @Test
    fun `editovany zaznam neni duplicitou sam sebe`() {
        val a = rec(id = 7, start = "10:00")
        assertNull(DuplicateCheck.find(a.copy(note = "zmena"), listOf(a)))
    }

    @Test
    fun `jiny den neni duplicita`() {
        assertFalse(DuplicateCheck.isDuplicate(rec(id = 1, start = "10:00", date = "2026-09-29"), rec(start = "10:00")))
    }

    @Test
    fun `garaz jen s garazovym elektromerem - shodny stav je duplicita`() {
        val a = rec(id = 1, type = ChargingType.GARAGE, garage = 500.0)
        assertTrue(DuplicateCheck.isDuplicate(a, rec(type = ChargingType.GARAGE, garage = 500.0)))
    }

    @Test
    fun `garaz bez elektromeru a bez casu neni duplicita`() {
        val a = rec(id = 1, type = ChargingType.GARAGE)
        assertFalse(DuplicateCheck.isDuplicate(a, rec(type = ChargingType.GARAGE)))
    }

    @Test
    fun `garaz s ruznym garazovym elektromerem a bez hlavniho neni duplicita`() {
        val a = rec(id = 1, type = ChargingType.GARAGE, garage = 500.0)
        assertFalse(DuplicateCheck.isDuplicate(a, rec(type = ChargingType.GARAGE, garage = 520.0)))
    }

    @Test
    fun `benzin s casem a nabijeni ve stejny cas nejsou duplicita`() {
        val gas = rec(id = 1, type = ChargingType.GASOLINE, start = "17:30")
        assertFalse(DuplicateCheck.isDuplicate(gas, rec(type = ChargingType.GARAGE, start = "17:30")))
    }

    @Test
    fun `dve tankovani benzinu ve stejny cas jsou duplicita`() {
        val gas = rec(id = 1, type = ChargingType.GASOLINE, start = "17:30")
        assertTrue(DuplicateCheck.isDuplicate(gas, rec(type = ChargingType.GASOLINE, start = "17:40")))
    }
}
