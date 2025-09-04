//
//  LunarDatePickerCoordinator.swift
//  LunarDatePicker
//
//  Coordinator for managing lunar date picker presentation flow
//

import UIKit

/// Coordinator responsible for managing the lunar date picker presentation flow
final class LunarDatePickerCoordinator {

  // MARK: - Properties

  private let configurationBuilder: ConfigurationProviding
  private let presenter: PickerPresenter
  private let dateConverter: DateConverting
  private var globalConfig: LDP_ConfigParams?
  private var currentRangeController: PickerController<PickerRange>?

  // MARK: - Initialization

  init(
    configurationBuilder: ConfigurationProviding = ConfigurationBuilder(),
    dateConverter: DateConverting = DateConverter(),
    presenter: PickerPresenter? = nil
  ) {
    self.configurationBuilder = configurationBuilder
    self.dateConverter = dateConverter
    self.presenter =
      presenter
      ?? PickerPresenter(
        configurationBuilder: configurationBuilder,
        dateConverter: dateConverter
      )
  }
  
  deinit {
    cleanup()
  }

  // MARK: - Public Methods

  /// Configures the global settings for the date picker
  /// - Parameter config: Global configuration parameters
  func configure(with config: LDP_ConfigParams) {
    self.globalConfig = config
  }

  
  
  /// Cleanup method to clear all references and prevent memory leaks
  func cleanup() {
    currentRangeController?.cleanup()
    currentRangeController = nil
  }

  /// Presents the date picker with the specified parameters
  /// - Parameter params: Presentation parameters
  /// - Throws: An error if the presentation fails
  func present(with params: LDP_PresentParams) throws {
    guard let rootViewController = getCurrentRootViewController() else {
      throw LunarDatePickerError.noRootViewController
    }

    let controller = presenter.createPickerController(
      from: params,
      globalConfig: globalConfig
    )
    currentRangeController = controller
    configureAndPresent(
      rangeController: controller,
      params: params,
      from: rootViewController
    )
  }

  // MARK: - Private Methods

  private func getCurrentRootViewController() -> UIViewController? {
    guard
      let windowScene = UIApplication.shared.connectedScenes.first
        as? UIWindowScene,
      let rootViewController = windowScene.windows.first?.rootViewController
    else {
      return nil
    }
    return rootViewController
  }

  private func configureAndPresent(
    rangeController: PickerController<PickerRange>,
    params: LDP_PresentParams,
    from viewController: UIViewController
  ) {
    rangeController.doneHandler = { [weak self] selected in
      guard let selected = selected,
        let self = self
      else { return }

      // Get timezone from config, fallback to current timezone
      let timeZone = self.globalConfig.flatMap { config in
        TimeZone(secondsFromGMT: Int(config.timeZoneOffset * 3600))
      }

      let isSingle = rangeController.config.controller.isSingleMode
      let result: LDP_Range
      if isSingle {
        // Single mode: to should be empty in callback
        result = LDP_Range(
          from: self.dateConverter.stringFromDate(selected.fromDate, timeZone: timeZone),
          to: nil
        )
      } else {
        result = self.dateConverter.rangeFromDates(
          from: selected.fromDate,
          to: selected.toDate ?? selected.fromDate,
          timeZone: timeZone
        )
      }
      
      // Call completion BEFORE clearing callbacks
      params.onDone(result)

      self.currentRangeController = nil
    }
    
    rangeController.cancelHandler = { [weak self] in
      self?.cleanup()
    }
    rangeController.present(above: viewController)
  }
}

// MARK: - Error Types

enum LunarDatePickerError: LocalizedError {
  case noRootViewController
  case invalidConfiguration
  case presentationFailed

  var errorDescription: String? {
    switch self {
    case .noRootViewController:
      return "Unable to find root view controller for presentation"
    case .invalidConfiguration:
      return "Invalid configuration parameters provided"
    case .presentationFailed:
      return "Failed to present the date picker"
    }
  }
}
