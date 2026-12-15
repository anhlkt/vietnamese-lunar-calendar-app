# Lịch Âm Dương Việt Nam

Tra ngày âm, đổi ngày hai chiều và theo dõi sự kiện cá nhân trên Android. Ứng dụng hoạt động **offline**, lưu sự kiện trên thiết bị và dùng giờ Việt Nam (UTC+7) để xác định ngày lịch.

**[Tải APK 0.1 cho Android](https://github.com/anhlkt/vietnamese-lunar-calendar-app/raw/refs/heads/main/apk/lich-am-duong-0.1-debug.apk)** · Bản thử nghiệm debug · 9,45 MB · Android 8.0 trở lên

## Cài đặt

1. Mở liên kết tải APK trên điện thoại rồi mở tệp trong thư mục **Tải xuống**.
2. Nếu Android yêu cầu, cho phép trình duyệt hoặc trình quản lý tệp cài ứng dụng từ nguồn này.
3. Chọn **Cài đặt** hoặc **Cập nhật**, sau đó mở **Lịch Âm Dương**.

Nếu Android báo xung đột chữ ký, hãy giữ bản đã cài để bảo toàn sự kiện cá nhân. Gỡ ứng dụng có thể xóa dữ liệu cục bộ.

<details>
<summary>Kiểm tra tệp APK</summary>

- Tệp [lich-am-duong-0.1-debug.apk](apk/lich-am-duong-0.1-debug.apk)
- Mã ứng dụng `vn.lich.app`
- SHA-256 `41BEF56ABA1DC45CC162C99F58F226779E72CB7CEE2CFD70F1D008C9E070282B`

</details>

## Sử dụng

| Bạn muốn | Thao tác |
|---|---|
| Xem ngày âm | Chạm một ngày trong lưới tháng. Thẻ phía trên hiển thị thứ, ngày dương, ngày âm và Can Chi năm. Chạm thẻ để xem chi tiết. |
| Tra ngày khác | Vuốt ngang để chuyển tháng, chạm tiêu đề tháng để chọn ngày hoặc nhấn **Hôm nay** để quay lại. |
| Đổi âm ↔ dương | Chọn **Đổi ngày** dưới lưới tháng. Khi nhập ngày âm, chọn tháng nhuận nếu năm đó có hai tháng cùng số. |
| Tính ngày | Mở **Tiện ích** để tính khoảng cách giữa hai ngày hoặc cộng, trừ số ngày từ ngày đã chọn. |
| Thêm sự kiện | Chọn ngày rồi nhấn **+** ở mục **Sự kiện trong ngày**. Có thể nhập ngày âm hoặc dương, thêm ghi chú và phân loại sinh nhật, ngày giỗ hoặc sự kiện khác. |
| Quản lý sự kiện | Chạm sự kiện để sửa hoặc xóa. Chọn **Xem tất cả** cạnh **Sắp tới** để tìm theo tên, ghi chú hoặc lọc theo ngày. |
| Đổi giao diện | Chạm bánh răng ở góc trên bên phải để chọn sáng, tối hoặc theo hệ thống. |

Màn hình chính đếm ngược tối đa 5 sự kiện sắp tới. Phiên bản 0.1 lưu sự kiện theo từng lần. Lịch lặp và thông báo nhắc thuộc kế hoạch phát triển tiếp theo.

## Thêm sự kiện vào Google Calendar

Mở một sự kiện hoặc nhập tên và ngày trong biểu mẫu tạo sự kiện. Chọn **Thêm vào Google Calendar** → **Cả ngày** hoặc chọn giờ bắt đầu và kết thúc theo UTC+7. Nếu giờ kết thúc sớm hơn giờ bắt đầu, sự kiện kết thúc vào ngày hôm sau.

Nhấn **Mở Google Calendar**, kiểm tra tài khoản, ngày giờ, tên và ghi chú rồi nhấn **Lưu** trong Google Calendar. Cần cài và bật Google Calendar trên điện thoại. Ngày âm được chuyển sang ngày dương tương ứng cho một lần diễn ra. Mỗi lần xác nhận tạo một bản sao độc lập. Nếu muốn lưu cả trong Lịch Âm Dương, quay lại biểu mẫu và nhấn **Lưu**. Hai ứng dụng quản lý các lần sửa và xóa riêng.

## Widget màn hình chính

Nhấn giữ vùng trống trên màn hình chính → **Widget** → **Lịch Âm Dương**. Chọn cỡ **2×1**, **2×2** hoặc **2×3**. Chạm widget để mở lịch tại ngày hôm nay.

- Đồng hồ hiển thị giờ thiết bị theo định dạng 24 giờ. Ngày âm và dương dùng UTC+7, kể cả khi bạn ở múi giờ khác.
- Trong **Cài đặt → Widget màn hình chính**, chọn nền trong suốt, nền lót tương phản, chữ đậm và màu chữ tự động, đen hoặc trắng. Các cỡ widget dùng chung tùy chọn.
- Trên Xiaomi, Redmi hoặc POCO, nếu widget cập nhật chậm sau khi khóa máy, mở **Cho phép hoạt động nền** trong cài đặt ứng dụng để xem hướng dẫn.

## Phạm vi và kiểm chứng

Lõi lịch hỗ trợ ngày dương từ **01/01/1900 đến 31/12/2100**. Quy ước UTC+7 cố định có thể dẫn đến khác biệt khi so với lịch sử dụng múi giờ khác.

Kiểm thử chuyển đổi hai chiều bao phủ 73.414 ngày. Bốn ngày mẫu được đối chiếu độc lập, gồm thời điểm sóc gần nửa đêm, tháng nhuận, giao thừa và Tết. Xem [thuật toán](docs/ALGORITHM.md) và [dữ liệu đối chiếu](core/calendar/src/test/resources/lunar-reference.csv).

## Dành cho lập trình viên

Ứng dụng dùng Kotlin, Jetpack Compose, Material 3 và Room. Module `:core:calendar` chạy trên Kotlin/JVM. Module `:app` chứa giao diện, quản lý sự kiện và widget Android.

Cài JDK 17 và Android SDK Platform 35, đặt `ANDROID_HOME` trỏ tới SDK. Chạy tại thư mục gốc trên Windows với PowerShell.

```powershell
.\gradlew.bat :core:calendar:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

Trên Linux hoặc macOS, dùng `./gradlew` thay cho `.\gradlew.bat`. Gradle tạo APK tại `app/build/outputs/apk/debug/app-debug.apk`. Để cài bản tự build lên thiết bị thử nghiệm, kết nối ADB rồi chạy `.\gradlew.bat :app:installDebug`.
