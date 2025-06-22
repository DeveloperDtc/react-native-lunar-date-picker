//
//  LunarDatePicker.swift
//  Pods
//
//  Created by Nguyen Van Duong on 7/4/25.
//
import Foundation
import UIKit

class LunarDatePicker: HybridLunarDatePickerSpec {

  /// Stored global configuration for the picker
  private var globalConfig: ConfigParams?

  public func configure(config: ConfigParams) throws {
    // Store the provided configuration for later use
    self.globalConfig = config
  }

  public func present(params: PresentParams) throws {
    DispatchQueue.main.async {
      if let windowScene = UIApplication.shared.connectedScenes.first
        as? UIWindowScene,
        let rootVC = windowScene.windows.first?.rootViewController
      {

        let pickerController = self.createPickerController(from: params)

        switch pickerController {
        case .range(let rangeController):
          self.configureRangeController(rangeController, config: params)
          rangeController.present(above: rootVC)

        case .date(let dateController):
          self.configureDateController(dateController, config: params)
          dateController.present(above: rootVC)
        }
      }
    }
  }

  // MARK: - Private Methods

  private func createPickerController(from config: PresentParams)
    -> PickerControllerType
  {
    let pickerConfig = self.buildPickerConfig(from: config)

    if config.mode == .range {
      let controller = PickerController<PickerRange>(
        mode: .range,
        config: pickerConfig
      )
      self.configureCommonDateProperties(controller, config: config)
      self.configureInitialRangeValue(controller, config: config)
      return .range(controller)
    } else {
      let controller = PickerController<Date>(
        mode: .single,
        config: pickerConfig
      )
      self.configureCommonDateProperties(controller, config: config)
      self.configureInitialDateValue(controller, config: config)
      return .date(controller)
    }
  }

  private func buildPickerConfig(from params: PresentParams) -> PickerConfig {
    var pickerConfig = PickerConfig.default

    pickerConfig.controller.title = params.title
    pickerConfig.controller.cancelButtonTitle = params.textCancel

    if let configThemes = self.globalConfig?.themes,
      let customTheme = configThemes[params.theme]
    {
      pickerConfig.controller.backgroundColor = ColorWrapper(
        fromHex: customTheme.backgroundColor
      )
      pickerConfig.controller.cancelColor = ColorWrapper(
        fromHex: customTheme.cancelColor
      )
      pickerConfig.controller.titleColor = ColorWrapper(
        fromHex: customTheme.titleColor
      )

      pickerConfig.dayCell.dateLabelColor = ColorWrapper(
        fromHex: customTheme.dateLabelColor
      )
      pickerConfig.dayCell.weekendLabelColor = ColorWrapper(
        fromHex: customTheme.weekendLabelColor
      )
      pickerConfig.dayCell.lunarDateLabelColor = ColorWrapper(
        fromHex: customTheme.lunarDateLabelColor
      )
      pickerConfig.dayCell.specialDateLabelColor = ColorWrapper(
        fromHex: customTheme.specialDayLabelColor
      )
      pickerConfig.dayCell.rangeBackgroundColor = ColorWrapper(
        fromHex: customTheme.rangeBackgroundColor
      )
      pickerConfig.dayCell.selectedBackgroundColor = ColorWrapper(
        fromHex: customTheme.selectedBackgroundColor
      )
      pickerConfig.dayCell.selectedBackgroundColor = ColorWrapper(
        fromHex: customTheme.selectedTextColor
      )
      pickerConfig.dayCell.rangeBackgroundAlpha =
        customTheme.rangeBackgroundAlpha

      pickerConfig.monthHeader.labelColor = ColorWrapper(
        fromHex: customTheme.monthLabelColor
      )

      pickerConfig.weekView.backgroundColor = ColorWrapper(
        fromHex: customTheme.weekViewBackgroundColor
      )
      pickerConfig.weekView.weekendLabelColor = ColorWrapper(
        fromHex: customTheme.weekendLabelColor
      )
      pickerConfig.weekView.weekLabelColor = ColorWrapper(
        fromHex: customTheme.dateLabelColor
      )
    }

    // Language configuration
    if let configLanguages = self.globalConfig?.languages,
      let customLanguage = configLanguages[params.language]
    {
      pickerConfig.monthHeader.monthNames = customLanguage.monthNames
      pickerConfig.weekView.weekdayNames = customLanguage.weekdayNames
    }

    // TimeZone configuration
    if let configTimeZone = self.globalConfig?.timeZoneOffset {
      pickerConfig.calendar.timeZone =
        TimeZone(secondsFromGMT: Int(configTimeZone * 3600)) ?? TimeZone.current
    }

    // Range configuration
    if let configYearRange = self.globalConfig?.yearRangeOffset {
      pickerConfig.yearRangeOffset = Int(configYearRange)
    }

    return pickerConfig
  }

  private func configureCommonDateProperties<T: PickerValue>(
    _ controller: PickerController<T>,
    config: PresentParams
  ) {
    if let maximumDate = config.maximumDate {
      controller.maximumDate = Date(timeIntervalSince1970: maximumDate / 1000)
    }

    if let minimumDate = config.minimumDate {
      controller.minimumDate = Date(timeIntervalSince1970: minimumDate / 1000)
    }
  }

  private func configureInitialRangeValue(
    _ controller: PickerController<PickerRange>,
    config: PresentParams
  ) {
    guard let initialValue = config.initialValue,
      let fromTimestamp = initialValue.from as Double?,
      let toTimestamp = initialValue.to as Double?
    else { return }

    let fromDate = Date(timeIntervalSince1970: fromTimestamp / 1000)
    let toDate = Date(timeIntervalSince1970: toTimestamp / 1000)
    controller.initialValue = PickerRange(from: fromDate, to: toDate)
  }

  private func configureInitialDateValue(
    _ controller: PickerController<Date>,
    config: PresentParams
  ) {
    guard let initialValue = config.initialValue,
      let fromTimestamp = initialValue.from as Double?
    else { return }

    controller.initialValue = Date(timeIntervalSince1970: fromTimestamp / 1000)
  }

  private func configureRangeController(
    _ controller: PickerController<PickerRange>,
    config: PresentParams
  ) {
    controller.doneHandler = { selected in
      guard let selected = selected else { return }
      let result = Range(
        from: selected.fromDate.timeIntervalSince1970 * 1000,
        to: selected.toDate.timeIntervalSince1970 * 1000
      )
      config.onDone(result)
    }
  }

  private func configureDateController(
    _ controller: PickerController<Date>,
    config: PresentParams
  ) {
    controller.doneHandler = { selected in
      guard let selected = selected else { return }
      let result = Range(
        selected.timeIntervalSince1970 * 1000,
        nil
      )
      config.onDone(result)
    }
  }
}

// MARK: - Supporting Types

extension LunarDatePicker {
  enum PickerControllerType {
    case range(PickerController<PickerRange>)
    case date(PickerController<Date>)
  }
}
