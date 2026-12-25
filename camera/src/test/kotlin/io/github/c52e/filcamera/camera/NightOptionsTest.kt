package io.github.c52e.filcamera.camera

import org.junit.Assert.*
import org.junit.Test

class NightOptionsTest {
    private fun options(maxSeconds: Double,maxIso: Int=6400)=NightOptions.create(10_000,(maxSeconds*1e9).toLong(),50,maxIso)
    @Test fun shutterTimesStayWithinTheSensorLimit() {
        assertEquals(listOf(1,2,4,8,15),options(16.0).seconds)
        assertEquals(listOf(1,2,4,8,10),options(10.7).seconds)
        assertEquals(listOf(1,2,4,8,15,30,60),options(200.0).seconds)
    }
    @Test fun shortSensorsAreUnsupported() {
        assertFalse(options(.5).supported);assertNull(options(.5).default())
        assertNull(options(.5).nearest(NightExposure(15,1600)))
    }
    @Test fun choicesMoveToTheNearestSupportedValue() {
        assertEquals(NightExposure(15,1600),options(60.0).default())
        assertEquals(NightExposure(4,800),options(4.0,800).nearest(NightExposure(15,3200)))
        assertNull(options(16.0).nearest(null))
    }
}
