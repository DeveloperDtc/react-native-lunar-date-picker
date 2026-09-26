package com.margelo.nitro.lunardatepicker.services

import com.margelo.nitro.lunardatepicker.LDP_ConfigParams
import com.margelo.nitro.lunardatepicker.LDP_CustomLanguage
import com.margelo.nitro.lunardatepicker.LDP_CustomStyle
import com.margelo.nitro.lunardatepicker.LDP_Mode
import com.margelo.nitro.lunardatepicker.LDP_NativeAssetSource
import com.margelo.nitro.lunardatepicker.LDP_PresentParams
import java.time.ZoneId
import java.util.Locale
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test

class ConfigurationBuilderTest {
  private val builder = ConfigurationBuilder(parseColor = String::hashCode)

  @Test
  fun rebuildsChangedThemeAndLanguageContentsForSameNames() {
    val params = params(showHeader = false)
    val first = builder.buildPickerConfig(
      params,
      config(theme = theme(backgroundColor = "#101010"), language = language("vi_VN", "T2")),
      ZoneId.of("UTC")
    )
    val second = builder.buildPickerConfig(
      params,
      config(theme = theme(backgroundColor = "#202020"), language = language("en_US", "Mo")),
      ZoneId.of("UTC")
    )

    assertEquals("#101010".hashCode(), first.controller.backgroundColor)
    assertEquals("#202020".hashCode(), second.controller.backgroundColor)
    assertEquals("vi", first.calendar.locale.language)
    assertEquals("VN", first.calendar.locale.country)
    assertEquals("en", second.calendar.locale.language)
    assertEquals("US", second.calendar.locale.country)
    assertArrayEquals(arrayOf("T2"), first.weekView.weekdayNames.copyOfRange(0, 1))
    assertArrayEquals(arrayOf("Mo"), second.weekView.weekdayNames.copyOfRange(0, 1))
    assertTrue(!first.controller.showHeader)
    assertTrue(!second.controller.showHeader)
  }

  @Test
  fun appliesThemeAndLanguageWhenOnlyOneIsConfigured() {
    val themeOnly = builder.buildPickerConfig(
      params(),
      config(theme = theme(titleColor = "#123456")),
      ZoneId.of("UTC")
    )
    val languageOnly = builder.buildPickerConfig(
      params(),
      config(language = language("vi_VN", "Thứ hai")),
      ZoneId.of("UTC")
    )

    assertEquals("#123456".hashCode(), themeOnly.controller.titleColor)
    assertEquals(Locale.getDefault(), themeOnly.calendar.locale)
    assertEquals("vi", languageOnly.calendar.locale.language)
    assertEquals("Thứ hai", languageOnly.weekView.weekdayNames[0])
  }

  @Test
  fun mapsAllThemeControlsAndCopiesMutableNestedState() {
    val colors = (1..16).map { "#$it" }
    val theme = theme(
      backgroundColor = colors[0],
      titleColor = colors[1],
      cancelColor = colors[2],
      dateLabelColor = colors[3],
      todayLabelColor = colors[4],
      lunarDateLabelColor = colors[5],
      selectedTextColor = colors[6],
      weekendLabelColor = colors[7],
      specialDayLabelColor = colors[8],
      monthLabelColor = colors[9],
      secondColor = colors[10],
      weekViewBackgroundColor = colors[11],
      selectedBackgroundColor = colors[12],
      rangeBackgroundColor = colors[13],
      borderColor = colors[14],
      gradientColors = arrayOf(colors[14], colors[15])
    )
    val weekdays = arrayOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val global = config(theme = theme, language = LDP_CustomLanguage(weekdays, "en_US"))
    val first = builder.buildPickerConfig(params(showHeader = true), global, ZoneId.of("UTC"))

    assertEquals(colors[2].hashCode(), first.controller.cancelColor)
    assertEquals(colors[10].hashCode(), first.controller.secondaryTextColor)
    assertEquals(colors[14].hashCode(), first.controller.borderColor)
    assertArrayEquals(intArrayOf(colors[14].hashCode(), colors[15].hashCode()), first.controller.confirmGradientColors)
    assertArrayEquals(intArrayOf(colors[14].hashCode(), colors[15].hashCode()), first.controller.headerGradientColors)
    assertEquals(colors[3].hashCode(), first.dayCell.dateLabelColor)
    assertEquals(colors[4].hashCode(), first.dayCell.todayLabelColor)
    assertEquals(colors[5].hashCode(), first.dayCell.lunarDateLabelColor)
    assertEquals(colors[6].hashCode(), first.dayCell.selectedTextColor)
    assertEquals(colors[7].hashCode(), first.weekView.weekendLabelColor)
    assertEquals(colors[8].hashCode(), first.dayCell.specialDateLabelColor)
    assertEquals(colors[9].hashCode(), first.monthHeader.labelColor)
    assertEquals(colors[11].hashCode(), first.weekView.backgroundColor)
    assertEquals(colors[12].hashCode(), first.calendar.selectedBackgroundColor)
    assertEquals(colors[13].hashCode(), first.dayCell.rangeBackgroundColor)
    assertTrue(first.controller.showHeader)

    first.controller.confirmGradientColors[0] = 0
    first.controller.headerGradientColors!![0] = 0
    first.weekView.weekdayNames[0] = "mutated"
    val second = builder.buildPickerConfig(params(), global, ZoneId.of("UTC"))

    assertNotSame(first, second)
    assertNotSame(first.controller, second.controller)
    assertArrayEquals(intArrayOf(colors[14].hashCode(), colors[15].hashCode()), second.controller.confirmGradientColors)
    assertArrayEquals(intArrayOf(colors[14].hashCode(), colors[15].hashCode()), second.controller.headerGradientColors)
    assertEquals("Mon", second.weekView.weekdayNames[0])
    assertEquals("Tue", second.weekView.weekdayNames[1])
  }

