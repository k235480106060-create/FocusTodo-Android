# FocusTodo – Ứng dụng Đếm ngược Pomodoro & Danh sách việc cần làm

Ứng dụng Android gọn nhẹ giúp quản lý thời gian tập trung theo phương pháp Pomodoro (25 phút tập trung / 5 phút nghỉ ngơi) kết hợp danh sách việc cần làm (To-do List), lưu trữ dữ liệu offline trên thiết bị.

## Thông tin tác giả
- **Họ và tên:** Nguyễn Văn Sang
- **Mã sinh viên:** K235480106060
- **Lớp:** K59KTP
- **Học phần:** Phát triển ứng dụng trên thiết bị di động (Android) · Mã TEE0419

## Chức năng chính
- **Đồng hồ Pomodoro:** Chuyển đổi linh hoạt giữa chế độ **Tập trung (25:00)** và **Nghỉ ngơi (05:00)**, hỗ trợ Bắt đầu / Tạm dừng / Tiếp tục / Đặt lại, thanh tiến trình trực quan và phát âm báo khi hết giờ.
- **Thống kê phiên tập trung:** Tự động đếm và lưu số phiên tập trung đã hoàn thành trong ngày.
- **Danh sách việc cần làm (To-do List):** Thêm công việc mới, đánh dấu hoàn thành (gạch ngang chữ), xóa công việc và hiển thị số việc đã xong trên tổng số việc.
- **Lưu trữ offline:** Toàn bộ công việc và số phiên trong ngày được lưu bằng `SharedPreferences` + JSON, không bị mất khi thoát ứng dụng.

## Công nghệ sử dụng
- **Ngôn ngữ:** Kotlin
- **Giao diện:** XML Views (`MaterialCardView`, `RecyclerView`, `ProgressBar`, Material Design 3)
- **Lưu trữ:** `SharedPreferences` & `org.json.JSONArray`
- **Biên dịch tự động:** Gradle 8.7 & GitHub Actions (`assembleDebug`)

## Hướng dẫn cài đặt & chạy thử
1. Vào tab **Actions** trên repo GitHub này, chọn lần chạy thành công mới nhất và tải về **FocusTodo-debug-apk** (hoặc clone repo về mở bằng Android Studio để Build APK).
2. Giải nén file `.zip` để lấy `app-debug.apk`, chép sang điện thoại Android và cài đặt để trải nghiệm.
