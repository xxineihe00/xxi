
package com.xxi.neihe

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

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

        val params = LinearLayout.LayoutParams(
            -1, -2
        ).apply {
            bottomMargin = dp(14)
        }
        parent.addView(box, params)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }

        val scroll = ScrollView(this)
        scroll.addView(root)

        val header = text("XXI KERNEL", 29f, blue, true)
        root.addView(header)

        val subtitle = text(
            "ANDROID OFFLINE DEMO  /  V1.0",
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

        panel.addView(text("SYSTEM STATUS", 13f, blue, true))

        status = text("● 离线演示模式已启动", 19f, white, true)
        status.setPadding(0, dp(14), 0, dp(8))
        panel.addView(status)

        panel.addView(
            text("当前为本地界面演示，不连接游戏。", 13f, Color.LTGRAY)
        )

        val panelParams = LinearLayout.LayoutParams(-1, -2)
        panelParams.bottomMargin = dp(22)
        root.addView(panel, panelParams)

        root.addView(text("功能展示", 21f, white, true))

        addCard(
            root,
            "01  人物绘制演示",
            "展示虚拟人物轮廓示意，不读取游戏数据。"
        )

        addCard(
            root,
            "02  灵敏度实验室",
            "本地展示灵敏度参数面板，不修改游戏设置。"
        )

        addCard(
            root,
            "03  弹道轨迹演示",
            "使用虚拟数据展示轨迹动画，不追踪真实子弹。"
        )

        addCard(
            root,
            "04  系统信息",
            "展示应用版本和离线运行状态。"
        )

        val button = TextView(this).apply {
            text = "检查演示状态"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(white)
            setPadding(dp(12), dp(15), dp(12), dp(15))
            background = GradientDrawable().apply {
                setColor(Color.rgb(0, 105, 190))
                cornerRadius = dp(12).toFloat()
            }
            }
    button.setOnClickListener {
    val paths = listOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/system/app/Superuser.apk",
        "/data/adb/magisk"
    )

    val found = paths.any {
        java.io.File(it).exists()
    }

    val testKeys = android.os.Build.TAGS?.contains("test-keys") == true

    status.text = if (found || testKeys) {
        "⚠ 检测到疑似 Root 环境"
    } else {
        "✓ 未发现常见 Root 标志"
    }

    Toast.makeText(
        this@MainActivity,
        status.text,
        Toast.LENGTH_LONG
    ).show()
 }

        root.addView(button)

        val footer = text(
            "XXI KERNEL  |  OFFLINE DEMO",
            11f,
            Color.GRAY
        )
        footer.gravity = Gravity.CENTER
        footer.setPadding(0, dp(25), 0, dp(12))
        root.addView(footer)

        setContentView(scroll)
    }
}
