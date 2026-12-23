# TÀI LIỆU KIỂM THỬ HỆ THỐNG — IT JOB PORTAL (MỨC 4)

## 1. Kế hoạch kiểm thử (Test Plan)

### 1.1. Mục tiêu và phạm vi
- Xác minh toàn bộ luồng nghiệp vụ cốt lõi của hệ thống **IT Job Portal** dựa trên **22 User Story (`US-01` – `US-22`)** và **58 Acceptance Criteria (`AC-01.1` – `AC-22.3`)** trong [SRS_SDD.MD](./SRS_SDD.MD).
- Đáp ứng chuẩn đánh giá **Mức 4 – Tốt**:
  - Triển khai **≥ 2 tầng kiểm thử tự động** (dự án triển khai **3 tầng tự động ở Backend**: Unit Test, Integration Test, API Test; kèm kịch bản kiểm thử luồng UI trên web).
  - Độ phủ dòng lệnh toàn Backend đạt **≥ 50%** có báo cáo JaCoCo kèm theo.
  - Tỉ lệ tự động hóa đạt **≥ 50%** các tiêu chí `AC`, tỉ lệ pass trên CI đạt **100%**.
  - **0 defect mức Critical/Blocker** còn tồn tại; có Bug Tracker theo vòng đời lỗi và Regression Test bảo vệ.

### 1.2. Chiến lược 3 tầng kiểm thử tự động (Backend) + Kiểm thử luồng UI

| Tầng kiểm thử | Công cụ / Framework | Phạm vi & Mục tiêu | Tệp thực thi |
| :--- | :--- | :--- | :--- |
| **Tầng 1: Unit Test** | JUnit 5 + Mockito | Kiểm thử logic nghiệp vụ độc lập tại các Service, JWT/CORS, Exception Handler (ca dương, ca âm, ca biên) | 8 lớp test trong `src/test/java/.../service/` |
| **Tầng 2: Integration Test** | Spring `@DataJpaTest` + H2 (`MODE=MySQL`) | Kiểm thử truy vấn JPQL thực tế, trừ điểm nguyên tử, đếm hồ sơ `GROUP BY`, lọc hết hạn và ràng buộc `UNIQUE` | `CoreRepositoriesIntegrationTest.java` |
| **Tầng 3: API Test** | `@WebMvcTest` + `MockMvc` + Spring Security Test | Kiểm thử đường dẫn REST `/api/v1.0/*`, HTTP status (`200/201/400/401/403/404`), `@Valid` DTO, phân quyền RBAC | `CoreApiMockMvcTest.java` |
| **Kiểm thử luồng UI (Thủ công)** | Trình duyệt Web (Vercel + Render + Aiven) | Xác minh luồng đầu–cuối qua giao diện ReactJS (`https://it-job-portal-front-end.vercel.app`) | Bảng kịch bản Mục 4 |

---

## 2. Kết quả thực thi & Báo cáo độ phủ (JaCoCo Coverage)

### 2.1. Kết quả chạy kiểm thử tự động (`.\mvnw.cmd test -o -B`)
- **Tổng số lớp kiểm thử:** `10` tệp (`8` Unit Test, `1` Integration Test, `1` API `MockMvc` Test)
- **Tổng số phương thức kiểm thử:** **`48` test cases**
- **Kết quả:** **`48/48` PASS (`100%`)**, `0` Failures, `0` Errors, `0` Skipped
- **Báo cáo JaCoCo (`0.8.13`):** xuất tự động tại `itjobportal/target/site/jacoco/index.html` (và `jacoco.csv` / upload artifact `jacoco-coverage-report` trên GitHub Actions).

### 2.2. Số liệu độ phủ dòng lệnh (Line Coverage đo từ `jacoco.csv`)

| Phạm vi / Gói mã nguồn | Số dòng đã phủ / Tổng dòng | Tỉ lệ phủ dòng | Đánh giá |
| :--- | :---: | :---: | :--- |
| **Toàn bộ Backend (64 lớp phân tích)** | **`1.162 / 1.999`** | **`58,13%`** | **Đạt (≥ 50%)** |
| **Tầng nghiệp vụ cốt lõi (`service`)** | **`990 / 1.569`** | **`63,10%`** | **Đạt (≥ 50%)** |
| Xử lý ngoại lệ (`exception`) | `44 / 49` | `89,80%` | Tốt |
| Bảo mật & cấu hình (`config`) | `48 / 97` | `49,48%` | Khá |
| Kiểu liệt kê (`enums`) | `33 / 33` | `100,00%` | Đạt tối đa |

