package nl.dicomcamera.dicom

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DicomUidTest {
    @Test
    fun newUid_uses_uuid_oid_arc() {
        val uid = DicomUid.newUid()
        assertThat(uid).startsWith("2.25.")
        assertThat(uid.length).isGreaterThan(10)
        assertThat(uid).doesNotContain("..")
    }

    @Test
    fun newUid_is_unique() {
        val a = DicomUid.newUid()
        val b = DicomUid.newUid()
        assertThat(a).isNotEqualTo(b)
    }

    @Test
    fun implementationClassUid_is_under_the_organisation_root() {
        val uid = PhotographicImageEncoder.IMPLEMENTATION_CLASS_UID
        assertThat(uid).isEqualTo("1.3.6.1.4.1.68233.2")
        assertThat(uid.length).isAtMost(64)
    }
}
