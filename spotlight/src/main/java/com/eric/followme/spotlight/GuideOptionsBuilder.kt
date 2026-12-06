package com.eric.followme.spotlight

/** Java-friendly builder for global defaults. */
class GuideOptionsBuilder {
    private var shape = GuideStep.Shape.ROUNDED_RECT
    private var paddingDp = 8f
    private var cornerRadiusDp = 16f
    private var allowTargetClick = false
    private var overlayColor = 0xCC101820.toInt()
    private var nextText: CharSequence = "下一步"
    private var previousText: CharSequence = "上一步"
    private var skipText: CharSequence = "跳过"
    private var finishText: CharSequence = "完成"
    private var showArrow = true
    private var advanceOnTargetClick = false
    private var animationDurationMillis = 240L
    private var bubblePosition = BubblePosition.AUTO

    fun setShape(value: GuideStep.Shape) = apply { shape = value }
    fun setPaddingDp(value: Float) = apply { paddingDp = value }
    fun setCornerRadiusDp(value: Float) = apply { cornerRadiusDp = value }
    fun setAllowTargetClick(value: Boolean) = apply { allowTargetClick = value }
    fun setOverlayColor(value: Int) = apply { overlayColor = value }
    fun setNextText(value: CharSequence) = apply { nextText = value }
    fun setPreviousText(value: CharSequence) = apply { previousText = value }
    fun setSkipText(value: CharSequence) = apply { skipText = value }
    fun setFinishText(value: CharSequence) = apply { finishText = value }
    fun setShowArrow(value: Boolean) = apply { showArrow = value }
    fun setAdvanceOnTargetClick(value: Boolean) = apply { advanceOnTargetClick = value }
    fun setAnimationDurationMillis(value: Long) = apply { animationDurationMillis = value }

    fun setBubblePosition(value: BubblePosition) = apply { bubblePosition = value }

    fun build() = GuideOptions(
        shape, paddingDp, cornerRadiusDp, allowTargetClick, overlayColor,
        nextText, previousText, skipText, finishText, showArrow,
        advanceOnTargetClick, animationDurationMillis, bubblePosition
    )
}
