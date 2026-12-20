package nl.dicomcamera.app.scan

import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BarcodeDecoderTest {
    /** Renders [text] as a barcode and returns it as a luminance frame (black = 0, white = 255). */
    private fun frame(text: String, format: BarcodeFormat, w: Int, h: Int): ByteArray {
        val m = MultiFormatWriter().encode(text, format, w, h)
        val out = ByteArray(m.width * m.height)
        for (y in 0 until m.height) for (x in 0 until m.width) {
            out[y * m.width + x] = if (m.get(x, y)) 0 else 255.toByte()
        }
        return out
    }

    @Test
    fun decodesCode128WristbandId() {
        val luma = frame("PAT-0012345", BarcodeFormat.CODE_128, 480, 160)
        assertEquals("PAT-0012345", BarcodeDecoder().decode(luma, 480, 480, 160))
    }

    @Test
    fun decodesQrCode() {
        val luma = frame("1234567^^^HOSP", BarcodeFormat.QR_CODE, 300, 300)
        assertEquals("1234567^^^HOSP", BarcodeDecoder().decode(luma, 300, 300, 300))
    }

    @Test
    fun decodesDataMatrix() {
        val luma = frame("ACC-2026-0042", BarcodeFormat.DATA_MATRIX, 300, 300)
        assertEquals("ACC-2026-0042", BarcodeDecoder().decode(luma, 300, 300, 300))
    }

    @Test
    fun handlesRowStrideLargerThanWidth() {
        val w = 480
        val h = 160
        val stride = 512
        val src = frame("STRIDE-1", BarcodeFormat.CODE_128, w, h)
        val padded = ByteArray(stride * h) { 255.toByte() }
        for (y in 0 until h) System.arraycopy(src, y * w, padded, y * stride, w)
        assertEquals("STRIDE-1", BarcodeDecoder().decode(padded, stride, w, h))
    }

    @Test
    fun blankFrameFindsNothing() {
        val blank = ByteArray(320 * 240) { 255.toByte() }
        assertNull(BarcodeDecoder().decode(blank, 320, 320, 240))
    }

    @Test
    fun invalidDimensionsReturnNull() {
        assertNull(BarcodeDecoder().decode(ByteArray(10), 0, 0, 0))
        assertNull(BarcodeDecoder().decode(ByteArray(10), 4, 8, 2))
    }
}
