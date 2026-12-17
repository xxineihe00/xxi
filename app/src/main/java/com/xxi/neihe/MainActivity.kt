package com.xxi.neihe
import android.speech.tts.TextToSpeech
import java.util.Locale
import android.app.AlertDialog
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Build
import java.util.concurrent.TimeUnit

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.animation.ValueAnimator
import android.view.View
import android.view.Gravity
import android.view.animation.DecelerateInterpolator
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.ArrayAdapter
import android.widget.Toast
import kotlin.random.Random

class MainActivity : Activity() {
    private lateinit var welcomeTTS: TextToSpeech   
    private var ttsReady = false
    private var welcomePending = false
    private val welcomeText ="欢迎使用 XXI 公益内核，祝您使用愉快！"
    private val bg = Color.rgb(5, 12, 28)
    private val blue = Color.rgb(0, 180, 255)
    private val white = Color.WHITE
    private lateinit var status: TextView

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun cardBackground(): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.rgb(13, 29, 53))
            cornerRadius = dp(16).toFloat()
            setStroke(dp(1), Color.rgb(0, 110, 180))
        }
    }

    private fun text(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun addCard(
        parent: LinearLayout,
        title: String,
        description: String
    ) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = cardBackground()
            setPadding(dp(18), dp(16), dp(18), dp(16))
        }

        box.addView(text(title, 19f, blue, true))

        val desc = text(description, 14f, white)
        desc.setPadding(0, dp(9), 0, 0)
        box.addView(desc)

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = dp(14)
        parent.addView(box, params)
    }
    
