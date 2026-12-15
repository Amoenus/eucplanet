package com.eried.eucplanet.ble

import com.eried.eucplanet.ble.VeteranControlProfile.AlarmWrite
import com.eried.eucplanet.ble.VeteranControlProfile.LightWrite
import com.eried.eucplanet.data.model.HeadlightMode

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
    private val headlightModeCommands = mapOf<HeadlightMode, () -> ByteArray>(
        HeadlightMode.OFF to { setLight(false) },
        HeadlightMode.LOW to { setLight(true) },
        HeadlightMode.HIGH to VeteranCommands::setNosfetHighBeam,
    )
    private val headlightModes = headlightModeCommands.keys.toList()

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

    override fun selectableHeadlightModes(build: Int?): List<HeadlightMode> =
        if (build != null && build in highBeamBuilds) headlightModes else emptyList()

    override fun setHeadlightMode(mode: HeadlightMode, build: Int?): ByteArray? {
        if (mode !in selectableHeadlightModes(build)) return null
        return headlightModeCommands[mode]?.invoke()
    }
}
