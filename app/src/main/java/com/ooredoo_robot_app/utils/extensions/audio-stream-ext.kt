package com.ooredoo_robot_app.utils.extensions

// Helper extension to convert read shorts to raw 16-bit little-endian PCM bytes
fun ShortArray.toPcmByteArray(samplesRead: Int): ByteArray {
    val bytes = ByteArray(samplesRead * 2)
    for (i in 0 until samplesRead) {
        val sample = this[i].toInt()
        bytes[i * 2] = (sample and 0xFF).toByte()
        bytes[i * 2 + 1] = ((sample shr 8) and 0xFF).toByte()
    }
    return bytes
}
