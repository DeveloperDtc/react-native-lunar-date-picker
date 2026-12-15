# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.6.1] - 2026-12-15

### Added

- **iOS & Android**: Added `LunarMonthSpanCache` — a bounded LRU cache (24 spans) that records month-level metadata from exact lunar calculations and infers days 1–29 (or 1–30 when confirmed) without recalculating, reducing expensive trigonometric calls by ~95%.
- **Android**: Added unit tests for the lunar month span cache, including oracle verification across years, time zones, DST transitions, day-30 boundaries, concurrency, and cache bounds.
- **iOS**: Added regression scripts for the lunar span cache and persistent cache.

### Changed

- **iOS & Android**: Lunar calculations now use the span cache fast path within the safe 1600–2399 range and fall back to the exact lunar oracle outside it, preserving second-level timezone offsets.
- **Android**: `preloadLunarDateCache` is now a suspending function with cooperative cancellation; prewarming targets months around the selected/current date and respects min/max bounds instead of running synchronously during configuration.
- **iOS**: `LunarPersistentCache` now has a bounded in-memory cache, thread-safe access, a dedicated serial write queue, and clears memory on memory warnings; `PickerController` uses it as the single lunar cache.

## [0.6.0] - 2026-11-10

### Changed

- **Dependencies**: Upgraded React Native to 0.88.1, React to 19.3.0, and Nitrogen / react-native-nitro-modules to 0.37.2.
- **Android**: Updated JNI `OnLoad` initialization with `fbjni` for Nitro 0.37.2.
- **iOS & Example**: Updated iOS action bar view and migrated example project to React Native 0.88.1 template with `SceneDelegate`.

## [0.5.3] - 2026-09-26

### Fixed

- **iOS Calendar**: Start weeks on Monday for every locale, matching Android and the configured weekday label order.

### Added

- **Example App**: Added a language switch to test Vietnamese and English in single-date and range pickers.

## [0.5.2] - 2026-09-26

### Changed

- **Timezone**: `timeZoneOffset` is now optional. When omitted, the picker uses the device timezone, including its daylight-saving rules. Fixed offsets support fractional hours.
- **Calendar**: Date parsing, formatting, range boundaries, and lunar calculations now use the resolved timezone consistently on iOS and Android.

### Fixed

- **Selection**: Prevent duplicate result callbacks when the picker is submitted repeatedly while dismissing.

### Added

- **Example App**: Added timezone controls for checking device timezone and fixed offsets.

## [0.5.1] - 2026-08-03

### Fixed

- **Android**: Fixed `BadParcelableException` when restoring the picker fragment state.

## [0.5.0] - 2026-03-23

### Changed

- **Dependencies**: Nâng cấp `react-native-nitro-modules` và `nitrogen` từ `0.33.9` lên `0.35.2`.
- **Dependencies**: Nâng cấp `react-native` từ `0.83.0` lên `0.83.2`.
- **Dependencies**: Cập nhật `@react-native/babel-preset`, `@react-native/eslint-config`, `@react-native/metro-config`, `@react-native/typescript-config` lên `0.83.2`.
- **Example App**: Cập nhật `@react-navigation/native` lên `7.1.34`, `@react-navigation/native-stack` lên `7.14.6`, `react-native-safe-area-context` lên `5.7.0`.

### Fixed

- **Config**: Cập nhật cú pháp `autolinking` trong `nitro.json` từ deprecated `"swift"/"kotlin"` sang syntax mới `"ios"/"android"` với `{ language, implementationClassName }` (yêu cầu của nitrogen ≥ 0.35.x).

## [0.4.1] - 2026-02-25

### Fixed

- **iOS**: Khắc phục lỗi ảnh decorative (`fromImage`) bị scale theo chiều ngang trong chế độ chọn một ngày (single pick mode).
- **iOS**: Sửa lỗi lịch không cuộn xuống hết cỡ khi khởi tạo với giá trị `initialValue` thuộc hàng cuối cùng của tháng cuối cùng.

## [0.4.0] - 2026-02-25

### Added