  @Test
  fun snapshotsAllAssetMetadataAndSubmitConfiguration() {
    val global = config().copy(
      showSubmitButton = false,
      fromImage = LDP_NativeAssetSource("from.png", 48.0, 32.0, 2.0),
      toImage = LDP_NativeAssetSource("to.png", 64.0, 40.0, 3.0),
      closeImage = LDP_NativeAssetSource("close.png", 20.0, 20.0, 1.0)
    )
    val first = builder.buildPickerConfig(params(), global, ZoneId.of("UTC"))
    val second = builder.buildPickerConfig(params(), global, ZoneId.of("UTC"))

    assertTrue(!first.controller.showSubmitButton)
    assertEquals("from.png", first.controller.fromImage.uri)
    assertEquals(48.0, first.controller.fromImage.width!!, 0.0)
    assertEquals(32.0, first.controller.fromImage.height!!, 0.0)
    assertEquals(2.0, first.controller.fromImage.scale!!, 0.0)
    assertEquals("to.png", first.controller.toImage.uri)
    assertEquals(3.0, first.controller.toImage.scale!!, 0.0)
    assertEquals("close.png", first.controller.closeImage.uri)
    assertEquals(20.0, first.controller.closeImage.width!!, 0.0)
    assertEquals(1.0, first.controller.closeImage.scale!!, 0.0)
    assertNotSame(first.controller.fromImage, second.controller.fromImage)
  }

  private fun params(showHeader: Boolean? = null) = LDP_PresentParams(
    theme = "theme",
    language = "language",
    title = "Title",
    submitText = "Done",
    fromText = "From",
    toText = "To",
    notSelectedText = "None",
    mode = LDP_Mode.RANGE,
    showHeader = showHeader,
    onDone = {},
    minimumDate = null,
    maximumDate = null,
    initialValue = null
  )

  private fun config(
    theme: LDP_CustomStyle? = null,
    language: LDP_CustomLanguage? = null
  ) = LDP_ConfigParams(
    themes = theme?.let { mapOf("theme" to it) } ?: emptyMap(),
    languages = language?.let { mapOf("language" to it) } ?: emptyMap(),
    yearRangeOffset = 20.0,
    timeZoneOffset = null,
    showSubmitButton = true,
    fromImage = LDP_NativeAssetSource("", null, null, null),
    toImage = LDP_NativeAssetSource("", null, null, null),
    closeImage = LDP_NativeAssetSource("", null, null, null)
  )

  private fun language(locale: String, weekday: String) = LDP_CustomLanguage(
    arrayOf(weekday, "2", "3", "4", "5", "6", "7"),
    locale
  )

  private fun theme(
    backgroundColor: String = "#000000",
    titleColor: String = "#000001",
    cancelColor: String = "#000002",
    dateLabelColor: String = "#000003",
    todayLabelColor: String = "#000004",
    lunarDateLabelColor: String = "#000005",
    selectedTextColor: String = "#000006",
    weekendLabelColor: String = "#000007",
    specialDayLabelColor: String = "#000008",
    monthLabelColor: String = "#000009",
    secondColor: String = "#00000A",
    weekViewBackgroundColor: String = "#00000B",
    selectedBackgroundColor: String = "#00000C",
    rangeBackgroundColor: String = "#00000D",
    borderColor: String = "#00000E",
    gradientColors: Array<String> = arrayOf("#00000F", "#000010")
  ) = LDP_CustomStyle(
    titleColor = titleColor,
    cancelColor = cancelColor,
    dateLabelColor = dateLabelColor,
    todayLabelColor = todayLabelColor,
    lunarDateLabelColor = lunarDateLabelColor,
    selectedTextColor = selectedTextColor,
    weekendLabelColor = weekendLabelColor,
    specialDayLabelColor = specialDayLabelColor,
    monthLabelColor = monthLabelColor,
    secondColor = secondColor,
    backgroundColor = backgroundColor,
    weekViewBackgroundColor = weekViewBackgroundColor,
    selectedBackgroundColor = selectedBackgroundColor,
    rangeBackgroundColor = rangeBackgroundColor,
    gradientColors = gradientColors,
    borderColor = borderColor
  )
}
