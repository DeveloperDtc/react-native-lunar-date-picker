require "json"

package = JSON.parse(File.read(File.join(__dir__, "package.json")))

Pod::Spec.new do |s|
  s.name         = "LunarDatePicker"
  s.version      = package["version"]
  s.summary      = package["description"]
  s.homepage     = package["homepage"]
  s.license      = package["license"]
  s.authors      = package["author"]

  s.platforms    = { :ios => min_ios_version_supported }
  s.source       = { :git => "https://github.com/DeveloperDtc/react-native-lunar-date-picker.git", :tag => "#{s.version}" }

  s.source_files = [
    "ios/**/*.{swift}",
    "ios/**/*.{m,mm}",
    "cpp/**/*.{hpp,cpp}",
  ]

  # Fix Swift compiler crash in Release mode
  s.pod_target_xcconfig = {
    'SWIFT_COMPILATION_MODE' => 'incremental',
    'SWIFT_DISABLE_SAFETY_CHECKS' => 'YES'
  }

  s.dependency 'React-jsi'
  s.dependency 'React-callinvoker'
  s.dependency 'JTAppleCalendar'

  load 'nitrogen/generated/ios/LunarDatePicker+autolinking.rb'
  add_nitrogen_files(s)

  install_modules_dependencies(s)
end
