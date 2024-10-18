//  Created by Duong Nguyen on 20/07/2023.

import Foundation
import UIKit
import React

@objc(LunarDatePicker)
class LunarDatePicker: NSObject {

  @objc
  func present(_ config: NSDictionary, doneHandler: @escaping RCTResponseSenderBlock
               //               , dismissHandler: @escaping RCTResponseSenderBlock
  ) {
    DispatchQueue.main.async {
      guard let rootViewController = UIApplication.shared.windows.first?.rootViewController else {
        return
      }
      
      let fastisController = self.getFastisController(cf: config)
      
      if case let .range(rangeController) = fastisController {
        // Handle rangeController
        rangeController.doneHandler = { result in
          let object = [
            "from": result!.fromDate.timeIntervalSince1970 * 1000 ,
            "to": result!.toDate.timeIntervalSince1970 * 1000 ,
          ]
          
          doneHandler([object])
          
        }
        
        //        rangeController.dismissHandler = {
        //          dismissHandler([])
        //        }
        rangeController.present(above: rootViewController)
        //        rootViewController.present(rangeController, animated: true, completion: nil)
      } else if case let .date(dateController) = fastisController {
        // Handle dateController
        dateController.doneHandler = { result in
          doneHandler([result!.timeIntervalSince1970 * 1000])
        }
        
        //        dateController.dismissHandler = {
        //          dismissHandler([])
        //        }
        dateController.present(above: rootViewController)
        //        rootViewController.present(dateController, animated: true, completion: nil)
      }
    }
  }
  
  enum FastisControllerType {
    case range(FastisController<FastisRange>)
    case date(FastisController<Date>)
  }
  
  let black = UIColor(
    red: 18.0 / 255.0,
    green: 18.0 / 255.0,
    blue: 18.0 / 255.0,
    alpha: 1.0
  )
  
  let white = UIColor(
    red: 255.0 / 255.0,
    green: 255.0 / 255.0,
    blue: 255.0 / 255.0,
    alpha: 1.0
  )
  
  
  private func getFastisController(cf: NSDictionary) ->FastisControllerType{
    // Cấu hình các thuộc tính tùy chỉnh cho fastisConfig từ configÏ
    let mode = cf["mode"] as! String
    
    let language = cf["language"] as? String ?? "en"
    
    let dark = cf["dark"] as? Bool ?? true
    
    var customConfig = FastisConfig.default
    
    if let textCancel = cf["textCancel"] as? String {
      customConfig.controller.cancelButtonTitle = textCancel
    }
    
    if let textDone = cf["textDone"] as? String {
      customConfig.controller.doneButtonTitle = textDone
    }else{
      customConfig.controller.hideWhenDone = true
    }
    
    if let title = cf["title"] as? String {
      customConfig.controller.title = title
    }
    
    if dark {
      customConfig.controller.backgroundColor =  black
      
      customConfig.weekView.backgroundColor =  UIColor(
        red: 35.0 / 255.0,
        green: 48.0 / 255.0,
        blue: 72.0 / 255.0,
        alpha: 1.0
      )
      
      customConfig.weekView.textColor =  white
      
      customConfig.controller.titleColor = white
      
    }else{
      customConfig.controller.backgroundColor = white
      
      customConfig.weekView.backgroundColor =  UIColor(
        red: 242.0 / 255.0,
        green: 242.0 / 255.0,
        blue: 242.0 / 255.0,
        alpha: 1.0
      )
      
      customConfig.weekView.textColor =  black
      
      customConfig.controller.titleColor = black
    }
    
    customConfig.monthHeader.language = language
    
    customConfig.weekView.language = language
    
    customConfig.monthHeader.dark = dark
    
    if mode == "range" {
      let rangeController = FastisController<FastisRange>(mode: .range,config: customConfig)
      
      rangeController.dateLabelColor = dark ? white: black
    
      rangeController.lunarDateLabelColor = dark ?  UIColor(
        red: 176.0 / 255.0,
        green: 176.0 / 255.0,
        blue: 176.0 / 255.0,
        alpha: 1.0
      ):  UIColor(
        red: 123.0 / 255.0,
        green: 123.0 / 255.0,
        blue: 123.0 / 255.0,
        alpha: 1.0
      )
      
      //      if let title = cf["title"] as? String {
      //        rangeController.title = title
      //      }
      
      if let allowDateRangeChanges = cf["allowDateRangeChanges"] as? Bool {
        rangeController.allowDateRangeChanges = allowDateRangeChanges
      }
      
      if let selectMonthOnHeaderTap = cf["selectMonthOnHeaderTap"] as? Bool {
        rangeController.selectMonthOnHeaderTap = selectMonthOnHeaderTap
      }
      
      if let allowToChooseNilDate = cf["allowToChooseNilDate"] as? Bool {
        rangeController.allowToChooseNilDate = allowToChooseNilDate
      }
      
      if let initialValue = cf["initialValue"] as? NSDictionary,
         let fromTimestamp = initialValue["from"] as? Double,
         let toTimestamp = initialValue["to"] as? Double{
        let fromDate =  Date(timeIntervalSince1970: fromTimestamp / 1000)
        let toDate =  Date(timeIntervalSince1970: toTimestamp / 1000)
        let initialRange = FastisRange(from: fromDate, to: toDate)
        rangeController.initialValue = initialRange
      }
      
      if let maximumDateTimestamp = cf["maximumDate"] as? Double{
        rangeController.maximumDate = Date(timeIntervalSince1970: maximumDateTimestamp / 1000)
      }
      
      if let minimumDateTimestamp = cf["minimumDate"] as? Double {
        rangeController.minimumDate = Date(timeIntervalSince1970: minimumDateTimestamp / 1000)
      }
      
      return .range(rangeController)
    } else {
      let dateController = FastisController<Date>(mode: .single,config: customConfig)
      
      dateController.dateLabelColor = dark ? white: black
      
      dateController.lunarDateLabelColor = dark ?  UIColor(
        red: 176.0 / 255.0,
        green: 176.0 / 255.0,
        blue: 176.0 / 255.0,
        alpha: 1.0
      ):  UIColor(
        red: 123.0 / 255.0,
        green: 123.0 / 255.0,
        blue: 123.0 / 255.0,
        alpha: 1.0
      )
      
      //      if let title = cf["title"] as? String {
      //        dateController.title = title
      //      }
      
      if let allowToChooseNilDate = cf["allowToChooseNilDate"] as? Bool {
        dateController.allowToChooseNilDate = allowToChooseNilDate
      }
      
      if let initialValueTimestamp = cf["initialValue"] as? Double {
        dateController.initialValue = Date(timeIntervalSince1970: initialValueTimestamp / 1000)
      }
      
      if let maximumDateTimestamp = cf["maximumDate"] as? Double{
        dateController.maximumDate = Date(timeIntervalSince1970: maximumDateTimestamp / 1000)
      }
      
      if let minimumDateTimestamp = cf["minimumDate"] as? Double{
        dateController.minimumDate = Date(timeIntervalSince1970: minimumDateTimestamp / 1000)
      }
      
      return .date(dateController)
    }
  }
  
  
  @objc
  static func requiresMainQueueSetup() -> Bool {
    return true
  }
}
