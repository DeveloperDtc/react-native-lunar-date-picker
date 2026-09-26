package com.margelo.nitro.lunardatepicker.services

import com.margelo.nitro.lunardatepicker.LDP_ConfigParams
import com.margelo.nitro.lunardatepicker.LDP_CustomLanguage
import com.margelo.nitro.lunardatepicker.LDP_CustomStyle
import com.margelo.nitro.lunardatepicker.LDP_Mode
import com.margelo.nitro.lunardatepicker.LDP_PresentParams
import com.margelo.nitro.lunardatepicker.models.PickerConfig
import com.margelo.nitro.lunardatepicker.models.SerializableNativeAssetSource
import com.margelo.nitro.lunardatepicker.utils.ColorUtils
import java.time.ZoneId
import java.util.Locale
import java.util.TimeZone

/** Builds a fresh picker snapshot for every presentation. */
class ConfigurationBuilder(
  private val parseColor: (String) -> Int = ColorUtils::colorFromHex
) {

  fun buildPickerConfig(
    params: LDP_PresentParams,
    globalConfig: LDP_ConfigParams?,
    timeZone: ZoneId
  ): PickerConfig {
    var config = PickerConfig()
    config = config.copy(
      controller = config.controller.copy(
        title = params.title,
        fromText = params.fromText,
        toText = params.toText,
        submitText = params.submitText,
        notSelectedText = params.notSelectedText,
        showHeader = params.showHeader ?: true,
        isSingleMode = params.mode == LDP_Mode.SINGLE
      ),
      calendar = config.calendar.copy(
        timeZone = TimeZone.getTimeZone(timeZone),
        locale = Locale.getDefault()
      )
    )

    globalConfig?.themes?.get(params.theme)?.let { theme ->
      config = applyTheme(theme, config)
    }
    globalConfig?.languages?.get(params.language)?.let { language ->
      config = applyLanguage(language, config)
    }
    globalConfig?.let { global ->
      config = config.copy(
        yearRangeOffset = global.yearRangeOffset.toInt(),
        controller = config.controller.copy(
          showSubmitButton = global.showSubmitButton,
          fromImage = SerializableNativeAssetSource(global.fromImage),
          toImage = SerializableNativeAssetSource(global.toImage),
          closeImage = SerializableNativeAssetSource(global.closeImage)
        )
      )
    }
    return config
  }

  private fun applyTheme(theme: LDP_CustomStyle, config: PickerConfig): PickerConfig {
    val gradientColors = theme.gradientColors.map(parseColor).toIntArray()
    return config.copy(
      controller = config.controller.copy(
        backgroundColor = parseColor(theme.backgroundColor),
        titleColor = parseColor(theme.titleColor),
        cancelColor = parseColor(theme.cancelColor),
        secondaryTextColor = parseColor(theme.secondColor),
        borderColor = parseColor(theme.borderColor),
        confirmGradientColors = gradientColors,
        headerGradientColors = gradientColors.copyOf(),
        selectedTextColor = parseColor(theme.selectedTextColor)
      ),
      dayCell = config.dayCell.copy(
        dateLabelColor = parseColor(theme.dateLabelColor),
        todayLabelColor = parseColor(theme.todayLabelColor),
        weekendLabelColor = parseColor(theme.weekendLabelColor),
        lunarDateLabelColor = parseColor(theme.lunarDateLabelColor),
        specialDateLabelColor = parseColor(theme.specialDayLabelColor),
        rangeBackgroundColor = parseColor(theme.rangeBackgroundColor),
        selectedBackgroundColor = parseColor(theme.selectedBackgroundColor),
        selectedTextColor = parseColor(theme.selectedTextColor)
      ),
      monthHeader = config.monthHeader.copy(
        labelColor = parseColor(theme.monthLabelColor),
        monthLabelColor = parseColor(theme.monthLabelColor)
      ),
      weekView = config.weekView.copy(
        backgroundColor = parseColor(theme.weekViewBackgroundColor),
        weekendLabelColor = parseColor(theme.weekendLabelColor),
        weekLabelColor = parseColor(theme.dateLabelColor)
      ),
      calendar = config.calendar.copy(
        selectedBackgroundColor = parseColor(theme.selectedBackgroundColor),
        selectedTextColor = parseColor(theme.selectedTextColor),
        rangeBackgroundColor = parseColor(theme.rangeBackgroundColor)
      )
    )
  }

  private fun applyLanguage(language: LDP_CustomLanguage, config: PickerConfig): PickerConfig {
    val normalizedTag = language.locale.replace('_', '-')
    val parsedLocale = Locale.forLanguageTag(normalizedTag)
    val locale = parsedLocale.takeIf { it.language.isNotBlank() } ?: Locale.getDefault()
    return config.copy(
      weekView = config.weekView.copy(weekdayNames = language.weekdayNames.copyOf()),
      calendar = config.calendar.copy(locale = locale)
    )
  }
}
