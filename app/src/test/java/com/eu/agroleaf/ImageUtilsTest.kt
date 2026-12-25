package com.eu.agroleaf

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStream

// Unit tests for the file helpers in ImageUtils.kt (run on the laptop: gradlew testDebugUnitTest)
class ImageUtilsTest {

    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun copyStream_copiesAllBytes() {
        val target = tmp.newFile("out.jpg")
        val data = ByteArray(20_000) { (it % 251).toByte() }
        assertTrue(ImageUtils.copyStreamTo(ByteArrayInputStream(data), target))
        assertEquals(data.toList(), target.readBytes().toList())
    }

    @Test
    fun copyStream_tooBig_isRefusedAndFileRemoved() {
        val target = tmp.newFile("big.jpg")
        val ok = ImageUtils.copyStreamTo(ByteArrayInputStream(ByteArray(1000)), target, maxBytes = 500)
        assertFalse(ok)
        assertFalse(target.exists())
    }

    @Test
    fun copyStream_readError_returnsFalseAndRemovesFile() {
        val target = tmp.newFile("broken.jpg")
        val broken = object : InputStream() {
            override fun read(): Int = throw IOException("lost permission")
            override fun read(b: ByteArray): Int = throw IOException("lost permission")
        }
        assertFalse(ImageUtils.copyStreamTo(broken, target))
        assertFalse(target.exists())
    }

    @Test
    fun cameraFile_isInsideCameraFolder_andOldPhotoIsRemoved() {
        val first = ImageUtils.cameraFileIn(tmp.root)
        first.writeText("old photo")
        val second = ImageUtils.cameraFileIn(tmp.root)
        assertEquals(first, second)
        assertEquals(ImageUtils.CAMERA_DIR, second.parentFile?.name)
        assertFalse(second.exists())
    }
}
