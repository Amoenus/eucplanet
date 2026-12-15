package com.eried.eucplanet.ble

import com.eried.eucplanet.data.model.HeadlightMode

/** Model-specific choices for the shared Veteran command and telemetry paths. */
internal sealed class VeteranControlProfile(
    private val lightWrite: LightWrite = LightWrite.HIGH_BEAM_PAIR,
    val measuresHeadlight: Boolean = false,
    val alarmWrite: AlarmWrite = AlarmWrite.LEGACY,
    val capabilities: WheelCapabilities = WheelCapabilities.VETERAN,
) {
    enum class LightWrite { HIGH_BEAM_PAIR, ASCII }
    enum class AlarmWrite { LEGACY, BANK_2 }

    fun setLight(on: Boolean): ByteArray = when (lightWrite) {
        LightWrite.HIGH_BEAM_PAIR -> VeteranCommands.setHighBeam(on)
        LightWrite.ASCII -> VeteranCommands.setLight(on)
    }

    fun setLightFollowup(on: Boolean): ByteArray? = when (lightWrite) {
        LightWrite.HIGH_BEAM_PAIR -> VeteranCommands.setHighBeamCompanion(on)
        LightWrite.ASCII -> null
    }

    open fun selectableHeadlightModes(build: Int?): List<HeadlightMode> = emptyList()

    open fun setHeadlightMode(mode: HeadlightMode, build: Int?): ByteArray? = null

    companion object {
        fun forModel(model: VeteranModel?): VeteranControlProfile =
            NosfetControlProfile.forModel(model) ?: when (model) {
                VeteranModel.SHERMAN, VeteranModel.SHERMAN_MAX -> LegacyShermanControlProfile
                else -> DefaultVeteranControlProfile
            }
    }
}

private object DefaultVeteranControlProfile : VeteranControlProfile()

private object LegacyShermanControlProfile : VeteranControlProfile(lightWrite = VeteranControlProfile.LightWrite.ASCII)
