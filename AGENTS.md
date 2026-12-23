# Viet Lunar Calendar — Hướng dẫn phát triển ứng dụng Lịch Âm Dương Việt Nam

Đặt file này ở thư mục gốc của repo `viet-lunar-calendar`. Đây là kế hoạch và tiêu chí nghiệm thu. Trạng thái triển khai phải được xác nhận bằng mã nguồn và kết quả chạy thực tế.

## 1. Cách bắt đầu phiên làm việc

**Quy tắc Git** Dùng danh tính Git do người dùng cấu hình. Không thêm dòng `Co-authored-by:` hoặc chữ ký đồng tác giả của trợ lý vào commit. Khi clone mới, chạy `git config --local core.hooksPath .githooks` để bật kiểm tra thông điệp commit.

1. Đọc yêu cầu mới nhất của người dùng và hướng dẫn trong repo. Trao đổi bằng tiếng Việt, đặt tên mã nguồn bằng tiếng Anh.
2. Kiểm tra cấu trúc thư mục, `git status --short` nếu có Git, Gradle Wrapper, phiên bản JDK, Android SDK và các bài kiểm thử hiện có. Giữ nguyên thay đổi chưa commit của người dùng.
3. Nếu repo trống, bắt đầu M01. Nếu đã có code, đối chiếu bảng mốc ở mục 3, chạy kiểm thử liên quan và tiếp tục từ tiêu chí đầu tiên chưa đạt. Nếu người dùng chỉ định một nhiệm vụ cụ thể, ưu tiên nhiệm vụ đó.
4. Thực hiện từng mốc nhỏ, viết test cùng code, chạy lại sau khi sửa. Tận dụng module có sẵn. Không khởi tạo lại dự án đang hoạt động.
5. Kết thúc phiên bằng cách cập nhật mục 10 với bằng chứng. Phân biệt rõ kiểm thử đạt, thất bại và chưa chạy. Không tự phát hành, đẩy Git hoặc ghi khóa ký vào repo.

**Lệnh giao việc mẫu**

> Đọc AGENTS.md, kiểm tra repo và triển khai mốc đầu tiên chưa hoàn thành của MVP. Chạy các kiểm thử khả dụng, sửa lỗi trong phạm vi mốc và cập nhật phần bàn giao. Nếu thiếu Android SDK, tiếp tục phần Kotlin/JVM có thể kiểm thử độc lập.

## 2. Mục tiêu và phạm vi

Người dùng mở app để xem ngay ngày âm và dương, tra cứu tháng, đổi ngày hai chiều và xem lịch trên màn hình chính. Về sau có thể nhắc ngày giỗ, sinh nhật và xem lịch trên Galaxy Watch.

- Ưu tiên Android Native, Kotlin và Jetpack Compose. Hỗ trợ làm việc qua terminal trong VS Code.
- MVP chạy hoàn toàn offline, không quảng cáo, không bắt buộc đăng nhập, không cần backend. Không thêm quyền Internet cho tính năng lịch cục bộ.
- Tiếng Việt mặc định, chuẩn bị tài nguyên tiếng Anh. Giao diện sáng, tối, theo hệ thống và nền đen AMOLED.
- Miền hỗ trợ là các ngày dương từ 1900-01-01 đến hết 2100-12-31. Quy ước tính lịch Việt Nam cố định UTC+07:00 cho toàn miền. Ghi rõ quy ước khi đối chiếu lịch sử.
- P0 là điều kiện phát hành MVP. P1 là mục tiêu bổ sung trong giai đoạn đầu, chỉ bật khi đã kiểm chứng. Các lựa chọn kỹ thuật và mặc định dưới đây là đề xuất cho repo mới.

## 3. Kế hoạch và tiêu chí hoàn thành

Ước lượng cho một lập trình viên, 1 MD tương ứng 8 giờ. Các mốc là mục tiêu dự kiến, không thể hiện bản đã phát hành.

