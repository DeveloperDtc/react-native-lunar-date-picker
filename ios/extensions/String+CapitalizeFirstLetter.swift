//
//  String+CapitalizeFirstLetter.swift
//  Base
//
//  Created by Datacom Vietnam on 20/07/2023.
//

import Foundation

extension String {

    func capitalizingFirstLetter() -> String {
        prefix(1).capitalized + dropFirst()
    }

    mutating func capitalizeFirstLetter() {
        self = self.capitalizingFirstLetter()
    }

}

