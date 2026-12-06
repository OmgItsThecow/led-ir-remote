package com.omgitsthecow.ledirremote

/**
 * Encodes 8-bit address and command bytes into a 38 kHz NEC IR pulse/space pattern (in microseconds).
 */
object NecIrEncoder {
    const val CARRIER_FREQUENCY_HZ = 38_000

    private const val HEADER_MARK_US = 9000
    private const val HEADER_SPACE_US = 4500
    private const val BIT_MARK_US = 560
    private const val ONE_SPACE_US = 1690
    private const val ZERO_SPACE_US = 560
    private const val STOP_MARK_US = 560

    fun encode(address: Int, command: Int, addressHigh: Int = address.inv() and 0xFF): IntArray {
        val pattern = ArrayList<Int>(68)
        pattern.add(HEADER_MARK_US)
        pattern.add(HEADER_SPACE_US)

        val addr = address and 0xFF
        val addrInv = addressHigh and 0xFF
        val cmd = command and 0xFF
        val cmdInv = cmd.inv() and 0xFF

        appendByte(pattern, addr)
        appendByte(pattern, addrInv)
        appendByte(pattern, cmd)
        appendByte(pattern, cmdInv)

        pattern.add(STOP_MARK_US)
        return pattern.toIntArray()
    }

    private fun appendByte(pattern: MutableList<Int>, value: Int) {
        for (bit in 0 until 8) {
            pattern.add(BIT_MARK_US)
            val isOne = ((value ushr bit) and 1) == 1
            pattern.add(if (isOne) ONE_SPACE_US else ZERO_SPACE_US)
        }
    }
}
