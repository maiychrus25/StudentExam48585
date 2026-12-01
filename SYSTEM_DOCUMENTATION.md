# StudentExam44858

Phiên bản: 1.0

<!-- docs-check: exam44858-2026-12-01 -->

Ứng dụng Android bài kiểm tra thực hành **Mã số: 44858** (Quản lý Thông tin Món ăn — Kotlin + XML Views + SQLite + RecyclerView), package `com.example.studentexam44858` (gói kiểm thử cô lập `com.example.studentexam44858.verification`). Đề gốc lưu tại `docs/reference/exam44858.jpg`, tài liệu học & vấn đáp tại `docs/LEARNING_GUIDE.md`.

## Kiến trúc và quy tắc nghiệp vụ

- **Câu 1 (Giao diện):**
  - Cửa sổ 01 (`MainActivity`, `activity_main.xml`): Khung thẻ tím lavender bo góc `16dp` căn giữa trong `ScrollView`, gồm tiêu đề `"Nhập thông tin\nmón ăn"`, 3 trường nhập (`edDishName`, `edDishDescription`, `edDishPrice`), nút `"Gửi thông tin"` (`btnSubmit`) và dòng báo lỗi trực tiếp (`tvValidationError`).
  - Cửa sổ 02 (`DishListActivity`, `activity_dish_list.xml` + `item_dish.xml`): `RecyclerView` hiển thị các thẻ món ăn nền trắng kèm minh họa bánh cupcake vector (`ic_cupcake.xml`), tên món, mô tả, giá định dạng `"Giá: 100,000đ"`, nút cam `"Thêm vào giỏ"` (`btnAddToCart`), và thanh dưới cùng chứa nút `"Back"` (`btnBack`).
  - Hệ màu sáng/tối song song (`values/colors.xml`, `values-night/colors.xml`) bảo đảm độ tương phản chữ >= 4.5:1 ở cả hai chế độ.
- **Câu 2a (Kiểm tra hợp lệ & gửi `Intent`):**
  - `DishValidator` kiểm tra không bỏ trống (`isBlank()`) và kiểm tra `Giá món ăn` chỉ chứa chữ số ASCII `'0'..'9'` (không tràn `Int` với giá trị lớn). Khi hợp lệ, đóng gói dữ liệu kèm `EXTRA_SUBMISSION_ID` duy nhất gửi sang `DishListActivity`.
- **Câu 2b (Nút `Back` không hủy Cửa sổ 02):**
  - `btnBack` mở lại `MainActivity` với cờ `Intent.FLAG_ACTIVITY_REORDER_TO_FRONT` và không gọi `finish()`, giữ nguyên thực thể `DishListActivity` trong Back Stack (`onStop()`).
- **Câu 3a, 3b, 3c (SQLite + `RecyclerView`):**
  - `DishDatabase` (`SQLiteOpenHelper`) quản lý bảng `dishes` trong `dish_catalog.db`.
  - `DishListActivity` nhận dữ liệu ở cả `onCreate` và `onNewIntent`, chống chèn trùng khi xoay màn hình sau nhiều lượt gửi nhờ lưu tập hợp `handledSubmissionIds` trong `Bundle`, lưu vào SQLite và cập nhật `DishAdapter` ngay lập tức.

## Build và kiểm chứng

- Lệnh kiểm chứng chuẩn: `make build`, `make test`, `make lint` (`node scripts/check-docs.js`).
- Kết quả 2 vòng stress test trên máy ảo `Medium_Phone_API_37.0`:

| Vòng | Khung nhìn logic | Chế độ màu / cỡ chữ | Kết quả UI Test |
| :--- | :--- | :--- | :---: |
| 1A | Điện thoại `360×800dp` | Sáng / `1.0` | 4/4 PASS |
| 1B | Màn hình rộng `1600×720dp` | Tối / `1.0` | 4/4 PASS |
| 2A | Điện thoại `360×800dp` | Tối / `1.4` | 4/4 PASS |
| 2B | Màn hình rộng `1600×720dp` | Sáng / `1.4` | 4/4 PASS |

- Đã đối chiếu ảnh chụp thực tế ở cả 4 cấu hình: không tràn ngang, không đè chữ, độ tương phản >= 4.5:1 trên toàn bộ bề mặt và nút bấm, không nhân bản bản ghi SQLite khi xoay màn hình, và nút `Back` giữ sống `DishListActivity` trong Back Stack.
