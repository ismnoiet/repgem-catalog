//
//  PixelGlowMotion.kt
//  PixelGlow
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
package com.repgem.pixelglow

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.floor

/** Three light sweeps, one every third of the loop, described by keyframes. */
object PixelGlowMotion {
    /** Length of one loop, in seconds. */
    const val period = 4.98f

    /** The moment shown when the glow holds still (animations off, Battery Saver). */
    const val STILL_TIME = 1.9f

    private const val firstPeak = 0.55f
    private const val halfWindow = 1.35f

    /**
     * 3 sweeps x 12 values: angle, 7 curve points, log width ahead, log width behind,
     * taper, amplitude (0...1).
     */
    fun sweeps(time: Float): FloatArray {
        val out = FloatArray(36)
        for (index in KEYS.indices) {
            var offset = (time - firstPeak - index * period / 3f) % period
            if (offset < -period / 2f) offset += period
            if (offset >= period / 2f) offset -= period
            sample(KEYS[index], offset, out, index * 12)
        }
        return out
    }

    private fun sample(track: Array<FloatArray>, offset: Float, out: FloatArray, at: Int) {
        val last = track.size - 1
        val x = (offset + halfWindow) / (2f * halfWindow) * last
        val i = floor(x).toInt().coerceIn(0, last - 1)
        val t = (x - i).coerceIn(0f, 1f)

        for (k in 0 until 12) {
            val p0 = track[maxOf(i - 1, 0)][k]
            val p1 = track[i][k]
            val p2 = track[i + 1][k]
            val p3 = track[minOf(i + 2, last)][k]
            val a = 2f * p1 + (p2 - p0) * t
            val b = (2f * p0 - 5f * p1 + 4f * p2 - p3) * t * t
            val c = (3f * p1 - p0 - 3f * p2 + p3) * t * t * t
            out[at + k] = 0.5f * (a + b + c)
        }

        // Amplitude: squash to 0...1 and fade at both ends of the window.
        val edge = ((halfWindow - abs(offset)) / 0.25f).coerceIn(0f, 1f)
        out[at + 11] = 1f / (1f + exp(-out[at + 11])) * edge * edge * (3f - 2f * edge)
    }

