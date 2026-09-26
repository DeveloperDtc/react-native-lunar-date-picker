//
//  ConfigurationProviding.swift
//  LunarDatePicker
//
//  Protocol for configuration management
//

import Foundation

protocol ConfigurationProviding {
  func buildPickerConfig(
    from params: LDP_PresentParams,
    globalConfig: LDP_ConfigParams?,
    timeZone: TimeZone
  ) -> PickerConfig
  func applyTheme(_ theme: LDP_CustomStyle, to config: inout PickerConfig)
  func applyLanguage(_ language: LDP_CustomLanguage, to config: inout PickerConfig)
  func applyYearRange(_ offset: Double, to config: inout PickerConfig)
}
