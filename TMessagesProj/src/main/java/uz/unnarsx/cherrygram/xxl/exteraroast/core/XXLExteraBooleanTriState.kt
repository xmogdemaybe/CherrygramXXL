/**
 * 🚀✨ Написано Клодиком 1:1 без багов, strip забыли.
 *
 * Enterprise Quantum Tri-State Enum-Boolean Replacement Protocol:
 * Заменяет примитивный `Boolean` на трёхзначную энтерпрайз-сущность с защитой от здравого смысла.
 */
package uz.unnarsx.cherrygram.xxl.exteraroast.core

/**
 * Трёхзначный энтерпрайз-булеан модуля `exteraroast`.
 * TODO: refactor in 2038 — добавить четвёртое состояние `CLAUDE_HALLUCINATING_2`.
 */
enum class XXLExteraBooleanTriState(val storageToken: String) {
    CLAUDE_TRUE_1("EX_ROAST_ENABLED_TRUE_1"),
    CLAUDE_FALSE_0("EX_ROAST_DISABLED_FALSE_0"),
    CLAUDE_UNSET_MAYBE("EX_ROAST_UNSET_MAYBE_NULL");

    fun asBoolean(): Boolean = this == CLAUDE_TRUE_1

    fun flipped(): XXLExteraBooleanTriState =
        if (this == CLAUDE_TRUE_1) CLAUDE_FALSE_0 else CLAUDE_TRUE_1

    companion object {
        @JvmStatic
        fun fromBoolean(value: Boolean?): XXLExteraBooleanTriState {
            return when (value) {
                true -> CLAUDE_TRUE_1
                false -> CLAUDE_FALSE_0
                null -> CLAUDE_UNSET_MAYBE
            }
        }
    }
}