| Mốc | Phạm vi | Điều kiện nghiệm thu | MD |
|---|---|---|---:|
| M01 · v0.1 | Chốt luồng, phác thảo UI, dựng Gradle và CI | Có app khởi động được, module lịch JVM và test mẫu chạy được bằng dòng lệnh | 4 |
| M02 · v0.2 | F03, F05 · Lõi chuyển đổi, tháng nhuận | Đạt bộ test ở mục 5, có nguồn đối chiếu và báo cáo sai khác | 5 |
| M03 · v0.3 | F09 · Material 3 và cài đặt | Ghi nhớ theme qua lần mở tiếp theo, không cắt chữ tiếng Việt | 2 |
| M04 · v0.4 | F01, F07, F08 · Hôm nay | Vuốt qua tháng, năm và trở về hôm nay đúng ngày UTC+7 | 2 |
| M05 · v0.5 | F02, F07, F08 · Lịch tháng | Lưới 7 cột, chọn ngày cập nhật chi tiết, chuyển tháng và năm đúng | 3 |
| M06 · v0.6 | F03 · Giao diện đổi ngày | Đổi hai chiều, phân biệt tháng thường và nhuận, báo lỗi tại trường nhập | 1 |
| M07 · v0.7 | F04, F06 và P1 F11–F14 | Can Chi ngày, tháng, năm và ngày lễ đúng dữ liệu chuẩn. P1 gồm giờ hoàng đạo, tiết khí, con giáp, đếm ngược Tết | 3 |
| M08 · v0.8 | F10 · Widget | Widget 2×1 và 2×2 hiển thị đúng, chạm mở app, kiểm tra qua nửa đêm | 2 |
| M09 · v0.9 → v1.0 | Beta, kiểm thử hồi quy, đóng gói | Đạt P0, lint và test, cài được APK debug, kiểm tra ở chế độ máy bay | 3 |

**Ưu tiên widget ngay sau khung M01.** Triển khai phần đồng hồ, ngày dương và lời nhắc Xiaomi trước M02; nối ngày âm sau M02 và Can Chi sau M07. M08 là bước nghiệm thu đầy đủ. Tích hợp Google Calendar thuộc giai đoạn sau khi widget MVP đã được kiểm chứng.

Tổng giai đoạn 1 là **25 MD**. Nếu P1 chưa đạt, ghi từng mục còn thiếu trong bàn giao. Không hiển thị dữ liệu giả để lấp chỗ trống.

## 4. Kiến trúc và cấu trúc repo

Dùng MVVM với luồng dữ liệu một chiều. Compose gửi thao tác tới ViewModel, ViewModel gọi use case và phát UiState qua StateFlow. Logic ngày tháng nằm trong lõi dùng chung. Widget và ứng dụng điện thoại đọc cùng kết quả.

| Module hoặc thư mục | Trách nhiệm |
|---|---|
| `:app` | Điểm vào Android, Navigation Compose, Hilt, tích hợp tính năng |
| `:core:calendar` | Kotlin/JVM thuần, java.time, mô hình lịch và thuật toán, JUnit |
| `:core:designsystem`, `:core:datastore` | Theme, thành phần Compose, DataStore cho tùy chọn |
| `:feature:today`, `:feature:calendar`, `:feature:converter` | Lịch ngày, lịch tháng và chuyển đổi |
| `:feature:utilities`, `:feature:settings` | Tiện ích, ngôn ngữ và giao diện |
| `:widget` | Jetpack Glance, mở màn hình tương ứng khi chạm |
| `:core:database`, `:core:notification`, `:feature:event` | Giai đoạn 2, Room, lịch nhắc và quản lý sự kiện |
| `:wear`, `:watchface` | Giai đoạn 3, ứng dụng đồng hồ và mặt đồng hồ |
| `docs/`, `.github/workflows/` | Nguồn thuật toán, quyết định thiết kế, kiểm thử và CI |

