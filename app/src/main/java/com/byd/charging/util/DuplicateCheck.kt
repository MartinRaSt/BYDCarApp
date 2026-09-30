package com.byd.charging.util

import com.byd.charging.data.ChargingSession

/** Hledani pravdepodobne duplicitniho zaznamu mezi zaznamy tehoz dne. */
object DuplicateCheck {

    /** Okno v minutach, ve kterem se dva zacatky povazuji za "stejny cas". */
    const val TIME_WINDOW_MIN = 15

    /** Cas, ktery formular uklada, kdyz uzivatel zadny cas nezadal. */
    const val UNSET_TIME = "00:00"

    /**
     * Vrati prvni zaznam z [sameDay], ktery je pravdepodobnou duplicitou [session], jinak null.
     *
     * Duplicita musi mit stejny typ (benzin a elektrina v jeden den jsou dve ruzna cerpani)
     * a navic shodny nenulovy pocatecni stav elektromeru auta nebo elektromeru garaze,
     * nebo oba zadane zacatky do 15 minut. Nezadany elektromer (0) se neporovnava - u garaze
     * lze vyplnit jen jeden z elektromeru, nebo zadny.
     * Nezadany cas (00:00) se s nicim neporovnava, jinak by kazde dva zaznamy bez casu
     * v jeden den vypadaly jako duplicita.
     */
    fun find(session: ChargingSession, sameDay: List<ChargingSession>): ChargingSession? =
        sameDay.find { existing -> isDuplicate(existing, session) }

    /** True pokud [existing] vypada jako tentyz zaznam jako [session]. */
    fun isDuplicate(existing: ChargingSession, session: ChargingSession): Boolean {
        if (session.id != 0L && existing.id == session.id) return false // editace sebe sama
        if (existing.date != session.date) return false
        if (existing.type != session.type) return false

        if (session.startMeterKwh > 0 && existing.startMeterKwh == session.startMeterKwh) return true
        if (session.garageMeterStartKwh > 0 && existing.garageMeterStartKwh == session.garageMeterStartKwh) return true

        val bothTimesSet = existing.startTime.trim() != UNSET_TIME && session.startTime.trim() != UNSET_TIME
        return bothTimesSet && DateUtil.absMinutesDiff(existing.startTime, session.startTime) < TIME_WINDOW_MIN
    }
}
