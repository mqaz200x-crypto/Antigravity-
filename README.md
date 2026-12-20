# Registry Editor MAX VIP

Ứng dụng Kotlin native để quản lý cài đặt hệ thống Android. Android không có
registry như Windows; ứng dụng này đọc, ghi và xóa từng mục trong `Settings.System`.

## Tính năng

- Đọc cài đặt hệ thống theo khóa.
- Ghi giá trị sau khi được cấp quyền đặc biệt "Sửa đổi cài đặt hệ thống".
- Xóa cài đặt sau khi xác nhận rõ ràng.
- Lưu danh sách khóa vừa chỉnh sửa trên thiết bị để truy cập nhanh.
- Chỉ dùng `Activity` và widget có sẵn: không AppCompat, AndroidX, `javax`,
  thư viện runtime bên ngoài hoặc biểu thức lambda Kotlin.

Ứng dụng không truy cập `Settings.Secure`, `Settings.Global`, dữ liệu riêng tư
của ứng dụng khác hoặc cài đặt yêu cầu root. Phiên bản Android và nhà sản xuất
có thể từ chối một số khóa; ứng dụng sẽ thông báo khi thao tác thất bại. "MAX VIP"
chỉ là tên phiên bản, không có thu phí hay mở khóa tính năng.

## Build

Mở dự án bằng Android Studio với JDK 17, hoặc chạy:

```sh
./gradlew assembleDebug
```

Dự án nhắm tới Android 15 (API 35), hỗ trợ Android 6.0 (API 23) trở lên. Để
ghi hoặc xóa cài đặt, hãy cấp quyền "Sửa đổi cài đặt hệ thống" trong màn hình
cài đặt Android được ứng dụng mở ra.
