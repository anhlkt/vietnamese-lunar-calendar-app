# Lịch Việt Nam theo UTC+7

Ứng dụng tra bảng theo năm âm. Mỗi dòng CSV lưu ngày dương của mùng 1 Tết và độ dài các tháng liên tiếp. Số âm đánh dấu tháng nhuận lặp lại số tháng ngay trước. Bảng bắt đầu ở năm âm 1899 để bao phủ ngày dương 01/01/1900.

## Tạo lại bảng

Cài `astronomy-engine==2.1.19` vào môi trường Python riêng rồi chạy `python tools/generate_lunar_years.py`. Công cụ dùng Astronomy Engine của Don Cross theo giấy phép MIT để tính thời điểm sóc, đông chí và kinh độ Mặt Trời. APK chỉ mang theo bảng kết quả. [Astronomy Engine và giấy phép](https://github.com/cosinekitty/astronomy)

Ngày chứa sóc theo UTC+7 là ngày đầu tháng. Chuyển thời điểm sang ngày dân sự bằng cách cộng 7 giờ rồi lấy phần ngày. Tháng 11 chứa ngày đông chí. Nếu hai tháng 11 liên tiếp cách nhau 13 tháng, tháng nhuận là tháng đầu tiên sau tháng 11 không có trung khí. Công cụ so sánh cung kinh độ Mặt Trời tại hai đầu tháng lúc 0 giờ Việt Nam, mỗi cung bằng phần nguyên của kinh độ chia 30°. Toàn miền dùng cùng UTC+7 khi đối chiếu lịch sử. [Quy tắc lịch Việt Nam](https://www.informatik.uni-leipzig.de/~duc/amlich/calrules_en.html)

## Đối chiếu

Bốn ngày mẫu trong `core/calendar/src/test/resources/lunar-reference.csv` khớp cả ngày, tháng, năm và cờ nhuận. Gồm sóc gần nửa đêm dịp Tết 2007, đầu tháng 6 nhuận năm 2025, giao thừa và Tết năm 2026. Hai chiều chuyển đổi khớp trên 73.414 ngày dương liên tiếp. Độ chính xác thiên văn ngoài các ngày mẫu chưa được đối chiếu toàn miền với nguồn độc lập.
