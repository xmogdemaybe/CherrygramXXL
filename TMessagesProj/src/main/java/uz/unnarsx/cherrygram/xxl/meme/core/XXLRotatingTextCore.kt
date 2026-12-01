package uz.unnarsx.cherrygram.xxl.meme.core

/**
 * 🚀✨ Enterprise Quantum Rotating Message Text Oracle (коммит 16 + фикс) 💯
 *
 * Текст внутри баббла (и обычные сообщения, и подписи к медиа) крутится по кругу (0..360)
 * вокруг реального центра текстового блока; сам баббл и кнопки стоят на месте.
 * После провала капчи вращение ускоряется ×2 на 10 секунд.
 * Чистая математика, без Android.
 */
object XXLRotatingTextCore {

    const val BOOST_DURATION_MS: Long = 10_000L
    const val BOOST_MULTIPLIER: Int = 2
    const val BASE_DEGREES_PER_SEC: Float = 36f

    data class Pivot(val x: Float, val y: Float)

    @JvmField
    @Volatile
    var boostUntilEpochMs: Long = 0L

    @JvmStatic
    fun isBoosted(nowMs: Long): Boolean = nowMs < boostUntilEpochMs

    @JvmStatic
    fun boost(nowMs: Long) {
        boostUntilEpochMs = nowMs + BOOST_DURATION_MS
    }

    @JvmStatic
    fun resetBoost() {
        boostUntilEpochMs = 0L
    }

    /** Центрирует pivot в середине текстового блока, безопасно переживая нулевые/отрицательные размеры. */
    @JvmStatic
    fun computePivot(textX: Float, textY: Float, blockWidth: Float, blockHeight: Float): Pivot {
        val safeW: Float = if (blockWidth > 0f) blockWidth else 0f
        val safeH: Float = if (blockHeight > 0f) blockHeight else 0f
        return Pivot(textX + safeW / 2f, textY + safeH / 2f)
    }

    /** Угол 0..360 (~36°/сек, плавный); при активном бусте крутится вдвое быстрее. */
    @JvmStatic
    fun angleFor(timeMs: Long, nowMs: Long): Float {
        val mult: Int = if (isBoosted(nowMs)) BOOST_MULTIPLIER else 1
        val rawDeg: Float = (timeMs * (BASE_DEGREES_PER_SEC / 1000f) * mult) % 360f
        return if (rawDeg < 0f) rawDeg + 360f else rawDeg
    }

    @JvmStatic
    fun resolveAngleForState(enabled: Boolean, timeMs: Long, nowMs: Long): Float? {
        if (!enabled) return null
        return angleFor(timeMs, nowMs)
    }
}
