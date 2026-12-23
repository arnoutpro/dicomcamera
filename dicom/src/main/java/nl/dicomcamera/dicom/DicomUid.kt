package nl.dicomcamera.dicom

import java.math.BigInteger
import java.nio.ByteBuffer
import java.util.UUID

/**
 * Generates DICOM UIDs under the organisation root `1.3.6.1.4.1.68233` (IANA Private Enterprise Number 68233):
 * `1.3.6.1.4.1.68233.<decimal of a random 128-bit UUID>`. That is at most 18 + 39 = 57 characters, within the
 * 64-character UID limit. The Implementation Class UID is `<root>.2` (see [PhotographicImageEncoder]).
 */
object DicomUid {
    const val UID_ROOT = "1.3.6.1.4.1.68233"

    fun newUid(): String {
        val uuid = UUID.randomUUID()
        val buffer = ByteBuffer.allocate(16)
        buffer.putLong(uuid.mostSignificantBits)
        buffer.putLong(uuid.leastSignificantBits)
        val decimal = BigInteger(1, buffer.array()).toString()
        return "$UID_ROOT.$decimal"
    }
}
