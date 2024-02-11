package com.grofers.customerapp.showcase

import android.os.Bundle
import android.view.LayoutInflater
import com.blinkit.blinkitCommonsKit.base.ui.activity.ViewBindingActivity
import com.blinkit.blinkitCommonsKit.ui.customviews.stepper.Stepper
import com.blinkit.blinkitCommonsKit.ui.customviews.stepper.constants.StepperSize.MEDIUM
import com.blinkit.blinkitCommonsKit.ui.customviews.stepper.constants.StepperSize.SMALL
import com.blinkit.blinkitCommonsKit.ui.customviews.stepper.constants.StepperStyle.CUSTOM
import com.blinkit.blinkitCommonsKit.ui.customviews.stepper.constants.StepperStyle.FILL
import com.blinkit.blinkitCommonsKit.ui.customviews.stepper.constants.StepperStyle.OUTLINE
import com.blinkit.blinkitCommonsKit.ui.customviews.stepper.constants.StepperSubtextPosition.BOTTOM
import com.blinkit.blinkitCommonsKit.ui.customviews.stepper.constants.StepperSubtextPosition.OVERLAPPING
import com.blinkit.blinkitCommonsKit.ui.customviews.stepper.interfaces.StepperInteraction
import com.blinkit.blinkitCommonsKit.ui.customviews.stepper.models.StepperData
import com.blinkit.blinkitCommonsKit.ui.customviews.stepper.models.StepperData.NonZeroLayoutConfig
import com.blinkit.blinkitCommonsKit.ui.customviews.stepper.models.StepperData.SubtextData
import com.blinkit.blinkitCommonsKit.ui.customviews.stepper.models.StepperData.ZeroLayoutConfig
import com.blinkit.blinkitCommonsKit.utils.extensions.showToast
import com.grofers.customerapp.databinding.ActivityStepperShowcaseBinding
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData

class StepperShowcaseActivity: ViewBindingActivity<ActivityStepperShowcaseBinding>() {

	override val bindingInflater: (LayoutInflater) -> ActivityStepperShowcaseBinding
		get() = ActivityStepperShowcaseBinding::inflate

	private fun getStepperInteraction(stepper: Stepper): StepperInteraction {
		return object: StepperInteraction {
			override fun onIncrement(actions: List<ActionItemData>) {
				stepper.setCount(stepper.count + 1)
			}

			override fun onDecrement(actions: List<ActionItemData>) {
				stepper.setCount(stepper.count - 1)
			}

			override fun onIncrementFail(actions: List<ActionItemData>) {
				showToast("increment failed")
			}
		}
	}

