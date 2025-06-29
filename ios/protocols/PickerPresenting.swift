//
//  PickerPresenting.swift
//  LunarDatePicker
//
//  Protocol for presenting picker controllers
//

import UIKit

protocol PickerPresenting {
  func presentPicker(
    params: LDP_PresentParams,
    from viewController: UIViewController
  ) throws
}
