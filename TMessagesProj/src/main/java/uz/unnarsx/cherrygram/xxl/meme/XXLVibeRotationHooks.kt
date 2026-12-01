package uz.unnarsx.cherrygram.xxl.meme

import android.graphics.Canvas
import android.os.SystemClock
import android.view.View
import uz.unnarsx.cherrygram.xxl.config.XXLVibeConfig
import uz.unnarsx.cherrygram.xxl.config.core.XXLVibeFeature
import uz.unnarsx.cherrygram.xxl.meme.core.XXLRotatingTextCore
import java.util.WeakHashMap

/**
 * 🚀✨ Enterprise Quantum Rotating Text Canvas Bridge (коммит 16 + фикс рендера) 💯
 *
 * Сток (ChatMessageCell) оборачивает отрисовку обычного текста, подписей к медиа и richLayout
 * в save/rotate(angle, pivotX, pivotY)/restore вокруг реального центра текстового блока,
 * а в конце drawInternal планирует следующий кадр через postInvalidateOnAnimation() (~30fps).
 * Никаких исключений наружу (§2A).
 */
object XXLVibeRotationHooks {

    private const val FRAME_THROTTLE_MS: Long = 33L
    private val lastInvalidationByView: WeakHashMap<View, Long> = WeakHashMap()
    private val pendingDelayedByView: WeakHashMap<View, Boolean> = WeakHashMap()

    @JvmStatic
    fun isRotationActive(): Boolean {
        return try {
            XXLVibeConfig.isEnabled(XXLVibeFeature.TEXT_ROTATION)
        } catch (ignored: Throwable) {
            false
        }
    }

    /** @return save-count для restore, или -1 если вращение выключено. */
    @JvmStatic
    fun applyTextRotation(canvas: Canvas?, pivotX: Float, pivotY: Float): Int {
        return try {
            if (canvas == null) return -1
            val uptime: Long = SystemClock.uptimeMillis()
            val angle: Float = XXLRotatingTextCore.resolveAngleForState(isRotationActive(), uptime, uptime)
                ?: return -1
            val save: Int = canvas.save()
            canvas.rotate(angle, pivotX, pivotY)
            save
        } catch (ignored: Throwable) {
            -1
        }
    }

    /**
     * Вращает вокруг реального центра текстового блока [textX, textX + blockWidth] x [textY, textY + blockHeight].
     * @return save-count для restore, или -1 если вращение выключено.
     */
    @JvmStatic
    fun applyTextRotationForBlock(
        canvas: Canvas?,
        textX: Float,
        textY: Float,
        blockWidth: Float,
        blockHeight: Float
    ): Int {
        return try {
            if (canvas == null) return -1
            val uptime: Long = SystemClock.uptimeMillis()
            val angle: Float = XXLRotatingTextCore.resolveAngleForState(isRotationActive(), uptime, uptime)
                ?: return -1
            val pivot = XXLRotatingTextCore.computePivot(textX, textY, blockWidth, blockHeight)
            val save: Int = canvas.save()
            canvas.rotate(angle, pivot.x, pivot.y)
            save
        } catch (ignored: Throwable) {
            -1
        }
    }

    @JvmStatic
    fun restoreTextRotation(canvas: Canvas?, save: Int) {
        try {
            if (canvas != null && save >= 0) canvas.restoreToCount(save)
        } catch (ignored: Throwable) {
        }
    }

    /**
     * Перерисовывает ячейку чата, пока вращение включено и view прикреплена к окну.
     * Троттлинг ~30fps, чтобы не вешать UI-поток.
     */
    @JvmStatic
    fun scheduleNextFrame(cell: View?) {
        try {
            if (cell == null || !isRotationActive() || !cell.isAttachedToWindow) return
            val now: Long = SystemClock.uptimeMillis()
            val elapsed: Long = synchronized(lastInvalidationByView) {
                val prev: Long = lastInvalidationByView[cell] ?: 0L
                now - prev
            }
            if (elapsed >= FRAME_THROTTLE_MS) {
                synchronized(lastInvalidationByView) {
                    lastInvalidationByView[cell] = now
                    pendingDelayedByView.remove(cell)
                }
                cell.postInvalidateOnAnimation()
            } else {
                val alreadyPending: Boolean = synchronized(lastInvalidationByView) {
                    if (pendingDelayedByView[cell] == true) {
                        true
                    } else {
                        pendingDelayedByView[cell] = true
                        false
                    }
                }
                if (!alreadyPending) {
                    val waitMs: Long = (FRAME_THROTTLE_MS - elapsed).coerceAtLeast(1L)
                    cell.postDelayed({
                        try {
                            synchronized(lastInvalidationByView) {
                                pendingDelayedByView.remove(cell)
                                lastInvalidationByView[cell] = SystemClock.uptimeMillis()
                            }
                            if (cell.isAttachedToWindow && isRotationActive()) {
                                cell.postInvalidateOnAnimation()
                            }
                        } catch (ignored: Throwable) {
                        }
                    }, waitMs)
                }
            }
        } catch (ignored: Throwable) {
        }
    }
}
