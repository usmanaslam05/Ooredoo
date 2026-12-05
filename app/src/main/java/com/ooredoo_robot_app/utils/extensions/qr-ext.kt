package com.ooredoo_robot_app.utils.extensions

import android.graphics.Bitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import androidx.core.graphics.createBitmap
import android.graphics.Color
import android.util.Log
import androidx.core.graphics.set

fun String.toQrCode(size: Int): Bitmap? {
    return try {
        Log.d("QR_CODE", this)
        val bitMatrix = QRCodeWriter().encode(
            this,
            BarcodeFormat.QR_CODE,
            size,
            size
        )

        val bitmap = createBitmap(size, size)

        for (x in 0 until size) {
            for (y in 0 until size) {
                bitmap[x, y] = if (bitMatrix[x, y]) Color.BLACK
                else Color.WHITE
            }
        }
        Log.d("QR_CODE",bitmap.toString())
        bitmap
    } catch (e: Exception) {
        Log.e("QR_CODE", e.toString())
        null
    }
}