private fun changeAppAppearance(
    aliasName: String
) {
    val aliases = listOf(
        ".LauncherDefault",
        ".LauncherTools",
        ".LauncherDevice",
        ".LauncherLab"
    )

    if (aliasName !in aliases) return

    val pm = packageManager

    val selected = ComponentName(
        this,
        packageName + aliasName
    )

    try {
        // 启用新的桌面入口
        pm.setComponentEnabledSetting(
            selected,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )

        // 禁用其他桌面入口
        aliases.filter { it != aliasName }.forEach {
            pm.setComponentEnabledSetting(
                ComponentName(this, packageName + it),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
        }

        Toast.makeText(
            this,
            "应用名称切换成功，请检查桌面",
            Toast.LENGTH_LONG
        ).show()

    } catch (e: Exception) {
        Toast.makeText(
            this,
            "切换失败：" + e.message,
            Toast.LENGTH_LONG
        ).show()
    }
}
private fun initWelcomeVoice() {

    welcomeTTS = TextToSpeech(this) { status ->

        if (status == TextToSpeech.SUCCESS) {

            val result = welcomeTTS.setLanguage(
                Locale.SIMPLIFIED_CHINESE
            )

            if (result != TextToSpeech.LANG_MISSING_DATA &&
                result != TextToSpeech.LANG_NOT_SUPPORTED) {

                welcomeTTS.setPitch(1.08f)
                welcomeTTS.setSpeechRate(1.00f)

                ttsReady = true
if (welcomePending) {
    welcomePending = false
    playWelcomeVoice()
}
            }
        }
    }
}
// 主页欢迎语音播放
private fun playWelcomeVoice() {

    if (!ttsReady) {
        welcomePending = true
        return
    }

    welcomeTTS.speak(
        welcomeText,
        TextToSpeech.QUEUE_FLUSH,
        null,
        "XXI_WELCOME"
    )
}
    // =====================================
    // XXI KERNEL APP IDENTITY SWITCH
    // =====================================

    private fun switchLauncher(alias: String) {

        val aliases = listOf(
            "LauncherDefault",
            "LauncherTools",
            "LauncherDevice",
            "LauncherVideo"
        )

        if (alias !in aliases) return

        try {

            val pm = packageManager

            val selected = ComponentName(
                this,
                "$packageName.$alias"
            )

            // 先启用新入口，避免桌面入口暂时全部消失
            pm.setComponentEnabledSetting(
                selected,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )

            // 再关闭其他入口
            aliases.filter { it != alias }.forEach {

                val component = ComponentName(
                    this,
                    "$packageName.$it"
                )

                pm.setComponentEnabledSetting(
                    component,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            }

            Toast.makeText(
                this,
                "桌面名称切换成功，请检查桌面刷新状态",
                Toast.LENGTH_LONG
            ).show()

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "切换失败：" + (e.message ?: "未知错误"),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // =====================================
    // IDENTITY SELECTION DIALOG
    // =====================================

    private fun showIdentityDialog() {
    val names = arrayOf(
        "XXI KERNEL（默认）",
        "系统工具",
        "设备管理",
        "91视频"
    )

    val aliases = arrayOf(
        "LauncherDefault",
        "LauncherTools",
        "LauncherDevice",
        "LauncherVideo"
    )

    AlertDialog.Builder(this)
        .setTitle("应用名称与图标")
        .setItems(names) { _, which ->
            switchLauncher(aliases[which])
        }
        .setNegativeButton("取消", null)
        .show()
    }
    private fun addSystemInfoCard(parent: LinearLayout) {

    val panel = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = cardBackground()
        setPadding(
            dp(18), dp(16),
            dp(18), dp(16)
        )
    }

    // 标题
    panel.addView(
        text("03  系统信息", 19f, blue, true)
    )

    val device =
        "${Build.MANUFACTURER} ${Build.MODEL}"

    val system =
        "Android ${Build.VERSION.RELEASE} · API ${Build.VERSION.SDK_INT}"

    val architecture =
        Build.SUPPORTED_ABIS.firstOrNull() ?: "未知"

    val kernel =
        System.getProperty("os.version") ?: "未知"

    val appVersion = try {
        @Suppress("DEPRECATION")
        packageManager.getPackageInfo(
            packageName, 0
        ).versionName ?: "未知"
    } catch (e: Exception) {
        "未知"
    }

    val information = listOf(
        "设备" to device,
        "系统" to system,
        "架构" to architecture,
        "内核" to kernel,
        "软件" to "XXI KERNEL V$appVersion"
    )

    information.forEachIndexed { index, item ->

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(
                0, dp(13), 0, dp(13)
            )
        }

        val label = text(
            item.first,
            14f,
            Color.WHITE,
            true
        )

        row.addView(
            label,
            LinearLayout.LayoutParams(
                dp(65), -2
            )
        )

        val value = text(
            item.second,
            13f,
            Color.rgb(165, 185, 205)
        )

        value.gravity = Gravity.RIGHT
        value.setPadding(dp(5), 0, 0, 0)

        row.addView(
            value,
            LinearLayout.LayoutParams(
                0, -2, 1f
            )
        )

        panel.addView(row)

        if (index != information.lastIndex) {
            val divider = View(this).apply {
                setBackgroundColor(
                    Color.rgb(0, 75, 105)
                )
            }

            panel.addView(
                divider,
                LinearLayout.LayoutParams(
                    -1, dp(1)
                )
            )
        }
    }

    val params =
        LinearLayout.LayoutParams(-1, -2)

    params.bottomMargin = dp(14)

    parent.addView(panel, params)
    }
    private fun addRootStatusCard(parent: LinearLayout) {

    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = cardBackground()
        setPadding(dp(18), dp(16), dp(18), dp(16))
    }

    box.addView(
        text("02  ROOT 状态检测", 19f, blue, true)
    )

    val result = text(
        "正在检测 ROOT 状态...",
        16f,
        Color.LTGRAY,
        true
    )

    result.setPadding(0, dp(14), 0, 0)
    box.addView(result)

    val params = LinearLayout.LayoutParams(-1, -2)
    params.bottomMargin = dp(14)

    parent.addView(box, params)

    checkRootPermission { granted ->

        if (granted) {
            result.text = "✓ ROOT 权限已获取"
            result.setTextColor(Color.GREEN)
        } else {
            result.text = "✕ ROOT 权限未获取"
            result.setTextColor(Color.RED)
        }
    }
    }
    // =================================
    // XXI ROOT PERMISSION CHECK
    // =================================

    private fun checkRootPermission(
        callback: (Boolean) -> Unit
    ) {
        Thread {

            var granted = false

            try {
                val process = Runtime.getRuntime().exec(
                    arrayOf("su", "-c", "id -u")
                )

                val finished = process.waitFor(
                    5,
                    TimeUnit.SECONDS
                )

                if (finished) {

                    val output = process.inputStream
                        .bufferedReader()
                        .use { it.readText() }

                    granted = process.exitValue() == 0 &&
                            output.trim() == "0"

                } else {
                    process.destroyForcibly()
                }

            } catch (e: Exception) {
                granted = false
            }

            runOnUiThread {
                callback(granted)
            }

        }.start()
    }

    override fun onDestroy() {
    if (::welcomeTTS.isInitialized) {
        welcomeTTS.stop()
        welcomeTTS.shutdown()
    }

    super.onDestroy()
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initWelcomeVoice()
        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        showSplash()
    }

    // ==============================
    // CINEMATIC STARTUP ANIMATION
    // ==============================

    private fun showSplash() {
        val splash = SplashView()
        setContentView(splash)
    }

    private inner class Particle(
        val sx: Float,
        val sy: Float,
        val tx: Float,
        val ty: Float,
        val radius: Float
    )

    private inner class SplashView : View(this@MainActivity) {

        private val random = Random(42)

        private val bitmap =
            BitmapFactory.decodeResource(
                resources,
                R.drawable.logo
            )

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        private val particles = mutableListOf<Particle>()

        private var progress = 0f
        private var started = false

        private val logoPath = Path()

        private val logoRect = RectF()

        private val animator = ValueAnimator.ofFloat(0f, 1f)

        private fun dpF(value: Float): Float =
            value * resources.displayMetrics.density

        init {
            setBackgroundColor(Color.BLACK)
        }

        override fun onSizeChanged(
            w: Int,
            h: Int,
            oldw: Int,
            oldh: Int
        ) {
            super.onSizeChanged(w, h, oldw, oldh)

            if (!started && w > 0 && h > 0) {
                started = true
                createParticles(w, h)
                startAnimation()
            }
        }

        private fun createParticles(w: Int, h: Int) {

            particles.clear()

            val size = minOf(w * 0.58f, dpF(220f))

            val left = (w - size) / 2f
            val top = (h - size) / 2f

            logoRect.set(
                left, top,
                left + size, top + size
            )

            logoPath.reset()
            logoPath.addRoundRect(
                logoRect,
                dpF(30f),
                dpF(30f),
                Path.Direction.CW
            )

            val brightPixels = mutableListOf<Pair<Int, Int>>()

            val stepX = maxOf(1, bitmap.width / 100)
            val stepY = maxOf(1, bitmap.height / 100)

            for (y in 0 until bitmap.height step stepY) {
                for (x in 0 until bitmap.width step stepX) {

                    val color = bitmap.getPixel(x, y)

                    val brightness = (
                        Color.red(color) +
                        Color.green(color) +
                        Color.blue(color)
                    ) / 3

                    if (brightness > 45) {
                        brightPixels.add(Pair(x, y))
                    }
                }
            }

            if (brightPixels.isEmpty()) return

            repeat(220) {

                val target = brightPixels[
                    random.nextInt(brightPixels.size)
                ]

                val tx = left +
                    target.first.toFloat() /
                    bitmap.width * size

                val ty = top +
                    target.second.toFloat() /
                    bitmap.height * size

                particles.add(
                    Particle(
                        random.nextFloat() * w,
                        random.nextFloat() * h,
                        tx,
                        ty,
                        dpF(1f + random.nextFloat() * 1.5f)
                    )
                )
            }
        }

        private fun startAnimation() {

            animator.apply {
                duration = 2600
                interpolator = DecelerateInterpolator()

                addUpdateListener {
                    progress = it.animatedValue as Float
                    invalidate()
                }

                addListener(object :
                    android.animation.AnimatorListenerAdapter() {
override fun onAnimationEnd(
    animation: android.animation.Animator
) {
    postDelayed({
        this@SplashView.animate()
            .alpha(0f)
            .setDuration(180)
            .withEndAction {

    checkRootPermission { granted ->

        if (granted) {

            showMainScreen()

        } else {

            showRootPage()

        }

    }
            }
            .start()
    }, 500)
}
                })

                start()
            }
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            canvas.drawColor(Color.BLACK)

            val p = progress
            val eased = p * p * (3f - 2f * p)

            // Particle convergence
            particles.forEachIndexed { index, particle ->

                val x = particle.sx +
                    (particle.tx - particle.sx) * eased

                val y = particle.sy +
                    (particle.ty - particle.sy) * eased

                val alpha = (
                    255f * (1f - p * 0.85f)
                ).toInt().coerceIn(0, 255)

                paint.color = if (index % 3 == 0) {
                    Color.argb(alpha, 0, 180, 255)
                } else {
                    Color.argb(alpha, 220, 240, 255)
                }

                paint.setShadowLayer(
                    dpF(5f),
                    0f,
                    0f,
                    Color.CYAN
                )

                canvas.drawCircle(
                    x, y,
                    particle.radius,
                    paint
                )
            }

            paint.clearShadowLayer()

            // Logo fade and scale
            val logoAlpha = (
                ((p - 0.48f) / 0.52f) * 255f
            ).toInt().coerceIn(0, 255)

            val scale = 0.82f + 0.18f * eased

            val centerX = width / 2f
            val centerY = height / 2f

            val half = logoRect.width() * scale / 2f

            val dst = RectF(
                centerX - half,
                centerY - half,
                centerX + half,
                centerY + half
            )

            val save = canvas.save()

            val path = Path()
            path.addRoundRect(
                dst,
                dpF(30f),
                dpF(30f),
                Path.Direction.CW
            )

            canvas.clipPath(path)

            paint.alpha = logoAlpha
            paint.setShadowLayer(
                dpF(22f),
                0f,
                0f,
                Color.rgb(0, 130, 255)
            )

            canvas.drawBitmap(
                bitmap,
                null,
                dst,
                paint
            )

            paint.alpha = 255
            paint.clearShadowLayer()

        canvas.restoreToCount(save)

            // XXI KERNEL 粒子文字
            val title = "XXI KERNEL"
            val textProgress =
                ((progress - 0.48f) / 0.52f).coerceIn(0f, 1f)

            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = dpF(27f)
                typeface = Typeface.create(
                    "sans-serif",
                    Typeface.BOLD
                )
                textAlign = Paint.Align.CENTER
            }

            val textPath = Path()
            val textWidth = textPaint.measureText(title)
            val textTop = logoRect.bottom + dpF(32f)

            textPaint.getTextPath(
                title,
                0,
                title.length,
                width / 2f - textWidth / 2f,
                textTop + dpF(25f),
                textPath
            )

            val bounds = RectF()
            textPath.computeBounds(bounds, true)
            val offsetX = width / 2f - bounds.centerX()
            textPath.offset(offsetX, 0f)
            bounds.offset(offsetX, 0f)
            val clipRegion = Region(
                bounds.left.toInt(),
                bounds.top.toInt(),
                bounds.right.toInt(),
                bounds.bottom.toInt()
            )

            val textRegion = Region()
            textRegion.setPath(textPath, clipRegion)
            val textRandom = Random(88)
            val easedText = textProgress * textProgress *
                (3f - 2f * textProgress)

            paint.style = Paint.Style.FILL

            repeat(1800) { i ->
                val targetX = bounds.left +
                    textRandom.nextFloat() * bounds.width()
                val targetY = bounds.top +
                    textRandom.nextFloat() * bounds.height()

                if (textRegion.contains(targetX.toInt(), targetY.toInt())) {
                    val startX = textRandom.nextFloat() * width
                    val startY = textRandom.nextFloat() * height

                    val currentX = startX +
                        (targetX - startX) * easedText
                    val currentY = startY +
                        (targetY - startY) * easedText

                    paint.color = if (i % 4 == 0) {
                        Color.CYAN
                    } else {
                        Color.WHITE
                    }

                    paint.alpha = (textProgress * 255)
                        .toInt().coerceIn(0, 255)

                    canvas.drawCircle(
                        currentX,
                        currentY,
                        dpF(1.1f),
                        paint
                    )
                }
            }

            paint.alpha = 255
            paint.style = Paint.Style.FILL
        }
    }   
        