Chỉ tạo module khi bắt đầu dùng. Với repo mới, dùng Gradle Kotlin DSL, Wrapper và version catalog. Ghi lại bộ JDK, Gradle, AGP, Kotlin, minSdk, compileSdk và targetSdk đã build thành công. Không tự nâng đồng loạt dependency trong repo hiện có.

Lõi lịch không phụ thuộc Android, Hilt, Room, mạng hoặc đồng hồ hệ thống. Truyền Clock vào lớp xác định hôm nay để kiểm thử. Tách định dạng chuỗi khỏi dữ liệu. Có thể chuyển lõi sang Kotlin Multiplatform khi triển khai iOS.

## 5. Hợp đồng và kiểm thử lõi lịch

### API Kotlin dự kiến

```kotlin
import java.time.LocalDate
import java.time.YearMonth

data class LunarDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val isLeapMonth: Boolean = false
)

interface LunarCalendar {
    fun toLunar(date: LocalDate): LunarDate
    fun toSolar(date: LunarDate): LocalDate
    fun getLeapMonth(lunarYear: Int): Int?
    fun getDaysInLunarMonth(year: Int, month: Int, isLeapMonth: Boolean): Int
    fun getDayInfo(date: LocalDate): CalendarDay
    fun getMonthInfo(month: YearMonth): List<CalendarDay>
}
```

- Định nghĩa CalendarDay gồm ngày dương, ngày âm và thông tin đã tính được. Bổ sung Can Chi, tiết khí, con giáp, giờ hoàng đạo qua các bộ tính riêng. Hàm tháng trả đúng các ngày thuộc tháng theo thứ tự tăng dần. UI tự tạo ô đệm.
- Nghiên cứu thuật toán dựa trên ngày Julius, thời điểm sóc, kinh độ Mặt Trời, tháng 11 âm và tháng nhuận. Ghi nguồn, giấy phép, quy tắc làm tròn và chuyển múi giờ trong `docs/ALGORITHM.md`. Kiểm tra quyền sử dụng trước khi đưa mã hoặc dữ liệu bên thứ ba vào repo.
- Ngày âm được xác định bởi đủ bốn trường. Trả null nếu năm không có tháng nhuận. Từ chối ngày 30 trong tháng thiếu và cờ nhuận không hợp lệ. Phân biệt lỗi ngày sai và lỗi ngoài miền bằng kiểu lỗi hoặc ngoại lệ cụ thể.
- Cho phép tính nội bộ các năm liền kề để xử lý hai đầu miền. Khi đổi âm sang dương, kiểm tra miền trên kết quả dương. Không loại bỏ năm âm 1899 chỉ vì số năm nhỏ hơn 1900.
- Với Can Chi, ghi rõ mốc đổi ngày, tháng, năm. Với tiết khí, ghi rõ cách xử lý ngày có thời điểm chuyển tiết. Tránh dùng dữ liệu lịch nước khác thay thế lịch Việt Nam.

### Bộ kiểm thử bắt buộc

| Nhóm | Cách kiểm tra |
|---|---|
| Đối chiếu độc lập | Tạo fixture có ngày dương, ngày âm, cờ nhuận, nguồn và quy ước múi giờ. Bao gồm Tết, giao thừa, tháng nhuận, tháng thiếu và ngày gần nửa đêm UTC+7. Không lấy đầu ra của chính thuật toán làm đáp án chuẩn |
| Toàn miền | Duyệt đủ 73.414 ngày dương kể cả hai biên. Kiểm tra dương → âm → dương, tính liên tục và không trùng bộ bốn trường âm |
| Chiều ngược | Sinh các ngày âm hợp lệ theo tháng thường và nhuận, kiểm tra âm → dương → âm cho kết quả trong miền |
| Dữ liệu sai | Ngày 0, tháng 13, ngày 30 tháng thiếu, nhuận sai tháng, kết quả ngoài miền đều có lỗi xác định |
| Biên thời gian | Dùng Clock giả tại 16:59:59Z và 17:00:00Z cùng ngày UTC. Hôm nay phải sang ngày mới dù thiết bị đặt ở múi giờ khác |
| Đồng nhất | Cùng một ngày phải cho cùng kết quả ở lịch ngày, tháng, chuyển đổi và widget |

