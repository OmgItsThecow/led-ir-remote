package com.omgitsthecow.ledirremote

import android.content.Context
import android.hardware.ConsumerIrManager

class IrTransmitter(context: Context) {
    private val irManager = context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

    val hasIrEmitter: Boolean
        get() = irManager?.hasIrEmitter() == true

    fun sendNecCommand(
        command: Int,
        address: Int = 0x00,
        addressHigh: Int = address.inv() and 0xFF
    ): Boolean {
        val manager = irManager ?: return false
        if (!manager.hasIrEmitter()) return false

        val pattern = NecIrEncoder.encode(
            address = address,
            command = command,
            addressHigh = addressHigh
        )
        manager.transmit(NecIrEncoder.CARRIER_FREQUENCY_HZ, pattern)
        return true
    }
}
