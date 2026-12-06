package com.eric.followme.spotlight

import android.view.View

/** Vertical placement of the guide bubble relative to the highlighted target. */
enum class BubblePosition { AUTO, ABOVE, BELOW }

/** Describes one target and its spotlight message. */
data class GuideStep @JvmOverloads constructor(
    val target: View,
    val title: CharSequence,
    val description: CharSequence,
    val shape: Shape? = null,
    val paddingDp: Float? = null,
    val cornerRadiusDp: Float? = null,
    val allowTargetClick: Boolean? = null,
    val overlayColor: Int? = null,
    val nextText: CharSequence? = null,
    val previousText: CharSequence? = null,
    val skipText: CharSequence? = null,
    val finishText: CharSequence? = null,
    val showArrow: Boolean? = null,
    val advanceOnTargetClick: Boolean? = null,
    val animationDurationMillis: Long? = null,
    val bubblePosition: BubblePosition? = null
) {
    enum class Shape { CIRCLE, ROUNDED_RECT }
}

/** Defaults shared by every step. A non-null GuideStep value overrides this option. */
data class GuideOptions @JvmOverloads constructor(
    val shape: GuideStep.Shape = GuideStep.Shape.ROUNDED_RECT,
    val paddingDp: Float = 8f,
    val cornerRadiusDp: Float = 16f,
    val allowTargetClick: Boolean = false,
    val overlayColor: Int = 0xCC101820.toInt(),
    val nextText: CharSequence = "下一步",
    val previousText: CharSequence = "上一步",
    val skipText: CharSequence = "跳过",
    val finishText: CharSequence = "完成",
    val showArrow: Boolean = true,
    val advanceOnTargetClick: Boolean = false,
    val animationDurationMillis: Long = 240L,
    val bubblePosition: BubblePosition = BubblePosition.AUTO
)