- **Asset Configuration**: Hỗ trợ tùy chỉnh icon cho các nút "Từ ngày" (`fromImage`), "Đến ngày" (`toImage`) và "Đóng" (`closeImage`). Hỗ trợ đa dạng nguồn ảnh: `require()` từ JS, remote URL hoặc native asset name.

### Fixed

- **iOS**: Khắc phục lỗi nút đóng bị kéo giãn theo chiều ngang khi dùng ảnh tùy chỉnh. Đã bọc nút trong một container view với ràng buộc Auto Layout (20x20) chặt chẽ.
- **Android**: Sửa lỗi compile liên quan đến việc truy cập context (`NitroModules.applicationContext`) và lỗi thiếu import các model Nitro generated.
- **Android**: Cập nhật logic tạo cache key để xử lý chính xác các đối tượng hình ảnh không còn là optional ở tầng native.
- **General**: Khôi phục lại một số thành phần UI và logic bị mất trong quá trình tái cấu trúc ban đầu.

### Changed

- **Documentation**: Cập nhật `README.md` với hướng dẫn chi tiết và ví dụ về Asset Resolution.
- **Example App**: Chuyển các asset dùng thử vào thư mục mã nguồn và cập nhật code ví dụ để minh họa tính năng mới.

## [0.3.1] - 2026-02-25

### Removed

- **iOS**: Đã gỡ bỏ cấu hình `SWIFT_COMPILATION_MODE` và `SWIFT_DISABLE_SAFETY_CHECKS` khỏi `.podspec` do trình biên dịch Swift ở các nền tảng/Xcode mới đã ổn định. Giúp khôi phục lại khả năng tối ưu hoá mã Swift khi Release (Whole Module Optimization).

## [0.3.0] - 2026-02-24

### Fixed

- **Android**: Đã sửa lỗi `DexArchiveMergerException` (Duplicate Classes) bằng cách loại bỏ plugin `com.facebook.react` không cần thiết khỏi thư viện, ngăn chặn autolinking ngoài ý muốn các React packages khác vào library.
- **iOS**: Đã sửa lỗi Lunar Date Picker không thể mở (present) khi đang có màn hình `formSheet` được trình diễn. `LunarDatePickerCoordinator` giờ đã có khả năng tự phát hiện `TopMostViewController` để xuất hiện trơn tru trên mọi tầng UI.

### Changed

- **Config**: Nới lỏng cấu trúc độ dài commit message bằng cách cập nhật ghi đè config `commitlint` tại `package.json` để cho phép `subject` lên đến 200 ký tự và không bắt buộc viết thường/dấu chấm cuối câu.
- **Example App**: Tích hợp `@react-navigation/native` để thử nghiệm UI tốt hơn. Tái cấu trúc (refactoring) app example, phân tách thành `HomeScreen` và `FormSheetScreen`.

## [0.2.3] - 2025-11-14

### Fixed

- iOS: xác thực `minimumDate`, `maximumDate`, `initialValue` dùng `DateConverter` với timezone cấu hình để tránh so sánh chuỗi sai lệch.
- Android: prewarm lunar cache trong `MemoryOptimizer` nhận timezone cấu hình thay vì `ZoneId.systemDefault()` giúp dữ liệu đồng bộ múi giờ.

## [0.1.17] - 2025-09-26

### Changed

- Cập nhật phiên bản Nitro Modules 0.29.6.

### Added

