package uz.unnarsx.cherrygram.xxl.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

class XXLBackdoorAuditCleanupTest {

    @Test
    fun `XXLSecurityAuditSupport stripComments and extractMethodBody handle literals and nested comments`() {
        val kotlinSample = """
            val url = "https://t.me/test" // trailing comment
            val blockLit = "/* literal */"
            val raw = ${"\"\"\""}path\${"\"\"\""}
            /* outer /* inner */ outer */
            fun f() = return/*c*/false
        """.trimIndent()

        val strippedKotlin = XXLSecurityAuditSupport.stripComments(kotlinSample, isKotlin = true)
        assertTrue(strippedKotlin.contains("\"https://t.me/test\""))
        assertTrue(strippedKotlin.contains("\"/* literal */\""))
        assertTrue(strippedKotlin.contains("${"\"\"\""}path\\${"\"\"\""}"))
        assertFalse(strippedKotlin.contains("trailing comment"))
        assertFalse(strippedKotlin.contains("outer"))
        assertFalse(strippedKotlin.contains("inner"))
        assertTrue(strippedKotlin.contains("return false"))

        val methodSample = """
            public String demo() {
                String a = "} not closing {";
                char c = '}';
                return a;
            }
        """.trimIndent()
        val body = XXLSecurityAuditSupport.extractMethodBody(methodSample, "public String demo()", isKotlin = false)
        assertTrue(body.contains("return a;"))
        assertTrue(body.contains("\"} not closing {\""))

        try {
            XXLSecurityAuditSupport.extractMethodBody(methodSample, "public void missing()", isKotlin = false)
            fail("Ожидался AssertionError при отсутствующем якоре")
        } catch (_: AssertionError) {
            // expected
        }

        val duplicateSample = "void dup() { } void dup() { }"
        try {
            XXLSecurityAuditSupport.extractMethodBody(duplicateSample, "void dup()", isKotlin = false)
            fail("Ожидался AssertionError при дублирующемся якоре")
        } catch (_: AssertionError) {
            // expected
        }
    }

    @Test
    fun `ChatsHelper checkDeepLink is neutralized and TRUSTED_ADMINS kill triggers are removed`() {
        val root = XXLSecurityAuditSupport.resolveRepoRoot()
        val raw = File(root, "TMessagesProj/src/main/java/uz/unnarsx/cherrygram/chats/helpers/ChatsHelper.java").readText()
        val stripped = XXLSecurityAuditSupport.stripComments(raw, isKotlin = false)

        assertFalse("TRUSTED_ADMINS должен быть удалён", stripped.contains("TRUSTED_ADMINS"))
        assertFalse("AppRestartHelper не должен упоминаться в ChatsHelper", stripped.contains("AppRestartHelper"))
        assertFalse("killApp( не должен вызываться в ChatsHelper", stripped.contains("killApp("))
        assertFalse("restartApp( не должен вызываться в ChatsHelper", stripped.contains("restartApp("))

        val body = XXLSecurityAuditSupport.extractMethodBody(
            stripped,
            "public boolean checkDeepLink(String url, long userID)",
            isKotlin = false
        ).trim()
        assertEquals("return false;", body)
    }

    @Test
    fun `ConnectionsManager has no dormant TEST-NET proxy sabotage or checkContent hook`() {
        val root = XXLSecurityAuditSupport.resolveRepoRoot()
        val raw = File(root, "TMessagesProj/src/main/java/org/telegram/tgnet/ConnectionsManager.java").readText()
        val stripped = XXLSecurityAuditSupport.stripComments(raw, isKotlin = false)

        for (forbidden in listOf(
            "203.0.113.",
            "198.51.100.",
            "192.0.2.",
            "checkIP(",
            "checkPort(",
            "getCheckContent(",
            "ThreadLocalRandom"
        )) {
            assertFalse("ConnectionsManager.java не должен содержать '$forbidden'", stripped.contains(forbidden))
        }
    }

    @Test
    fun `CherrygramCoreConfig checkContent is a constant false stub without preference delegate`() {
        val root = XXLSecurityAuditSupport.resolveRepoRoot()
        val raw = File(root, "TMessagesProj/src/main/java/uz/unnarsx/cherrygram/core/configs/CherrygramCoreConfig.kt").readText()
        val stripped = XXLSecurityAuditSupport.stripComments(raw, isKotlin = true)

        assertFalse("Ключ CG_CheckContent3 должен быть удалён", stripped.contains("CG_CheckContent3"))

        val setBody = XXLSecurityAuditSupport.extractMethodBody(
            stripped,
            "fun setCheckContentEnabled()",
            isKotlin = true
        ).trim()
        assertEquals("", setBody)

        val stubRegex = Regex("""var\s+checkContent\s*:\s*Boolean\s+get\(\)\s*=\s*false\s+set\(_\)\s*\{\s*\}""")
        assertTrue("checkContent должен быть заглушкой get() = false / set(_) {}", stubRegex.containsMatchIn(stripped))
    }
}
