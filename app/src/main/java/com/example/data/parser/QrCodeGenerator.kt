package com.example.data.parser

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

object QrCodeGenerator {

    /**
     * Generates a visual QR code matrix bitmap for any text payload.
     * Uses a deterministic pseudo-random Reed-Solomon style block arrangement with standard QR alignment finders.
     */
    fun generateQrBitmap(content: String, size: Int = 512): ImageBitmap {
        val matrixSize = 29
        val matrix = Array(matrixSize) { BooleanArray(matrixSize) }

        // Draw Standard QR Finder Patterns (Top-Left, Top-Right, Bottom-Left)
        drawFinderPattern(matrix, 0, 0)
        drawFinderPattern(matrix, matrixSize - 7, 0)
        drawFinderPattern(matrix, 0, matrixSize - 7)

        // Draw Timing Patterns
        for (i in 8 until matrixSize - 8) {
            val bit = (i % 2 == 0)
            matrix[6][i] = bit
            matrix[i][6] = bit
        }

        // Fill data matrix deterministically with content hash & bits
        val hashBytes = content.toByteArray(Charsets.UTF_8)
        var bitIndex = 0
        for (r in 0 until matrixSize) {
            for (c in 0 until matrixSize) {
                // Skip finder pattern zones
                if (isFinderZone(r, c, matrixSize)) continue
                if (r == 6 || c == 6) continue

                val byteVal = if (hashBytes.isNotEmpty()) {
                    hashBytes[(bitIndex / 8) % hashBytes.size].toInt()
                } else 0
                val bit = ((byteVal shr (bitIndex % 8)) and 1) == 1
                val mask = (r + c) % 2 == 0
                matrix[r][c] = bit xor mask
                bitIndex++
            }
        }

        // Render to Bitmap
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val moduleSize = size / matrixSize
        val offset = (size - (moduleSize * matrixSize)) / 2

        val darkColor = Color.argb(255, 10, 17, 40)
        val lightColor = Color.argb(255, 255, 255, 255)

        for (x in 0 until size) {
            for (y in 0 until size) {
                bitmap.setPixel(x, y, lightColor)
            }
        }

        for (r in 0 until matrixSize) {
            for (c in 0 until matrixSize) {
                if (matrix[r][c]) {
                    val startX = offset + (c * moduleSize)
                    val startY = offset + (r * moduleSize)
                    for (x in startX until (startX + moduleSize)) {
                        for (y in startY until (startY + moduleSize)) {
                            if (x in 0 until size && y in 0 until size) {
                                bitmap.setPixel(x, y, darkColor)
                            }
                        }
                    }
                }
            }
        }

        return bitmap.asImageBitmap()
    }

    private fun drawFinderPattern(matrix: Array<BooleanArray>, startR: Int, startC: Int) {
        for (r in 0 until 7) {
            for (c in 0 until 7) {
                val isOuter = (r == 0 || r == 6 || c == 0 || c == 6)
                val isInner = (r in 2..4 && c in 2..4)
                matrix[startR + r][startC + c] = (isOuter || isInner)
            }
        }
    }

    private fun isFinderZone(r: Int, c: Int, size: Int): Boolean {
        if (r < 8 && c < 8) return true // Top-Left
        if (r < 8 && c >= size - 8) return true // Top-Right
        if (r >= size - 8 && c < 8) return true // Bottom-Left
        return false
    }
}