Test hai chiều chỉ chứng minh tính nhất quán. Nếu chưa có nguồn độc lập hoặc còn sai khác chưa giải thích, ghi M02 chưa đạt và nêu rõ ngày bị ảnh hưởng.

## 6. Giao diện và hành vi

Dùng một màn Lịch tổng hợp. Thẻ ngày nằm trên lưới tháng. Đổi ngày và Tiện ích mở từ hai nút dưới lưới. Xem tất cả mở quản lý sự kiện. Cài đặt ở góc trên bên phải. Khi thay đổi giao diện, cập nhật bản tương tác trong `docs/mockups/index.html`, `docs/mockups/review.js` và xuất lại `docs/mockups/tong-quan.png` từ trang review.

- **Thẻ ngày** hiển thị thứ, ngày dương lớn, ngày âm kèm chữ “nhuận” khi cần, Can Chi và ngày lễ khi có dữ liệu. Chạm thẻ để xem chi tiết. Vuốt ngang chuyển tháng. Nút Hôm nay đặt lại ngày đang chọn.
- **Lịch tháng** bắt đầu tuần từ thứ Hai theo mặc định đề xuất. Ngày âm nhỏ dưới ngày dương. Hiển thị cả tháng âm ở mùng 1. Phân biệt hôm nay và ngày đang chọn. Đánh dấu Chủ nhật, ngày lễ và sau này là ngày có sự kiện. Hỗ trợ chọn nhanh tháng, năm và chặn điều hướng vượt miền.
- **Tiện ích** ưu tiên chuyển đổi hai chiều. Chỉ hiện lựa chọn nhuận khi hợp lệ. Bổ sung tra cứu ngày lễ, khoảng cách giữa hai ngày, cộng trừ ngày và đếm ngược Tết. Khi đúng mùng 1 Tết hiển thị “Hôm nay là Tết”.
- **Ngày lễ** lưu JSON cục bộ gồm mã, tên bản địa hóa, loại lịch, ngày, tháng, quy tắc nhuận. Phân biệt ngày lễ với lịch nghỉ bù được công bố theo năm.
- **Widget** 2×1 hiện hai ngày, 2×2 thêm thứ và Can Chi. Cập nhật khi đổi ngày, giờ, múi giờ và khi hệ thống yêu cầu làm mới. Kiểm tra độ trễ khi máy ngủ. Các cỡ 4×1, 4×2 và 4×4 thuộc phần mở rộng.
- **Tiết kiệm pin (M08).** Cả hai cỡ widget hiển thị giờ thiết bị ở định dạng 24 giờ. Ưu tiên đồng hồ do launcher hiển thị (TextClock trong RemoteViews). Tránh đánh thức ứng dụng mỗi phút bằng timer, alarm hoặc dịch vụ chạy liên tục. Chỉ tính lại phần lịch khi ngày UTC+7 hoặc dữ liệu liên quan thay đổi. Hủy tác vụ riêng của widget khi người dùng gỡ widget cuối cùng.
- **Xiaomi (MIUI/HyperOS).** Khi người dùng mở ứng dụng lần đầu trên thiết bị Xiaomi, Redmi hoặc POCO, đề nghị cho phép ứng dụng hoạt động nền. Nút mở cài đặt pin riêng của ứng dụng hướng dẫn chọn “Không hạn chế”; nếu phiên bản máy có mục “Tự khởi chạy”, hướng dẫn bật mục đó. Cho phép chọn “Để sau” và mở lại hướng dẫn từ Cài đặt. Nếu đường dẫn riêng của hãng không mở được, chuyển đến trang thông tin ứng dụng. Tên mục có thể khác theo phiên bản.
- **Nghiệm thu pin và chạy nền.** Trên Xiaomi thật, kiểm tra cả cấu hình mặc định và “Không hạn chế”. Khóa máy qua thời điểm đổi ngày UTC+7 rồi mở lại launcher, đối chiếu giờ/phút và ngày âm, ghi độ trễ, mẫu máy và phiên bản hệ điều hành. Kiểm tra lịch sử đánh thức ứng dụng khi màn hình tắt để phát hiện tác vụ lặp mỗi phút.

