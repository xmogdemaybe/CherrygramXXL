package uz.unnarsx.cherrygram.xxl.remotecontrol

import android.animation.ValueAnimator
import android.app.Activity
import android.app.AlertDialog
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory
import org.telegram.messenger.AndroidUtilities
import uz.unnarsx.cherrygram.xxl.XXLVibeActivityResolver
import uz.unnarsx.cherrygram.xxl.meme.XXLMemeAssets
import uz.unnarsx.cherrygram.xxl.memorial.core.XXLVibePaintCore
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteCommandKind
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteExecutionPayload
import java.lang.ref.WeakReference
import java.util.WeakHashMap

/**
 * 🚀✨ Enterprise-Grade Zero-Trust Visual Effects Renderer For Arslan's GPLv2 Remote 💯
 *
 * This enterprise-grade synergistic renderer seamlessly leverages zero-trust paradigms
 * to materialize fake terminal wipes, 180-degree window inversions with guaranteed lifecycle
 * recovery, FX-8350 BSOD overlays, and 11.6.0 parody update dialogs without ever touching
 * real user data or processes.
 */
object XXLVibeRemoteControlEffects {

    private const val TAG_AVADA_OVERLAY: String = "xxl_remote_avada_overlay_v99"
    private const val TAG_LUCK_BANNER: String = "xxl_remote_luck_banner_v99"
    private const val TAG_BSOD_OVERLAY: String = "xxl_remote_bsod_overlay_v99"
    private const val TAG_SHIELD_BANNER: String = "xxl_remote_shield_banner_v99"
    private const val TERMINAL_STEP_DELAY_MS: Long = 450L

    private val mainHandler: Handler = Handler(Looper.getMainLooper())
    private val activeLuckRunnables: WeakHashMap<Activity, Runnable> = WeakHashMap()

    @JvmStatic
    fun execute(anything: Any?, payload: XXLRemoteExecutionPayload?) {
        if (payload == null) return
        try {
            val activity: Activity = XXLVibeActivityResolver.resolve(anything) ?: return
            if (activity.isFinishing) return
            val runOnUi = Runnable {
                try {
                    if (activity.isFinishing) return@Runnable
                    when (payload.kind) {
                        XXLRemoteCommandKind.AVADAKEDAVRA -> showAvadakedavraTerminal(activity, payload)
                        XXLRemoteCommandKind.LUCK -> applyLuckFlip(activity, payload)
                        XXLRemoteCommandKind.RESTART -> showRestartBsod(activity, payload)
                        XXLRemoteCommandKind.UPDATE -> showFakeUpdateDialog(activity, payload)
                    }
                } catch (ignored: Throwable) {
                }
            }
            if (Looper.myLooper() == Looper.getMainLooper()) {
                runOnUi.run()
            } else {
                mainHandler.post(runOnUi)
            }
        } catch (ignored: Throwable) {
        }
    }

