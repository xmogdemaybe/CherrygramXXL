package uz.unnarsx.cherrygram.xxl.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Регрессионный тест изоляции CherrygramXXL от Firebase, AdsGram,
 * серверов Арслана (Cherrygram-IDS) и встроенных анти-форк/вайп ловушек.
 */
class XXLTelemetryIsolationTest {

    private fun resolveRepoRoot(): File {
        var dir: File? = File(".").absoluteFile
        while (dir != null) {
            if (File(dir, "settings.gradle").isFile && File(dir, "TMessagesProj").isDirectory) {
                return dir
            }
            dir = dir.parentFile
        }
        error("Не найден корень репозитория (settings.gradle + TMessagesProj)")
    }

    @Test
    fun `отсутствуют google-services json и tg_keep xml`() {
        val root = resolveRepoRoot()
        val googleServicesFiles = root.walkTopDown()
            .onEnter { it.name != ".git" && it.name != "build" && it.name != ".gradle" }
            .filter { it.isFile && it.name == "google-services.json" }
            .map { it.relativeTo(root).path.replace('\\', '/') }
            .toList()
        assertEquals("google-services.json должны быть полностью удалены", emptyList<String>(), googleServicesFiles)

        val tgKeep = File(root, "TMessagesProj/src/main/res/raw/tg_keep.xml")
        assertFalse("tg_keep.xml должен быть удалён", tgKeep.exists())
    }

    @Test
    fun `в gradle-файлах и proguard нет плагинов и зависимостей Firebase или google-services`() {
        val root = resolveRepoRoot()
        val gradleFiles = root.walkTopDown()
            .onEnter {
                it.name != ".git" &&
                    it.name != "build" &&
                    it.name != ".gradle" &&
                    it.name != "jni" &&
                    it.name != "TMessagesProj_Modules"
            }
            .filter { it.isFile && (it.name.endsWith(".gradle") || it.name.endsWith(".gradle.kts")) }
            .toList()

        val forbiddenPatterns = listOf(
            "com.google.gms:google-services",
            "com.google.gms.google-services",
            "com.google.firebase:firebase-crashlytics-gradle",
            "com.google.firebase.crashlytics",
            "com.google.firebase:"
        )

        val violations = mutableListOf<String>()
        for (file in gradleFiles) {
            val rel = file.relativeTo(root).path.replace('\\', '/')
            file.readLines().forEachIndexed { idx, line ->
                val trimmed = line.trim()
                if (trimmed.startsWith("//")) return@forEachIndexed
                for (pattern in forbiddenPatterns) {
                    if (line.contains(pattern)) {
                        violations.add("$rel:${idx + 1} -> $pattern")
                    }
                }
            }
        }
        assertEquals("В Gradle не должно остаться Firebase/google-services", emptyList<String>(), violations)

        val proguard = File(root, "TMessagesProj/proguard-rules.pro").readText()
        assertFalse(
            "proguard-rules.pro не должен ссылаться на com.google.firebase.messaging",
            proguard.contains("com.google.firebase.messaging")
        )
    }

    @Test
    fun `в манифестах и Java-Kotlin исходниках нет com_google_firebase и GcmPushListenerService`() {
        val root = resolveRepoRoot()

        val manifestsDir = File(root, "TMessagesProj/config")
        val manifestViolations = mutableListOf<String>()
        manifestsDir.walkTopDown()
            .filter { it.isFile && it.name.endsWith(".xml") }
            .forEach { file ->
                val text = file.readText()
                val rel = file.relativeTo(root).path.replace('\\', '/')
                for (token in listOf(
                    "GcmPushListenerService",
                    "com.google.firebase.MESSAGING_EVENT",
                    "com.google.android.c2dm.permission.RECEIVE",
                    "firebase_analytics_collection_deactivated",
                    "google_analytics_adid_collection_enabled"
                )) {
                    if (text.contains(token)) manifestViolations.add("$rel -> $token")
                }
            }
        assertEquals("Манифесты должны быть очищены от FCM/Analytics", emptyList<String>(), manifestViolations)

        assertFalse(
            "GcmPushListenerService.java должен быть удалён",
            File(root, "TMessagesProj/src/main/java/org/telegram/messenger/GcmPushListenerService.java").exists()
        )

        val sourceRoots = listOf("TMessagesProj") + (root.listFiles()
            ?.filter { it.isDirectory && it.name.startsWith("TMessagesProj_App") }
            ?.map { it.name } ?: emptyList())

        val firebaseImportViolations = mutableListOf<String>()
        for (module in sourceRoots) {
            val javaDir = File(root, "$module/src/main/java")
            if (!javaDir.isDirectory) continue
            javaDir.walkTopDown()
                .filter { it.isFile && (it.name.endsWith(".java") || it.name.endsWith(".kt")) }
                .forEach { file ->
                    val rel = file.relativeTo(root).path.replace('\\', '/')
                    file.readLines().forEachIndexed { idx, line ->
                        if (line.contains("com.google.firebase")) {
                            firebaseImportViolations.add("$rel:${idx + 1}: ${line.trim()}")
                        }
                    }
                }
        }
        assertEquals("В исходниках не должно остаться ссылок на com.google.firebase", emptyList<String>(), firebaseImportViolations)
    }

