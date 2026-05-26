# Tóm Tắt Chiến Lược Kiểm Thử - Booking Microservice

---

## 1. Thách Thức & Giải Pháp Kiến Trúc
* **Thách thức:** Hệ thống Microservices gặp lỗi về phụ thuộc mạng, bất đồng bộ version API, dữ liệu phân tán và ranh giới giao tiếp giữa các dịch vụ (UserService, BookingService, NotificationService).
* **Vấn đề của Unit Test:** Chỉ test cô lập, **KHÔNG** bắt được lỗi tích hợp, lỗi sai lệch định dạng JSON/HTTP, timeout hay lỗi kết nối Database thật.

---

## 2. Kim Tự Tháp Kiểm Thử (Test Pyramid)

| Tầng Kiểm Thử | Tỷ Lệ | Công Cụ Sử Dụng | Mục Tiêu & Kỹ Thuật |
|---|---|---|---|
| **Unit Test** | 60% - 70% | JUnit 5, Mockito, AssertJ | Test logic class/method cô lập, dùng Mock để chạy siêu nhanh. |
| **Integration Test** | 25% - 35% | `@DataJpaTest`, `@WebMvcTest`, Testcontainers, REST Assured | Test tương tác DB thật (Docker), bắt lỗi Controller Layer và Repository. |
| **End-to-End (E2E)** | 5% - 10% | Selenium, Cypress, Docker Compose | Test 3-5 luồng nghiệp vụ chính của người dùng từ đầu đến cuối. |

---

## 3. Quản Lý Chất Lượng với JaCoCo (Quality Gates)
* **Quy tắc chặn lỗi (CI/CD Fail Build):** Cấu hình bắt buộc đạt tối thiểu **80% Line Coverage** và **70% Branch Coverage** (Kiểm tra nhánh `if` quan trọng hơn dòng code để tránh sót edge case).
* **Tác dụng:** Ngăn chặn code kém chất lượng merge vào hệ thống, tạo tư duy viết test sớm.

---

## 4. Chiến Lược Kiểm Thử Giao Tiếp Giữa Các Services

1. **Testcontainers (Integration Test):** Khởi động Docker container chạy PostgreSQL/MySQL thật khi test, giúp bắt lỗi Database chính xác mà không dùng Mock.
2. **Consumer-Driven Contract Testing (Pact):** * Bên nhận (BookingService) ra "Hợp đồng" mong muốn -> Bên cung cấp (UserService) chạy kiểm tra xem có thỏa mãn hợp đồng không.
    * Phát hiện lỗi lệch pha API (API Mismatch) cực sớm mà không cần bật cả 2 service cùng lúc.
3. **E2E với Docker Compose:** Gom tất cả các service lại, chạy giả lập môi trường thật để test luồng hoàn chỉnh (Đăng ký -> Đặt lịch -> Gửi mail).

---

## 5. Tích Hợp Pipeline CI/CD (GitHub Actions / GitLab CI)

* **Nguyên tắc "Fail Fast" (Thất bại sớm):** Quy trình chạy theo thứ tự từ nhanh đến chậm. Lỗi bước trước dừng ngay bước sau.