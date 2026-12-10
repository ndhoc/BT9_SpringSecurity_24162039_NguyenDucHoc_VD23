# BT9 Spring Security

Mở project BT9 từ thư mục gốc có `pom.xml` trong Spring Tools. Cả ba ví dụ nằm trong project đã sao chép từ BT5. Các view của bài dùng Thymeleaf và lấy trực tiếp CSS, Bootstrap, ảnh, menu di động của BT5 trong `src/main/webapp`.

| Ví dụ | Spring profile | Địa chỉ |
| --- | --- | --- |
| 1 · Đăng nhập email | `vi-du-1` (mặc định) | http://localhost:8088/login |
| 2 · Custom login | `vi-du-2` | http://localhost:8089/login |
| 3 · OTP và quản lý | `vi-du-3` | http://localhost:8090/login |

Trong Spring Tools, chạy cùng ứng dụng Spring Boot và chọn profile ở **Run Configurations → Spring Boot App → Profile**. Cũng có thể chạy từ PowerShell trong thư mục BT9.

```powershell
mvn spring-boot:run
mvn spring-boot:run "-Dspring-boot.run.profiles=vi-du-2"
mvn spring-boot:run "-Dspring-boot.run.profiles=vi-du-3"
```

| Quyền | Tên đăng nhập cho Ví dụ 2 và 3 | Email | Mật khẩu demo |
| --- | --- | --- | --- |
| ADMIN | `admin` | `admin@example.test` | `AdminDemo123!` |
| USER | `user` | `user@example.test` | `UserDemo123!` |
| USER | `an` | `an@example.test` | `AnDemo123!` |
| USER | `binh` | `binh@example.test` | `BinhDemo123!` |
| USER | `chi` | `chi@example.test` | `ChiDemo123!` |

- **Ví dụ 1** dùng fragment Thymeleaf thông thường. Header hiển thị họ tên, email và vai trò. Chỉ ADMIN truy cập `/dashboard`.
- **Ví dụ 2** dùng Thymeleaf Layout Dialect và Spring Security Dialect. Header hiển thị họ tên và ảnh đại diện.
- **Ví dụ 3** thêm đăng ký và kích hoạt qua OTP, gửi lại OTP, đặt lại mật khẩu, quản lý người dùng và sản phẩm, tìm kiếm, phân trang, thống kê và upload ảnh. Tài khoản ADMIN vào `/admin/users`. Mỗi tài khoản quản lý sản phẩm của mình ở `/products`.

Các ví dụ dùng H2 mặc định để chạy ngay bằng Java 21. Dữ liệu demo được tạo lại khi khởi động. Trong cấu hình H2, OTP hiện trong Console. Profile `bt9` dùng luồng cũ của bản sao BT5.

## Danh mục sản phẩm BT5

Đường dẫn `/catalog` hiển thị tám sản phẩm đã lấy từ cơ sở dữ liệu BT5 lúc khôi phục. Danh mục có tìm kiếm, lọc theo nhóm và trang chi tiết. Ảnh lấy từ tài nguyên cục bộ của BT5. Trong Ví dụ 3, `/products` là trang quản lý sản phẩm của tài khoản đang đăng nhập.

## Chạy Ví dụ 3 với SQL Server, SMTP và Cloudinary

Tạo cơ sở dữ liệu SQL Server cho bài thực hành. Tạo `.env` trong thư mục BT9 và điền giá trị của mình.

```properties
DB_URL=jdbc:sqlserver://localhost:1433;databaseName=BT9;encrypt=true;trustServerCertificate=true
DB_USERNAME=
DB_PASSWORD=
MAIL_HOST=
MAIL_PORT=587
MAIL_USERNAME=
MAIL_PASSWORD=
MAIL_FROM=
CLOUDINARY_URL=
ADMIN_EMAIL=
ADMIN_PASSWORD=
```

Sau đó chạy profile `vi-du-3,sqlserver`.

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=vi-du-3,sqlserver"
```

Spring Security dùng session và mật khẩu BCrypt. Profile SQL Server tạo hai vai trò và tạo quản trị viên nếu có `ADMIN_EMAIL` và `ADMIN_PASSWORD`. Tên đăng nhập của quản trị viên này là `admin`. Không đưa `.env` lên Git.

### Thêm 5 tài khoản mẫu vào SQL Server

Sau khi profile `vi-du-3,sqlserver` đã tạo bảng, chọn database BT9 trong SSMS và chạy `database/bt9-users.sql`. Mật khẩu và email giống bảng tài khoản demo ở trên. Tài khoản quản trị mẫu trong file SQL dùng username `admin-demo`. Script giữ nguyên các tài khoản có email hoặc username trùng.

Các file `database/schema.sql` và `database/seed.sql` là schema và dữ liệu của bản sao BT5.

## Panel quản trị BT5

Chạy project BT9 với profile Spring Boot `bt9` và mở [Dashboard](http://localhost:8091/dashboard).
Đăng nhập bằng tài khoản ADMIN của cơ sở dữ liệu BT5. Tài khoản thực hành mặc định là `admin` / `123456`.

| Panel | Đường dẫn |
| --- | --- |
| Người dùng | `/admin/user` |
| Danh mục | `/admin/category` |
| Sản phẩm | `/admin/product/list` |
| Video | `/admin/video/list` |

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=bt9"
```

Profile này dùng dữ liệu SQL Server của BT5 và chạy ở cổng 8091. Profile `vi-du-3` dùng hệ thống tài khoản thực hành Spring Security. Hai profile có cookie phiên riêng.