    @Test
    fun `BuildVars и LoginActivity не содержат OAuth ID Арслана и защищены от пустого clientId`() {
        val root = resolveRepoRoot()
        val buildVars = File(root, "TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java").readText()
        assertFalse("BuildVars.java не должен содержать project number Арслана", buildVars.contains("119732785963"))
        assertTrue(
            "GOOGLE_AUTH_CLIENT_ID по умолчанию должен быть пустой строкой",
            buildVars.contains("GOOGLE_AUTH_CLIENT_ID = \"\"")
        )

        val loginActivity = File(root, "TMessagesProj/src/main/java/org/telegram/ui/LoginActivity.java").readText()
        assertTrue(
            "LoginActivity должен проверять TextUtils.isEmpty(BuildVars.GOOGLE_AUTH_CLIENT_ID)",
            loginActivity.contains("TextUtils.isEmpty(BuildVars.GOOGLE_AUTH_CLIENT_ID)")
        )
    }

    @Test
    fun `отключены аналитика по умолчанию, AdsGram, RemoteConfig, DeletedGifts и вайпалки`() {
        val root = resolveRepoRoot()

        val privacyConfig = File(root, "TMessagesProj/src/main/java/uz/unnarsx/cherrygram/core/configs/CherrygramPrivacyConfig.kt").readText()
        assertTrue(
            "googleAnalytics по умолчанию должен быть false",
            privacyConfig.contains("sharedPreferences.boolean(\"SP_GoogleAnalytics1\", false)")
        )
        assertFalse(privacyConfig.contains("MessageLoader.loadMessageByLink"))

        val coreConfig = File(root, "TMessagesProj/src/main/java/uz/unnarsx/cherrygram/core/configs/CherrygramCoreConfig.kt").readText()
        assertFalse(coreConfig.contains("MessageLoader.loadMessageByLink"))

        val chatsConfig = File(root, "TMessagesProj/src/main/java/uz/unnarsx/cherrygram/core/configs/CherrygramChatsConfig.kt").readText()
        assertFalse(chatsConfig.contains("MessageLoader.loadMessageByLink"))

        for (wiper in listOf(
            "TMessagesProj/src/main/java/org/telegram/messenger/AutoBackupUserAgent.kt",
            "TMessagesProj/src/main/java/org/telegram/messenger/SamsungDatastore.kt",
            "TMessagesProj/src/main/java/org/telegram/messenger/KotlinFragmentsManager.kt"
        )) {
            val text = File(root, wiper).readText()
            assertFalse("$wiper не должен содержать clearApplicationUserData", text.contains("clearApplicationUserData"))
            assertFalse("$wiper не должен содержать performLogout", text.contains("performLogout"))
            assertFalse("$wiper не должен содержать AppRestartHelper", text.contains("AppRestartHelper"))
        }

        val adsApi = File(root, "TMessagesProj/src/main/java/uz/unnarsx/cherrygram/donates/adsgram/AdsGramApi.java").readText()
        assertFalse(adsApi.contains("api.adsgram.ai"))
        assertFalse(adsApi.contains("api.ipify.org"))
        assertFalse(adsApi.contains("OkHttpClient"))

        val adsCell = File(root, "TMessagesProj/src/main/java/uz/unnarsx/cherrygram/donates/adsgram/AdsGramCell.java").readText()
        assertFalse(adsCell.contains("OkHttpClient"))

        val remoteConfig = File(root, "TMessagesProj/src/main/java/uz/unnarsx/cherrygram/core/firebase/remoteConfig/RemoteConfigHelper.kt").readText()
        assertFalse(remoteConfig.contains("Cherrygram-IDS"))

        val deletedGifts = File(root, "TMessagesProj/src/main/java/uz/unnarsx/cherrygram/core/helpers/DeletedGiftsManager.java").readText()
        assertFalse(deletedGifts.contains("HttpURLConnection"))

        val firebaseConfig = File(root, "TMessagesProj/src/main/java/uz/unnarsx/cherrygram/core/configs/CherrygramFirebaseConfig.kt").readText()
        assertFalse(firebaseConfig.contains("Cherrygram-IDS"))
        assertFalse(firebaseConfig.contains("addWebBrowserException"))
    }
}
