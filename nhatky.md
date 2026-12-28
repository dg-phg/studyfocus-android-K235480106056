# Nhật ký thực hiện — Bài tập số 2: Vibe coding ứng dụng Android StudyFocus

- **Tác giả:** Dương Thị Anh Phương — MSSV: `K235480106056` — Lớp: `K59KTP`
- **Tên sản phẩm:** **StudyFocus v2.0** (Ứng dụng Pomodoro & Quản lý Deadline học tập cho sinh viên)
- **Repository:** https://github.com/dg-phg/studyfocus-android-K235480106056

---

## Bước 1. Xây dựng ý tưởng & tinh chỉnh Prompt

### 1.1. Ý tưởng ban đầu và yêu cầu đặt ra
Tôi muốn xây dựng một ứng dụng Android gọn nhẹ, thiết thực cho sinh viên quản lý thời gian tự học và theo dõi hạn nộp bài tập:
- Giao diện hiện đại theo chuẩn **Material Design 3**, hoàn toàn bằng tiếng Việt, có biểu tượng ứng dụng (**Adaptive Icon**) riêng.
- Gồm 3 màn hình chuyển đổi qua thanh điều hướng dưới cùng (*Bottom Navigation*):
  1. **Pomodoro:** Đếm ngược 3 chế độ (*Tập trung 25p* màu xanh dương, *Nghỉ ngắn 5p* màu xanh ngọc, *Nghỉ dài 15p* màu tím), vòng tròn tiến độ trực quan, giữ sáng màn hình, âm báo + hộp thoại thông báo khi hết phiên.
  2. **Nhiệm vụ:** Thêm bài tập mới kèm môn học, **hạn nộp (Deadline)** và **độ ưu tiên (Cao / Trung bình / Thấp)**; bộ lọc 3 chế độ (*Tất cả / Chưa xong / Đã xong*), đánh dấu hoàn thành (gạch ngang) và xóa.
  3. **Thống kê:** Thống kê số phiên Pomodoro, tổng phút tập trung, thanh tiến độ `%` hoàn thành nhiệm vụ, lưu trữ dữ liệu bền vững bằng `SharedPreferences` và hiển thị thông tin tác giả.

### 1.2. Quá trình trao đổi với AI & Prompt cuối cùng dùng cho Google AI Studio
Qua quá trình trao đổi tinh chỉnh cấu hình Gradle (`compileSdk = 34`, `minSdk = 24`, Kotlin + Jetpack Compose) và nâng cấp từ phiên bản v1.0 lên v2.0 (bổ sung `SharedPreferences`, Deadline, mức ưu tiên, bộ lọc, âm báo và App Icon riêng), prompt hoàn chỉnh sử dụng là:

```text
Hãy đóng vai lập trình viên Android chuyên nghiệp. Tạo dự án Android hoàn chỉnh sử dụng Kotlin và Jetpack Compose (Material 3) mang tên "StudyFocus" (package com.dgphg.studyfocus, compileSdk 34, minSdk 24, versionName 2.0).

Ứng dụng gồm 3 tab BottomNavigation bằng tiếng Việt và tự động lưu dữ liệu bền vững bằng SharedPreferences:
1. Tab "Pomodoro": Đồng hồ đếm ngược 3 chế độ (Tập trung 25p, Nghỉ ngắn 5p, Nghỉ dài 15p) với màu chủ đạo riêng, hiển thị nhiệm vụ ưu tiên đang làm, vẽ vòng tròn tiến độ bằng Canvas, nút Bắt đầu/Tạm dừng, Đặt lại và Hoàn thành phiên ngay. Giữ sáng màn hình khi đang chạy, phát âm báo (ToneGenerator) và hiện hộp thoại chúc mừng khi kết thúc phiên.
2. Tab "Nhiệm vụ": Form nhập Tên công việc, Môn học, Hạn nộp (Deadline), chọn Độ ưu tiên (Cao/Trung bình/Thấp), nút Thêm; thanh lọc 3 chế độ (Tất cả / Chưa xong / Đã xong); danh sách LazyColumn có Checkbox gạch ngang, nhãn màu độ ưu tiên, biểu tượng ngày hạn nộp và nút Xóa.
3. Tab "Thống kê": Thẻ số phiên Pomodoro, tổng phút tập trung, thanh tiến độ phần trăm hoàn thành bài tập (LinearProgressIndicator), nút Đặt lại thống kê có xác nhận, và thẻ Thông tin tác giả (Dương Thị Anh Phương - MSSV K235480106056 - Lớp K59KTP).

Yêu cầu xuất đầy đủ: settings.gradle.kts, build.gradle.kts, app/build.gradle.kts, AndroidManifest.xml, Vector Adaptive Icon riêng, MainActivity.kt và README.md.
```