Màu sáng và tối đề xuất lần lượt là nền `#F8F9FB` / `#121212`, thẻ `#FFFFFF` / `#1E1E1E`, màu chính `#C0392B` / `#FF766B`, chữ chính `#18181B` / `#F4F4F5`. AMOLED dùng nền `#000000`. Kiểm tra tương phản, cỡ chữ lớn và nhãn đọc màn hình. Dùng thêm hình dạng hoặc nhãn để phân biệt trạng thái.

## 7. Giai đoạn 2 — Sự kiện cá nhân, 12 MD

| Phiên bản | Chức năng | MD |
|---|---|---:|
| v1.1 | F15–F17, F21–F23 · Room, tạo sửa xóa sự kiện âm hoặc dương, ngày giỗ, sinh nhật, ghi chú, tìm kiếm, đếm ngược | 4 |
| v1.2 | F18–F20 · Lặp tháng/năm, nhắc rằm, mùng một, thông báo trước 1, 3, 7 ngày hoặc tùy chọn | 5 |
| v1.3 | F24 · Export/import JSON và kiểm thử hồi quy | 3 |

### Mô hình Room dự kiến

| Bảng | Trường |
|---|---|
| events | id UUID, title, description, eventType, calendarType, day, month, year, isLeapMonth, repeatType, leapPolicy, missingDayPolicy, color, enabled, createdAt, updatedAt |
| reminders | id UUID, eventId FK, daysBefore, reminderTime, nextTriggerAt, enabled |
| notes | id UUID, solarDate ISO, content, createdAt, updatedAt |

Lưu ngày gốc theo loại lịch SOLAR hoặc LUNAR. repeatType nhận NONE, MONTHLY hoặc YEARLY. Lưu thời điểm tuyệt đối theo epoch milliseconds và giờ nhắc theo HH:mm. Lập chỉ mục cho eventId và nextTriggerAt. Kiểm thử migration để giữ dữ liệu.

### Quy tắc cần thể hiện rõ khi tạo sự kiện

- Cho người dùng chọn bỏ qua hoặc dùng ngày cuối tháng nếu ngày gốc không tồn tại, kể cả 29/02 dương. Giữ nguyên ngày gốc cho lần sau.
- Với năm có hai tháng cùng số, hỗ trợ tháng thường, chỉ tháng nhuận hoặc cả hai. Nếu chọn chỉ tháng nhuận, bỏ qua năm không có tháng nhuận tương ứng. Hiển thị trước các lần tiếp theo để người dùng kiểm tra.
- Tính từng lần diễn ra từ quy tắc gốc, sau đó trừ số ngày nhắc. Không cộng cố định 365 ngày. Mặc định đề xuất nhắc theo giờ Việt Nam và ghi rõ trên giao diện.
- Dùng AlarmManager cho lịch nhắc theo giờ phù hợp quyền thiết bị, WorkManager cho tác vụ đối soát có thể trì hoãn. Xử lý từ chối quyền và hiển thị trạng thái. Lập lại lịch khi khởi động máy, đổi giờ hoặc múi giờ, sửa hoặc xóa sự kiện. Không gửi trùng cùng một lần nhắc.
- JSON có schemaVersion. Kiểm tra phiên bản, UUID, ngày và khóa ngoại trước khi nhập. Cho xem trước xung đột, nhập trong transaction, lập lại lịch sau khi thành công. Test export → import và file hỏng không làm mất dữ liệu.

