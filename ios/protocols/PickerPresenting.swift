//
//  PickerPresenting.swift
//  LunarDatePicker
//
//  Protocol for presenting picker controllers
//

import UIKit

protocol PickerPresenting {
  func presentPicker(
    params: PresentParams,
    from viewController: UIViewController
  ) throws
}