<img src="images/01-y-tuong-prompt.png" width="650" alt="Xây dựng ý tưởng và tinh chỉnh prompt">

---

## Bước 2. Sinh mã nguồn với AI Studio & đẩy lên GitHub

1. Dán prompt đã tinh chỉnh vào công cụ AI / Google AI Studio để sinh toàn bộ cấu trúc dự án Android (`settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`, `AndroidManifest.xml`, Vector Icon, `MainActivity.kt`, `README.md`).
2. Kiểm tra tương thích phiên bản Kotlin `1.9.24`, Compose BOM `2024.06.00`, Java `17`, thêm Gradle Wrapper (`gradlew`) và GitHub Actions tự động biên dịch APK.
3. Khởi tạo kho Git cục bộ, commit mã nguồn và đẩy lên kho Public trên GitHub:
   ```bash
   git add .
   git commit -m "feat: upgrade StudyFocus to v2.0 (persistence, deadlines, priorities, sound alert, custom icon)"
   git push origin main
   ```

<img src="images/02-aistudio-sinh-code.png" width="650" alt="Cấu trúc mã nguồn dự án Android">

<img src="images/03-push-github.png" width="650" alt="Đẩy mã nguồn lên GitHub">

---

## Bước 3. Mở dự án trên Android Studio & Biên dịch tệp APK

1. Mở dự án trong **Android Studio** (thiết lập Android SDK `API 34`, `build-tools 34.0.0`, `JDK 17`).
2. Thực hiện biên dịch ra tệp cài đặt Android (`app-debug.apk`, dung lượng `14.85 MB`) thành công với kết quả `BUILD SUCCESSFUL`:

<img src="images/04-android-studio-build.jpg" width="700" alt="Mở dự án StudyFocus trên Android Studio">

---

## Bước 4. Cài đặt và chạy thực tế trên điện thoại Android thật

Chuyển tệp `StudyFocus-K235480106056.apk` sang điện thoại Android thật, cài đặt thành công và kiểm thử toàn bộ 3 màn hình cùng các tính năng của phiên bản **v2.0**:

### 4.1. Tab Pomodoro — 3 chế độ màu sắc & Hộp thoại thông báo hết phiên
- Chế độ **Tập trung (25p)**, **Nghỉ ngắn (5p)**, **Nghỉ dài (15p)** hiển thị rõ ràng, tự động cập nhật màu sắc và hiện hộp thoại thông báo khi kết thúc phiên.

<p>
  <img src="images/05-app-pomodoro-tap-trung.jpg" width="210" alt="Pomodoro Tập trung 25p">
  <img src="images/06-app-pomodoro-nghi-ngan.jpg" width="210" alt="Pomodoro Nghỉ ngắn 5p">
  <img src="images/07-app-pomodoro-nghi-dai.jpg" width="210" alt="Pomodoro Nghỉ dài 15p">
  <img src="images/08-app-pomodoro-thong-bao.jpg" width="210" alt="Thông báo kết thúc phiên">
</p>

### 4.2. Tab Nhiệm vụ — Thêm Deadline, Độ ưu tiên & Bộ lọc 3 chế độ
- Hiển thị đầy đủ bộ lọc **Tất cả**, **Chưa xong**, **Đã xong** kèm nhãn màu độ ưu tiên (*Cao*, *Trung bình*, *Thấp*), hạn nộp và gạch ngang nhiệm vụ đã hoàn thành. Dữ liệu được giữ nguyên sau khi tắt mở lại ứng dụng.

<p>
  <img src="images/09-app-nhiem-vu-tat-ca.jpg" width="250" alt="Nhiệm vụ - Tất cả">
  <img src="images/10-app-nhiem-vu-chua-xong.jpg" width="250" alt="Nhiệm vụ - Chưa xong">
  <img src="images/11-app-nhiem-vu-da-xong.jpg" width="250" alt="Nhiệm vụ - Đã xong">
</p>

### 4.3. Tab Thống kê — Tiến độ học tập & Thông tin tác giả
- Hiển thị chính xác số phiên Pomodoro đã hoàn thành (`1`), tổng phút tập trung (`25 phút`), thanh tiến độ nhiệm vụ (`1/4 — 25%`) và thông tin tác giả (*Dương Thị Anh Phương — MSSV: K235480106056 — Lớp: K59KTP*).

<p>
  <img src="images/12-app-thong-ke-tac-gia.jpg" width="280" alt="Tab Thống kê và Thông tin tác giả">
</p>
