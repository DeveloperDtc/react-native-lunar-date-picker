// swift-tools-version: 5.9
import PackageDescription

let package = Package(
  name: "LunarDatePickerCore",
  products: [
    .library(name: "LunarDatePickerCore", targets: ["LunarDatePickerCore"]),
  ],
  targets: [
    .target(name: "LunarDatePickerCore", path: "ios/core"),
    .testTarget(
      name: "LunarDatePickerCoreTests",
      dependencies: ["LunarDatePickerCore"],
      path: "tests/swift"
    ),
  ]
)
