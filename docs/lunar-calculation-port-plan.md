# Kế hoạch port cơ chế tính ngày âm lịch thông minh

Nguồn tham chiếu: `/Users/datacom/Desktop/react-native-lunar-date-picker` (v1.3.x)
Đích: dự án hiện tại `@datacomvn/lunar-date-picker` (0.6.0)

## 1. Cơ chế tính ngày âm lịch thông minh ở dự án nguồn

### 1.1. Oracle toán học chính xác

- Thuật toán âm lịch Việt Nam (bộ công thức kiểu Hồ Ngọc Đức) được cô lập thành calculator thuần túy, không phụ thuộc UI hay cache:
  - Android: `VietnameseLunarDateCalculator.calculate(date: LocalDate, timeZoneOffset: Double)`
  - iOS: `getVietnameseLunarDateExact(_ date: Date, _ timeZone: TimeZone)` dùng `LunarCalculator`
- Các bước chính: đổi ngày dương lịch sang Julian Day Number -> tính ngày sóc (new moon) gần nhất bằng công thức lượng giác -> tính góc kinh độ mặt trời -> xác định tháng 11 âm lịch và tháng nhuận -> suy ra ngày/tháng/năm âm lịch.
- Timezone được giữ đến từng giây (`offsetSeconds / 3600.0`), không làm tròn về giờ nguyên, nên xử lý đúng các múi giờ lẻ như `+05:30`, `+05:45`, `+12:45` và các chuyển DST/date-line.
- Có xử lý ranh giới lịch Julian/Gregorian theo công thức JDN.

### 1.2. LunarMonthSpanCache — phần "thông minh" cốt lõi

Thay vì gọi lại oracle lượng giác cho từng ngày trong lịch, cache lưu metadata cấp tháng âm:

- Mỗi lần tính exact một ngày sẽ thu được `(lunarDay, lunarMonth, lunarYear)`.
- Từ đó suy ra ngày bắt đầu tháng âm: `startJdn = dateJdn - (lunarDay - 1)`.
- Lưu một `Span` gồm: `startJdn`, `lunarMonth`, `lunarYear`, `hasDay30`, khóa theo:
  - `timeZoneIdentifier` (tránh lẫn giữa các ZoneId khác nhau dù cùng offset)
  - `timeZoneOffsetSeconds` (tránh lẫn khi DST làm offset đổi)
  - `gregorianYear` (tránh lẫn metadata tháng/năm khi qua năm dương lịch)
  - `startJdn`
- Khi truy vấn một ngày:
  - Nếu ngày đó nằm trong span đã biết và ngày âm trong khoảng `1..29`: suy ra ngay `day = dateJdn - startJdn + 1`, `month`, `year` mà không gọi lượng giác.
  - Ngày âm 30 chỉ được suy ra nếu span đó đã được một lần tính exact xác nhận `hasDay30 = true` (tránh đoán sai tháng thiếu 29 ngày).
  - Ngày đầu tháng / ngày không chắc chắn sẽ fallback về oracle exact và ghi lại span mới.
- Tìm span theo bucket `synodicMonthIndex` với bán kính ±1 tháng để tìm được tháng liền kề mà không phụ thuộc thứ tự truy cập xuôi/ngược.
- Cache giới hạn kích thước bằng LRU (24 spans), có đồng bộ hóa để an toàn khi đọc/ghi đa luồng.
- Chỉ dùng fast-path trong dải năm an toàn `1600..2399` và JDN từ `1582-10-15`; ngoài dải luôn dùng oracle exact (do khác biệt lịch sử Julian/Gregorian).

### 1.3. Các cải tiến cache và prewarm đi kèm

- Android: `DateConverter` dùng `LunarMonthSpanCache` trước khi gọi oracle; `preloadLunarDateCache` chạy dạng `suspend` có kiểm tra hủy (`ensureActive()`); prewarm được thu hẹp quanh ngày được chọn/today, giới hạn bởi min/max, tránh prewarm thừa.
- iOS: `LunarPersistentCache` có in-memory cache giới hạn 1000 entry, lock an toàn đa luồng, ghi disk qua serial queue, clear bộ nhớ khi nhận memory warning; `PickerController` dùng trực tiếp cache này, bỏ in-memory cache trùng lặp; prewarm chạy nền, không giữ reference tới controller.
- Cache key persistent vẫn phân biệt ngày, timezone; giá trị lưu `(day, month)` ở iOS và `(day, month, year)` ở Android như hiện tại.