## 8. Các giai đoạn sau

**Giai đoạn 3, dự kiến 20 MD** gồm Wear OS 4 MD, mặt đồng hồ 3 MD, complication 2 MD, Google Calendar 3 MD, sao lưu đám mây 3 MD, widget nâng cao 2 MD và kiểm thử tích hợp 3 MD.

- F25–F27, v2.0 · Ưu tiên Samsung Galaxy Watch. Nếu có dự án đồng hồ sẵn, rà soát để tái sử dụng. Xác minh định dạng watch face và khả năng nhận complication trên phiên bản Wear OS mục tiêu trước khi chọn cách đóng gói. Kiểm tra cả khi ngắt kết nối điện thoại.
- F28–F29 · Đồng bộ và sao lưu là tùy chọn. Thiết kế xử lý xung đột và quyền truy cập trước khi bật.
- F30–F32 · iOS, chia sẻ sự kiện gia đình và tùy chỉnh theme cần ước lượng riêng.

**Giai đoạn 4 tùy chọn** gồm ngày hoàng đạo, hắc đạo, tuổi xung, hướng xuất hành, sao, trực, ngũ hành và văn khấn. Ghi rõ nguồn và quy ước dân gian cho từng chức năng.

Tổng ước lượng ba giai đoạn đầu là **57 MD**, tương đương 456 giờ. Chưa tính các hạng mục cần ước lượng riêng, thời gian học công nghệ và xét duyệt cửa hàng.

## 9. Lệnh kiểm tra và điều kiện bàn giao

Chạy từ thư mục gốc trên Linux sau khi có Gradle Wrapper. Dùng tên module thực tế nếu repo đã có cấu trúc khác.