// =================================
    // XXI ROOT PERMISSION UI
    // =================================

    private fun showRootPage() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(
                dp(28), dp(30),
                dp(28), dp(30)
            )
            setBackgroundColor(Color.rgb(3, 8, 18))
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(Color.rgb(3, 8, 18))
        }

        scroll.addView(root)

        // 警告图标容器
        val iconBox = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(55, 19, 25))
                setStroke(
                    dp(1),
                    Color.rgb(160, 55, 65)
                )
            }
        }

        val warning = text(
            "!",
            49f,
            Color.rgb(255, 100, 105),
            true
        )

        warning.gravity = Gravity.CENTER

        warning.setShadowLayer(
            dp(12).toFloat(),
            0f,
            0f,
            Color.rgb(255, 55, 65)
        )

        iconBox.addView(
            warning,
            LinearLayout.LayoutParams(
                dp(92),
                dp(92)
            )
        )

        root.addView(
            iconBox,
            LinearLayout.LayoutParams(
                dp(92),
                dp(92)
            ).apply {
                bottomMargin = dp(25)
            }
        )

        // 主标题
        val title = text(
            "需要 Root 权限",
            27f,
            Color.WHITE,
            true
        )

        title.gravity = Gravity.CENTER

        root.addView(
            title,
            LinearLayout.LayoutParams(
                -1,
                -2
            ).apply {
                bottomMargin = dp(15)
            }
        )

        // 权限说明
        val description = text(
            "本应用需要 Root 权限才能正常运行。\n" +
            "请确认您的设备已 Root",
            15f,
            Color.rgb(175, 185, 200)
        )

        description.gravity = Gravity.CENTER
        description.setLineSpacing(
            dp(5).toFloat(),
            1f
        )

        root.addView(
            description,
            LinearLayout.LayoutParams(
                -1,
                -2
            ).apply {
                bottomMargin = dp(32)
            }
        )

        // 重新检测按钮
        val retryButton = TextView(this).apply {

            text = "重新检测"
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(225, 240, 255))

            setPadding(
                dp(20), dp(17),
                dp(20), dp(17)
            )

            background = GradientDrawable().apply {
                setColor(Color.rgb(30, 48, 72))
                cornerRadius = dp(17).toFloat()
                setStroke(
                    dp(1),
                    Color.rgb(0, 150, 220)
                )
            }

            setOnClickListener {

                isEnabled = false
                text = "正在检测..."

                checkRootPermission { granted ->

                    if (granted) {

                        showMainScreen()

                    } else {

                        isEnabled = true
                        text = "重新检测"

                        Toast.makeText(
                            this@MainActivity,
                            "未检测到 Root 授权",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }

        root.addView(
            retryButton,
            LinearLayout.LayoutParams(
                dp(205),
                -2
            ).apply {
                bottomMargin = dp(15)
            }
        )

        // 退出应用按钮
        val exitButton = TextView(this).apply {

            text = "退出应用"
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(
                Color.rgb(255, 105, 105)
            )

            setPadding(
                dp(20), dp(17),
                dp(20), dp(17)
            )

            background = GradientDrawable().apply {
                setColor(Color.rgb(65, 24, 25))
                cornerRadius = dp(17).toFloat()
                setStroke(
                    dp(1),
                    Color.rgb(150, 55, 60)
                )
            }

            setOnClickListener {
                finish()
            }
        }

        root.addView(
            exitButton,
            LinearLayout.LayoutParams(
                dp(205),
                -2
            )
        )

        // 页面底部标识
        val footer = text(
            "XXI KERNEL  |  ROOT SECURITY",
            10f,
            Color.rgb(75, 110, 140)
        )

        footer.gravity = Gravity.CENTER

        root.addView(
            footer,
            LinearLayout.LayoutParams(
                -1,
                -2
            ).apply {
                topMargin = dp(35)
            }
        )

        // 显示页面
        scroll.alpha = 0f

        setContentView(scroll)

        scroll.animate()
            .alpha(1f)
            .setDuration(350)
            .setInterpolator(
                DecelerateInterpolator()
            )
            .start()
    }
        
    // ==============================
    // ORIGINAL MAIN INTERFACE
    // ==============================

    private fun showMainScreen() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }

        val scroll = ScrollView(this)
        scroll.addView(root)

        root.addView(
            text("XXI KERNEL", 29f, blue, true)
        )

        val subtitle = text(
            "ANDROID OFFLINE DEMO / V1.0",
            12f,
            Color.LTGRAY
        )

        subtitle.setPadding(0, dp(7), 0, dp(22))
        root.addView(subtitle)

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = cardBackground()
            setPadding(dp(18), dp(20), dp(18), dp(20))
        }

        panel.addView(
            text("SYSTEM STATUS", 13f, blue, true)
        )

        status = text(
            "公告",
            19f,
            white,
            true
        )

        status.setPadding(0, dp(14), 0, dp(8))
        panel.addView(status)

        panel.addView(
            text(
                "欢迎使用XXi公益内核",
                13f,
                Color.LTGRAY
            )
        )

        val panelParams =
            LinearLayout.LayoutParams(-1, -2)

        panelParams.bottomMargin = dp(22)
        root.addView(panel, panelParams)

        root.addView(
            text("功能展示", 21f, white, true)
        )
