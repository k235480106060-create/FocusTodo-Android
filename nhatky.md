# Nhật ký thực hiện Bài tập số 2: Vibe coding ứng dụng Android với AI Studio

- **Sinh viên thực hiện:** Nguyễn Văn Sang
- **Mã sinh viên:** K235480106060
- **Lớp:** K59KTP
- **Học phần:** Phát triển ứng dụng trên thiết bị di động (Android) · Mã TEE0419
- **Tên sản phẩm:** FocusTodo – Ứng dụng Đếm ngược Pomodoro & Danh sách việc cần làm

---

## Bước 1. Xây dựng và tinh chỉnh prompt
- **Ý tưởng ban đầu:** Xây dựng ứng dụng Android gọn nhẹ kết hợp đồng hồ Pomodoro (25 phút tập trung / 5 phút nghỉ ngơi) và danh sách việc cần làm (To-do List), lưu trữ offline bằng `SharedPreferences` để tối ưu cho máy tính cấu hình yếu.
- **Quá trình trao đổi:** Trao đổi với AI để chốt kiến trúc Kotlin + XML Views, loại bỏ các thư viện nặng (Jetpack Compose, Room, Retrofit) nhằm giảm dung lượng bộ nhớ khi biên dịch.
- **Ảnh minh họa quá trình xây dựng prompt:**

![Xây dựng prompt](images/01-y-tuong-prompt.png)

## Bước 2. Sinh mã nguồn bằng Google AI Studio và đẩy lên GitHub
- Dán prompt đã tinh chỉnh vào Google AI Studio (`aistudio.google.com`) để sinh mã nguồn ứng dụng FocusTodo và file `README.md`.

![AI Studio sinh code](images/02-aistudio-sinh-code.png)

- Tạo repository GitHub ở chế độ Public và đưa toàn bộ mã nguồn, `README.md` lên GitHub.

![Push mã nguồn lên GitHub](images/03-push-github.png)

## Bước 3. Biên dịch ứng dụng ra file APK
- Sử dụng Gradle trên GitHub Actions (do máy tính cá nhân hạn chế RAM và dung lượng ổ cứng không cài đặt được Android Studio) để tự động biên dịch dự án và xuất ra file `app-debug.apk`. *(Hoặc mở trong Android Studio để Build APK).*

![Biên dịch APK thành công](images/04-android-studio-build.png)

## Bước 4. Chạy thử ứng dụng trên điện thoại
- Tải file `app-debug.apk` đã biên dịch về điện thoại Android, cài đặt và kiểm tra các chức năng: đếm ngược Pomodoro, chuyển chế độ Tập trung / Nghỉ ngơi, thêm/đánh dấu hoàn thành/xóa công việc và kiểm tra lưu dữ liệu khi mở lại app.

![Ứng dụng chạy trên điện thoại](images/05-app-chay-tren-dien-thoai.png)
