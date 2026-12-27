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

## 3. Chức năng chính
1. **Đồng hồ Pomodoro (`Pomodoro`):**
   - Hỗ trợ 3 chế độ: *Tập trung (25 phút)*, *Nghỉ ngắn (5 phút)*, *Nghỉ dài (15 phút)*.
   - Vòng tròn tiến độ trực quan, hỗ trợ **Bắt đầu / Tạm dừng / Đặt lại** và tự động cộng phiên hoàn thành vào thống kê.
2. **Quản lý bài tập & Deadline (`Nhiệm vụ`):**
   - Thêm nhanh nhiệm vụ mới kèm tên môn học.
   - Đánh dấu hoàn thành (checkbox gạch ngang) hoặc xóa nhiệm vụ.
3. **Thống kê học tập & Thông tin tác giả (`Thống kê`):**
   - Hiển thị tổng số phiên Pomodoro đã hoàn thành, tổng số phút tập trung và tiến độ hoàn thành bài tập trong ngày.

## 4. Công nghệ sử dụng
- **Ngôn ngữ:** Kotlin 1.9.24
- **Giao diện:** Jetpack Compose & Material Design 3
- **Hệ thống build:** Gradle 8.7 (Android Gradle Plugin 8.5.2, `compileSdk = 34`, `minSdk = 24`)
- **CI/CD tự động build APK:** GitHub Actions (`.github/workflows/build-apk.yml`)

## 5. Hướng dẫn biên dịch (Build APK)
### Cách 1: Bằng Android Studio
1. Clone repository về máy:
   ```bash
   git clone https://github.com/dg-phg/studyfocus-android-K235480106056.git
   ```
2. Mở thư mục dự án trong **Android Studio** và chờ Gradle Sync hoàn tất.
3. Chọn **Build → Build Bundle(s) / APK(s) → Build APK(s)** để xuất `app-debug.apk`, hoặc bấm **Run** để chạy trên điện thoại thật / Android Emulator.

### Cách 2: Tải APK tự động từ GitHub Actions
- Vào tab **Actions** trên repository này → chọn workflow **Build Android Debug APK** mới nhất → tải tệp `StudyFocus-debug-apk` ở mục **Artifacts** về cài trực tiếp lên điện thoại Android.

## 6. Nhật ký thực hiện
Xem chi tiết quá trình xây dựng prompt, sinh mã nguồn, biên dịch APK và chạy thử trong tệp [nhatky.md](nhatky.md).
