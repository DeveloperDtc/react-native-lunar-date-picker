//
//  PickerPresenter.swift
//  LunarDatePicker
//
//  Service for presenting picker controllers
//

import UIKit

final class PickerPresenter: PickerPresenting {

  // MARK: - Properties

  private let configurationBuilder: ConfigurationProviding
  private let dateConverter: DateConverting
  private let controllerFactory: PickerControllerFactoryProtocol

  // MARK: - Initialization

  init(
    configurationBuilder: ConfigurationProviding = ConfigurationBuilder(),
    dateConverter: DateConverting = DateConverter(),
    controllerFactory: PickerControllerFactoryProtocol =
      PickerControllerFactory()
  ) {
    self.configurationBuilder = configurationBuilder
    self.dateConverter = dateConverter
    self.controllerFactory = controllerFactory
  }

  // MARK: - PickerPresenting

  func presentPicker(
    params: PresentParams,
    from viewController: UIViewController
  ) throws {
    let pickerController = createPickerController(
      from: params,
      globalConfig: nil
    )

    switch pickerController {
    case .range(let rangeController):
      configureRangeController(rangeController, params: params)
      rangeController.present(above: viewController)

    case .date(let dateController):
      configureDateController(dateController, params: params)
      dateController.present(above: viewController)
    }
  }

  // MARK: - Internal Methods

  func createPickerController(
    from params: PresentParams,
    globalConfig: ConfigParams?,
    onMonthVisible: ((String) -> Void)? = nil
  ) -> PickerControllerType {
    // Determine if prices should be shown
    // nil = don't show prices, empty array = show prices but empty
    let shouldShowPrices = params.prices != nil
    let pricesData = params.prices ?? []

    let pickerConfig = configurationBuilder.buildPickerConfig(
      from: params,
      globalConfig: globalConfig
    )

    if params.mode == .range {
      let controller = controllerFactory.makeRangePickerController(
        config: pickerConfig
      )
      configureCommonDateProperties(controller, params: params)
      configureInitialRangeValue(controller, params: params)
      configurePricesProperties(
        controller,
        prices: pricesData,
        shouldShowPrices: shouldShowPrices,
        onMonthVisible: onMonthVisible
      )
      return .range(controller)
    } else {
      let controller = controllerFactory.makeSinglePickerController(
        config: pickerConfig
      )
      configureCommonDateProperties(controller, params: params)
      configureInitialDateValue(controller, params: params)
      configurePricesProperties(
        controller,
        prices: pricesData,
        shouldShowPrices: shouldShowPrices,
        onMonthVisible: onMonthVisible
      )
      return .date(controller)
    }
  }

  // MARK: - Private Methods

  private func configureCommonDateProperties<T: PickerValue>(
    _ controller: PickerController<T>,
    params: PresentParams
  ) {
    if let maximumDate = params.maximumDate {
      controller.maximumDate = dateConverter.dateFromJavaScriptTimestamp(
        maximumDate
      )
    }

    if let minimumDate = params.minimumDate {
      controller.minimumDate = dateConverter.dateFromJavaScriptTimestamp(
        minimumDate
      )
    }
  }

  private func configureInitialRangeValue(
    _ controller: PickerController<PickerRange>,
    params: PresentParams
  ) {
    guard let initialValue = params.initialValue else { return }

    let fromTimestamp = initialValue.from as Double
    let fromDate = dateConverter.dateFromJavaScriptTimestamp(fromTimestamp)

    if let toTimestamp = initialValue.to as Double? {
      // Full range with both from and to
      let toDate = dateConverter.dateFromJavaScriptTimestamp(toTimestamp)
      controller.initialValue = PickerRange(from: fromDate, to: toDate)
    } else {
      // Only from date provided, create a single-day range
      controller.initialValue = PickerRange(from: fromDate, to: fromDate)
    }
  }

  private func configureInitialDateValue(
    _ controller: PickerController<Date>,
    params: PresentParams
  ) {
    guard let initialValue = params.initialValue else { return }

    let fromTimestamp = initialValue.from as Double
    controller.initialValue = dateConverter.dateFromJavaScriptTimestamp(
      fromTimestamp
    )
  }

  private func configurePricesProperties<T: PickerValue>(
    _ controller: PickerController<T>,
    prices: [PriceData],
    shouldShowPrices: Bool,
    onMonthVisible: ((String) -> Void)? = nil
  ) {
    controller.shouldShowPrices = shouldShowPrices
    controller.onMonthVisible = onMonthVisible
    if shouldShowPrices {
      // Use old format for initial prices (backward compatibility)
      let priceUpdateParams = PriceUpdateParams(
        mode: .replace,
        monthData: nil,
        allPrices: prices
      )
      controller.updatePrices(priceUpdateParams)
    }
  }

  private func configureRangeController(
    _ controller: PickerController<PickerRange>,
    params: PresentParams
  ) {
    controller.doneHandler = { [weak self] selected in
      guard let selected = selected,
        let self = self
      else { return }

      let result = self.dateConverter.rangeFromDates(
        from: selected.fromDate,
        to: selected.toDate
      )
      params.onDone(result)
    }
  }

  private func configureDateController(
    _ controller: PickerController<Date>,
    params: PresentParams
  ) {
    controller.doneHandler = { [weak self] selected in
      guard let selected = selected,
        let self = self
      else { return }

      let result = self.dateConverter.rangeFromDate(selected)
      params.onDone(result)
    }
  }
}

// MARK: - Supporting Types

extension PickerPresenter {
  enum PickerControllerType {
    case range(PickerController<PickerRange>)
    case date(PickerController<Date>)
  }
}
