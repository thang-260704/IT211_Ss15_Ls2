# IT211_Ss15_Ls2 - Phân tích SecurityFilterChain cho REST API và CSRF

## 1. Bối cảnh bài toán

Ứng dụng cần xây dựng Backend REST API cho client di động. Các API xác thực như `/api/auth/register` và `/api/auth/login` phải được truy cập công khai để người dùng có thể đăng ký và đăng nhập. Tuy nhiên, các API nghiệp vụ khác như `/api/customers`, `/api/tickets` cần được bảo vệ và chỉ cho phép người dùng đã xác thực truy cập.

Cấu hình mặc định của Spring Security thường phù hợp hơn với ứng dụng web truyền thống có form login, session và cookie. Trong khi đó, REST API cho mobile thường sử dụng token, hoạt động theo hướng stateless và không phụ thuộc vào session.

---

## 2. Sự khác biệt giữa CSRF trong web truyền thống và REST API

CSRF là kiểu tấn công lợi dụng việc trình duyệt tự động gửi cookie/session của người dùng đến server. Trong ứng dụng web truyền thống, người dùng đăng nhập và server lưu session. Trình duyệt giữ cookie session và tự động gửi cookie này trong các request tiếp theo. Vì vậy, nếu người dùng truy cập một trang độc hại, trang đó có thể gửi request giả mạo đến hệ thống đang đăng nhập. Đây là lý do Spring Security bật CSRF protection mặc định cho các ứng dụng web dùng session.

Ngược lại, REST API cho mobile thường không dùng session cookie. Client thường gửi token qua HTTP Header, ví dụ `Authorization: Bearer token` hoặc dùng Basic Auth trong bài thực hành. Vì token không được trình duyệt tự động gắn vào request giống cookie, nguy cơ CSRF thấp hơn nhiều. Do đó, với REST API stateless, việc disable CSRF là cách cấu hình thường gặp và hợp lý.

---

## 3. Vì sao không nên vô hiệu hóa CSRF một cách mù quáng?

Việc tắt CSRF không phải lúc nào cũng đúng. Nếu ứng dụng là web truyền thống, dùng form login, session và cookie, việc disable CSRF có thể tạo ra lỗ hổng bảo mật nghiêm trọng. Khi đó, kẻ tấn công có thể lợi dụng trình duyệt của người dùng đã đăng nhập để gửi request thay đổi dữ liệu như đổi mật khẩu, tạo đơn hàng hoặc xóa thông tin.

Vì vậy, chỉ nên tắt CSRF khi hiểu rõ ứng dụng đang hoạt động theo mô hình REST API stateless, không phụ thuộc vào cookie/session truyền thống. Nếu hệ thống vừa có web truyền thống vừa có REST API, cần cấu hình CSRF cẩn thận theo từng nhóm endpoint thay vì tắt toàn bộ.

---

## 4. Cấu hình SecurityFilterChain trong bài

Cấu hình sử dụng:

```java
.csrf(csrf -> csrf.disable())
```

Dòng này tắt CSRF để phù hợp với REST API stateless.

```java
.sessionManagement(session -> session
    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
)
```

Dòng này yêu cầu Spring Security không tạo và không lưu session phía server. Mỗi request cần tự mang thông tin xác thực.

```java
.requestMatchers("/api/auth/register", "/api/auth/login").permitAll()
```

Hai endpoint đăng ký và đăng nhập được truy cập công khai, không cần xác thực.

```java
.requestMatchers("/api/**").authenticated()
```

Tất cả endpoint còn lại bắt đầu bằng `/api/**` đều yêu cầu xác thực.

```java
.formLogin(form -> form.disable())
```

Tắt form login mặc định vì REST API không cần giao diện đăng nhập HTML.

```java
.httpBasic(Customizer.withDefaults())
```

Trong bài thực hành, Basic Auth được dùng để kiểm tra nhanh trên Postman. Với hệ thống thực tế, phần này thường được thay bằng JWT token.

---

## 5. Kết quả mong đợi

| Request                   | Trạng thái                  | Kết quả          |
| ------------------------- | --------------------------- | ---------------- |
| POST `/api/auth/register` | Không đăng nhập             | Truy cập được    |
| POST `/api/auth/login`    | Không đăng nhập             | Truy cập được    |
| GET `/api/customers`      | Không đăng nhập             | 401 Unauthorized |
| POST `/api/tickets`       | Không đăng nhập             | 401 Unauthorized |
| GET `/api/customers`      | Có Basic Auth user/password | Truy cập được    |
| POST `/api/tickets`       | Có Basic Auth user/password | Truy cập được    |

---

## 6. Kết luận

Bài này giúp tùy chỉnh Spring Security cho REST API thay vì dùng cấu hình mặc định của web truyền thống. Việc tắt form login, cấu hình stateless session, permit các endpoint auth và bắt xác thực với `/api/**` giúp hệ thống phù hợp hơn với client mobile/API. CSRF được disable trong trường hợp này là hợp lý vì API không dùng session cookie truyền thống.
