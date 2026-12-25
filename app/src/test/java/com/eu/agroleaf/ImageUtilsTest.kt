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
    fun copyStream_exactLimitPasses_oneOverFails() {
        assertTrue(ImageUtils.copyStreamTo(ByteArrayInputStream(ByteArray(500)), tmp.newFile("a.jpg"), 500))
        assertFalse(ImageUtils.copyStreamTo(ByteArrayInputStream(ByteArray(501)), tmp.newFile("b.jpg"), 500))
    }

    @Test
    fun saneSize_acceptsNormalPhotos() {
        assertTrue(ImageUtils.isSaneSize(4000, 3000))   // 12 MP phone photo
        assertTrue(ImageUtils.isSaneSize(3000, 4000))   // same, portrait
        assertTrue(ImageUtils.isSaneSize(640, 480))
        assertTrue(ImageUtils.isSaneSize(10_000, 10_000))   // exactly 100 MP is allowed
    }

    @Test
    fun saneSize_refusesBrokenHugeOrThinImages() {
        assertFalse(ImageUtils.isSaneSize(0, 100))
        assertFalse(ImageUtils.isSaneSize(100, -1))
        assertFalse(ImageUtils.isSaneSize(10_001, 10_000))     // just over 100 MP
        assertFalse(ImageUtils.isSaneSize(Int.MAX_VALUE, Int.MAX_VALUE))   // no overflow
        assertFalse(ImageUtils.isSaneSize(5000, 100))          // 50:1 strip
        assertTrue(ImageUtils.isSaneSize(1000, 100))           // exactly 10:1 is allowed
    }

    @Test
    fun safeName_dropsFolderParts() {
        assertEquals("x.jpg", ImageUtils.safeName("../../x.jpg"))
        assertEquals("photo.jpg", ImageUtils.safeName(""))
    }

    @Test
    fun deleteOldFiles_removesOnlyOldOnes() {
        val old = tmp.newFile("old.jpg").apply { setLastModified(1_000L) }
        val fresh = tmp.newFile("fresh.jpg").apply { setLastModified(9_500L) }
        ImageUtils.deleteOldFiles(tmp.root, maxAgeMs = 2_000L, now = 10_000L)
        assertFalse(old.exists())
        assertTrue(fresh.exists())
    }

    // file_paths.xml must share exactly the folder ImageUtils saves the camera photo into
    @Test
    fun fileProviderPaths_matchCameraFolder() {
        val xml = java.io.File("src/main/res/xml/file_paths.xml").readText()
        assertTrue(xml.contains("path=\"${ImageUtils.CAMERA_DIR}/\""))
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
