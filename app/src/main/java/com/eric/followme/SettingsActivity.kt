package com.eric.followme

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class SettingsActivity : AppCompatActivity() {
    private lateinit var page: LinearLayout
    private lateinit var shapeGroup: MaterialButtonToggleGroup
    private lateinit var stepShapeGroup: MaterialButtonToggleGroup
    private lateinit var overrideShape: SwitchMaterial
    private lateinit var colorGroup: MaterialButtonToggleGroup
    private lateinit var arrow: SwitchMaterial
    private lateinit var click: SwitchMaterial
    private lateinit var next: TextInputEditText
    private lateinit var previous: TextInputEditText
    private lateinit var skip: TextInputEditText
    private lateinit var finish: TextInputEditText
    private lateinit var paddingValue: TextView
    private lateinit var cornerValue: TextView
    private lateinit var durationValue: TextView
    private var settings = DemoSettings()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = MainActivity.CANVAS
        window.navigationBarColor = MainActivity.CANVAS
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        settings = DemoSettings.load(this)
        buildPage()
    }

    private fun buildPage() {
        val shell = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(MainActivity.CANVAS) }
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(dp(20), dp(8), dp(20), dp(8)) }
        val back = MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
            text = "‹"; contentDescription = "返回"; minWidth = dp(48); setOnClickListener { finish() }
        }
        top.addView(back)
        top.addView(label("Spotlight 设置", 19f, MainActivity.INK, true), LinearLayout.LayoutParams(0, dp(52), 1f).apply { leftMargin = dp(12) })
        shell.addView(top)
        val scroll = android.widget.ScrollView(this).apply { isFillViewport = true }
        page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), dp(24)) }
        scroll.addView(page); shell.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f)); setContentView(shell)

        page.addView(label("全局默认配置", 25f, MainActivity.INK, true))
        page.addView(label("以下设置应用于所有步骤；步骤单独填写的值会覆盖全局默认值。", 13f, MainActivity.MUTED), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8); bottomMargin = dp(18) })

        section("高亮")
        shapeGroup = toggle("圆角矩形" to 0, "圆形" to 1)
        shapeGroup.check(if (settings.shape == 0) R.id.opt_0 else R.id.opt_1)
        stepShapeGroup = toggle("本步圆角矩形" to 0, "本步圆形" to 1)
        stepShapeGroup.check(if (settings.stepShape == 0) R.id.opt_0 else R.id.opt_1)
        colorGroup = toggle("墨色" to 0, "蓝灰" to 1, "暖灰" to 2)
        colorGroup.check(when(settings.color) { 1 -> R.id.opt_1; 2 -> R.id.opt_2; else -> R.id.opt_0 })
        overrideShape = switch("在第二步单独覆盖为圆形", settings.shapeOverride) { settings = settings.copy(shapeOverride = it) }
        paddingValue = range("高亮留白", 0, 24, settings.padding) { value -> settings = settings.copy(padding = value); paddingValue.text = "$value dp" }.first
        cornerValue = range("圆角半径", 0, 40, settings.corner) { value -> settings = settings.copy(corner = value); cornerValue.text = "$value dp" }.first

        section("交互与动画")
        arrow = switch("显示气泡箭头", settings.arrow) { settings = settings.copy(arrow = it) }
        click = switch("点击高亮目标后进入下一步", settings.clickTarget) { settings = settings.copy(clickTarget = it) }
        durationValue = range("高亮移动时长", 0, 800, settings.duration) { value -> settings = settings.copy(duration = value); durationValue.text = "$value ms" }.first

        section("按钮文字")
        next = input("下一步", settings.next)
        previous = input("上一步", settings.previous)
        skip = input("跳过", settings.skip)
        finish = input("完成", settings.finish)

        val apply = MaterialButton(this).apply {
            text = "保存设置并预览引导"; setBackgroundColor(MainActivity.LIME); setTextColor(MainActivity.INK)
            setOnClickListener { saveAndPreview() }
        }
        page.addView(apply, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(20) })
        val reset = MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
            text = "重置首次展示状态"; setOnClickListener { getSharedPreferences("SpotlightGuide", MODE_PRIVATE).edit().remove("spotlight_done_spotlight_demo_v1").apply(); toast("已重置，可以重新播放首次引导") }
        }
        page.addView(reset, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(10) })
        page.addView(label("设置保存在本机。应用全局默认值并直接预览；单步预览使用当前配置。", 12f, MainActivity.MUTED), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
    }

    private fun saveAndPreview() {
        settings = settings.copy(next = field(next, "下一步"), previous = field(previous, "上一步"), skip = field(skip, "跳过"), finish = field(finish, "完成"))
        settings = settings.copy(
            shape = if (shapeGroup.checkedButtonId == R.id.opt_1) 1 else 0,
            color = when (colorGroup.checkedButtonId) { R.id.opt_1 -> 1; R.id.opt_2 -> 2; else -> 0 },
            arrow = arrow.isChecked, clickTarget = click.isChecked,
            stepShape = if (stepShapeGroup.checkedButtonId == R.id.opt_1) 1 else 0,
            shapeOverride = overrideShape.isChecked
        )
        settings.save(this)
        getSharedPreferences("SpotlightGuide", MODE_PRIVATE).edit().remove("spotlight_done_spotlight_demo_v1").apply()
        setResult(RESULT_OK)
        finish()
    }

    private fun toggle(vararg items: Pair<String, Int>): MaterialButtonToggleGroup {
        val group = MaterialButtonToggleGroup(this).apply { isSingleSelection = true; isSelectionRequired = true }
        items.forEach { (title, id) -> group.addView(MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
            this.id = when(id) { 0 -> R.id.opt_0; 1 -> R.id.opt_1; else -> R.id.opt_2 }; text = title; isCheckable = true
        }) }
        page.addView(group, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(8) })
        return group
    }

    private fun range(title: String, min: Int, max: Int, initial: Int, changed: (Int) -> Unit): Pair<TextView, SeekBar> {
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val value = label("$initial", 13f, MainActivity.GREEN_DARK, true)
        row.addView(label(title, 13f, MainActivity.INK), LinearLayout.LayoutParams(0, -2, 1f)); row.addView(value)
        page.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) })
        val seek = SeekBar(this).apply { this.max = max-min; progress = (initial-min).coerceIn(0,this.max); setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) { changed(progress+min); value.text = "${progress+min}" }
            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        }) }
        page.addView(seek, LinearLayout.LayoutParams(-1, dp(42)))
        return value to seek
    }

    private fun switch(title: String, checked: Boolean, changed: (Boolean) -> Unit) = SwitchMaterial(this).apply {
        text = title; isChecked = checked; setOnCheckedChangeListener { _, value -> changed(value) }
        page.addView(this, LinearLayout.LayoutParams(-1, dp(52)))
    }

    private fun input(title: String, value: String): TextInputEditText {
        val edit = TextInputEditText(this).apply { setText(value); setSingleLine() }
        val wrap = TextInputLayout(this).apply { hint = title; addView(edit) }
        page.addView(wrap, LinearLayout.LayoutParams(-1, dp(64)).apply { topMargin = dp(8) })
        return edit
    }

    private fun section(title: String) = page.addView(label(title, 16f, MainActivity.INK, true), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(22) })
    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply { text = value; textSize = size; setTextColor(color); if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD) }
    private fun field(edit: TextInputEditText, default: String) = edit.text?.toString()?.trim()?.takeIf { it.isNotEmpty() } ?: default
    private fun dp(v: Int) = (v*resources.displayMetrics.density+.5f).toInt()
    private fun toast(message: String) = android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
}
