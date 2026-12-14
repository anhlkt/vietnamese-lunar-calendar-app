# Lịch Âm Dương Việt Nam

Khung Android Kotlin/Compose gồm ứng dụng `:app` và lõi Kotlin/JVM `:core:calendar`. Màn hình khởi động hiển thị ngày dương theo UTC+7.

## Chạy trên Windows

Cài JDK 17, Android SDK Platform 35 và đặt ANDROID_HOME tới thư mục SDK. Từ thư mục gốc chạy:

```powershell
.\gradlew.bat :core:calendar:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
.\gradlew.bat :app:installDebug
```

Lệnh cài đặt cần thiết bị hoặc emulator đang kết nối. APK debug nằm ở `app/build/outputs/apk/debug/app-debug.apk` sau khi build thành công.

## Phác thảo luồng MVP

- **Hôm nay** mở đầu bằng ngày dương lớn, bên dưới là ngày âm và Can Chi. Vuốt để đổi ngày.
- **Lịch tháng** dùng lưới bảy cột. Chọn ô ngày để xem chi tiết.
- **Tiện ích** mở bộ đổi ngày hai chiều và dẫn tới Cài đặt.

Ba mục dùng chung thanh điều hướng dưới. Lộ trình và tiêu chí nghiệm thu nằm trong AGENTS.md.
