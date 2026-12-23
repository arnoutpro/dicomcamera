package nl.dicomcamera.dicom

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DicomUidTest {
    @Test
    fun newUid_uses_the_organisation_root() {
        val uid = DicomUid.newUid()
        assertThat(uid).startsWith("1.3.6.1.4.1.68233.")
        assertThat(uid.length).isGreaterThan(18)
        assertThat(uid.length).isAtMost(64)
        assertThat(uid).matches("[0-9]+(\\.[0-9]+)+")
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
