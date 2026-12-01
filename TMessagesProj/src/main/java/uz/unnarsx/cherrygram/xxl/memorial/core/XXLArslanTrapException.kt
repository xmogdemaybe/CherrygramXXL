package uz.unnarsx.cherrygram.xxl.memorial.core

import java.util.Collections
import java.util.IdentityHashMap

/**
 * Типизированное исключение ловушки профиля Арслана (pure-JVM).
 * Позволяет отличать намеренный краш ловушки от реальных падений в Crashlytics.uncaughtException
 * и не перекрывать пост-краш баннер восстановления диалогом CrashReportBottomSheet.
 */
class XXLArslanTrapException @JvmOverloads constructor(
    message: String = XXLArslanProfileTrapCore.CRASH_MESSAGE,
    cause: Throwable? = null
) : RuntimeException(message, cause) {

    companion object {
        private const val MAX_CAUSE_DEPTH = 64

        @JvmStatic
        fun isInCauseChain(throwable: Throwable?): Boolean {
            if (throwable == null) return false
            val visited: MutableSet<Throwable> = Collections.newSetFromMap(IdentityHashMap())
            var current: Throwable? = throwable
            var depth = 0
            while (current != null && depth < MAX_CAUSE_DEPTH) {
                if (current is XXLArslanTrapException) return true
                if (!visited.add(current)) return false
                current = current.cause
                depth++
            }
            return false
        }
    }
}