    // angle, curve x7, log width ahead, log width behind, taper, amplitude
    private val KEYS: Array<Array<FloatArray>> = arrayOf(
        arrayOf(
            floatArrayOf(0.0655f, -1.2865f, -1.4789f, -1.6825f, -1.8966f, -2.0858f, -2.2263f, -2.3291f, -1.4874f, -1.4735f, 1.1735f, -1.7256f),
            floatArrayOf(-0.0133f, -1.1865f, -1.3683f, -1.5404f, -1.6925f, -1.7894f, -1.7992f, -1.7045f, -1.1904f, -1.3494f, 0.9964f, -1.0627f),
            floatArrayOf(-0.0744f, -1.0829f, -1.2576f, -1.4040f, -1.4857f, -1.4749f, -1.3410f, -1.1126f, -0.9099f, -1.2256f, 0.8083f, -0.3932f),
            floatArrayOf(-0.1030f, -0.9684f, -1.1919f, -1.3230f, -1.2886f, -1.1317f, -0.9106f, -0.6507f, -0.7386f, -1.1084f, 0.5889f, 0.2300f),
            floatArrayOf(-0.1196f, -0.8611f, -1.2097f, -1.2578f, -1.0916f, -0.8367f, -0.6217f, -0.3457f, -0.6038f, -1.0107f, 0.3637f, 0.4916f),
            floatArrayOf(-0.1000f, -0.4079f, -1.2207f, -1.2052f, -0.8830f, -0.6013f, -0.3044f, -0.0018f, -0.3528f, -0.8616f, 0.1977f, 0.5057f),
            floatArrayOf(-0.0205f, -0.0790f, -0.9271f, -1.0239f, -0.6334f, -0.2996f, 0.1115f, 0.3855f, -0.2403f, -0.7218f, 0.2194f, 0.4962f),
            floatArrayOf(-0.0250f, -0.0652f, -0.7058f, -0.6825f, -0.3321f, 0.1023f, 0.5543f, 0.7807f, -0.1732f, -0.6149f, 0.2746f, 0.5441f),
            floatArrayOf(-0.0331f, 0.3200f, -0.4744f, -0.4221f, 0.0313f, 0.4992f, 0.9118f, 1.1925f, -0.1346f, -0.5101f, 0.2697f, 0.5231f),
            floatArrayOf(-0.0664f, 0.8453f, -0.1390f, -0.0779f, 0.4195f, 0.8269f, 1.2574f, 1.6279f, -0.0957f, -0.4386f, 0.2466f, 0.3829f),
            floatArrayOf(-0.0830f, 1.0023f, 0.1755f, 0.2775f, 0.7451f, 1.1964f, 1.7031f, 2.0610f, -0.2147f, -0.4605f, 0.2929f, -0.1612f),
            floatArrayOf(-0.3326f, 0.8401f, 0.5066f, 0.6955f, 1.0518f, 1.4367f, 1.9423f, 2.4342f, -0.3861f, -0.4419f, 0.3762f, -0.9193f),
            floatArrayOf(-0.6457f, 0.7850f, 0.8562f, 1.1261f, 1.4250f, 1.8024f, 2.2704f, 2.7732f, -0.5529f, -0.4191f, 0.5786f, -1.7168f),
            floatArrayOf(-0.8373f, 0.8581f, 1.1750f, 1.4851f, 1.8144f, 2.2280f, 2.6627f, 3.1182f, -0.7150f, -0.2628f, 0.9593f, -2.2819f),
            floatArrayOf(-0.8170f, 0.9989f, 1.4300f, 1.8218f, 2.1861f, 2.5729f, 3.0202f, 3.4723f, -0.8657f, 0.1099f, 1.4699f, -2.6847f),
            floatArrayOf(-0.7645f, 1.1628f, 1.6664f, 2.1382f, 2.5596f, 2.9563f, 3.3787f, 3.8254f, -1.0064f, 0.4956f, 1.9879f, -3.0585f),
        ),
        arrayOf(
            floatArrayOf(2.0977f, -0.1503f, -0.6446f, -1.2654f, -1.6833f, -2.0365f, -2.3685f, -2.6792f, -0.8653f, -1.0034f, 0.1966f, 1.1916f),
            floatArrayOf(2.0947f, -0.5214f, -0.8960f, -1.5496f, -1.7018f, -1.8024f, -1.8416f, -1.8644f, -0.7550f, -1.0567f, 0.5604f, 0.5568f),
            floatArrayOf(1.8458f, -0.8717f, -1.2642f, -1.4577f, -1.4467f, -1.5561f, -1.3871f, -1.1011f, -0.6781f, -1.0940f, 0.8992f, 0.1637f),
            floatArrayOf(1.7066f, -1.0921f, -1.2470f, -1.2240f, -1.1001f, -1.0347f, -0.7370f, -0.4217f, -0.7357f, -1.0856f, 0.9335f, 0.4726f),
            floatArrayOf(1.7196f, -1.0365f, -1.1680f, -1.1666f, -0.8118f, -0.6175f, -0.3426f, 0.0399f, -0.6683f, -0.9366f, 0.7148f, 0.5917f),
            floatArrayOf(1.6742f, -0.7948f, -1.1229f, -0.9207f, -0.5453f, -0.4232f, -0.0861f, 0.3719f, -0.5531f, -0.7939f, 0.4482f, 0.5715f),
            floatArrayOf(1.5075f, -0.4230f, -0.7254f, -0.5127f, -0.3353f, -0.2047f, 0.1202f, 0.3584f, -0.5303f, -0.7251f, 0.1854f, 0.5150f),
            floatArrayOf(0.8800f, 0.2731f, 0.0961f, -0.0274f, -0.1069f, -0.1394f, -0.2248f, -0.0718f, -0.4955f, -0.7891f, -0.0921f, 0.5126f),
            floatArrayOf(0.3826f, 1.2758f, 0.7246f, 0.5573f, 0.1657f, -0.2185f, -0.4825f, -0.4590f, -0.1151f, -0.6477f, -0.0938f, 0.5635f),
            floatArrayOf(0.2506f, 2.0343f, 1.3680f, 0.9782f, 0.6034f, 0.0023f, -0.3420f, -0.4348f, 0.2161f, -0.4112f, -0.1028f, 0.4969f),
            floatArrayOf(0.2819f, 2.5581f, 1.9030f, 1.4171f, 0.9471f, 0.4546f, 0.0645f, -0.0910f, 0.4401f, -0.3485f, -0.1714f, -0.1888f),
            floatArrayOf(0.5018f, 3.0360f, 2.3565f, 1.7324f, 1.2080f, 0.8386f, 0.5688f, 0.3596f, 0.7217f, -0.2731f, -0.4066f, -0.8202f),
            floatArrayOf(1.1451f, 3.4869f, 2.7831f, 2.0611f, 1.5137f, 1.1792f, 0.9408f, 0.6308f, 1.0157f, -0.2510f, -0.9326f, -1.2967f),
            floatArrayOf(1.8985f, 3.8955f, 3.1697f, 2.4337f, 1.8300f, 1.4115f, 0.9411f, 0.6366f, 1.3059f, -0.1627f, -1.6259f, -1.1451f),
            floatArrayOf(2.1002f, 4.2950f, 3.5264f, 2.7721f, 2.1246f, 1.5460f, 0.8378f, 0.5048f, 1.5885f, -0.0010f, -2.4374f, -0.6419f),
            floatArrayOf(2.1192f, 4.6960f, 3.8826f, 3.1008f, 2.3284f, 1.5256f, 0.7669f, 0.2635f, 1.8655f, 0.2907f, -3.2690f, -0.0170f),
        ),
        arrayOf(
            floatArrayOf(-0.9969f, -4.3982f, -3.8499f, -3.3273f, -2.8441f, -2.4130f, -2.0100f, -1.5895f, 0.2576f, 1.0465f, 0.2633f, -2.3621f),
            floatArrayOf(-0.6933f, -3.9361f, -3.3670f, -2.8045f, -2.2696f, -1.8334f, -1.5616f, -1.3815f, 0.0877f, 0.8672f, 0.0147f, -1.5631f),
            floatArrayOf(-0.3639f, -3.4676f, -2.8975f, -2.2847f, -1.7336f, -1.2569f, -1.0823f, -1.1861f, -0.0924f, 0.6883f, -0.2397f, -0.7568f),
            floatArrayOf(-0.2050f, -2.9697f, -2.4324f, -1.7623f, -1.2350f, -0.7224f, -0.4401f, -0.9425f, -0.1490f, 0.5020f, -0.3372f, 0.1349f),
            floatArrayOf(-0.0861f, -2.4189f, -1.8977f, -1.3267f, -0.8667f, -0.2522f, 0.0298f, -0.5357f, -0.1633f, 0.2949f, -0.3357f, 0.4169f),
            floatArrayOf(-0.0404f, -1.8784f, -1.2687f, -0.8309f, -0.4041f, 0.1559f, 0.4346f, -0.1449f, -0.2903f, 0.1700f, -0.3030f, 0.4101f),
            floatArrayOf(-0.0258f, -1.3078f, -0.8021f, -0.3835f, 0.1089f, 0.5531f, 0.7618f, 0.1344f, -0.5015f, 0.1031f, -0.3286f, 0.4695f),
            floatArrayOf(-0.0298f, -0.6713f, -0.4040f, -0.0047f, 0.4432f, 0.8872f, 0.9751f, 0.2612f, -0.6589f, -0.0956f, -0.3197f, 0.4826f),
            floatArrayOf(-0.0805f, -0.2798f, 0.0008f, 0.3175f, 0.6590f, 1.1166f, 1.1708f, 0.4839f, -0.6959f, -0.3504f, -0.1503f, 0.4806f),
            floatArrayOf(-0.1540f, -0.0992f, 0.2839f, 0.5793f, 0.8711f, 1.1604f, 1.2419f, 0.8136f, -0.5838f, -0.6330f, -0.0975f, 0.4068f),
            floatArrayOf(-0.2843f, 0.2496f, 0.6278f, 0.8168f, 1.0286f, 1.2360f, 1.2606f, 1.1282f, -0.4854f, -0.8444f, -0.0103f, -0.1265f),
            floatArrayOf(-0.4957f, 0.5633f, 0.9739f, 1.0836f, 1.2047f, 1.3381f, 1.4515f, 1.4885f, -0.3323f, -0.8457f, 0.1256f, -0.7925f),
            floatArrayOf(-0.8562f, 0.6473f, 1.1273f, 1.4635f, 1.6125f, 1.6411f, 1.7620f, 1.9101f, -0.1647f, -0.9627f, 0.2268f, -1.2707f),
            floatArrayOf(-1.1465f, 0.7019f, 0.9500f, 1.4797f, 1.8363f, 2.0115f, 2.1878f, 2.4046f, 0.0062f, -1.0735f, 0.2561f, -1.1731f),
            floatArrayOf(-1.0807f, 0.7621f, 0.7147f, 1.3427f, 1.8876f, 2.2894f, 2.6347f, 2.9777f, 0.1764f, -1.2200f, 0.4314f, -0.6165f),
            floatArrayOf(-1.0778f, 0.5298f, 0.5442f, 1.0846f, 1.8348f, 2.5106f, 3.0786f, 3.5899f, 0.3421f, -1.3908f, 0.6229f, 0.2420f),
        ),
    )
}
