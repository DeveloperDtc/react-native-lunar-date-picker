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

  s.source_files = "ios/**/*.{h,m,mm,swift}"

  # Fix Swift compiler crash in Release mode
  s.pod_target_xcconfig = {
    'SWIFT_COMPILATION_MODE' => 'incremental',
    'SWIFT_DISABLE_SAFETY_CHECKS' => 'YES'
  }

  s.dependency 'JTAppleCalendar'

  load 'nitrogen/generated/ios/LunarDatePicker+autolinking.rb'
  add_nitrogen_files(s)

# Use install_modules_dependencies helper to install the dependencies if React Native version >=0.71.0.
# See https://github.com/facebook/react-native/blob/febf6b7f33fdb4904669f99d795eba4c0f95d7bf/scripts/cocoapods/new_architecture.rb#L79.
if respond_to?(:install_modules_dependencies, true)
  install_modules_dependencies(s)
else
  s.dependency "React-Core"
end
end