// 01 更改应用图标和名字

val identityCard = LinearLayout(this).apply {

    orientation = LinearLayout.VERTICAL
    background = cardBackground()

    setPadding(
        dp(18), dp(16),
        dp(18), dp(16)
    )

    addView(
        text(
            "01 应用伪装",
            19f,
            blue,
            true
        )
    )

    val description = text(
        "点击更改应用名称和图标",
        14f,
        white
    )

    description.setPadding(0, dp(9), 0, 0)

    addView(description)

    setOnClickListener {
        showIdentityDialog()
    }
}

val identityParams =
    LinearLayout.LayoutParams(-1, -2)

identityParams.bottomMargin = dp(14)

root.addView(identityCard, identityParams)

        
          
    addRootStatusCard(root)

// 03 系统信息
addSystemInfoCard(root)

        val footer = text(
            "XXI KERNEL | OFFLINE DEMO",
            11f,
            Color.GRAY
        )

        footer.gravity = Gravity.CENTER
        footer.setPadding(0, dp(25), 0, dp(12))

        root.addView(footer)
// ==============================
// XXI 底部导航栏
// ==============================

val bottomNav = LinearLayout(this).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER
    setBackgroundColor(Color.rgb(18, 22, 32))
    elevation = dp(12).toFloat()
}