### 1.4. Ngoài phạm vi port

Không port các thay đổi không liên quan tới tính ngày âm:
- API tra cứu standalone `getLunarDate` / `getLunarMonth` (feature mới khác của bản nguồn).
- Targeted calendar invalidation, price diff, object pool removal, thay đổi UI/layout/chức năng khác.
- Các sửa đổi validation/property không thuộc phần tính âm lịch.

## 2. Kế hoạch triển khai trên dự án hiện tại

### Pha 1 — Android
1. Thêm `utils/LunarMonthSpanCache.kt` đã tuân thủ thiết kế span cache ở mục 1.2, dùng `LunarDate` hiện có.
2. Mở rộng `LunarCalculator.kt` bằng overload nhận `LocalDate`/offset giây (hoặc helper offset) để `DateConverter` gọi oracle exact gọn ràng, giữ nguyên API hiện tại cho test.
3. Cập nhật `DateConverter.kt`:
   - thêm `calculateWithMonthSpanCache(date, timeZone, cache)` dùng `date.atStartOfDay(timeZone).offset.totalSeconds` và `LunarMonthSpanCache`.
   - `getVietnameseLunarDate` đọc in-memory/persistent cache trước, khi miss thì gọi span cache thay vì oracle trực tiếp.
   - `preloadLunarDateCache` chuyển thành `suspend` và dùng `ensureActive()`.
4. Bỏ prewarm đồng bộ trong `LunarDatePicker.configure`/`MemoryOptimizer`, chỉ giữ prewarm bất đồng bộ ở fragment; cập nhật fragment chọn khoảng 3 tháng quanh ngày chọn/today và clamp theo min/max.
5. Port test `LunarMonthSpanCacheTest.kt` + oracle độc lập `OriginalDateConverterLunarOracle.kt`, chỉnh tham chiếu sang `LunarCalculator`/`DateConverter` hiện tại.

### Pha 2 — iOS
1. Thêm `utils/LunarMonthSpanCache.swift` (bounded LRU 24 spans, khóa zone id + offset seconds + năm dương lịch + startJdn, day 1..29 suy luận, day 30 chỉ khi xác nhận, lock an toàn).
2. Tách `LunarDateUtil.swift` thành:
   - `getVietnameseLunarDateExact`: wrapper gọi `LunarCalculator.calculate` như hiện tại.
   - `getVietnameseLunarDate`: dùng span cache trong dải `1600...2399`, fallback exact ngoài dải.
   - Expose helper JDN nội bộ từ `LunarCalculator` để cache dùng chung phép tính, không nhân đôi code toán học.
3. Nâng cấp `LunarPersistentCache.swift` theo bản nguồn (memory cache giới hạn, lock, serial write queue, memory warning).
4. Cập nhật `PickerController.swift`: bỏ `lunarDateCache` trùng lặp, dùng `LunarPersistentCache.shared`; `lunarCacheKey` thành static; prewarm chạy nền không giữ self.

### Pha 3 — Kiểm thử và tài liệu
1. Android: chạy unit test (tối thiểu các test `utils`), bao gồm đối chiếu span cache với oracle qua nhiều năm/timezone/DST/date-line, giới hạn LRU, concurrent, ngày 30, ngoài dải an toàn.
2. iOS: `swift test` cho core; thêm/cập nhật regression script Swift cho span cache và persistent cache, chạy được bằng `swiftc`.
3. Cập nhật `CHANGELOG.md` mục Unreleased và README phần performance nếu phù hợp.
4. Review code, chạy lại test và kiểm tra `git diff` không kéo theo thay đổi ngoài phạm vi.

## 3. Tiêu chí nghiệm thu

- Kết quả âm lịch của mọi ngày trong dải thử nghiệm trùng khớp 100% với oracle exact trên Android/iOS.
- Sau lần tính exact đầu tháng, các ngày 1..29 tái sử dụng được; ngày 30 chỉ tái sử dụng khi đã xác nhận.
- Cache không rò rỉ dữ liệu giữa các timezone/offset/năm; cache iOS không vượt 1000 entry; span cache không vượt 24 span.
- Không thay đổi API JS/Nitro hiện có; không ảnh hưởng UI/chức năng khác.
- Test hiện có và test mới đều pass (trong khả năng môi trường local).