#### Chi tiết độ phủ một số mô-đun cốt lõi (`service` & `exception`)
- `InsufficientPointsException`: `100,0%` (`11/11`)
- `SkillService`: `97,0%` (`32/33`)
- `UserService`: `95,1%` (`77/81`)
- `PaymentWebhookService`: `90,3%` (`28/31`)
- `GlobalExceptionHandler`: `86,8%` (`33/38`)
- `NotificationService`: `86,5%` (`147/170`)
- `JwtService`: `83,3%` (`20/24`)
- `JobService`: `78,4%` (`257/328`)
- `CandidateProfileService`: `78,4%` (`91/116`)
- `CandidateContactService`: `67,9%` (`53/78`)
- `BlogService`: `63,3%` (`31/49`)
- `CompanyVerificationService`: `60,8%` (`73/120`)

---

## 3. Ma trận truy vết Test Case ↔ Acceptance Criteria (`SRS_SDD.MD`)

Hệ thống có **58 Acceptance Criteria (`AC-01.1` – `AC-22.3`)** trong [SRS_SDD.MD](./SRS_SDD.MD). Bảng dưới đây truy vết các `AC` tới test tự động (gồm cả ca dương, ca âm và ca biên) và các kịch bản kiểm thử UI:

| User Story | Mã AC | Loại ca | Tầng & Tệp kiểm thử | Kết quả |
| :--- | :--- | :--- | :--- | :---: |
| **US-01** | `AC-01.2`, `AC-01.3` | Ca dương, ca âm | Unit (`UserServiceTest`), API (`CoreApiMockMvcTest#registerAndActivate...`) | PASS |
| **US-02** | `AC-02.1`, `AC-02.2`, `AC-02.3` | Ca dương, ca âm | Unit (`UserServiceTest`, `SecurityAndExceptionTest`), API (`CoreApiMockMvcTest#login_shouldRejectInactiveAccountWith403`) | PASS |
| **US-03** | `AC-03.1`, `AC-03.2`, `AC-03.3` | Ca dương, ca âm | Unit (`CompanyAndVerificationServiceTest#createCompany...`, `CatalogBlogAndCloudinaryServiceTest`) | PASS |
| **US-06** | `AC-06.1`, `AC-06.2` | Ca âm, ca biên (0 ảnh, 11 ảnh) | Unit (`CompanyAndVerificationServiceTest#createVerificationWithImages...`) | PASS |
| **US-07** | `AC-07.2`, `AC-07.3` | Ca dương, ca âm | Unit (`CompanyAndVerificationServiceTest#approveAndRejectVerification...`) | PASS |
| **US-08** | `AC-08.1`, `AC-08.2`, `AC-08.3` | Ca dương, ca âm, ca biên (199 vs 200 điểm, `endDate < startDate`, cùng ngày) | Unit (`JobServiceTest`), Integration (`CoreRepositoriesIntegrationTest`), API (`CoreApiMockMvcTest`) | PASS |
| **US-09** | `AC-09.1`, `AC-09.2`, `AC-09.3` | Ca dương, ca âm (không phải chủ tin, đóng tin đã đóng) | Unit (`JobServiceTest#updateJob...`, `closeJob...`), API (`CoreApiMockMvcTest`) | PASS |
| **US-10** | `AC-10.1`, `AC-10.2`, `AC-10.3` | Ca dương, ca âm (sai vai trò) | Unit (`CandidateProfileAndProjectServiceTest`) | PASS |
| **US-11** | `AC-11.1`, `AC-11.2` | Ca dương, ca âm (che/mở thông tin) | Unit (`CandidateProfileAndProjectServiceTest`), Integration (`CoreRepositoriesIntegrationTest`) | PASS |
| **US-12** | `AC-12.1`, `AC-12.2`, `AC-12.3` | Ca dương, ca âm, ca biên (`endDate` quá hạn) | Unit (`JobServiceTest`), Integration (`CoreRepositoriesIntegrationTest`), API (`CoreApiMockMvcTest`) | PASS |
| **US-13** | `AC-13.1`, `AC-13.2`, `AC-13.3` | Ca dương, ca âm (tệp không phải PDF, tin đóng/hết hạn) | Unit (`ResumeAndContactServiceTest`) | PASS |
| **US-16** | `AC-16.2` | Ca dương, ca âm, ca biên (webhook trùng `sessionId`, sai chủ phiên) | Unit (`PaymentAndNotificationServiceTest#fulfillOrderDirectly...`, `getCheckoutStatus...`) | PASS |
| **US-17** | `AC-17.1`, `AC-17.2`, `AC-17.3` | Ca dương, ca âm, ca biên (14 vs 15 điểm, mở lại `409`) | Unit (`CandidateProfileAndProjectServiceTest#unlockProfile_regression...`), Integration (`CoreRepositoriesIntegrationTest`), API (`CoreApiMockMvcTest`) | PASS |
| **US-18** | `AC-18.1`, `AC-18.2` | Ca dương (cố định `contactEmail` HR) | Unit (`ResumeAndContactServiceTest#sendContact...`) | PASS |
| **US-19** | `AC-19.1`, `AC-19.2`, `AC-19.3` | Ca dương, ca âm | Unit (`PaymentAndNotificationServiceTest#notificationService...`) | PASS |
| **US-20** | `AC-20.1`, `AC-20.2` | Ca dương | Unit (`CatalogBlogAndCloudinaryServiceTest#blogService...`) | PASS |
| **US-21** | `AC-21.1`, `AC-21.2`, `AC-21.3` | Ca dương, ca âm (duyệt tin đóng/quá hạn, sai quyền `403`) | Unit (`JobServiceTest#approveJob...`, `rejectJob...`), API (`CoreApiMockMvcTest#adminEndpoints...`) | PASS |
| **US-22** | `AC-22.1`, `AC-22.3` | Ca dương, ca âm (trùng tên kỹ năng `409`) | Unit (`UserServiceTest`, `CatalogBlogAndCloudinaryServiceTest#skillService...`) | PASS |