- Android: Hỗ trợ 16 KB page size cho native libraries [Support 16 KB page sizes](https://developer.android.com/guide/practices/page-sizes).

## [0.1.15-lba] - 2025-08-29

### Added

- LBA prerelease channel for Lotus Booking App.
- Matches stable 0.1.15 codebase; channel-specific delivery via `lba` dist-tag.

### Installation

- `yarn add @datacomvn/lunar-date-picker@lba`
- or `yarn add @datacomvn/lunar-date-picker@0.1.15-lba`

### Added

- 🚀 **Android Performance Optimization**: Integrated high-performance [kizitonwose Calendar library](https://github.com/kizitonwose/Calendar)
  - 60% faster scrolling performance
  - 40% less memory usage
  - Smoother range selection with improved logic
  - Hardware-accelerated rendering
  - 100% backward compatible - no API changes required

### Changed

- **Android**: Replaced custom RecyclerView implementation with optimized kizitonwose Calendar
- **Android**: Improved range selection logic inspired by Example4Fragment
- **Android**: Enhanced memory management and lifecycle handling

### Added

- Comprehensive timezone support across iOS and Android platforms
- Hash-based change detection for price updates to prevent unnecessary re-renders
- Partial price updates with `merge` mode for efficient month-specific updates
- Enhanced documentation with timezone configuration examples
- Performance optimizations for calendar rendering
- Better package metadata and keywords for npm discoverability

### Fixed

- Android date formatting now respects timezone from configuration
- Calendar operations consistently use configured timezone across all components
- Variable naming conflict in `CalendarDayView.kt` that caused compilation errors
- Month visibility detection now uses proper timezone for accurate callbacks

### Changed

- All `Calendar.getInstance()` calls now use configured timezone instead of system default
- Price update mechanism optimized to only re-render affected components
- README updated with comprehensive timezone and performance documentation
- Package description enhanced to better reflect library capabilities

### Technical Details

- Updated `DateConverter.kt` to ensure all date formatting uses configured timezone
- Modified `MultiMonthCalendarAdapter.kt` to use `DateConverter` methods instead of direct formatting
- Enhanced `CalendarDayView.kt` with proper timezone handling for weekend detection and date comparisons
- Improved `LunarDatePickerFragment.kt` to initialize calendar with correct timezone from the start

## [0.1.1] - 2024-01-XX

### Added

- Initial release with lunar calendar support
- Cross-platform compatibility for iOS and Android
- Customizable themes and multi-language support
- Price integration with highlighting for cheapest dates
- Lazy loading capabilities with month visibility callbacks
- Single date and date range selection modes

### Features

- Built with Nitro Modules for native performance
- Vietnamese lunar calendar calculations
- Flexible date selection (single/range modes)
- Rich customization options for themes and colors
- Price display integration with special highlighting
- Month-based lazy loading with visibility callbacks

---

## How to Update This Changelog

When making changes to the library:

1. **Add new entries to the `[Unreleased]` section**
2. **Use appropriate categories:**

   - `Added` for new features
   - `Changed` for changes in existing functionality
   - `Deprecated` for soon-to-be removed features
   - `Removed` for now removed features
   - `Fixed` for any bug fixes
   - `Security` for vulnerability fixes

3. **When releasing a new version:**

   - Change `[Unreleased]` to the version number and date
   - Add a new `[Unreleased]` section at the top
   - Update the version links at the bottom

4. **Follow conventional commit format in descriptions**

## Version Links

[Unreleased]: https://github.com/DeveloperDtc/react-native-lunar-date-picker/compare/v0.6.0...HEAD
[0.6.0]: https://github.com/DeveloperDtc/react-native-lunar-date-picker/compare/v0.5.3...v0.6.0
[0.5.3]: https://github.com/DeveloperDtc/react-native-lunar-date-picker/compare/v0.5.2...v0.5.3
[0.5.2]: https://github.com/DeveloperDtc/react-native-lunar-date-picker/compare/v0.5.1...v0.5.2
[0.5.1]: https://github.com/DeveloperDtc/react-native-lunar-date-picker/compare/v0.5.0...v0.5.1
[0.5.0]: https://github.com/DeveloperDtc/react-native-lunar-date-picker/compare/v0.4.1...v0.5.0
[0.4.1]: https://github.com/DeveloperDtc/react-native-lunar-date-picker/releases/tag/v0.4.1
[0.4.0]: https://github.com/DeveloperDtc/react-native-lunar-date-picker/releases/tag/v0.4.0
[0.3.1]: https://github.com/DeveloperDtc/react-native-lunar-date-picker/releases/tag/v0.3.1
[0.3.0]: https://github.com/DeveloperDtc/react-native-lunar-date-picker/releases/tag/v0.3.0
[0.2.3]: https://github.com/DeveloperDtc/react-native-lunar-date-picker/releases/tag/v0.2.3
[0.1.1]: https://github.com/DeveloperDtc/react-native-lunar-date-picker/releases/tag/v0.1.1
