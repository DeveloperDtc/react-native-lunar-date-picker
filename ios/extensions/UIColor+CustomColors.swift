//
//  UIColor+CustomColors.swift
//  Pods
//
//  Created by Nguyen Van Duong on 7/4/25.
//

import Foundation
import UIKit

extension UIColor {

  static let customBlack = UIColor(
    red: 18.0 / 255.0,
    green: 18.0 / 255.0,
    blue: 18.0 / 255.0,
    alpha: 1.0
  )
  static let customWhite = UIColor(
    red: 255.0 / 255.0,
    green: 255.0 / 255.0,
    blue: 255.0 / 255.0,
    alpha: 1.0
  )

  static let darkDateLabel = customBlack
  static let lightDateLabel = customWhite

  static let weekendColor = UIColor(
    red: 2.0 / 255.0,
    green: 88.0 / 255.0,
    blue: 156.0 / 255.0,
    alpha: 1.0
  )
  static let darkLunarDateColor = UIColor(
    red: 107.0 / 255.0,
    green: 115.0 / 255.0,
    blue: 128.0 / 255.0,
    alpha: 1.0
  )
  static let lightLunarDateColor = darkLunarDateColor
}
