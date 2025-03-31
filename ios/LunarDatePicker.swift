//
//  LunarDatePicker.swift
//  Pods
//
//  Created by Nguyen Van Duong on 26/3/25.
//
//
//  LunarDatePicker.swift
//  Pods
//
//  Created by Nguyen Van Duong on 26/3/25.
//

import Foundation
import UIKit

class LunarDatePicker: HybridLunarDatePickerSpec {

class LunarDatePicker: HybridLunarDatePickerSpec {

  func present(config: Config) throws {
  func present(config: Config) throws {

    DispatchQueue.main.async {

      if let windowScene = UIApplication.shared.connectedScenes.first
        as? UIWindowScene
      {
        if let rootVC = windowScene.windows.first?.rootViewController {
          let pickerController = self.getPickerController(cf: config)

          if case let .range(rangeController) = pickerController {
            // Handle rangeController
            rangeController.doneHandler = { selected in
              let result = Range(
                from: selected!.fromDate.timeIntervalSince1970 * 1000,
                to: selected!.toDate.timeIntervalSince1970 * 1000)
              config.onDone(result)
            }

            rangeController.present(above: rootVC)

          } else if case let .date(dateController) = pickerController {
            // Handle dateController
            dateController.doneHandler = { selected in
              let result = Range(
                selected!.timeIntervalSince1970 * 1000,
                nil)
              config.onDone(result)
            }

            dateController.present(above: rootVC)
          }
        }
      }
    }
  }

  enum PickerControllerType {
    case range(PickerController<PickerRange>)
    case date(PickerController<Date>)
  }

  private func getPickerController(cf: Config) -> PickerControllerType {

    let language = cf.language

    let dark = cf.darkTheme ?? false

    var defaultConfig = PickerConfig.default

    defaultConfig.controller.cancelButtonTitle = cf.textCancel

    defaultConfig.controller.title = cf.title

    defaultConfig.controller.darkTheme = dark

    defaultConfig.weekView.darkTheme = dark

    defaultConfig.monthHeader.darkTheme = dark

    defaultConfig.monthHeader.language = language

    defaultConfig.weekView.language = language

    if cf.mode == .range {
      let rangeController = PickerController<PickerRange>(
        mode: .range, config: defaultConfig)

      if let initialValue = cf.initialValue {
        if let fromTimestamp = initialValue.from as Double?,
          let toTimestamp = initialValue.to as Double?
        {
          let fromDate = Date(timeIntervalSince1970: fromTimestamp / 1000)
          let toDate = Date(timeIntervalSince1970: toTimestamp / 1000)
          let initialRange = PickerRange(from: fromDate, to: toDate)
          rangeController.initialValue = initialRange
        }
      }

      if let maximumDateTimestamp = cf.maximumDate {
        rangeController.maximumDate = Date(
          timeIntervalSince1970: maximumDateTimestamp / 1000)
      }

      if let minimumDateTimestamp = cf.minimumDate {
        rangeController.minimumDate = Date(
          timeIntervalSince1970: minimumDateTimestamp / 1000)

      if let minimumDateTimestamp = cf.minimumDate {
        rangeController.minimumDate = Date(
          timeIntervalSince1970: minimumDateTimestamp / 1000)
      }


      return .range(rangeController)
    } else {
      let dateController = PickerController<Date>(
        mode: .single, config: defaultConfig)

      if let initialValue = cf.initialValue {
        if let fromTimestamp = initialValue.from as Double? {
          dateController.initialValue =
            Date(
              timeIntervalSince1970: fromTimestamp / 1000)
        }
      }

      if let maximumDateTimestamp = cf.maximumDate {
        dateController.maximumDate = Date(
          timeIntervalSince1970: maximumDateTimestamp / 1000)
      }

      if let minimumDateTimestamp = cf.minimumDate {
        dateController.minimumDate = Date(
          timeIntervalSince1970: minimumDateTimestamp / 1000)

      if let minimumDateTimestamp = cf.minimumDate {
        dateController.minimumDate = Date(
          timeIntervalSince1970: minimumDateTimestamp / 1000)
      }


      return .date(dateController)
    }
  }
}
