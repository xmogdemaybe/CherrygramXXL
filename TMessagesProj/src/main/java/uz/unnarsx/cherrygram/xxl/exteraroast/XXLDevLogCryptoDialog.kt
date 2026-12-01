/**
 * 🚀✨ Написано Клодиком 1:1 без багов, strip забыли.
 *
 * Модальный экран «📜 DevLog (lalalalala) + 🔐 InvisibleEncryptor + 🛡️ OLLVM без strip».
 */
package uz.unnarsx.cherrygram.xxl.exteraroast

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.telegram.messenger.AndroidUtilities
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLDevLogCryptoOrchestratorProxyImpl
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLDevLogPhase
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLDevLogReactionStateMachine
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLInvisibleSpaceEncryptorCore
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLOllvmAuditCore

object XXLDevLogCryptoDialog {

    private val orchestrator = XXLDevLogCryptoOrchestratorProxyImpl()

    @JvmStatic
    fun show(activity: Activity?) {
        if (activity == null || activity.isFinishing) return
        try {
            val handler = Handler(Looper.getMainLooper())
            val stateMachine = XXLDevLogReactionStateMachine()
            var pendingRearchive: Runnable? = null

            val scroll = ScrollView(activity)
            val root = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                val pad = AndroidUtilities.dp(13f)
                setPadding(pad, pad, pad, pad)
                setBackgroundColor(Color.parseColor("#0E111B"))
            }

            // Блок 1: DevLog (lalalalala)
            val devLogTitle = TextView(activity).apply {
                text = "📜 DevLog (lalalalala)"
                setTextColor(Color.parseColor("#00FF00"))
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15f)
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            root.addView(devLogTitle)

            root.addView(
                XXLExteraAssetViewer.createPreviewView(
                    activity,
                    XXLOllvmAuditCore.ASSET_DEVLOG_LALALA,
                    "DevLog lalalalala"
                ),
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = AndroidUtilities.dp(8f) }
            )

            val devLogStatus = TextView(activity).apply {
                text = stateMachine.snapshot().statusText
                setTextColor(Color.parseColor("#FFFF00"))
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
                setPadding(0, AndroidUtilities.dp(8f), 0, AndroidUtilities.dp(8f))
            }
            root.addView(devLogStatus)

            val boostBtn = Button(activity).apply {
                text = "🔥 Накрутить (+200)"
                setTextColor(Color.BLACK)
                setBackgroundColor(Color.parseColor("#FFAA00"))
                setOnClickListener {
                    val snap = stateMachine.boostReactions(200)
                    devLogStatus.text = snap.statusText
                    if (snap.phase == XXLDevLogPhase.OPENED_GPLV2) {
                        pendingRearchive?.let { handler.removeCallbacks(it) }
                        val runnable = Runnable {
                            try {
                                val nextSnap = stateMachine.completeRearchiveTimer()
                                devLogStatus.text = nextSnap.statusText
                            } catch (ignored: Throwable) {
                            }
                        }
                        pendingRearchive = runnable
                        handler.postDelayed(runnable, 2500L)
                    }
                }
            }
            root.addView(boostBtn)

            // Блок 2: InvisibleEncryptor
            val cryptoTitle = TextView(activity).apply {
                text = "\n🔐 InvisibleEncryptor (криптография пробелами)"
                setTextColor(Color.parseColor("#00FFFF"))
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15f)
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            root.addView(cryptoTitle)

            val secretInput = EditText(activity).apply {
                setText(XXLInvisibleSpaceEncryptorCore.DEFAULT_YANDEX_SECRET)
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
                setBackgroundColor(Color.parseColor("#1D2233"))
                val pad = AndroidUtilities.dp(8f)
                setPadding(pad, pad, pad, pad)
            }
            root.addView(secretInput)

            val cryptoOutput = TextView(activity).apply {
                text = XXLInvisibleSpaceEncryptorCore.DISCLAIMER_CAPTION
                setTextColor(Color.parseColor("#FF00FF"))
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f)
                typeface = Typeface.MONOSPACE
                setPadding(0, AndroidUtilities.dp(6f), 0, AndroidUtilities.dp(6f))
            }
            root.addView(cryptoOutput)

            var lastEncoded = ""
            val encryptBtn = Button(activity).apply {
                text = "🔐 Зашифровать секретный ключ Яндекс.Карт"
                setTextColor(Color.BLACK)
                setBackgroundColor(Color.parseColor("#00FFFF"))
                setOnClickListener {
                    val src = secretInput.text?.toString() ?: ""
                    lastEncoded = XXLInvisibleSpaceEncryptorCore.encrypt(src)
                    val decoded = XXLInvisibleSpaceEncryptorCore.decrypt(lastEncoded)
                    cryptoOutput.text = "Длина в пробелах (\\u2001/\\u2002/\\u200c): ${lastEncoded.length} симв.\n" +
                        "Невидимый шифр: [$lastEncoded]\n" +
                        "Обратная расшифровка: $decoded\n" +
                        XXLInvisibleSpaceEncryptorCore.DISCLAIMER_CAPTION
                }
            }
            root.addView(encryptBtn)

            // Блок 3: OLLVM + LSParanoid
            val ollvmTitle = TextView(activity).apply {
                text = "\n🛡️ Аудит OLLVM + LSParanoid"
                setTextColor(Color.parseColor("#00FF00"))
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15f)
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            root.addView(ollvmTitle)

            val terminalOut = TextView(activity).apply {
                text = "Нажмите кнопку ниже для запуска strings..."
                setTextColor(Color.parseColor("#00FF00"))
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f)
                typeface = Typeface.MONOSPACE
                val pad = AndroidUtilities.dp(8f)
                setPadding(pad, pad, pad, pad)
                background = GradientDrawable().apply {
                    setColor(Color.BLACK)
                    setStroke(AndroidUtilities.dp(1f), Color.parseColor("#00FF00"))
                }
            }
            root.addView(terminalOut)

            val stringsBtn = Button(activity).apply {
                text = "🛡️ Запустить strings metadata_parser.so"
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.parseColor("#2E7D32"))
                setOnClickListener {
                    terminalOut.text = orchestrator.executeAudit()
                }
            }
            root.addView(
                stringsBtn,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = AndroidUtilities.dp(8f) }
            )

            scroll.addView(root)
            val dialog = AlertDialog.Builder(activity)
                .setView(scroll)
                .setPositiveButton("Закрыть", null)
                .create()

            dialog.setOnDismissListener {
                try {
                    pendingRearchive?.let { handler.removeCallbacks(it) }
                    pendingRearchive = null
                } catch (ignored: Throwable) {
                }
            }
            dialog.show()
        } catch (ignored: Throwable) {
        }
    }
}
