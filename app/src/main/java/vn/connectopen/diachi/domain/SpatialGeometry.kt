package vn.connectopen.diachi.domain

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.Inflater
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Decodes compressed ward boundary polygons and performs offline Ray-Casting
 * point-in-polygon detection plus Haversine distance fallback.
 */
object SpatialGeometry {

    fun decompressZlib(compressed: ByteArray): ByteArray {
        val inflater = Inflater()
        inflater.setInput(compressed)
        val out = ByteArrayOutputStream(compressed.size * 3)
        val buffer = ByteArray(4096)
        return try {
            while (!inflater.finished()) {
                val count = inflater.inflate(buffer)
                if (count == 0) {
                    if (inflater.needsInput() || inflater.needsDictionary()) break
                } else {
                    out.write(buffer, 0, count)
                }
            }
            out.toByteArray()
        } finally {
            inflater.end()
        }
    }

    fun pointInPolygonBlob(lat: Double, lon: Double, compressedBlob: ByteArray): Boolean {
        val raw = runCatching { decompressZlib(compressedBlob) }.getOrNull() ?: return false
        if (raw.size < 2) return false
        val buf = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN)
        val ringCount = buf.short.toInt() and 0xFFFF
        val targetLon = lon
        val targetLat = lat

        for (r in 0 until ringCount) {
            if (buf.remaining() < 4) break
            val pointCount = buf.int
            if (pointCount < 3 || buf.remaining() < pointCount * 8) break
            val lons = DoubleArray(pointCount)
            val lats = DoubleArray(pointCount)
            for (i in 0 until pointCount) {
                lons[i] = buf.int / 100_000.0
                lats[i] = buf.int / 100_000.0
            }
            if (pointInRing(targetLon, targetLat, lons, lats)) {
                return true
            }
        }
        return false
    }

    fun pointInRing(lon: Double, lat: Double, ringLons: DoubleArray, ringLats: DoubleArray): Boolean {
        val n = ringLons.size
        if (n < 3) return false
        var inside = false
        var j = n - 1
        for (i in 0 until n) {
            val xi = ringLons[i]
            val yi = ringLats[i]
            val xj = ringLons[j]
            val yj = ringLats[j]
            val crosses = (yi > lat) != (yj > lat)
            if (crosses) {
                val denom = if (yj - yi != 0.0) (yj - yi) else 1e-12
                val xIntersect = (xj - xi) * (lat - yi) / denom + xi
                if (lon < xIntersect) {
                    inside = !inside
                }
            }
            j = i
        }
        return inside
    }

    fun haversineDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2.0) * sin(dLat / 2.0) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2.0) * sin(dLon / 2.0)
        val c = 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
        return earthRadiusKm * c
    }
}