fun addNavItem(
    label: String,
    selected: Boolean,
    action: () -> Unit
) {
    val item = TextView(this).apply {
        text = label
        textSize = 14f
        gravity = Gravity.CENTER
        setTextColor(
            if (selected) Color.rgb(45, 145, 255)
            else Color.LTGRAY
        )
        setPadding(dp(4), dp(12), dp(4), dp(12))
        setOnClickListener { action() }
    }

    bottomNav.addView(
        item,
        LinearLayout.LayoutParams(0, dp(62), 1f)
    )
}

addNavItem("⌂\n主页", true) {
    scroll.smoothScrollTo(0, 0)
}

addNavItem("⚙\n驱动", false) {
    Toast.makeText(this, "驱动页面", Toast.LENGTH_SHORT).show()
}

addNavItem("客服", false) {
    Toast.makeText(this, "客服页面", Toast.LENGTH_SHORT).show()
}

addNavItem("☷\n设置", false) {
    Toast.makeText(this, "设置页面", Toast.LENGTH_SHORT).show()
}

// 创建整体页面容器
val page = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    setBackgroundColor(bg)
}

// 原主页占据剩余空间
page.addView(
    scroll,
    LinearLayout.LayoutParams(
        -1,
        0,
        1f
    )
)

// 底部导航固定显示
page.addView(
    bottomNav,
    LinearLayout.LayoutParams(
        -1,
        dp(62)
    )
)
        scroll.alpha = 0f
setContentView(page)

scroll.animate()
    .alpha(1f)
    .setDuration(280)
    .setInterpolator(DecelerateInterpolator())
    .start()
    // 主页欢迎语音
playWelcomeVoice()
    }
}
