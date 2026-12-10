# BT9 – Spring Security – Nguyễn Đức Học (24162039)

## Tài khoản test

| Vai trò | Username | Email | Mật khẩu |
| --- | --- | --- | --- |
| ADMIN | admin | admin@example.test | AdminDemo123! |
| USER | user | user@example.test | UserDemo123! |
| USER | an | an@example.test | AnDemo123! |
| USER | binh | binh@example.test | BinhDemo123! |
| USER | chi | chi@example.test | ChiDemo123! |

Ví dụ 1 đăng nhập bằng email. Ví dụ 2 và 3 đăng nhập bằng username hoặc email.

## Yêu cầu đã thực hiện

- **Ví dụ 1** – Đăng nhập bằng email từ bảng User và Role, phân quyền ADMIN và USER, hiển thị thông tin tài khoản trên header. Layout dùng fragment Thymeleaf thuần.
- **Ví dụ 2** – Đăng nhập bằng username hoặc email, hiển thị họ tên, ảnh đại diện và vai trò trên header. Giao diện dùng Thymeleaf Layout Dialect.
- **Ví dụ 3** – Đăng ký, xác nhận và gửi lại OTP, đặt lại mật khẩu và quản lý phiên đăng nhập. Quản lý người dùng và sản phẩm với các thao tác thêm, xem, sửa, xóa, tìm kiếm, phân trang và thống kê. Sử dụng SQL Server, MapStruct và Thymeleaf, có tích hợp SMTP và tải ảnh lên Cloudinary.