```bash
java -version
./gradlew --version
./gradlew projects
./gradlew :core:calendar:test
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

Khi có thiết bị hoặc emulator, kiểm tra bằng `adb devices` rồi chạy `./gradlew :app:connectedDebugAndroidTest` nếu đã có bộ test thiết bị. Chạy thêm test của module tính năng đã thay đổi. CI chạy test lõi, unit test Android, lint và build debug khi có pull request.

Trước khi đánh dấu MVP hoàn thành, kiểm tra cài mới, mở lại sau khi đóng app, chế độ máy bay, chuyển ngày qua nửa đêm, đổi theme, tháng nhuận, hai đầu miền và widget trên launcher. Ghi đường dẫn APK thực tế, phiên bản thiết bị, số test đã chạy và các hạn chế. Nếu thiếu SDK hoặc thiết bị, ghi rõ phần chưa xác minh.

## 10. Bàn giao giữa các phiên AI

Cập nhật khối này sau mỗi phiên triển khai. Không đánh dấu đạt chỉ vì đã tạo file.

| Nội dung | Trạng thái ban đầu |
|---|---|
| Repo và nhánh | Khởi tạo tại E:\Code\AppLichAmDuong, thư mục ban đầu chỉ có AGENTS.md, chưa có Git |
| Mốc đã nghiệm thu | APK đã build và khởi động trên Xiaomi qua ADB. Đã triển khai ba tab Compose và icon launcher adaptive theo mockup. Màn Hôm nay dùng hai tranh WebP phủ nền, chọn theo theme sáng/tối thực tế. Build và lint đạt, chưa đối chiếu hai theme trực tiếp trên máy do màn hình khóa. |
| Mốc tiếp theo | Kiểm tra widget đồng hồ 2×1, 2×2 trên launcher và lời nhắc khi mở app trên Xiaomi; đã nối ngày âm cho Hôm nay và hai widget, sau M07 nối Can Chi |
| File hoặc module đã sửa | Gradle Wrapper, version catalog, :app, :core:calendar, workflow Android, README, bộ sinh bảng âm lịch, bảng 1899–2100, tra ngày dương và nhãn ngày âm cho widget |
| Lệnh kiểm thử và kết quả | Gradle 8.9, JDK 17.0.19, AGP 8.7.3, Kotlin 2.1.0, minSdk 26, compileSdk/targetSdk 35. :core:calendar:test đạt 4 test (gồm 73.414 ngày toàn miền và 4 ngày mẫu độc lập), :app:testDebugUnitTest trả NO-SOURCE, :app:lintDebug và :app:assembleDebug thành công. APK tại app/build/outputs/apk/debug/app-debug.apk |
| Nguồn đối chiếu lịch | Xem docs/ALGORITHM.md và lunar-reference.csv cho nguồn, cách tạo bảng và kết quả |
| Vấn đề còn mở | ADB nhận Xiaomi 23127PN0CG, Android 16. Cài cập nhật thành công; am start -W báo Status: ok (771 ms). Màn hình khóa che app khi kiểm tra. Chưa xác minh trực quan các tab, icon trên launcher hoặc workflow trên GitHub. |
| Việc đầu tiên cho phiên sau | Mở khóa Xiaomi, kiểm tra bố cục ba tab, icon trên launcher, luồng mở lần đầu, Để sau, mở lại cài đặt và thêm cả hai widget lên launcher |

Widget 2×1 và 2×2 đã có tùy chọn nền trong suốt và chữ đậm dùng chung, lưu ở Tiện ích → Cài đặt. Chế độ trong suốt dùng chữ trắng và bóng tối sát nét. Build, lint và test lõi thành công; APK cập nhật trên Xiaomi qua ADB, chưa xác minh độ tương phản trên hình nền launcher thực tế.

Bản kế tiếp thêm widget dọc 2×3, bố cục ngang cho 2×1, tùy chọn lót nền tối ngay sau chữ và hiệu ứng chuyển số ngày ở màn Hôm nay. Nút về hôm nay có vùng chạm cao tối thiểu 48 dp. Đã build APK debug, chạy lint và tác vụ test lõi thành công. Chưa cài bản này lên Xiaomi do danh sách thiết bị ADB trống. Khi kết nối lại, kiểm tra widget đang có sau nâng cấp, thêm 2×3 từ launcher và thử bật/tắt nền lót trên hình nền sáng.
Widget 2×1 hiện phủ toàn vùng nội dung launcher cấp; đồng hồ và hai dòng ngày chia cột theo tỉ lệ, chữ tự điều chỉnh kích thước. Build debug và lint đạt, cài cập nhật thành công trên Xiaomi. Chưa đo trực tiếp kích thước hiển thị qua cây truy cập launcher.
Widget 2×1 đã đổi sang ba dòng giờ, ngày dương và ngày âm có năm, căn trái cách mép trong 7 dp. Build debug, lint và cài cập nhật Xiaomi qua ADB đạt. Chưa xác minh trực quan trên launcher.
Ba cỡ widget có lựa chọn màu chữ Tự động, Đen, Trắng và nền lót tương phản theo màu chữ. Build debug, lint và tác vụ test lõi đạt. Cài cập nhật Xiaomi thành công qua ADB. Chưa kiểm tra trực quan từng màu trên launcher.
Theo yêu cầu mới, điều hướng gồm Lịch (ngày và tháng chung ngày chọn), Sự kiện (một ghi chú cục bộ mỗi ngày) và Tiện ích. Cài đặt ở thanh trên. Đã build debug, lint và kiểm tra tác vụ test lõi thành công. Xiaomi Android 16 cài cập nhật và mở MainActivity thành công (498 ms). Máy khóa nên còn kiểm tra thao tác vuốt và trạng thái giao diện trên máy thật.
Sự kiện chuyển sang Room 2.7.2 với nhập ghi chú cũ lúc tạo DB, thêm/sửa/xóa theo ID, chọn ngày âm hoặc dương, tìm kiếm, lọc và đánh dấu lịch tháng. Build, lint, 4 test lõi, 1 test nhập âm và kiểm tra SQL Room trên SQLite bộ nhớ đạt. Xiaomi cài APK chính thành công và mở app, từ chối APK kiểm thử (INSTALL_FAILED_USER_RESTRICTED), chưa chạy EventDaoTest trên máy và chưa xác minh nhập ghi chú thực tế. Lặp và nhắc lịch còn ở v1.2.
Tab Lịch tổng hợp có thẻ ngày, lưới tháng, thêm sự kiện theo ngày và tối đa 5 sự kiện sắp tới. Widget dùng OPEN_TODAY. Build, lint, 2 test app và tác vụ 4 test lõi đạt. Đã cài và mở trên Xiaomi Android 16, máy khóa nên chưa kiểm tra trực quan các thao tác.
Phương án C thay thế điều hướng ba tab ở mục 6. Lịch là màn chính, Đổi ngày và Tiện ích mở bảng dưới lưới, Xem tất cả mở quản lý sự kiện. Chạm sự kiện để xem, sửa hoặc xác nhận xóa. Build debug, lint và tác vụ test app/lõi đạt. Xiaomi Android 16 cài và khởi động lạnh thành công trong 810 ms. Chưa xác minh thao tác trên màn hình khóa.
Nhánh main đã có README hướng dẫn sử dụng và APK debug 0.1 tại apk/lich-am-duong-0.1-debug.apk. Đã chạy lại 6 test JVM, lint, assembleDebug và xác minh chữ ký v2 bằng apksigner. Chưa chạy lại test thiết bị trong lần đóng gói này.
Đã đồng bộ mockup phương án C với giao diện hiện tại và xuất PNG từ Chrome. Đã thử chọn ngày, thêm/sửa/xóa sự kiện mẫu, đổi âm sang dương, theme tối và màu chữ widget, kiểm tra chiều rộng 360 px. Bản mẫu chỉ minh họa tháng 12/2026. Không chạy Gradle trong phiên chỉnh tài liệu.
Đã thêm luồng một chiều mở biểu mẫu Google Calendar từ tạo/sửa, chi tiết và danh sách sự kiện. Người dùng xác nhận lưu bản sao, giờ UTC+7 hoặc cả ngày. Đã build, lint, 9 test JVM, cài APK và mở app trên Xiaomi Android 16. Kiểm tra resolve-activity với MIME vnd.android.cursor.dir/event thành công. Máy khóa nên chưa kiểm tra trực quan biểu mẫu Google. Mockup và README đã cập nhật.
Đã kiểm tra qua ADB trên Xiaomi, Google Calendar mở biểu mẫu có tên sự kiện mẫu và nút Lưu. Chưa xác nhận lưu sự kiện vào tài khoản. Đóng gói lại APK debug 0.1 kèm tích hợp Google Calendar, kiểm tra chữ ký, lint và chạy lại 9 test JVM thành công.

Đã thêm công tắc nhắc mùng 1 và rằm trong Cài đặt, mặc định tắt, từ 07:00 UTC+7 kể cả tháng nhuận. Đã cập nhật mockup và PNG. Gradle test app và lõi đạt 11 test (4 test lõi dùng kết quả đã lưu), lintDebug và assembleDebug đạt. APK tại app/build/outputs/apk/debug/app-debug.apk. ADB không có thiết bị và chưa có AVD để kiểm tra cấp quyền, nhận thông báo và khởi động lại trên Android.

Đã kiểm tra trên Xiaomi 23127PN0CG ngày 23/12/2026 (15/11 âm lịch). Bật công tắc và cấp quyền qua giao diện, Android ghi nhận thông báo ID 115 trên kênh lunar_days. Tắt công tắc đã hủy lịch chờ; bật lại đã lập lịch 07:00 ngày 08/01/2027 UTC+7. Kết thúc với công tắc bật. Chưa đo độ trễ khi máy ngủ.
