# Nhật ký thực hiện — Bài tập số 2: Vibe coding ứng dụng Android StudyFocus

- **Tác giả:** Dương Thị Anh Phương — MSSV: `K235480106056` — Lớp: `K59KTP`
- **Tên sản phẩm:** **StudyFocus** (Ứng dụng Pomodoro & Quản lý Deadline học tập cho sinh viên)
- **Repository:** https://github.com/dg-phg/studyfocus-android-K235480106056

---

## Bước 1. Xây dựng ý tưởng & tinh chỉnh Prompt

### 1.1. Ý tưởng ban đầu và yêu cầu đặt ra
Tôi muốn xây dựng một ứng dụng Android đơn giản, hữu ích cho sinh viên chạy deadline môn học:
- Giao diện hiện đại theo chuẩn **Material Design 3**, hoàn toàn bằng tiếng Việt.
- Có 3 màn hình chuyển qua lại bằng thanh điều hướng dưới cùng (*Bottom Navigation*):
  1. **Pomodoro:** Đếm ngược 25 phút tập trung / 5 phút nghỉ ngắn / 15 phút nghỉ dài, có vòng tròn tiến độ trực quan.
  2. **Nhiệm vụ:** Thêm bài tập mới kèm môn học, tick hoàn thành, xóa nhiệm vụ.
  3. **Thống kê:** Đếm số phiên Pomodoro đã xong, tổng phút tập trung, tỷ lệ bài tập hoàn thành và thông tin tác giả.

### 1.2. Quá trình trao đổi với AI & Prompt cuối cùng dùng cho Google AI Studio
Qua trao đổi tinh chỉnh yêu cầu về phiên bản Gradle/Compose để dễ biên dịch trên Android Studio (`compileSdk = 34`, `minSdk = 24`, Kotlin + Jetpack Compose), tôi chốt được **Prompt hoàn chỉnh**:

```text
Hãy đóng vai lập trình viên Android chuyên nghiệp. Tạo một dự án Android hoàn chỉnh sử dụng Kotlin và Jetpack Compose (Material 3) có tên "StudyFocus" (package com.dgphg.studyfocus, compileSdk 34, minSdk 24).

Ứng dụng gồm 3 tab BottomNavigation bằng tiếng Việt:
1. Tab "Pomodoro": Đồng hồ đếm ngược 3 chế độ (Tập trung 25p, Nghỉ ngắn 5p, Nghỉ dài 15p), vẽ vòng tròn tiến độ bằng Canvas, nút Bắt đầu/Tạm dừng và Đặt lại. Khi kết thúc 1 phiên Tập trung thì tự cộng vào bộ đếm thống kê.
2. Tab "Nhiệm vụ": Form nhập tên công việc + môn học, nút Thêm nhiệm vụ, danh sách LazyColumn có Checkbox đánh dấu hoàn thành (gạch ngang chữ) và nút Xóa.
3. Tab "Thống kê": Thẻ thống kê số phiên Pomodoro, tổng phút tập trung, số bài tập đã xong / tổng số, và thẻ Thông tin tác giả (Dương Thị Anh Phương - MSSV K235480106056 - Lớp K59KTP).

Yêu cầu xuất đầy đủ: settings.gradle.kts, build.gradle.kts, app/build.gradle.kts, AndroidManifest.xml, MainActivity.kt, resources và file README.md giới thiệu dự án.
```

![Quá trình xây dựng ý tưởng và tinh chỉnh prompt](images/01-y-tuong-prompt.png)

---

## Bước 2. Sinh mã nguồn với AI Studio & đẩy lên GitHub

1. Dán prompt hoàn chỉnh vào công cụ AI / Google AI Studio để sinh toàn bộ cấu trúc dự án Android (`settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`, `AndroidManifest.xml`, `MainActivity.kt`, `README.md`).
2. Kiểm tra lại cú pháp Kotlin/Compose, cấu hình `compileSdk = 34`, `JavaVersion.VERSION_17`, `kotlinCompilerExtensionVersion = "1.5.14"` tương thích với Kotlin `1.9.24`.
3. Khởi tạo kho Git cục bộ và đẩy mã nguồn lên kho Public trên GitHub:
   ```bash
   git init
   git branch -M main
   git add .
   git commit -m "feat: initial StudyFocus Android app with Pomodoro and Task Manager"
   git remote add origin https://github.com/dg-phg/studyfocus-android-K235480106056.git
   git push -u origin main
   ```

![Sinh mã nguồn và cấu trúc dự án Android](images/02-aistudio-sinh-code.png)

![Đẩy mã nguồn dự án lên GitHub](images/03-push-github.png)

---

## Bước 3. Biên dịch ứng dụng ra tệp APK

1. Dự án được thiết lập chuẩn **Android Studio Gradle** để có thể pull về Android Studio và chọn **Build → Build APK(s)**.
2. Đồng thời, tôi cấu hình thêm **GitHub Actions (`.github/workflows/build-apk.yml`)** sử dụng JDK 17 và Gradle 8.7 để tự động biên dịch lệnh `gradle assembleDebug` mỗi khi có commit mới trên nhánh `main` và xuất ra tệp cài đặt `app-debug.apk` (Artifact `StudyFocus-debug-apk`).

![Biên dịch thành công tệp app-debug.apk](images/04-android-studio-build.png)

---

## Bước 4. Chạy thử ứng dụng trên thiết bị Android

1. Tải tệp `app-debug.apk` vừa biên dịch về điện thoại Android (hoặc kéo thả vào Android Emulator).
2. Cài đặt và kiểm thử đầy đủ 3 màn hình:
   - **Tab Pomodoro:** Chuyển đổi mượt giữa 25p / 5p / 15p, bấm **Bắt đầu** đồng hồ đếm ngược từng giây và vòng tròn tiến độ thu hẹp tương ứng, bấm **Tạm dừng** / **Đặt lại** hoạt động chính xác.
   - **Tab Nhiệm vụ:** Thêm mới bài tập hiển thị ngay đầu danh sách, tick Checkbox gạch ngang tiêu đề và cập nhật số lượng hoàn thành, bấm biểu tượng thùng rác xóa đúng mục.
   - **Tab Thống kê:** Hiển thị chính xác số nhiệm vụ đã hoàn thành, số phiên Pomodoro và thông tin tác giả *Dương Thị Anh Phương — K235480106056*.

![Ứng dụng StudyFocus chạy trên điện thoại Android](images/05-app-chay-tren-dien-thoai.png)
