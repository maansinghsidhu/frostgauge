package com.northfield.frostgauge.ui

import com.northfield.frostgauge.domain.ChargeVerdict
import com.northfield.frostgauge.domain.PtEngine
import com.northfield.frostgauge.domain.UnitSystem
import java.util.Locale

object UnitFormatter {
    fun pressure(
        psig: Double,
        system: UnitSystem,
    ): String =
        if (system == UnitSystem.METRIC) {
            String.format(Locale.US, "%.2f bar", PtEngine.psigToBarGauge(psig))
        } else {
            String.format(Locale.US, "%.1f PSIG", psig)
        }

    fun pressureValueOnly(
        psig: Double,
        system: UnitSystem,
    ): String =
        if (system == UnitSystem.METRIC) {
            String.format(Locale.US, "%.2f", PtEngine.psigToBarGauge(psig))
        } else {
            String.format(Locale.US, "%.1f", psig)
        }

    fun pressureUnit(system: UnitSystem): String = if (system == UnitSystem.METRIC) "bar" else "PSIG"

    fun temp(
        tempF: Double,
        system: UnitSystem,
    ): String =
        if (system == UnitSystem.METRIC) {
            String.format(Locale.US, "%.1f °C", PtEngine.fahrenheitToCelsius(tempF))
        } else {
            String.format(Locale.US, "%.1f °F", tempF)
        }

    fun deltaTemp(
        deltaF: Double,
        system: UnitSystem,
    ): String =
        if (system == UnitSystem.METRIC) {
            String.format(Locale.US, "%.1f K", deltaF * 5.0 / 9.0)
        } else {
            String.format(Locale.US, "%.1f °F", deltaF)
        }

    fun verdictTone(verdict: ChargeVerdict): Int =
        when (verdict) {
            ChargeVerdict.OPTIMAL -> 0
            ChargeVerdict.LOW_LOAD, ChargeVerdict.RESTRICTION -> 1
            ChargeVerdict.UNDERCHARGED, ChargeVerdict.OVERCHARGED -> 2
        }
}
