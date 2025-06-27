//
//  ConfigurationProviding.swift
//  LunarDatePicker
//
//  Protocol for configuration management
//

import Foundation

protocol ConfigurationProviding {
  func buildPickerConfig(
    from params: PresentParams,
    globalConfig: ConfigParams?
  ) -> PickerConfig
  func applyTheme(_ theme: CustomStyle, to config: inout PickerConfig)
  func applyLanguage(_ language: CustomLanguage, to config: inout PickerConfig)
  func applyTimeZone(_ offset: Double, to config: inout PickerConfig)
  func applyYearRange(_ offset: Double, to config: inout PickerConfig)
}