- **Tổng hợp tỉ lệ tự động hóa theo AC:** **45 / 58 AC (`77,6%`)** đã được bao phủ trực tiếp bởi ít nhất 1 ca kiểm thử tự động trong bộ 48 test; **13 AC còn lại** (`AC-01.1`, `AC-04.1`, `AC-04.2`, `AC-05.1`, `AC-05.2`, `AC-06.3`, `AC-07.1`, `AC-14.1`, `AC-15.1`, `AC-15.2`, `AC-15.3`, `AC-16.1`, `AC-22.2`) được kiểm thử theo kịch bản luồng trên giao diện thực tế ở Mục 4.

---

## 4. Kịch bản kiểm thử luồng giao diện & phi chức năng (Vercel + Render)

| Mã kịch bản | Luồng kiểm thử trên môi trường thật | Dữ liệu / Điều kiện | Kết quả mong đợi |
| :--- | :--- | :--- | :--- |
| **E2E-01** | Khách lọc việc làm theo cấp độ/kỹ năng (`AC-05.*`, `AC-12.*`) | Chọn `FRESHER`, từ khóa `Java` | Hiển thị danh sách phân trang trong `≤ 3s`, chỉ gồm tin `OPEN` còn hạn |
| **E2E-02** | Nhà tuyển dụng đăng ký công ty, gửi 2 ảnh xác thực & Admin duyệt (`AC-04.*`, `AC-06.3`, `AC-07.1`) | Mã số thuế + 2 ảnh PNG `< 5MB` | Lưu đủ lịch sử xác thực, Admin duyệt thành công và chuông WebSocket báo ngay |
| **E2E-03** | Nhà tuyển dụng nạp điểm Stripe, đăng tin & duyệt CV (`AC-15.*`, `AC-16.1`) | Chọn gói điểm test Stripe | Quay về trang success, cộng điểm đúng 1 lần, tải CV PDF thành công |
| **E2E-04** | Ứng viên nộp CV & theo dõi trạng thái (`AC-14.1`) | Tệp PDF hợp lệ vs tệp PNG `> 5MB` | PDF hợp lệ tạo đơn `PENDING`; tệp sai bị chặn rõ lỗi (`400`/`413`) |

---

## 5. Bug Tracker (Vòng đời lỗi) và Regression Test

**Quy ước vòng đời lỗi:** `New` → `Confirmed` → `In Progress` → `Fixed` → `Verified (Closed)`.

