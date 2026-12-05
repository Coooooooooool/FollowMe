package com.eric.followme

import androidx.appcompat.app.AppCompatActivity
import com.eric.followme.spotlight.GuideOptions
import com.eric.followme.spotlight.GuideStep

internal data class DemoSettings(
    val shape: Int = 0, val padding: Int = 8, val corner: Int = 16, val color: Int = 0,
    val arrow: Boolean = true, val clickTarget: Boolean = false, val duration: Int = 240,
    val next: String = "下一步", val previous: String = "上一步", val skip: String = "跳过", val finish: String = "完成",
    val shapeOverride: Boolean = true, val stepShape: Int = 1
) {
    fun toOptions() = GuideOptions(
        shape = if (shape == 0) GuideStep.Shape.ROUNDED_RECT else GuideStep.Shape.CIRCLE,
        paddingDp = padding.toFloat(), cornerRadiusDp = corner.toFloat(),
        allowTargetClick = clickTarget, advanceOnTargetClick = clickTarget,
        overlayColor = when (color) { 1 -> 0xCC18314B.toInt(); 2 -> 0xCC35241D.toInt(); else -> 0xCC101820.toInt() },
        showArrow = arrow, animationDurationMillis = duration.toLong(),
        nextText = next, previousText = previous, skipText = skip, finishText = finish
    )

    fun save(activity: AppCompatActivity) {
        activity.getSharedPreferences("spotlight_demo_settings", AppCompatActivity.MODE_PRIVATE).edit()
            .putInt("shape", shape).putInt("padding", padding).putInt("corner", corner).putInt("color", color)
            .putBoolean("arrow", arrow).putBoolean("click", clickTarget).putInt("duration", duration)
            .putBoolean("shapeOverride", shapeOverride).putInt("stepShape", stepShape)
            .putString("next", next).putString("previous", previous).putString("skip", skip).putString("finish", finish).apply()
    }

    companion object {
        fun load(activity: AppCompatActivity): DemoSettings {
            val p = activity.getSharedPreferences("spotlight_demo_settings", AppCompatActivity.MODE_PRIVATE)
            return DemoSettings(
                p.getInt("shape", 0), p.getInt("padding", 8), p.getInt("corner", 16), p.getInt("color", 0),
                p.getBoolean("arrow", true), p.getBoolean("click", false), p.getInt("duration", 240),
                p.getString("next", "下一步") ?: "下一步", p.getString("previous", "上一步") ?: "上一步",
                p.getString("skip", "跳过") ?: "跳过", p.getString("finish", "完成") ?: "完成",
                p.getBoolean("shapeOverride", true), p.getInt("stepShape", 1)
            )
        }
    }
}