	override fun setup(savedInstanceState: Bundle?) {
		super.setup(savedInstanceState)

		binding.stepperFillSmall.setData(
			StepperData(
				SMALL,
				99,
				100,
				zeroLayoutConfig = ZeroLayoutConfig(style = FILL),
				nonZeroLayoutConfig = NonZeroLayoutConfig(style = FILL)
			)
		)
		binding.stepperFillSmall.setInteraction(getStepperInteraction(binding.stepperFillSmall))

		binding.stepperFillMedium.setData(
			StepperData(
				MEDIUM,
				0,
				5,
				zeroLayoutConfig = ZeroLayoutConfig(style = FILL),
				nonZeroLayoutConfig = NonZeroLayoutConfig(style = OUTLINE)
			)
		)
		binding.stepperFillMedium.setInteraction(getStepperInteraction(binding.stepperFillMedium))

		binding.stepperOutlineSmall.setData(
			StepperData(
				SMALL,
				0,
				5,
				zeroLayoutConfig = ZeroLayoutConfig(style = OUTLINE),
				nonZeroLayoutConfig = NonZeroLayoutConfig(style = OUTLINE)
			)
		)
		binding.stepperOutlineSmall.setInteraction(getStepperInteraction(binding.stepperOutlineSmall))

		binding.stepperOutlineMedium.setData(
			StepperData(
				MEDIUM,
				0,
				5,
				zeroLayoutConfig = ZeroLayoutConfig(style = OUTLINE),
				nonZeroLayoutConfig = NonZeroLayoutConfig(style = FILL)
			)
		)
		binding.stepperOutlineMedium.setInteraction(getStepperInteraction(binding.stepperOutlineMedium))

		binding.stepperCustomSmall.setData(
			StepperData(
				SMALL, 0, 5, zeroLayoutConfig = ZeroLayoutConfig(
					style = CUSTOM,
					text = TextData("BUY NOW", color = ColorData(ColorName.CORN, VariationType.VARIATION_900)),
					bgColor = ColorData(ColorName.CIDER, VariationType.VARIATION_50),
					borderColor = ColorData(ColorName.CORN, VariationType.VARIATION_900),
				), nonZeroLayoutConfig = NonZeroLayoutConfig(
					style = CUSTOM,
					text = TextData("5", color = ColorData(ColorName.CORN, VariationType.VARIATION_900)),
					iconColor = ColorData(ColorName.CORN, VariationType.VARIATION_900),
					bgColor = ColorData(ColorName.CIDER, VariationType.VARIATION_50),
					borderColor = ColorData(ColorName.CORN, VariationType.VARIATION_900),
				)
			)
		)
		binding.stepperCustomSmall.setInteraction(getStepperInteraction(binding.stepperCustomSmall))

		binding.stepperCustomMedium.setData(
			StepperData(
				MEDIUM, 0, 5, zeroLayoutConfig = ZeroLayoutConfig(
					style = CUSTOM,
					text = TextData("BUY NOW", color = ColorData(ColorName.CORN, VariationType.VARIATION_900)),
					bgColor = ColorData(ColorName.CIDER, VariationType.VARIATION_50),
					borderColor = ColorData(ColorName.CORN, VariationType.VARIATION_900)
				), nonZeroLayoutConfig = NonZeroLayoutConfig(
					style = CUSTOM,
					text = TextData(null, color = ColorData(ColorName.CORN, VariationType.VARIATION_900)),
					iconColor = ColorData(ColorName.CORN, VariationType.VARIATION_900),
					bgColor = ColorData(ColorName.CIDER, VariationType.VARIATION_50),
					borderColor = ColorData(ColorName.CORN, VariationType.VARIATION_900),
				)
			)
		)
		binding.stepperCustomMedium.setInteraction(getStepperInteraction(binding.stepperCustomMedium))

		binding.stepperFillSmallFullWidth.setData(
			StepperData(
				SMALL,
				0,
				5,
				zeroLayoutConfig = ZeroLayoutConfig(style = FILL, isFullWidth = true),
				nonZeroLayoutConfig = NonZeroLayoutConfig(style = FILL, isFullWidth = true)
			)
		)
		binding.stepperFillSmallFullWidth.setInteraction(getStepperInteraction(binding.stepperFillSmallFullWidth))

		binding.stepperOutlineMediumFullWidth.setData(
			StepperData(
				MEDIUM,
				0,
				5,
				zeroLayoutConfig = ZeroLayoutConfig(style = OUTLINE, isFullWidth = true),
				nonZeroLayoutConfig = NonZeroLayoutConfig(style = OUTLINE, isFullWidth = true)
			)
		)
		binding.stepperOutlineMediumFullWidth.setInteraction(getStepperInteraction(binding.stepperOutlineMediumFullWidth))

		binding.stepperOutlineSmallSubtext.setData(
			StepperData(
				SMALL, 0, 5, zeroLayoutConfig = ZeroLayoutConfig(
					style = OUTLINE, subtext = SubtextData(
						TextData(
							"69 options",
							color = ColorData(ColorName.GREY, VariationType.VARIATION_500),
							font = TextSizeData(FontName.MEDIUM, VariationType.VARIATION_50)
						), OVERLAPPING
					)
				), nonZeroLayoutConfig = NonZeroLayoutConfig(
					style = OUTLINE, subtext = SubtextData(
						TextData(
							"ABBA JABBA",
							color = ColorData(ColorName.GREEN, VariationType.VARIATION_700),
							font = TextSizeData(FontName.MEDIUM, VariationType.VARIATION_50)
						), BOTTOM
					)
				)
			)
		)
		binding.stepperOutlineSmallSubtext.setInteraction(getStepperInteraction(binding.stepperOutlineSmallSubtext))

		binding.stepperFillMediumSubtext.setData(
			StepperData(
				MEDIUM, 0, 5, zeroLayoutConfig = ZeroLayoutConfig(
					style = FILL, subtext = SubtextData(
						TextData(
							"ABBA JABBA",
							color = ColorData(ColorName.GREY, VariationType.VARIATION_500),
							font = TextSizeData(FontName.MEDIUM, VariationType.VARIATION_100)
						), BOTTOM
					)
				), nonZeroLayoutConfig = NonZeroLayoutConfig(
					style = FILL, subtext = SubtextData(
						TextData(
							"ABBA JABBA",
							color = ColorData(ColorName.GREEN, VariationType.VARIATION_700),
							font = TextSizeData(FontName.MEDIUM, VariationType.VARIATION_100)
						), BOTTOM
					)
				)
			)
		)
		binding.stepperFillMediumSubtext.setInteraction(getStepperInteraction(binding.stepperFillMediumSubtext))

		binding.stepperCustomSmallWithSuffixIcon.setData(
			StepperData(
				SMALL, 0, 5, zeroLayoutConfig = ZeroLayoutConfig(
					style = CUSTOM,
					text = TextData(
						"BUY NOW",
						color = ColorData(ColorName.CORN, VariationType.VARIATION_900),
						suffixIcon = IconData(
							BUY_NOW_ICON,
							color = ColorData(ColorName.CORN, VariationType.VARIATION_900),
							fontSize = VariationType.VARIATION_300
						)
					),
					bgColor = ColorData(ColorName.CIDER, VariationType.VARIATION_50),
					borderColor = ColorData(ColorName.CORN, VariationType.VARIATION_900),
				), nonZeroLayoutConfig = NonZeroLayoutConfig(
					style = CUSTOM,
					text = TextData("5", color = ColorData(ColorName.CORN, VariationType.VARIATION_900)),
					iconColor = ColorData(ColorName.CORN, VariationType.VARIATION_900),
					bgColor = ColorData(ColorName.CIDER, VariationType.VARIATION_50),
					borderColor = ColorData(ColorName.CORN, VariationType.VARIATION_900),
				)
			)
		)
		binding.stepperCustomSmallWithSuffixIcon.setInteraction(getStepperInteraction(binding.stepperCustomSmallWithSuffixIcon))

		binding.stepperCustomMediumWithPrefixIcon.setData(
			StepperData(
				MEDIUM, 0, 5, zeroLayoutConfig = ZeroLayoutConfig(
					style = CUSTOM,
					text = TextData(
						"BUY NOW",
						color = ColorData(ColorName.CORN, VariationType.VARIATION_900),
						prefixIcon = IconData(
							BUY_NOW_ICON,
							color = ColorData(ColorName.CORN, VariationType.VARIATION_900),
							fontSize = VariationType.VARIATION_600
						),
					),
					bgColor = ColorData(ColorName.CIDER, VariationType.VARIATION_50),
					borderColor = ColorData(ColorName.CORN, VariationType.VARIATION_900)
				), nonZeroLayoutConfig = NonZeroLayoutConfig(
					style = CUSTOM,
					text = TextData(null, color = ColorData(ColorName.CORN, VariationType.VARIATION_900)),
					iconColor = ColorData(ColorName.CORN, VariationType.VARIATION_900),
					bgColor = ColorData(ColorName.CIDER, VariationType.VARIATION_50),
					borderColor = ColorData(ColorName.CORN, VariationType.VARIATION_900),
				)
			)
		)
		binding.stepperCustomMediumWithPrefixIcon.setInteraction(getStepperInteraction(binding.stepperCustomMediumWithPrefixIcon))
	}

	companion object {

		private const val BUY_NOW_ICON = "E97A"
	}
}
