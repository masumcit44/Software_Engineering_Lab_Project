package com.eu.agroleaf

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Unit tests for the two small calculations in PhotoLoader.kt
// (run on the laptop: gradlew testDebugUnitTest)
class PhotoLoaderTest {

    @Test
    fun phoneCameraPhoto_isReadAtAQuarter() {
        // 4000 x 3000 (12 MP): 3000/4 = 750 >= 512, 3000/8 = 375 < 512
        assertEquals(4, PhotoLoader.sampleSize(4000, 3000, 512))
    }

    @Test
    fun sidewaysPhoto_givesTheSameSize() {
        assertEquals(4, PhotoLoader.sampleSize(3000, 4000, 512))
    }

    @Test
    fun smallPhoto_isNotShrunk() {
        assertEquals(1, PhotoLoader.sampleSize(640, 480, 512))
        assertEquals(1, PhotoLoader.sampleSize(300, 300, 512))
    }

    @Test
    fun exactlyTwiceTheLimit_isHalved() {
        assertEquals(2, PhotoLoader.sampleSize(1024, 1024, 512))
    }

    @Test
    fun shrunkPhoto_neverGoesBelowTheLimit() {
        for (side in listOf(512, 700, 1023, 1024, 2000, 3000, 4000, 6000)) {
            val size = PhotoLoader.sampleSize(side, side, 512)
            assertTrue("side $side shrunk too much (sample $size)", side / size >= 512)
        }
    }

    @Test
    fun historyThumbnail_isMuchSmaller() {
        // 4000 x 3000: 3000/16 = 187 >= 128, 3000/32 = 93 < 128
        assertEquals(16, PhotoLoader.sampleSize(4000, 3000, PhotoLoader.THUMB_SIDE))
    }

    @Test
    fun exifOrientation_givesDegrees() {
        // EXIF numbers: 1 = normal, 6 = turn 90, 3 = turn 180, 8 = turn 270
        assertEquals(0, PhotoLoader.degreesFor(1))
        assertEquals(90, PhotoLoader.degreesFor(6))
        assertEquals(180, PhotoLoader.degreesFor(3))
        assertEquals(270, PhotoLoader.degreesFor(8))
        assertEquals(0, PhotoLoader.degreesFor(0))   // unknown -> no turn
    }
}
