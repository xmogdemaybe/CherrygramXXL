/**
 * 🚀✨ Enterprise Quantum Unit Test Suite For Elite Device Snob Detector 💯
 * Написано Клодиком 1:1 без багов, strip забыли.
 */
package uz.unnarsx.cherrygram.xxl.exteraroast

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLDeviceRoastCategory
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLDeviceSnobRoastCore
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLExteraBooleanTriState

class XXLDeviceSnobRoastCoreTest {

    @Test
    fun `classifies all 18 chinese brands and roasts GPL background killing`() {
        val brands = listOf(
            "xiaomi", "Redmi", "POCO", "OnePlus", "realme", "OPPO", "vivo", "iQOO",
            "HUAWEI", "honor", "Meizu", "TECNO", "Infinix", "Nothing", "ZTE", "nubia",
            "Lenovo", "motorola"
        )
        for (brand in brands) {
            val verdict = XXLDeviceSnobRoastCore.classify(brand, brand, "Ultra 5G")
            assertEquals("Expected CHINESE_PHONE for $brand", XXLDeviceRoastCategory.CHINESE_PHONE, verdict.category)
            assertTrue(verdict.message.contains("🇨🇳 Фу, китайфон"))
            assertTrue(verdict.message.contains("AOSP"))
            assertTrue(verdict.message.contains("Play Protect"))
        }
    }

    @Test
    fun `classifies google and pixel as tensor thermal throttling`() {
        val byMfg = XXLDeviceSnobRoastCore.classify("Google", "google", "Pixel 9 Pro")
        assertEquals(XXLDeviceRoastCategory.GOOGLE_PIXEL, byMfg.category)
        assertTrue(byMfg.message.contains("🔥 Фу, Пиксель (Pixel 9 Pro)"))
        assertTrue(byMfg.message.contains("FX-8350"))

        val byModel = XXLDeviceSnobRoastCore.classify("Unknown", "Unknown", "Pixel 7")
        assertEquals(XXLDeviceRoastCategory.GOOGLE_PIXEL, byModel.category)
    }

    @Test
    fun `classifies samsung as OneUI SamsungDatastore logout`() {
        val verdict = XXLDeviceSnobRoastCore.classify("samsung", "samsung", "Galaxy S24")
        assertEquals(XXLDeviceRoastCategory.SAMSUNG, verdict.category)
        assertTrue(verdict.message.contains("📱 Фу, Самсунг (Galaxy S24)"))
        assertTrue(verdict.message.contains("SamsungDatastore.vpwogjigjjur232()"))
    }

    @Test
    fun `classifies any other or null device as noname`() {
        val sony = XXLDeviceSnobRoastCore.classify("Sony", "Sony", "Xperia 1 VI")
        assertEquals(XXLDeviceRoastCategory.NONAME, sony.category)
        assertTrue(sony.message.contains("🤡 Фу, ноунейм (Sony Xperia 1 VI)"))
        assertTrue(sony.message.contains("обосрём вообще любой"))

        val nullDevice = XXLDeviceSnobRoastCore.classify(null, null, null)
        assertEquals(XXLDeviceRoastCategory.NONAME, nullDevice.category)
        assertTrue(nullDevice.message.contains("🤡 Фу, ноунейм"))
    }

    @Test
    fun `first open roast fires once when enabled and respects disabled state`() {
        val disabled = XXLDeviceSnobRoastCore.resolveFirstOpenRoast(
            toggleEnabled = XXLExteraBooleanTriState.CLAUDE_FALSE_0,
            alreadyShown = XXLExteraBooleanTriState.CLAUDE_FALSE_0,
            manufacturer = "Xiaomi",
            brand = "POCO",
            model = "F5"
        )
        assertNull(disabled)

        val already = XXLDeviceSnobRoastCore.resolveFirstOpenRoast(
            toggleEnabled = XXLExteraBooleanTriState.CLAUDE_TRUE_1,
            alreadyShown = XXLExteraBooleanTriState.CLAUDE_TRUE_1,
            manufacturer = "Xiaomi",
            brand = "POCO",
            model = "F5"
        )
        assertNull(already)

        val firstTime = XXLDeviceSnobRoastCore.resolveFirstOpenRoast(
            toggleEnabled = XXLExteraBooleanTriState.CLAUDE_TRUE_1,
            alreadyShown = XXLExteraBooleanTriState.CLAUDE_FALSE_0,
            manufacturer = "Xiaomi",
            brand = "POCO",
            model = "F5"
        )
        assertFalse(firstTime.isNullOrBlank())
        assertTrue(firstTime!!.contains("POCO F5"))
    }
}