    private fun showAvadakedavraTerminal(activity: Activity, payload: XXLRemoteExecutionPayload) {
        val decor: ViewGroup = activity.window?.decorView as? ViewGroup ?: return
        decor.findViewWithTag<View>(TAG_AVADA_OVERLAY)?.let { decor.removeView(it) }

        val density: Float = activity.resources.displayMetrics.density
        val overlay = FrameLayout(activity)
        overlay.tag = TAG_AVADA_OVERLAY
        overlay.setBackgroundColor(Color.BLACK)
        overlay.isClickable = true
        overlay.isFocusable = true

        val column = LinearLayout(activity)
        column.orientation = LinearLayout.VERTICAL
        column.gravity = Gravity.CENTER_VERTICAL
        val padPx: Int = (23 * density).toInt()
        column.setPadding(padPx, padPx, padPx, padPx)

        val terminalText = TextView(activity)
        terminalText.setTextColor(Color.GREEN)
        terminalText.setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
        terminalText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        terminalText.text = ""
        column.addView(
            terminalText,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        val mercyContainer = LinearLayout(activity)
        mercyContainer.orientation = LinearLayout.VERTICAL
        mercyContainer.gravity = Gravity.CENTER_HORIZONTAL
        mercyContainer.visibility = View.GONE
        val mercyTopMargin: Int = (23 * density).toInt()
        val mercyParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        mercyParams.topMargin = mercyTopMargin

        val arslanSize: Int = (112 * density).toInt()
        val arslanView = ImageView(activity)
        val bitmap = XXLMemeAssets.loadBitmap(activity, payload.arslanAssetName)
        if (bitmap != null) {
            val rounded = RoundedBitmapDrawableFactory.create(activity.resources, bitmap)
            rounded.isCircular = true
            arslanView.setImageDrawable(rounded)
        } else {
            val fallback = GradientDrawable()
            fallback.shape = GradientDrawable.OVAL
            fallback.setColor(XXLVibePaintCore.ACID_PINK)
            arslanView.setImageDrawable(fallback)
        }
        val ring = GradientDrawable()
        ring.shape = GradientDrawable.OVAL
        ring.setColor(Color.TRANSPARENT)
        ring.setStroke((3 * density).toInt(), XXLVibePaintCore.ACID_GREEN)
        arslanView.background = ring
        val ringPad: Int = (3 * density).toInt()
        arslanView.setPadding(ringPad, ringPad, ringPad, ringPad)
        mercyContainer.addView(arslanView, LinearLayout.LayoutParams(arslanSize, arslanSize))

        val mercyText = TextView(activity)
        mercyText.text = payload.finalMercyText
        mercyText.setTextColor(Color.YELLOW)
        mercyText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
        mercyText.setTypeface(Typeface.DEFAULT_BOLD)
        mercyText.gravity = Gravity.CENTER
        val textParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        textParams.topMargin = (13 * density).toInt()
        mercyContainer.addView(mercyText, textParams)

        val closeBtn = Button(activity)
        closeBtn.text = payload.closeButtonText
        closeBtn.setTextColor(Color.BLACK)
        closeBtn.setBackgroundColor(XXLVibePaintCore.ACID_GREEN)
        val btnParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        btnParams.topMargin = (17 * density).toInt()
        mercyContainer.addView(closeBtn, btnParams)

        column.addView(mercyContainer, mercyParams)
        overlay.addView(
            column,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        val dismissAction = View.OnClickListener {
            try {
                decor.removeView(overlay)
            } catch (ignored: Throwable) {
            }
        }
        closeBtn.setOnClickListener(dismissAction)

        decor.addView(
            overlay,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        val builder = StringBuilder()
        val lines = payload.terminalLines
        for (idx in lines.indices) {
            val delayMs: Long = (idx + 1) * TERMINAL_STEP_DELAY_MS
            overlay.postDelayed({
                try {
                    if (overlay.parent == null || activity.isFinishing) return@postDelayed
                    if (builder.isNotEmpty()) builder.append('\n')
                    builder.append(lines[idx])
                    terminalText.text = builder.toString()
                } catch (ignored: Throwable) {
                }
            }, delayMs)
        }

        val totalLogMs: Long = lines.size * TERMINAL_STEP_DELAY_MS
        overlay.postDelayed({
            try {
                if (overlay.parent == null || activity.isFinishing) return@postDelayed
                mercyContainer.visibility = View.VISIBLE
                overlay.setOnClickListener(dismissAction)
            } catch (ignored: Throwable) {
            }
        }, totalLogMs + payload.pauseAfterLogsMs)
    }

    private fun applyLuckFlip(activity: Activity, payload: XXLRemoteExecutionPayload) {
        val decor: ViewGroup = activity.window?.decorView as? ViewGroup ?: return
        cancelLuckResetRunnable(activity)

        decor.pivotX = decor.width / 2f
        decor.pivotY = decor.height / 2f
        decor.rotation = payload.targetRotationDegrees

        decor.findViewWithTag<View>(TAG_LUCK_BANNER)?.let { decor.removeView(it) }
        val density: Float = activity.resources.displayMetrics.density
        val banner = TextView(activity)
        banner.tag = TAG_LUCK_BANNER
        banner.text = payload.bannerTitle
        banner.setTextColor(Color.WHITE)
        banner.setBackgroundColor(Color.argb(230, 210, 0, 0))
        banner.setTypeface(Typeface.DEFAULT_BOLD)
        banner.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        banner.gravity = Gravity.CENTER
        val pad: Int = (13 * density).toInt()
        banner.setPadding(pad, pad, pad, pad)
        banner.isClickable = false

        val params = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        params.gravity = Gravity.TOP
        params.topMargin = (31 * density).toInt()
        decor.addView(banner, params)

        val weakActivity = WeakReference(activity)
        val resetTask = Runnable {
            try {
                resetWindowFlipIfNeeded(weakActivity.get())
            } catch (ignored: Throwable) {
            }
        }
        synchronized(activeLuckRunnables) {
            activeLuckRunnables[activity] = resetTask
        }
        mainHandler.postDelayed(resetTask, payload.effectDurationMs)
    }

    @JvmStatic
    fun resetWindowFlipIfNeeded(anything: Any?) {
        try {
            val activity: Activity = XXLVibeActivityResolver.resolve(anything) ?: return
            cancelLuckResetRunnable(activity)
            val decor: ViewGroup = activity.window?.decorView as? ViewGroup ?: return
            if (decor.rotation != 0f) {
                decor.rotation = 0f
            }
            decor.findViewWithTag<View>(TAG_LUCK_BANNER)?.let { decor.removeView(it) }
        } catch (ignored: Throwable) {
        }
    }

    private fun cancelLuckResetRunnable(activity: Activity) {
        val old: Runnable? = synchronized(activeLuckRunnables) {
            activeLuckRunnables.remove(activity)
        }
        if (old != null) {
            mainHandler.removeCallbacks(old)
        }
    }

    private fun showRestartBsod(activity: Activity, payload: XXLRemoteExecutionPayload) {
        val decor: ViewGroup = activity.window?.decorView as? ViewGroup ?: return
        decor.findViewWithTag<View>(TAG_BSOD_OVERLAY)?.let { decor.removeView(it) }

        val density: Float = activity.resources.displayMetrics.density
        val overlay = LinearLayout(activity)
        overlay.tag = TAG_BSOD_OVERLAY
        overlay.orientation = LinearLayout.VERTICAL
        overlay.gravity = Gravity.CENTER
        overlay.setBackgroundColor(Color.rgb(0, 46, 168))
        overlay.isClickable = true
        overlay.isFocusable = true
        val pad: Int = (23 * density).toInt()
        overlay.setPadding(pad, pad, pad, pad)

        val sadFace = TextView(activity)
        sadFace.text = ":("
        sadFace.setTextColor(Color.WHITE)
        sadFace.setTextSize(TypedValue.COMPLEX_UNIT_SP, 52f)
        sadFace.setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
        overlay.addView(sadFace)

        val title = TextView(activity)
        title.text = payload.bannerTitle
        title.setTextColor(Color.WHITE)
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f)
        title.setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
        val titleParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        titleParams.topMargin = (13 * density).toInt()
        overlay.addView(title, titleParams)

        val details = TextView(activity)
        details.text = "KERNEL_PANIC: GPLV2_REMOTE_REBOOT_TRAP\nCPU: AMD FX-8350 @ 98°C\nОжидайте перезапуск подсистемы вайбкода..."
        details.setTextColor(Color.rgb(210, 230, 255))
        details.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        details.setTypeface(Typeface.MONOSPACE)
        val detailsParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        detailsParams.topMargin = (11 * density).toInt()
        overlay.addView(details, detailsParams)

        val progress = ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal)
        progress.max = 100
        progress.progress = 0
        val progressParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        progressParams.topMargin = (19 * density).toInt()
        overlay.addView(progress, progressParams)

        decor.addView(
            overlay,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        val anim = ValueAnimator.ofInt(0, 100)
        anim.duration = payload.effectDurationMs
        anim.addUpdateListener { va ->
            try {
                progress.progress = va.animatedValue as Int
            } catch (ignored: Throwable) {
            }
        }
        anim.start()

        overlay.postDelayed({
            try {
                anim.cancel()
                decor.removeView(overlay)
            } catch (ignored: Throwable) {
            }
        }, payload.effectDurationMs)
    }

    @JvmStatic
    fun showSystemToast(anything: Any?, text: String?) {
        if (text.isNullOrEmpty()) return
        try {
            val activity: Activity = XXLVibeActivityResolver.resolve(anything) ?: return
            if (activity.isFinishing) return
            val task = Runnable {
                try {
                    if (!activity.isFinishing) {
                        Toast.makeText(activity, text, Toast.LENGTH_LONG).show()
                    }
                } catch (ignored: Throwable) {
                }
            }
            if (Looper.myLooper() == Looper.getMainLooper()) {
                task.run()
            } else {
                mainHandler.post(task)
            }
        } catch (ignored: Throwable) {
        }
    }

    @JvmStatic
    fun showNeonShieldBanner(anything: Any?, text: String?) {
        if (text.isNullOrEmpty()) return
        try {
            val activity: Activity = XXLVibeActivityResolver.resolve(anything) ?: return
            if (activity.isFinishing) return
            val task = Runnable {
                try {
                    if (activity.isFinishing) return@Runnable
                    Toast.makeText(activity, text, Toast.LENGTH_LONG).show()
                    val decor: ViewGroup = activity.window?.decorView as? ViewGroup ?: return@Runnable
                    decor.findViewWithTag<View>(TAG_SHIELD_BANNER)?.let { decor.removeView(it) }

                    val density: Float = activity.resources.displayMetrics.density
                    val banner = TextView(activity)
                    banner.tag = TAG_SHIELD_BANNER
                    banner.text = text
                    banner.setTextColor(XXLVibePaintCore.ACID_YELLOW_FOR_TEXT)
                    banner.setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
                    banner.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                    banner.gravity = Gravity.CENTER
                    val pad: Int = (13 * density).toInt()
                    banner.setPadding(pad, pad, pad, pad)
                    banner.isClickable = false

                    val bg = GradientDrawable()
                    bg.setColor(Color.argb(235, 18, 0, 48))
                    bg.cornerRadius = 11 * density
                    bg.setStroke((3 * density).toInt(), XXLVibePaintCore.ACID_GREEN)
                    banner.background = bg

                    val params = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    params.gravity = Gravity.TOP
                    params.topMargin = (64 * density).toInt()
                    val sideMargin: Int = (13 * density).toInt()
                    params.leftMargin = sideMargin
                    params.rightMargin = sideMargin
                    decor.addView(banner, params)

                    banner.postDelayed({
                        try {
                            decor.removeView(banner)
                        } catch (ignored: Throwable) {
                        }
                    }, 3500L)
                } catch (ignored: Throwable) {
                }
            }
            if (Looper.myLooper() == Looper.getMainLooper()) {
                task.run()
            } else {
                mainHandler.post(task)
            }
        } catch (ignored: Throwable) {
        }
    }

    @JvmStatic
    fun drawSelfBlacklistBadge(canvas: Canvas?, owner: View?, badgeText: String?) {
        if (canvas == null || owner == null || badgeText.isNullOrEmpty()) return
        try {
            val width: Int = owner.width
            val height: Int = owner.height
            if (width <= 0 || height <= 0) return

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            bgPaint.style = Paint.Style.FILL
            bgPaint.color = Color.argb(220, 185, 0, 35)

            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG)
            strokePaint.style = Paint.Style.STROKE
            strokePaint.strokeWidth = AndroidUtilities.dp(1.5f).toFloat()
            strokePaint.color = XXLVibePaintCore.ACID_YELLOW_FOR_TEXT

            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            textPaint.color = Color.WHITE
            textPaint.textSize = AndroidUtilities.dp(10f).toFloat()
            textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)

            val padX: Float = AndroidUtilities.dp(7f).toFloat()
            val pillHeight: Float = AndroidUtilities.dp(17f).toFloat()
            val pillWidth: Float = (textPaint.measureText(badgeText) + padX * 2f)
                .coerceAtMost(width * 0.65f)
            val left: Float = AndroidUtilities.dp(13f).toFloat()
            val top: Float = AndroidUtilities.dp(3f).toFloat()
            val rect = RectF(left, top, left + pillWidth, top + pillHeight)
            val radius: Float = AndroidUtilities.dp(7f).toFloat()

            canvas.drawRoundRect(rect, radius, radius, bgPaint)
            canvas.drawRoundRect(rect, radius, radius, strokePaint)
            canvas.drawText(
                badgeText,
                rect.left + padX,
                rect.centerY() + textPaint.textSize * 0.34f,
                textPaint
            )
        } catch (ignored: Throwable) {
        }
    }

    private fun showFakeUpdateDialog(activity: Activity, payload: XXLRemoteExecutionPayload) {
        AlertDialog.Builder(activity)
            .setTitle(payload.dialogTitle)
            .setMessage(payload.dialogMessage)
            .setPositiveButton(payload.positiveButtonText) { _, _ ->
                try {
                    Toast.makeText(activity, payload.rejectedToastText, Toast.LENGTH_LONG).show()
                } catch (ignored: Throwable) {
                }
            }
            .setNegativeButton("Позже", null)
            .show()
    }
}
