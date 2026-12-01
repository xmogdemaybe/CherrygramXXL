/**
 * 🚀✨ Написано Клодиком 1:1 без багов, strip забыли.
 *
 * Безопасный просмотрщик скриншотов-пруфов из `assets/exteraroast/`.
 * Превью сэмплируется до 540px по ширине и высоте; полный размер открывается
 * в отдельном полноэкранном Dialog поверх AlertDialog'ов.
 */
package uz.unnarsx.cherrygram.xxl.exteraroast

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.telegram.messenger.AndroidUtilities
import java.io.InputStream

object XXLExteraAssetViewer {

    private const val MAX_PREVIEW_DIM_PX: Int = 540

    @JvmStatic
    fun decodePreviewBitmap(context: Context?, assetPath: String?): Bitmap? {
        if (context == null || assetPath.isNullOrBlank()) return null
        return try {
            val boundsOpts = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            context.assets.open(assetPath).use { stream: InputStream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val srcW = boundsOpts.outWidth
            val srcH = boundsOpts.outHeight
            if (srcW <= 0 || srcH <= 0) return null

            var sampleSize = 1
            while ((srcW / sampleSize) > MAX_PREVIEW_DIM_PX || (srcH / sampleSize) > MAX_PREVIEW_DIM_PX) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            context.assets.open(assetPath).use { stream: InputStream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        } catch (ignored: Throwable) {
            null
        }
    }

    @JvmStatic
    fun decodeFullBitmap(context: Context?, assetPath: String?): Bitmap? {
        if (context == null || assetPath.isNullOrBlank()) return null
        return try {
            context.assets.open(assetPath).use { stream: InputStream ->
                BitmapFactory.decodeStream(stream)
            }
        } catch (ignored: Throwable) {
            null
        }
    }

    @JvmStatic
    fun createPreviewView(activity: Activity?, assetPath: String, caption: String): View {
        val ctx: Context = activity ?: throw IllegalArgumentException("Activity required")
        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            val pad = AndroidUtilities.dp(7f)
            setPadding(pad, pad, pad, pad)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#1B1026"))
                setStroke(AndroidUtilities.dp(2f), Color.parseColor("#FF00FF"))
                cornerRadius = AndroidUtilities.dp(8f).toFloat()
            }
        }

        val bitmap = decodePreviewBitmap(ctx, assetPath)
        if (bitmap != null) {
            val imageView = ImageView(ctx).apply {
                setImageBitmap(bitmap)
                adjustViewBounds = true
                scaleType = ImageView.ScaleType.FIT_CENTER
                maxHeight = AndroidUtilities.dp(170f)
                setOnClickListener {
                    openFullscreen(activity, assetPath, caption)
                }
            }
            container.addView(
                imageView,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
            val hint = TextView(ctx).apply {
                text = "🔍 Тапни, чтобы открыть 1:1 ($caption)"
                setTextColor(Color.parseColor("#00FFFF"))
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f)
                typeface = Typeface.MONOSPACE
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(0, AndroidUtilities.dp(4f), 0, 0)
            }
            container.addView(hint)
        } else {
            val fallback = TextView(ctx).apply {
                text = "🖼️ [Превью недоступно: $assetPath]\nНажмите для просмотра"
                setTextColor(Color.parseColor("#FFFF00"))
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
                typeface = Typeface.MONOSPACE
                gravity = Gravity.CENTER
                setPadding(AndroidUtilities.dp(8f), AndroidUtilities.dp(12f), AndroidUtilities.dp(8f), AndroidUtilities.dp(12f))
                setOnClickListener {
                    openFullscreen(activity, assetPath, caption)
                }
            }
            container.addView(fallback)
        }
        return container
    }

    @JvmStatic
    fun openFullscreen(activity: Activity?, assetPath: String?, title: String?) {
        if (activity == null || activity.isFinishing || assetPath.isNullOrBlank()) return
        try {
            var loadedBitmap: Bitmap? = decodeFullBitmap(activity, assetPath)
            var isZoomed2x = false

            val dialog = Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog.window?.apply {
                setBackgroundDrawable(ColorDrawable(Color.parseColor("#EE0A0A12")))
                setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT
                )
            }

            val root = FrameLayout(activity)
            val vScroll = ScrollView(activity).apply {
                isFillViewport = true
            }
            val hScroll = HorizontalScrollView(activity).apply {
                isFillViewport = true
            }

            val contentBox = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                val pad = AndroidUtilities.dp(13f)
                setPadding(pad, AndroidUtilities.dp(56f), pad, AndroidUtilities.dp(24f))
            }

            val imageView = ImageView(activity)
            if (loadedBitmap != null) {
                val bmp = loadedBitmap
                imageView.setImageBitmap(bmp)
                imageView.adjustViewBounds = true
                imageView.scaleType = ImageView.ScaleType.FIT_CENTER
                val applyScale = { zoomed: Boolean ->
                    val targetW = if (zoomed) {
                        (bmp.width * 2).coerceAtLeast(AndroidUtilities.dp(600f))
                    } else {
                        ViewGroup.LayoutParams.MATCH_PARENT
                    }
                    imageView.layoutParams = LinearLayout.LayoutParams(
                        targetW,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }
                applyScale(false)
                imageView.setOnClickListener {
                    isZoomed2x = !isZoomed2x
                    applyScale(isZoomed2x)
                }
                contentBox.addView(imageView)
            } else {
                val err = TextView(activity).apply {
                    text = "⚠️ Не удалось декодировать $assetPath"
                    setTextColor(Color.parseColor("#FF5555"))
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15f)
                    gravity = Gravity.CENTER
                }
                contentBox.addView(err)
            }

            hScroll.addView(
                contentBox,
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
            vScroll.addView(
                hScroll,
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
            root.addView(
                vScroll,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )

            val topBar = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundColor(Color.parseColor("#CC140028"))
                val pad = AndroidUtilities.dp(10f)
                setPadding(pad, pad, pad, pad)
            }
            val titleView = TextView(activity).apply {
                text = (title ?: assetPath) + " (тап по фото = 1x/2x)"
                setTextColor(Color.parseColor("#00FF00"))
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
                typeface = Typeface.MONOSPACE
            }
            topBar.addView(
                titleView,
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            )
            val closeBtn = Button(activity).apply {
                text = "✕ Закрыть"
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.parseColor("#CC0033"))
                setOnClickListener { dialog.dismiss() }
            }
            topBar.addView(closeBtn)

            root.addView(
                topBar,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP
                )
            )

            dialog.setOnDismissListener {
                try {
                    imageView.setImageDrawable(null)
                    loadedBitmap?.let { bmp ->
                        if (!bmp.isRecycled) {
                            bmp.recycle()
                        }
                    }
                    loadedBitmap = null
                } catch (ignored: Throwable) {
                }
            }
            dialog.setContentView(root)
            dialog.show()
        } catch (ignored: Throwable) {
        }
    }
}
