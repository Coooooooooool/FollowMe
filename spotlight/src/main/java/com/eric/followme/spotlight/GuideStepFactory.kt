package com.eric.followme.spotlight

import android.view.View

/** Java-friendly factories for GuideStep instances. */
object GuideStepFactory {
    @JvmStatic
    @JvmOverloads
    fun create(target: View, title: CharSequence, description: CharSequence, shape: GuideStep.Shape? = null): GuideStep =
        GuideStep(target, title, description, shape)

    @JvmStatic
    fun createWithBubblePosition(
        target: View,
        title: CharSequence,
        description: CharSequence,
        bubblePosition: BubblePosition
    ): GuideStep = GuideStep(target, title, description, bubblePosition = bubblePosition)

    @JvmStatic
    @JvmOverloads
    fun create(
        target: View,
        title: CharSequence,
        description: CharSequence,
        shape: GuideStep.Shape?,
        paddingDp: Float?,
        cornerRadiusDp: Float?,
        allowTargetClick: Boolean?,
        overlayColor: Int?,
        nextText: CharSequence?,
        previousText: CharSequence?,
        skipText: CharSequence?,
        finishText: CharSequence?,
        showArrow: Boolean?,
        advanceOnTargetClick: Boolean?,
        animationDurationMillis: Long?,
        bubblePosition: BubblePosition? = null
    ) = GuideStep(
        target, title, description, shape, paddingDp, cornerRadiusDp, allowTargetClick,
        overlayColor, nextText, previousText, skipText, finishText, showArrow,
        advanceOnTargetClick, animationDurationMillis, bubblePosition
    )
}
