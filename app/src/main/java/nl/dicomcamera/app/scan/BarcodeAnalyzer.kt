package nl.dicomcamera.app.scan

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import java.util.concurrent.atomic.AtomicBoolean

/** CameraX analyzer: decodes the Y plane of each frame and reports the first barcode found. */
class BarcodeAnalyzer(
    private val onFound: (String) -> Unit,
) : ImageAnalysis.Analyzer {
    private val decoder = BarcodeDecoder()
    private val done = AtomicBoolean(false)

    override fun analyze(image: ImageProxy) {
        try {
            if (done.get()) return
            val plane = image.planes[0]
            val buffer = plane.buffer
            val rowStride = plane.rowStride
            val data = ByteArray(maxOf(buffer.remaining(), rowStride * image.height))
            buffer.get(data, 0, buffer.remaining())
            val text = decoder.decode(data, rowStride, image.width, image.height)
            if (text != null && done.compareAndSet(false, true)) {
                onFound(text)
            }
        } finally {
            image.close()
        }
    }
}
