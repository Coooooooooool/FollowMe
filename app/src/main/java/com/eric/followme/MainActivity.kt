package com.eric.followme

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.eric.followme.spotlight.GuideListener
import com.eric.followme.spotlight.GuideManager
import com.eric.followme.spotlight.GuideOptions
import com.eric.followme.spotlight.GuideStep

class MainActivity : AppCompatActivity() {
    private val guide by lazy { GuideManager(this) }
    private lateinit var content: LinearLayout
    private lateinit var hero: TextView
    private lateinit var search: TextView
    private lateinit var map: FrameLayout
    private lateinit var location: TextView
    private lateinit var start: TextView
    private lateinit var profile: TextView
    private lateinit var status: TextView
    private var sharing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applySystemBars()
        buildPage()
        guide.persistKey = "spotlight_demo_v1"
        guide.listener = object : GuideListener {
            override fun onStepChanged(index: Int, step: GuideStep) {
                status.text = "正在展示第 ${index + 1} 步 · ${step.title}"
            }

            override fun onSkipped(index: Int) {
                status.text = "已跳过（第 ${index + 1} 步）"
            }

            override fun onFinished() {
                status.text = "引导完成 · 可在设置中重置状态"
            }
        }
        content.post { if (!guide.isCompleted()) showWalkthrough() }
    }

    private fun buildPage() {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setBackgroundColor(CANVAS)
        }
        val top = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL; setPadding(
            dp(22),
            dp(8),
            dp(22),
            dp(8)
        )
        }
        top.addView(text("fm", 22f, INK, true), LinearLayout.LayoutParams(0, dp(52), 1f))
        top.addView(command("⚙", "引导设置") {
            startActivity(
                Intent(
                    this,
                    SettingsActivity::class.java
                )
            )
        }, LinearLayout.LayoutParams(dp(48), dp(44)))
        outer.addView(top)
        val scroll = ScrollView(this).apply { isFillViewport = true; clipToPadding = false }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(
            dp(22),
            dp(12),
            dp(22),
            dp(30)
        )
        }
        scroll.addView(content)
        outer.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        status = text("Spotlight library playground", 12f, MUTED)
        outer.addView(status.apply { setPadding(dp(22), dp(12), dp(22), dp(16)) })
        setContentView(outer)

        content.addView(text("DEMO  /  01", 11f, GREEN_DARK, true))
        hero = text("每一段路，\n都有人同行。", 34f, INK, true)
        content.addView(hero, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) })
        content.addView(
            text("体验 Spotlight 高亮引导，设置会实时应用到每一步。", 14f, MUTED),
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
        search = text("⌕     搜索地点、路线或同行好友", 15f, MUTED).apply {
            gravity = Gravity.CENTER_VERTICAL; setPadding(dp(16), 0, dp(16), 0); background =
            rounded(WHITE, 14)
        }
        content.addView(search, LinearLayout.LayoutParams(-1, dp(56)).apply { topMargin = dp(24) })
        map = FrameLayout(this).apply { background = rounded(MAP_BG, 20); clipToOutline = true }
        content.addView(map, LinearLayout.LayoutParams(-1, dp(230)).apply { topMargin = dp(16) })
        map.addView(PlaygroundMap(this), FrameLayout.LayoutParams(-1, -1))
        map.addView(
            text("  ◉  城市漫游  ·  2.4 km", 12f, INK).apply {
                gravity = Gravity.CENTER_VERTICAL; background =
                rounded(0xF7FFFFFF.toInt(), 30); setPadding(dp(12), 0, dp(12), 0)
            },
            FrameLayout.LayoutParams(-2, dp(36), Gravity.TOP or Gravity.START)
                .apply { topMargin = dp(14); leftMargin = dp(14) })
        location = text("⌖", 23f, INK).apply {
            gravity = Gravity.CENTER; background = rounded(WHITE, 99); elevation =
            dp(4).toFloat(); contentDescription = "定位按钮"
        }
        map.addView(
            location,
            FrameLayout.LayoutParams(dp(48), dp(48), Gravity.BOTTOM or Gravity.END)
                .apply { bottomMargin = dp(14); rightMargin = dp(14) })
        val actions = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        actions.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(text("準備好出發了嗎？", 16f, INK, true))
            addView(text("分享位置，讓彼此安心抵達。", 12f, MUTED).apply {
                setPadding(
                    0,
                    dp(5),
                    0,
                    0
                )
            })
        }, LinearLayout.LayoutParams(0, -2, 1f))
        start = command("開始分享  →", "开始分享位置") {
            sharing = !sharing; start.text = if (sharing) "正在分享  ✓" else "開始分享  →"
        }
        actions.addView(start, LinearLayout.LayoutParams(-2, dp(50)))
        content.addView(actions, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(18) })
        val nav =
            LinearLayout(this).apply { gravity = Gravity.CENTER; background = rounded(WHITE, 16) }
        listOf("⌂\n探索", "◷\n行程", "♡\n好友", "◉\n我的").forEachIndexed { i, item ->
            val tab = text(item, 11f, if (i == 0) GREEN_DARK else MUTED, i == 0).apply {
                gravity = Gravity.CENTER; setLineSpacing(dp(4).toFloat(), 1f)
            }
            if (i == 3) profile = tab
            nav.addView(tab, LinearLayout.LayoutParams(0, dp(54), 1f))
        }
        content.addView(nav, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(20) })
        val shortcuts = LinearLayout(this).apply {
            gravity = Gravity.CENTER; orientation = LinearLayout.HORIZONTAL
        }
        shortcuts.addView(command("单步演示", "播放单步引导") { showSingle() })
        shortcuts.addView(
            command("完整流程", "播放多步骤引导") { showWalkthrough() },
            LinearLayout.LayoutParams(-2, dp(44)).apply { leftMargin = dp(10) })
        content.addView(shortcuts, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(18) })
    }

    private fun showSingle() {
        guide.options = DemoSettings.load(this).toOptions()
        guide.start(
            listOf(
                GuideStep(
                    search,
                    "搜索你的下一站",
                    "圆角矩形单步引导。点击按钮关闭，也可以试试设置目标点击转发。"
                )
            )
        )
    }

    private fun showWalkthrough() {
        val settings = DemoSettings.load(this)
        guide.options = settings.toOptions()
        guide.start(
            listOf(
                GuideStep(search, "找到你的下一站", "搜索城市、路线或同行好友。", paddingDp = 9f),
                GuideStep(
                    map,
                    "沿途，一目了然",
                    "这张地图卡片演示圆角矩形镂空；上下位置会根据可用空间选择。",
                    cornerRadiusDp = 22f
                ),
                GuideStep(
                    location,
                    "随时确认位置",
                    "圆形高亮适合定位、头像等图标控件。",
                    shape = if (settings.shapeOverride) if (settings.stepShape == 1) GuideStep.Shape.CIRCLE else GuideStep.Shape.ROUNDED_RECT else null
                ),
                GuideStep(start, "开始分享", "尝试点击镂空的目标，体验全局目标点击配置。"),
                GuideStep(
                    profile,
                    "管理你的同行好友",
                    "目标随页面布局变化时会重新定位。",
                    shape = GuideStep.Shape.CIRCLE
                )
            )
        )
    }

    private fun applySystemBars() {
        window.statusBarColor = CANVAS; window.navigationBarColor = CANVAS
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
    }

    private fun command(label: String, description: String, action: () -> Unit) =
        text(label, 14f, INK, true).apply {
            gravity = Gravity.CENTER; contentDescription = description; background =
            rounded(LIME, 13); setPadding(dp(14), 0, dp(14), 0); setOnClickListener { action() }
        }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color); if (bold) setTypeface(
            typeface,
            android.graphics.Typeface.BOLD
        )
        }

    private fun dp(value: Int) = (value * resources.displayMetrics.density + .5f).toInt()
    private fun rounded(color: Int, radius: Int) = android.graphics.drawable.GradientDrawable()
        .apply { setColor(color); cornerRadius = dp(radius).toFloat() }

    companion object {
        const val CANVAS = 0xFFF6F7F2.toInt();
        const val WHITE = 0xFFFFFFFF.toInt();
        const val INK = 0xFF1B281F.toInt()
        const val MUTED = 0xFF778078.toInt();
        const val GREEN_DARK = 0xFF3D5B43.toInt();
        const val LIME = 0xFFC3EF83.toInt();
        const val MAP_BG = 0xFFE7EDDD.toInt()
    }
}

