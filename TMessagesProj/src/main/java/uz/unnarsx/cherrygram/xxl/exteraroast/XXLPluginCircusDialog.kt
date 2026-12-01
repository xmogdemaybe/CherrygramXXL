/**
 * 🚀✨ Написано Клодиком 1:1 без багов, strip забыли.
 *
 * Модальный экран «🔌 Плагины 1:1 (как в exteraGram, без песочницы)».
 */
package uz.unnarsx.cherrygram.xxl.exteraroast

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.telegram.messenger.AndroidUtilities
import uz.unnarsx.cherrygram.xxl.config.XXLVibeConfig
import uz.unnarsx.cherrygram.xxl.exteraroast.core.DefaultExteraPluginRoastStrategyFactoryProvider
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLExteraBooleanTriState
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLPluginCircusActionKind
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLPluginCircusCore
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLPluginCircusExecutionContext
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLPluginCircusOrchestratorProxyImpl

object XXLPluginCircusDialog {

    private val orchestrator = XXLPluginCircusOrchestratorProxyImpl(
        DefaultExteraPluginRoastStrategyFactoryProvider()
    )

    @JvmStatic
    fun show(activity: Activity?) {
        if (activity == null || activity.isFinishing) return
        try {
            val scroll = ScrollView(activity)
            val root = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                val pad = AndroidUtilities.dp(13f)
                setPadding(pad, pad, pad, pad)
                setBackgroundColor(Color.parseColor("#12081F"))
            }

            val header = TextView(activity).apply {
                text = XXLPluginCircusCore.MODAL_TITLE
                setTextColor(Color.parseColor("#00FF00"))
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15f)
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            root.addView(header)

            val safeModeBox = CheckBox(activity).apply {
                text = "${XXLPluginCircusCore.SAFE_MODE_TITLE}\n${XXLPluginCircusCore.SAFE_MODE_DESC}"
                isChecked = XXLVibeConfig.isEnabledFor(XXLPluginCircusCore.PREF_KEY_SAFE_MODE, false)
                setTextColor(Color.parseColor("#FFFF00"))
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
                setPadding(0, AndroidUtilities.dp(10f), 0, AndroidUtilities.dp(10f))
                setOnCheckedChangeListener { _, checked ->
                    XXLVibeConfig.manager.setEnabledFor(XXLPluginCircusCore.PREF_KEY_SAFE_MODE, checked)
                    Toast.makeText(
                        activity,
                        if (checked) "🛡️ safeMode = true (всё заблокировано)" else "🤡 safeMode = false (песочница отключена)",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            root.addView(safeModeBox)

            for (card in XXLPluginCircusCore.cards()) {
                val cardLayout = LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    val pad = AndroidUtilities.dp(11f)
                    setPadding(pad, pad, pad, pad)
                    background = GradientDrawable().apply {
                        setColor(Color.parseColor("#240F38"))
                        setStroke(AndroidUtilities.dp(2f), Color.parseColor("#00FFFF"))
                        cornerRadius = AndroidUtilities.dp(10f).toFloat()
                    }
                }
                val lp = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = AndroidUtilities.dp(10f)
                }

                val titleTv = TextView(activity).apply {
                    text = card.title
                    setTextColor(Color.parseColor("#FF00FF"))
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
                    typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                }
                cardLayout.addView(titleTv)

                val detailsTv = TextView(activity).apply {
                    text = card.details
                    setTextColor(Color.WHITE)
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
                    setPadding(0, AndroidUtilities.dp(4f), 0, AndroidUtilities.dp(8f))
                }
                cardLayout.addView(detailsTv)

                cardLayout.addView(
                    XXLExteraAssetViewer.createPreviewView(activity, card.assetPath, card.title)
                )

                val actionBtn = Button(activity).apply {
                    text = card.actionTitle
                    setTextColor(Color.BLACK)
                    setBackgroundColor(Color.parseColor("#00FF00"))
                    setOnClickListener {
                        val safeModeState = XXLExteraBooleanTriState.fromBoolean(
                            XXLVibeConfig.isEnabledFor(XXLPluginCircusCore.PREF_KEY_SAFE_MODE, false)
                        )
                        val result = orchestrator.orchestrate(
                            XXLPluginCircusExecutionContext(card.actionKind, safeModeState)
                        )
                        AlertDialog.Builder(activity)
                            .setTitle(result.title)
                            .setMessage(result.message)
                            .setPositiveButton("ОК", null)
                            .show()
                    }
                }
                val btnLp = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = AndroidUtilities.dp(8f)
                }
                cardLayout.addView(actionBtn, btnLp)

                root.addView(cardLayout, lp)
            }

            val duckBtn = Button(activity).apply {
                text = "🦆 Скачать python_sdk_stable (can_not_skip=true)"
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.parseColor("#CC0066"))
                setOnClickListener {
                    showDuckDialog(activity)
                }
            }
            val duckLp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = AndroidUtilities.dp(14f)
            }
            root.addView(duckBtn, duckLp)

            scroll.addView(root)
            AlertDialog.Builder(activity)
                .setView(scroll)
                .setPositiveButton("Закрыть", null)
                .show()
        } catch (ignored: Throwable) {
        }
    }

    private fun showDuckDialog(activity: Activity) {
        val payload = XXLPluginCircusCore.pythonSdkDuckPayload()
        val box = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            val pad = AndroidUtilities.dp(16f)
            setPadding(pad, pad, pad, pad)
            setBackgroundColor(Color.parseColor("#1D0033"))
        }

        val titleTv = TextView(activity).apply {
            text = payload.title
            setTextColor(Color.parseColor("#FFFF00"))
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        box.addView(titleTv)

        val duckView = TextView(activity).apply {
            text = "🦆"
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 84f)
            gravity = Gravity.CENTER
            setPadding(0, AndroidUtilities.dp(12f), 0, AndroidUtilities.dp(12f))
        }
        box.addView(duckView)

        val subtitleTv = TextView(activity).apply {
            text = payload.subtitle
            setTextColor(Color.parseColor("#00FFFF"))
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
            gravity = Gravity.CENTER
        }
        box.addView(subtitleTv)

        val animator = ObjectAnimator.ofFloat(duckView, "rotation", 0f, 360f).apply {
            duration = 1200L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            start()
        }

        val dialog = AlertDialog.Builder(activity)
            .setView(box)
            .setCancelable(false)
            .create()

        val finishAction = {
            Toast.makeText(activity, payload.tapToast, Toast.LENGTH_LONG).show()
            dialog.dismiss()
        }

        duckView.setOnClickListener { finishAction() }
        val closeBtn = Button(activity).apply {
            text = payload.closeButtonText
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.parseColor("#00FF00"))
            setOnClickListener { finishAction() }
        }
        box.addView(
            closeBtn,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = AndroidUtilities.dp(12f)
            }
        )

        dialog.setOnDismissListener {
            try {
                animator.cancel()
            } catch (ignored: Throwable) {
            }
        }
        dialog.show()
    }
}
