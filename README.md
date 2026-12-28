# StudyFocus — Ứng dụng Quản lý Học tập Pomodoro & Deadline (Android)

> Sản phẩm **Bài tập số 2: Vibe coding ứng dụng Android với AI Studio**  
> Học phần: Phát triển ứng dụng trên thiết bị di động (Android) · Mã HP: `TEE0419` · Lớp `59KMT`

## 1. Thông tin tác giả
- **Họ và tên:** Dương Thị Anh Phương
- **Mã sinh viên:** `K235480106056`
- **Lớp:** `K59KTP`
- **GitHub:** [@dg-phg](https://github.com/dg-phg)

## 2. Ý tưởng dự án
Sinh viên đại học thường gặp hai vấn đề lớn khi tự học: dễ mất tập trung do điện thoại và hay quên các deadline bài tập về nhà. **StudyFocus** kết hợp đồng hồ tập trung **Pomodoro** cùng danh sách **Nhiệm vụ / Deadline theo môn học** trong một ứng dụng Android gọn nhẹ, giao diện tiếng Việt trực quan theo chuẩn **Material Design 3**.

## 3. Chức năng chính (Phiên bản 2.0)
1. **Đồng hồ Pomodoro (`Pomodoro`):**
   - Hỗ trợ 3 chế độ màu sắc riêng: *Tập trung (25 phút)*, *Nghỉ ngắn (5 phút)*, *Nghỉ dài (15 phút)*.
   - Hiển thị nhiệm vụ ưu tiên đang làm, giữ sáng màn hình khi đang chạy, phát âm báo (`ToneGenerator`) + hộp thoại chúc mừng khi hoàn thành phiên và nút *Hoàn thành phiên ngay* để kiểm thử nhanh.
2. **Quản lý bài tập & Deadline (`Nhiệm vụ`):**
   - Thêm nhiệm vụ kèm **Môn học**, **Hạn nộp (Deadline)** và **Độ ưu tiên (Cao / Trung bình / Thấp)**.
   - Bộ lọc 3 chế độ (*Tất cả / Chưa xong / Đã xong*), đánh dấu hoàn thành (checkbox gạch ngang) và xóa nhiệm vụ.
3. **Thống kê học tập & Lưu trữ bền vững (`Thống kê`):**
   - Tự động lưu toàn bộ nhiệm vụ và thống kê vào **`SharedPreferences`** (tắt app mở lại không bị mất dữ liệu).
   - Thanh tiến độ hoàn thành bài tập theo `%`, nút đặt lại thống kê và thẻ Thông tin tác giả.
4. **Biểu tượng ứng dụng riêng (`Adaptive Icon`):** Thiết kế Vector Icon riêng của StudyFocus thay cho biểu tượng Android mặc định.

## 4. Công nghệ sử dụng
- **Ngôn ngữ:** Kotlin 1.9.24
- **Giao diện:** Jetpack Compose & Material Design 3
- **Hệ thống build:** Gradle 8.7 (Android Gradle Plugin 8.5.2, `compileSdk = 34`, `minSdk = 24`)
- **CI/CD tự động build APK:** GitHub Actions (`.github/workflows/build-apk.yml`)

## 5. Hướng dẫn biên dịch (Build APK)
### Cách 1: Bằng Android Studio
1. Clone repository về máy:
   ```bash
   git clone https://github.com/dg-phg/studyfocus-android-K235480106056
   ```
2. Mở thư mục dự án trong **Android Studio** và chờ Gradle Sync hoàn tất.
3. Chọn **Build → Build Bundle(s) / APK(s) → Build APK(s)** để xuất `app-debug.apk`, hoặc bấm **Run** để chạy trên điện thoại thật / Android Emulator.

### Cách 2: Tải APK tự động từ GitHub Actions
- Vào tab **Actions** trên repository này → chọn workflow **Build Android Debug APK** mới nhất → tải tệp `StudyFocus-debug-apk` ở mục **Artifacts** về cài trực tiếp lên điện thoại Android.

## 6. Nhật ký thực hiện
Xem chi tiết quá trình xây dựng prompt, sinh mã nguồn, biên dịch APK và chạy thử trong tệp [nhatky.md](nhatky.md).
