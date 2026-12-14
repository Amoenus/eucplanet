package com.eried.eucplanet.ble

import com.eried.eucplanet.ble.VeteranControlProfile.AlarmWrite
import com.eried.eucplanet.ble.VeteranControlProfile.LightWrite
import com.eried.eucplanet.data.model.HeadlightReadback

/** NOSFET model mappings for the shared Veteran packet builders. */
internal class NosfetControlProfile private constructor(
    alarmWrite: AlarmWrite,
) : VeteranControlProfile(
    lightWrite = LightWrite.ASCII,
    measuresHeadlight = true,
    alarmWrite = alarmWrite,
    capabilities = nosfetCapabilities,
) {
    companion object {
        private val nosfetCapabilities = WheelCapabilities.VETERAN.copy(hasLock = false)
        private val legacyAlarm = NosfetControlProfile(AlarmWrite.LEGACY)
        private val bank2Alarm = NosfetControlProfile(AlarmWrite.BANK_2)

        // Binary 1 selects Low on older builds of the same model.
        fun supportsHighBeam(model: VeteranModel?, build: Int?): Boolean = when (model) {
            VeteranModel.NOSFET_AERO -> build == 502_007
            VeteranModel.NOSFET_AEON -> build == 503_005
            VeteranModel.NOSFET_XENO -> build == 504_005
            else -> false
        }

        fun forModel(model: VeteranModel?): NosfetControlProfile? = when (model) {
            VeteranModel.NOSFET_APEX -> legacyAlarm
            VeteranModel.NOSFET_AERO, VeteranModel.NOSFET_AEON, VeteranModel.NOSFET_XENO -> bank2Alarm
            else -> null
        }
    }

    fun setHeadlightMode(mode: HeadlightReadback.Level): ByteArray? = when (mode) {
        HeadlightReadback.Level.OFF -> setLight(false)
        HeadlightReadback.Level.LOW -> setLight(true)
        HeadlightReadback.Level.HIGH -> VeteranCommands.setNosfetHighBeam()
        HeadlightReadback.Level.MEDIUM -> null
    }
}
