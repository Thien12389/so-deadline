# Sổ Deadline

## Ý tưởng
Trong quá trình học tập đại học, sinh viên thường phải theo dõi nhiều bài tập, báo cáo và đồ án cùng lúc ở nhiều môn khác nhau. **Sổ Deadline** ra đời như một cuốn sổ tay điện tử gọn nhẹ, hoạt động hoàn toàn **offline**, không cần đăng nhập hay kết nối Internet, giúp sinh viên nắm bắt nhanh hạn nộp gần nhất, ưu tiên đúng việc và hạn chế tối đa tình trạng trễ hạn.

## Chức năng chính
1. **Thêm bài tập mới**: Nhập tên bài tập (bắt buộc, có kiểm tra dữ liệu rỗng), môn học (tùy chọn), chọn ngày và giờ hạn nộp bằng **Material 3 DatePicker** và **TimePicker** (hỗ trợ cả đồng hồ xoay lẫn nhập phím), và chọn mức độ ưu tiên **Thấp / Vừa / Cao**.
2. **Sắp xếp & đếm ngược trực quan**: Danh sách tự động sắp xếp bài chưa xong theo hạn nộp gần nhất, hiển thị chính xác thời gian còn lại (hoặc thời gian đã quá hạn) và tự động làm mới định kỳ.
3. **Thao tác nhanh**: Đánh dấu hoàn thành / mở lại, chỉnh sửa thông tin bài tập, xóa bài tập có hộp thoại xác nhận (kèm nút **Hoàn tác** trên thanh thông báo).
4. **Bộ lọc thông minh**: Lọc nhanh theo **Tất cả / Chưa xong / Đã xong / Quá hạn**, có đếm số lượng từng nhóm.
5. **Thống kê đầu màn hình**: Hiển thị rõ số bài **Chưa xong**, số bài **Quá hạn** và thanh tiến độ hoàn thành.
6. **Cảnh báo trực quan bằng màu sắc**:
   - Thẻ **quá hạn**: viền đỏ nổi bật.
   - Thẻ **còn dưới 24 giờ**: viền cam cảnh báo.
   - Thẻ **đã hoàn thành**: chữ mờ và gạch ngang.
7. **Giao diện tiếng Việt, sáng & tối**: Hỗ trợ chế độ sáng / tối / theo hệ thống và nút chuyển đổi nhanh trên thanh tiêu đề.
8. **An toàn & bền vững**: Lưu trữ hoàn toàn offline bằng `SharedPreferences` (định dạng JSON thông qua `org.json` có sẵn trong Android SDK), không dùng Room hay thư viện bên ngoài. Giữ nguyên dữ liệu và trạng thái hộp thoại khi xoay màn hình; có màn hình trống kèm hướng dẫn thân thiện.

## Công nghệ sử dụng
- **Ngôn ngữ**: Kotlin
- **Giao diện**: Jetpack Compose & Material Design 3
- **Kiến trúc**: MVVM (`AndroidViewModel` + `StateFlow`)
- **Lưu trữ**: `SharedPreferences` (chuỗi JSON với `org.json`)
- **Yêu cầu hệ thống**: `minSdk 26` (Android 8.0+)
- **Offline 100%**: Không đăng nhập, không gọi API, không cần API key

## Cách biên dịch
### Cách 1: Bằng Android Studio
1. Mở **Android Studio** và chọn **Open** → trỏ đến thư mục gốc của dự án `Sổ Deadline`.
2. Đợi Gradle đồng bộ (Sync) hoàn tất.
3. Chọn thiết bị ảo (Emulator) hoặc điện thoại Android thật (Android 8.0 / API 26 trở lên).
4. Nhấn nút **Run** (`Shift + F10`) để biên dịch và chạy ứng dụng.

### Cách 2: Bằng dòng lệnh (Gradle)
```bash
# Kiểm tra và biên dịch bản Debug APK
./gradlew assembleDebug

# Chạy kiểm thử đơn vị (Unit Test)
./gradlew testDebugUnitTest
```
File APK sau khi biên dịch sẽ nằm tại: `app/build/outputs/apk/debug/app-debug.apk`.

## Tác giả
- **Họ và tên**: Lê Đỗ Hoàng Thiện
- **MSSV**: K234480106068
- **Lớp**: K59KTP
