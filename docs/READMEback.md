# Tài liệu dự án IT Job Portal (Backend & Triển khai)

## 1. Giới thiệu tổng quan

**IT Job Portal** là nền tảng tuyển dụng việc làm ngành Công nghệ Thông tin tập trung vào nhóm ứng viên mới vào nghề (**Intern, Fresher, Junior**), hỗ trợ kết nối ba vai trò:

- **Ứng viên (`ROLE_CANDIDATE`):** Quản lý hồ sơ năng lực, kỹ năng, trạng thái sẵn sàng nhận việc (`isOpenToWork`), danh sách dự án cá nhân kèm liên kết mã nguồn/demo, tìm kiếm/lọc tin tuyển dụng và nộp CV PDF.
- **Nhà tuyển dụng (`ROLE_EMPLOYER`):** Tạo hồ sơ công ty, gửi yêu cầu xác thực doanh nghiệp kèm giấy phép kinh doanh, nạp điểm thanh toán trực tuyến qua Stripe, đăng/đóng tin tuyển dụng, duyệt CV và mở khóa hồ sơ ứng viên.
- **Quản trị viên (`ROLE_ADMIN`):** Duyệt/từ chối xác thực công ty, kiểm duyệt tin tuyển dụng và chuẩn hóa kỹ năng mới, quản lý gói điểm thanh toán, lịch sử giao dịch, kỹ năng, người dùng và nội dung Blog.

### Công nghệ chính
- **Backend:** Java 21, Spring Boot 4.0.6 (WebMVC, Spring Security + OAuth2 Resource Server JWT `HS512`, Spring Data JPA/Hibernate, Validation, WebSocket STOMP + SockJS, Spring Mail)
- **Frontend:** ReactJS SPA (triển khai trên **Vercel**: `https://it-job-portal-front-end.vercel.app`)
- **Cơ sở dữ liệu:** MySQL 8 (triển khai trên **Aiven Cloud**, kết nối TLS `sslMode=REQUIRED`)
- **Dịch vụ tích hợp:** Cloudinary (lưu CV PDF & hình ảnh), Stripe (Checkout & Webhook), Brevo HTTPS API / Gmail SMTP (gửi email)
- **CI/CD & Triển khai Backend:** GitHub Actions (`.github/workflows/ci-cd.yml`), Docker (`eclipse-temurin:21-jre-alpine`) trên **Render** (`https://it-job-portal-t3f6.onrender.com`)

> Tài liệu liên quan trong thư mục `docs/`:
> - Đặc tả Use Cases & Yêu cầu phi chức năng: [use-cases.MD](./use-cases.MD)
> - Từ điển dữ liệu MySQL: [tudiendulieu.MD](./tudiendulieu.MD)
> - Sơ đồ triển khai chi tiết: [trienkhai.MD](./trienkhai.MD)
> - Bảng phân công & danh mục tác vụ: [LIST_TASK.MD](./LIST_TASK.MD)

---

## 2. Hướng dẫn cài đặt và chạy dự án

### 2.1. Yêu cầu môi trường (Local)
- **JDK 21** (bắt buộc theo `<java.version>21</java.version>` trong `itjobportal/pom.xml`)
- **MySQL 8+** (cục bộ hoặc Aiven Managed MySQL)
- **Git**, và tùy chọn **Docker** nếu muốn build/chạy container cục bộ

### 2.2. Cấu hình biến môi trường (`.env`)
Tạo hoặc cấu hình các biến môi trường sau (tuyệt đối **không** commit tệp `.env` lên Git):

```env
# Server & URLs
PORT=5454
FRONTEND_URL=http://localhost:3000
APP_BACKEND_URL=http://localhost:5454

# Database MySQL (Aiven hoặc local)
DB_HOST=your-mysql-host
DB_PORT=3306
DB_NAME=defaultdb
DB_USERNAME=your-db-username
DB_PASSWORD=your-db-password

# Bảo mật JWT (chuỗi bí mật đủ dài cho HS512)
SECRETKEY=your-hs512-secret-key

# Email (SMTP Gmail cho local; bổ sung BREVO_API_KEY khi chạy trên Render)
GMAIL_USERNAME=your-email@gmail.com
GMAIL_PASSWORD=your-gmail-app-password
GMAIL_FROM_EMAIL=your-email@gmail.com
BREVO_API_KEY=

# Cloudinary
CLOUD_NAME=your-cloudinary-cloud-name
API_KEY=your-cloudinary-api-key
API_SECRET=your-cloudinary-api-secret

# Stripe
STRIPE_SECRET_KEY=sk_test_...
STRIPE_WEBHOOK=whsec_...
```

