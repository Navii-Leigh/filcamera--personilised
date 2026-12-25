package io.github.c52e.filcamera.camera

import kotlin.math.abs

/** Manual shutter and sensitivity for a tripod shot of the night sky. */
data class NightExposure(val seconds: Int,val iso: Int) {
    val nanoseconds: Long get()=seconds*1_000_000_000L
}

/** Shutter times and sensitivities the current lens reports; both are empty when it has no manual sensor control. */
data class NightOptions(val seconds: List<Int> = emptyList(),val isos: List<Int> = emptyList()) {
    val supported: Boolean get()=seconds.isNotEmpty() && isos.isNotEmpty()
    fun default(): NightExposure?=if(!supported) null else
        NightExposure(seconds.lastOrNull {it<=15} ?: seconds.first(),isos.minBy {abs(it-1600)})
    /** Carry a choice to another lens, moving to its nearest supported values. */
    fun nearest(value: NightExposure?): NightExposure?=if(value==null || !supported) null else
        NightExposure(seconds.minBy {abs(it-value.seconds)},isos.minBy {abs(it-value.iso)})
    companion object {
        const val DELAY_MS=3000L
        fun create(minNs: Long,maxNs: Long,minIso: Int,maxIso: Int): NightOptions {
            val longest=(maxNs/1_000_000_000L).coerceIn(0,60).toInt()
            val steps=listOf(1,2,4,8,15,30,60).filter {it<=longest && it*1_000_000_000L>=minNs}
            // Offer the sensor's own limit when it is clearly longer than the last regular step.
            val seconds=if(steps.isNotEmpty() && longest*4>=steps.last()*5) steps+longest else steps
            return NightOptions(seconds,listOf(200,400,800,1600,3200,6400).filter {it in minIso..maxIso})
        }
    }
}