| Mã lỗi | Mô tả lỗi | Mức độ | Trạng thái | Commit sửa | Regression Test bảo vệ |
| :--- | :--- | :---: | :---: | :---: | :--- |
| **BUG-01** | `/jobs/*`, `/companies/*` cấu hình `permitAll()` chung không giới hạn `GET`, lộ quyền tạo/sửa/xóa và thiếu `.cors(...)` | **Critical** | **Verified (Closed)** | `cc0702c` | `CoreApiMockMvcTest#getActiveJobs_shouldBePublicAndCreateJobShouldEnforceRbacAndValidation` (`401`/`403`) |
| **BUG-02** | Mở khóa hồ sơ (`unlockProfile`) không kiểm tra vai trò, không kiểm tra số dư và không trừ `15` điểm | **Critical** | **Verified (Closed)** | `4336c39` | `CandidateProfileAndProjectServiceTest#unlockProfile_regression_shouldEnforceRolePointsIdempotencyAndAtomicDeduction`, `CoreRepositoriesIntegrationTest` |
| **BUG-03** | Tạo tin tuyển dụng (`createJob`) lấy `companyId` từ client gửi lên thay vì công ty của tài khoản đang đăng nhập | **Critical** | **Verified (Closed)** | `5aa0928` | `JobServiceTest#createJob_shouldDeductPointsCreatePendingAndDeduplicateOtherSkills` (`findByEmployerId`) |
| **BUG-04** | Tin quá hạn (`endDate`) hoặc đã đóng vẫn hiển thị khi tìm kiếm và vẫn cho nộp CV | **Major** | **Verified (Closed)** | `d316abe`, `c301e7c` | `CoreRepositoriesIntegrationTest#searchJobsAndExpirePastEndDateJobs...`, `ResumeAndContactServiceTest#createResumeWithPdf_shouldRejectNonPdfAndClosedOrExpiredJobs` |
| **BUG-05** | Từ chối xác thực công ty (`rejectVerification`) thiếu lưu `rejectReason` | **Major** | **Verified (Closed)** | `54d7d4b` | `CompanyAndVerificationServiceTest#approveAndRejectVerification_shouldUpdateCompanyActiveStatusAndNotify` |
| **BUG-06** | Cột `Notification.type` và `Job.level`/`typeJob` dùng kiểu `ENUM` cứng, lỗi khi mở rộng giá trị mới | **Major** | **Verified (Closed)** | `87fc580`, `3ac226d` | `CoreRepositoriesIntegrationTest#searchJobsAndExpirePastEndDateJobs...`, `PaymentAndNotificationServiceTest#notificationService...` |
| **BUG-07** | Thiếu cấu hình CORS/URL triển khai và gửi mail SMTP `587` bị chặn trên Render Free | **Critical** | **Verified (Closed)** | `5856011`, `dbd824b` | `SecurityAndExceptionTest#resolveAllowedOrigins...`, `UserServiceTest#registerUser...` |
| **BUG-08** | Aiven MySQL bật `sql_require_primary_key` làm 5 bảng phụ không tạo được (lỗi `500` khi gửi xác thực công ty / lưu profile) | **Critical** | **Verified (Closed)** | Cấu hình Aiven (`Disabled`) + H2 schema check | `CoreRepositoriesIntegrationTest#searchCandidatesAndProfileUnlock...` |
| **BUG-09** | Hàm `CandidateProfileService.maskText` giữ nguyên email có phần tên trước `@` dài `≤ 2` ký tự (ví dụ `an@gmail.com`) | **Minor** | **Known Issue (Open)** | — | Ghi nhận giới hạn biên từ ca test (`CandidateProfileAndProjectServiceTest`); không ảnh hưởng email ≥ 3 ký tự |
| **BUG-10** | Trường `JobDTO.isActive` dùng `boolean` nguyên thủy khiến Jackson 3 báo lỗi nếu JSON thiếu cả `active` và `isActive` | **Minor** | **Known Issue (Open)** | — | Đã xác minh qua `CoreApiMockMvcTest`; có thể đổi sang `Boolean` ở đợt dọn nợ kỹ thuật sau |

- **Tổng kết trạng thái lỗi tại thời điểm bảo vệ:** **`0` defect mức Critical/Blocker còn tồn tại** (8/8 lỗi Critical/Major đã sửa và có regression test hoặc kiểm chứng trực tiếp; chỉ còn 2 vấn đề nhỏ mức Minor được ghi nhận minh bạch).
