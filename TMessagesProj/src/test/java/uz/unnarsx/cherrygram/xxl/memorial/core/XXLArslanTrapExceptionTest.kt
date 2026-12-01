package uz.unnarsx.cherrygram.xxl.memorial.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.InvocationTargetException

class XXLArslanTrapExceptionTest {

    @Test
    fun `прямое исключение XXLArslanTrapException определяется как ловушка`() {
        val trap: Throwable = XXLArslanTrapException()
        assertTrue(trap is RuntimeException)
        assertTrue(XXLArslanTrapException.isInCauseChain(trap))
    }

    @Test
    fun `обёрнутое через 2-3 уровня исключение определяется в цепочке cause`() {
        val trap = XXLArslanTrapException("trap")
        val lvl1 = InvocationTargetException(trap, "reflect")
        val lvl2 = RuntimeException("wrapper-1", lvl1)
        val lvl3 = IllegalStateException("wrapper-2", lvl2)

        assertTrue(XXLArslanTrapException.isInCauseChain(lvl1))
        assertTrue(XXLArslanTrapException.isInCauseChain(lvl3))
    }

    @Test
    fun `циклическая ссылка cause без ловушки не зацикливается и возвращает false`() {
        val a = RuntimeException("a")
        val b = RuntimeException("b", a)
        a.initCause(b)

        assertFalse(XXLArslanTrapException.isInCauseChain(a))
        assertFalse(XXLArslanTrapException.isInCauseChain(b))
    }

    @Test
    fun `null и обычное исключение возвращают false`() {
        assertFalse(XXLArslanTrapException.isInCauseChain(null))
        assertFalse(XXLArslanTrapException.isInCauseChain(RuntimeException("normal crash")))
        assertFalse(XXLArslanTrapException.isInCauseChain(IllegalArgumentException("bad arg", NullPointerException())))
    }
}
