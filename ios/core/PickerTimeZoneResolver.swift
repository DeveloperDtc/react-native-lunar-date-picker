import Foundation

/// Resolves the configured fixed offset or snapshots the device timezone once.
struct PickerTimeZoneResolver {
  private let deviceTimeZoneProvider: () -> TimeZone

  init(deviceTimeZoneProvider: @escaping () -> TimeZone = { .current }) {
    self.deviceTimeZoneProvider = deviceTimeZoneProvider
  }

  func resolve(offsetHours: Double?) -> TimeZone {
    guard let offsetHours else { return deviceTimeZoneProvider() }
    return TimeZone(secondsFromGMT: Int(offsetHours * 3_600)) ?? deviceTimeZoneProvider()
  }
}