> **Lưu ý khi dùng Aiven MySQL:** Aiven mặc định bật `mysql.sql_require_primary_key = Enabled`. Để Hibernate `ddl-auto=update` tạo được 5 bảng phụ (`tbl_company_verification_files`, `tbl_profile_skills`, `job_skill`, `tbl_job_other_skills`, `tbl_project_links`), cần tạm tắt `mysql.sql_require_primary_key` trong *Aiven Console → Service settings → Advanced configuration* (hoặc bổ sung khóa chính cho các bảng phụ).

### 2.3. Chạy ứng dụng & kiểm thử cục bộ

Di chuyển vào thư mục mã nguồn backend `itjobportal/`:

```powershell
cd itjobportal

# Kiểm tra cấu hình và biên dịch
.\mvnw.cmd validate test-compile

# Chạy unit test
.\mvnw.cmd test

# Khởi chạy máy chủ Backend (mặc định tại http://localhost:5454/api/v1.0)
.\mvnw.cmd spring-boot:run
```

Hoặc đóng gói & chạy bằng Docker:

```powershell
docker build -t itjobportal-backend ./itjobportal
docker run -p 5454:5454 --env-file ./itjobportal/.env itjobportal-backend
```

### 2.4. Cấu hình triển khai Cloud (Vercel + Render + Aiven + GitHub Actions)
1. **Aiven MySQL:** Tạo database, tắt `mysql.sql_require_primary_key` (nếu dùng schema hiện tại) và lấy thông tin kết nối (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`).
2. **Render (Backend):** Tạo Web Service từ repo GitHub với **Root Directory** là `itjobportal/`, runtime **Docker**, điền toàn bộ biến môi trường ở mục 2.2 (trong đó `FRONTEND_URL=https://it-job-portal-front-end.vercel.app`, `APP_BACKEND_URL=https://it-job-portal-t3f6.onrender.com`, kèm `BREVO_API_KEY` để gửi mail qua HTTPS cổng `443`).
3. **Vercel (Frontend):** Thiết lập `VITE_API_BASE_URL` trỏ về URL Backend trên Render.
4. **CI/CD (GitHub Actions):** Tắt `Auto-Deploy = Off` trên Render, lấy **Deploy Hook** và thêm vào GitHub Secrets với tên `RENDER_DEPLOY_HOOK_URL` để bước `5. Deploy` chỉ chạy sau khi 4 bước CI pass trên nhánh `main`.

---

## 3. Sơ đồ triển khai hệ thống

```mermaid
flowchart LR
    Client["Trình duyệt Web<br/>(Máy tính)"]

    subgraph Vercel["Vercel"]
        FE["ReactJS SPA<br/>(it-job-portal-front-end.vercel.app)"]
    end

    subgraph Render["Render (Docker Container)"]
        BE["Spring Boot 4 / Java 21<br/>REST API (/api/v1.0) + WebSocket"]
    end

    subgraph Aiven["Aiven Cloud"]
        DB[("MySQL 8 (defaultdb)<br/>sslMode=REQUIRED")]
    end

    subgraph External["Dịch vụ bên ngoài (HTTPS 443)"]
        CLD["Cloudinary (CV, Ảnh)"]
        STR["Stripe (Thanh toán & Webhook)"]
        BRV["Brevo API (Gửi Email)"]
    end

    CI["GitHub & Actions (CI/CD)<br/>Lint -> Test -> Build -> Scan -> Deploy"]

    Client -- "HTTPS" --> FE
    Client <-->|"HTTPS (JWT) / WSS"| BE
    BE -- "JDBC / TLS" --> DB
    BE -- "HTTPS" --> CLD
    BE <-->|"Checkout & Webhook"| STR
    BE -- "HTTPS" --> BRV
    CI -. "Auto-Deploy" .-> FE
    CI -. "Deploy Hook" .-> BE
```

*(Xem bảng đặc tả chi tiết nút triển khai, cổng kết nối và mô tả kiến trúc tại [trienkhai.MD](./trienkhai.MD).)*

---

## 4. Danh mục nợ kỹ thuật (Technical Debt) và kế hoạch xử lý

| Mã | Hạng mục nợ kỹ thuật | Hiện trạng & Rủi ro trong mã nguồn | Mức độ | Kế hoạch xử lý đề xuất |
| :--- | :--- | :--- | :--- | :--- |
| **TD-01** | Lệnh quét lỗ hổng Trivy chưa quét nội dung `.jar` và còn mật khẩu local cũ trong comment | Trong `.github/workflows/ci-cd.yml`, `trivy fs` trên `dist/` bỏ qua tệp `.jar` (`Vulnerabilities: -`), vẫn đặt `--exit-code 0`; tệp `application.properties` còn dòng comment `#spring.datasource.password=5423010203`. | Cao | Xóa các dòng comment `#spring.datasource.*` cũ; đổi `trivy fs` sang `trivy rootfs` ở bước quét JAR để quét thực tế bằng `trivy-java-db` và bỏ `--exit-code 0` khi siết chất lượng. |
| **TD-02** | Độ bao phủ kiểm thử tự động còn thấp | Thư mục `src/test/java` mới có `JobServiceTest` (3 ca kiểm thử); các service nghiệp vụ khác (`UserService`, `StripeService`, `CompanyVerificationService`, `CandidateProfileService`, `ResumeService`, `NotificationService`) chưa có unit/integration test. | Cao | Bổ sung unit test JUnit 5/Mockito cho các luồng cốt lõi (xác thực, thanh toán lũy đẳng, trừ điểm, mở khóa hồ sơ, duyệt tin) và gắn JaCoCo đo coverage trên CI. |
| **TD-03** | Chưa có Refresh Token / thu hồi JWT và một số API còn nhận ID người dùng từ request | `JwtService` phát hành access token 30 phút chưa có refresh token hoặc blacklist khi đăng xuất; một số endpoint (`CandidateProfileController`, `CompanyVerificationController`) vẫn nhận `userId`/`employerId` từ query/path. | Cao | Bổ sung Refresh Token và danh sách thu hồi khi đăng xuất; chuẩn hóa lấy `currentUser` trực tiếp từ `SecurityContext` trên toàn bộ endpoint bảo vệ. |
| **TD-04** | Quản lý schema bằng `ddl-auto=update` và 5 bảng phụ thiếu Primary Key | Dùng `spring.jpa.hibernate.ddl-auto=update`; 5 bảng phụ (`tbl_company_verification_files`, `tbl_profile_skills`, `job_skill`, `tbl_job_other_skills`, `tbl_project_links`) không có khóa chính nên phải tắt `sql_require_primary_key` trên Aiven. | Trung bình | Thêm `@OrderColumn` hoặc chuyển sang `Set` để các bảng phụ có khóa chính chuẩn, sau đó chuyển sang Flyway/Liquibase quản lý migration có phiên bản. |
| **TD-05** | Gửi email đồng bộ khi đăng ký và phụ thuộc duyệt tài khoản Brevo | `UserService.registerUser` lưu user vào DB rồi gọi `EmailService.sendEmail` đồng bộ (lỗi gửi mail làm API trả `500` dù user đã tạo); tài khoản Brevo dùng `@gmail.com` cần thời gian xét duyệt quyền Transactional (`403`). | Trung bình | Xác minh tên miền riêng cho Brevo (hoặc cấu hình dự phòng Gmail API/Apps Script); chuyển gửi mail kích hoạt sang `@Async` kèm API gửi lại email kích hoạt. |
| **TD-06** | Thiếu Rate Limiting, SonarCloud/Checkstyle và hạn chế của hạ tầng Free | Chưa giới hạn tần suất (rate limit) cho `/login`, `/register`; chưa tích hợp SonarCloud/Checkstyle đo tĩnh tự động; Render Free bị ngủ khi ít truy cập (~50 giây cold start) và WebSocket dùng broker in-memory. | Thấp | Kết nối SonarCloud tự động cho repo; thêm rate limiting cho nhóm endpoint xác thực; khi mở rộng người dùng thì nâng cấp gói Render và chuyển WebSocket broker sang Redis/RabbitMQ. |
