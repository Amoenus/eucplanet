package com.eried.eucplanet.ble

import com.eried.eucplanet.ble.VeteranControlProfile.AlarmWrite
import com.eried.eucplanet.ble.VeteranControlProfile.LightWrite
import com.eried.eucplanet.data.model.HeadlightReadback

/** NOSFET model mappings for the shared Veteran packet builders. */
internal class NosfetControlProfile private constructor(
    alarmWrite: AlarmWrite = AlarmWrite.BANK_2,
    private val highBeamBuilds: Set<Int> = emptySet(),
) : VeteranControlProfile(
    lightWrite = LightWrite.ASCII,
    measuresHeadlight = true,
    alarmWrite = alarmWrite,
    capabilities = nosfetCapabilities,
) {
    companion object {
        private val nosfetCapabilities = WheelCapabilities.VETERAN.copy(hasLock = false)

        // Binary 1 selects Low on older builds of the same model.
        private val profiles = mapOf(
            VeteranModel.NOSFET_APEX to NosfetControlProfile(alarmWrite = AlarmWrite.LEGACY),
            VeteranModel.NOSFET_AERO to NosfetControlProfile(highBeamBuilds = setOf(502_007)),
            VeteranModel.NOSFET_AEON to NosfetControlProfile(highBeamBuilds = setOf(503_005)),
            VeteranModel.NOSFET_XENO to NosfetControlProfile(highBeamBuilds = setOf(504_005)),
        )

        fun forModel(model: VeteranModel?): NosfetControlProfile? = profiles[model]
    }

    fun supportsHighBeam(build: Int?): Boolean = build != null && build in highBeamBuilds

    fun setHeadlightMode(mode: HeadlightReadback.Level): ByteArray? = when (mode) {
        HeadlightReadback.Level.OFF -> setLight(false)
        HeadlightReadback.Level.LOW -> setLight(true)
        HeadlightReadback.Level.HIGH -> VeteranCommands.setNosfetHighBeam()
        HeadlightReadback.Level.MEDIUM -> null
    }
}