private class PlaygroundMap(context: android.content.Context) : View(context) {
    private val green = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD4E4C7.toInt() }
    private val road = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFF9FAF4.toInt(); style = Paint.Style.STROKE; strokeWidth =
        18f * resources.displayMetrics.density; strokeCap = Paint.Cap.ROUND
    }
    private val line = Paint(road).apply {
        color = 0xFFD7DFCE.toInt(); strokeWidth = 5f * resources.displayMetrics.density
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas); canvas.drawColor(MainActivity.MAP_BG)
        canvas.drawRoundRect(
            width * .05f,
            height * .22f,
            width * .35f,
            height * .48f,
            32f,
            32f,
            green
        )
        canvas.drawRoundRect(
            width * .68f,
            height * .55f,
            width * .98f,
            height * .85f,
            38f,
            38f,
            green
        )
        val paths = listOf(
            Path().apply {
                moveTo(-10f, height * .66f); cubicTo(
                width * .3f,
                height * .52f,
                width * .65f,
                height * .8f,
                width * 1.1f,
                height * .57f
            )
            },
            Path().apply {
                moveTo(width * .52f, -10f); cubicTo(
                width * .38f,
                height * .34f,
                width * .62f,
                height * .7f,
                width * .44f,
                height * 1.1f
            )
            },
            Path().apply {
                moveTo(width * .83f, -10f); cubicTo(
                width * .74f,
                height * .3f,
                width * .88f,
                height * .62f,
                width * .74f,
                height * 1.1f
            )
            }
        )
        paths.forEach { canvas.drawPath(it, road); canvas.drawPath(it, line) }
        canvas.drawCircle(
            width * .52f,
            height * .48f,
            10f * resources.displayMetrics.density,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = MainActivity.GREEN_DARK })
    }
}

