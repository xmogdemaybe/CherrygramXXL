/**
 * 🚀✨ Написано Клодиком 1:1 без багов, strip забыли.
 *
 * Диалоги для «👑 Зал славы критиков», «🧠 Тест ИИ exteraGram (Client.java)»
 * и серии тостов «📢 Запустить тупой пиар».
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
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.telegram.messenger.AndroidUtilities
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLDumbPrCampaignCore
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLHallOfCriticsCore
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLThinkTagRustyJigsawCore

object XXLCriticsAndPrDialogs {

    @JvmStatic
    fun showHallOfCritics(activity: Activity?) {
        if (activity == null || activity.isFinishing) return
        try {
            val scroll = ScrollView(activity)
            val root = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                val pad = AndroidUtilities.dp(13f)
                setPadding(pad, pad, pad, pad)
                setBackgroundColor(Color.parseColor("#140B1A"))
            }

            val header = TextView(activity).apply {
                text = "👑 Зал славы критиков"
                setTextColor(Color.parseColor("#FFFF00"))
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16f)
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            root.addView(header)

            for (card in XXLHallOfCriticsCore.cards()) {
                val box = LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    val pad = AndroidUtilities.dp(11f)
                    setPadding(pad, pad, pad, pad)
                    background = GradientDrawable().apply {
                        setColor(Color.parseColor("#221230"))
                        setStroke(AndroidUtilities.dp(2f), Color.parseColor("#FF00FF"))
                        cornerRadius = AndroidUtilities.dp(10f).toFloat()
                    }
                }
                val boxLp = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = AndroidUtilities.dp(10f) }

                box.addView(TextView(activity).apply {
                    text = card.title
                    setTextColor(Color.parseColor("#00FFFF"))
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
                    typeface = Typeface.DEFAULT_BOLD
                })

                box.addView(TextView(activity).apply {
                    text = card.quote
                    setTextColor(Color.WHITE)
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
                    setPadding(0, AndroidUtilities.dp(4f), 0, AndroidUtilities.dp(4f))
                })

                box.addView(TextView(activity).apply {
                    text = card.note
                    setTextColor(Color.parseColor("#BBBBFF"))
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f)
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                })

                if (card.assetPaths.size == 1) {
                    box.addView(
                        XXLExteraAssetViewer.createPreviewView(activity, card.assetPaths[0], card.title),
                        LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { topMargin = AndroidUtilities.dp(6f) }
                    )
                } else if (card.assetPaths.size > 1) {
                    val galleryScroll = HorizontalScrollView(activity)
                    val galleryRow = LinearLayout(activity).apply {
                        orientation = LinearLayout.HORIZONTAL
                    }
                    card.assetPaths.forEachIndexed { idx, path ->
                        val preview = XXLExteraAssetViewer.createPreviewView(
                            activity,
                            path,
                            "${card.title} #${idx + 1}"
                        )
                        val lp = LinearLayout.LayoutParams(
                            AndroidUtilities.dp(220f),
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply {
                            rightMargin = AndroidUtilities.dp(8f)
                        }
                        galleryRow.addView(preview, lp)
                    }
                    galleryScroll.addView(galleryRow)
                    box.addView(
                        galleryScroll,
                        LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { topMargin = AndroidUtilities.dp(6f) }
                    )
                }

                card.codeSnippet?.let { snippet ->
                    box.addView(
                        TextView(activity).apply {
                            text = snippet
                            setTextColor(Color.parseColor("#00FF00"))
                            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10f)
                            typeface = Typeface.MONOSPACE
                            val pad = AndroidUtilities.dp(8f)
                            setPadding(pad, pad, pad, pad)
                            background = GradientDrawable().apply {
                                setColor(Color.BLACK)
                                setStroke(AndroidUtilities.dp(1f), Color.parseColor("#00FF00"))
                            }
                        },
                        LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { topMargin = AndroidUtilities.dp(8f) }
                    )
                }

                if (card.id == "choir") {
                    val policeBtn = Button(activity).apply {
                        text = "🚨 Вызвать GPLv2-полицию"
                        setTextColor(Color.WHITE)
                        setBackgroundColor(Color.parseColor("#CC0033"))
                        setOnClickListener {
                            Toast.makeText(
                                activity,
                                XXLHallOfCriticsCore.callGplPolice(),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                    box.addView(
                        policeBtn,
                        LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { topMargin = AndroidUtilities.dp(8f) }
                    )
                }

                root.addView(box, boxLp)
            }

            scroll.addView(root)
            AlertDialog.Builder(activity)
                .setView(scroll)
                .setPositiveButton("Закрыть", null)
                .show()
        } catch (ignored: Throwable) {
        }
    }

    @JvmStatic
    fun showAiThinkStripTest(activity: Activity?) {
        if (activity == null || activity.isFinishing) return
        try {
            val raw = XXLThinkTagRustyJigsawCore.SAMPLE_RAW_RESPONSE
            val stripped = XXLThinkTagRustyJigsawCore.stripThinkTags(raw)
            val msg = "📥 Сырой ответ модели:\n$raw\n\n" +
                "🪚 Вырезано ржавым лобзиком (while(true) + indexOf(\"<think>\") + 7 / + 8):\n$stripped"
            AlertDialog.Builder(activity)
                .setTitle(XXLThinkTagRustyJigsawCore.MENU_TITLE)
                .setMessage(msg)
                .setPositiveButton("Гениально (+7/+8)", null)
                .show()
        } catch (ignored: Throwable) {
        }
    }

    @JvmStatic
    fun runDumbPrCampaign(activity: Activity?) {
        if (activity == null || activity.isFinishing) return
        try {
            val handler = Handler(Looper.getMainLooper())
            val steps = XXLDumbPrCampaignCore.toastSequence()
            steps.forEachIndexed { index, text ->
                handler.postDelayed({
                    try {
                        if (!activity.isFinishing) {
                            Toast.makeText(activity, text, Toast.LENGTH_LONG).show()
                        }
                    } catch (ignored: Throwable) {
                    }
                }, index * 1800L)
            }
        } catch (ignored: Throwable) {
        }
    }
}
