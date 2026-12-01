# HỌC LIỆU BÀI KIỂM TRA 44858 — QUẢN LÝ MÓN ĂN

Kotlin + XML Views truyền thống + SQLite + RecyclerView · Môn Lập trình cho thiết bị di động.

Tài liệu này giải thích toàn bộ mã nguồn trong dự án `StudentExam44858`. Ảnh đề gốc nằm tại `docs/reference/exam44858.jpg`.

---

## 1. Phân tích đề và thang điểm

| Câu | Điểm | Yêu cầu cốt lõi | File thực hiện |
| :--- | :---: | :--- | :--- |
| **Câu 1** | 2.0 | Thiết kế và giải thích giao diện Cửa sổ 01 (form nhập món ăn), Cửa sổ 02 & thẻ món ăn | `activity_main.xml`, `activity_dish_list.xml`, `item_dish.xml` |
| **Câu 2a** | 1.0 | Bấm *Gửi thông tin*: kiểm tra nhập đầy đủ và *giá* là số hợp lệ trước khi gửi sang Cửa sổ 02 | `DishValidator.kt`, `MainActivity.submitDish()` |
| **Câu 2b** | 1.0 | Thêm nút *Back* trên Cửa sổ 02: quay lại Cửa sổ 01 mà **không hủy** Cửa sổ 02 | `DishListActivity.kt` (`FLAG_ACTIVITY_REORDER_TO_FRONT`) |
| **Câu 3a** | 2.0 | Tạo cơ sở dữ liệu SQLite lưu thông tin *Món ăn* | `Dish.kt`, `DishDatabase.kt` (`SQLiteOpenHelper`) |
| **Câu 3b** | 3.0 | Đổi Cửa sổ 02 thành danh sách *Món ăn*, mỗi dòng có giao diện như hình mẫu | `RecyclerView` + `DishViewHolder.kt` + `DishAdapter.kt` |
| **Câu 3c** | 1.0 | Khi Cửa sổ 02 nhận thông tin *Món ăn* từ Cửa sổ 01 thì lưu vào CSDL và hiển thị lên danh sách | `DishListActivity.handleIncomingIntent()` |

---

## 2. Mở và chạy dự án trên Android Studio

1. Mở Android Studio → **File → Open** → chọn thư mục `/Users/maiychrus/AndroidStudioProjects/StudentExam44858`.
2. Đợi **Gradle Sync** hoàn tất → chọn máy ảo Android (API 24+) → nhấn **`▶` Run**.
3. Luồng kiểm thử:
   - Bấm *Gửi thông tin* khi để trống hoặc nhập giá `"100abc"` → báo lỗi đỏ tại ô nhập, không chuyển màn hình.
   - Nhập `Tên món ăn`, `Mô tả món ăn`, `Giá món ăn` (`100000`) → bấm *Gửi thông tin* → sang Cửa sổ 02, món ăn tự động lưu vào SQLite và hiện thành thẻ kèm hình bánh cupcake, giá `"Giá: 100,000đ"` và nút `"Thêm vào giỏ"`.
   - Bấm nút **Back** ở cuối Cửa sổ 02 → quay về Cửa sổ 01 mà Cửa sổ 02 không bị hủy; nhập thêm món thứ 2 bấm *Gửi thông tin* → Cửa sổ 02 cập nhật hiển thị cả 2 món.

---

## 3. Câu 1 (2 điểm) — Giải thích cách xây dựng giao diện & sử dụng thành phần

### 3.1. Cửa sổ 01 (`res/layout/activity_main.xml`)
- **`ScrollView` gốc (`android:fillViewport="true"`) + `FrameLayout` đệm `16dp`**: Giúp khung form luôn căn giữa khi màn hình rộng nhưng vẫn cuộn mượt khi bàn phím ảo bật lên hoặc khi phóng to cỡ chữ hệ thống mà không che khuất nút *Gửi thông tin*.
- **Khung thẻ tím nhạt (`formCard`)**: `LinearLayout` dọc có nền bo góc `16dp` (`@drawable/bg_form_card`) và chiều rộng giới hạn tối đa trên màn hình lớn (`@dimen/form_width`).
- **`TextView` tiêu đề (`tvFormTitle`)**: Căn giữa hai dòng `"Nhập thông tin\nmón ăn"`, cỡ chữ `22sp` in đậm màu tím.
- **Ba cặp nhãn `TextView` + ô nhập `EditText` (`edDishName`, `edDishDescription`, `edDishPrice`)**:
  - Ô `edDishDescription` dùng `minHeight="96dp"` và `gravity="top|start"` để tạo khung nhập mô tả nhiều dòng giống ảnh đề.
  - Ô `edDishPrice` để `inputType="text"` nhằm cho phép thử nhập ký tự chữ và kiểm chứng logic kiểm tra số ở Câu 2a.
- **`Button` (`btnSubmit`)**: Nút bo tròn tím đậm `"Gửi thông tin"` chiếm toàn chiều ngang thẻ (`match_parent`).
- **`TextView` (`tvValidationError`)**: Vùng hiển thị thông báo lỗi tổng quát ngay dưới nút bấm.

### 3.2. Cửa sổ 02 (`activity_dish_list.xml`) & Thẻ Món ăn (`item_dish.xml`)
- **`item_dish.xml` (Giao diện từng món ăn)**: `LinearLayout` ngang bo góc `12dp` nền trắng (`@drawable/bg_dish_card`), gồm 3 phần:
  1. `ImageView` (`ivDishIcon`, `56dp × 56dp`): Hiển thị vector bánh cupcake (`@drawable/ic_cupcake`).
  2. Cột giữa `LinearLayout` dọc (`layout_width="0dp"`, `layout_weight="1"`): Chiếm phần không gian co giãn ở giữa cho Tên món (`tvDishName` in đậm), Mô tả ngắn (`tvDishDescription`), và Giá (`tvDishPrice` màu đỏ).
  3. `Button` (`btnAddToCart`): Nút cam bo tròn `"Thêm vào giỏ"` bên phải.
- **`activity_dish_list.xml`**: `LinearLayout` dọc chứa `RecyclerView` (`rvDishes`, `0dp` + `layout_weight="1"`) ở trên và nút `btnBack` (`"Back"`) ghim cố định ở dưới đáy.

---

## 4. Câu 2 (2 điểm) — Kiểm tra dữ liệu, gửi `Intent` & nút `Back` không hủy Cửa sổ 02

### 4.1. Câu 2a — Kiểm tra hợp lệ và gửi sang Cửa sổ 02
Trong `DishValidator.kt` và `MainActivity.submitDish()`:
1. **Kiểm tra đầy đủ**: Dùng `value.isBlank()` (bắt được cả chuỗi rỗng `""` lẫn chuỗi toàn dấu cách `"   "`). Nếu thiếu bất kỳ trường nào, gán `editText.error` và dừng lại (`return`).
2. **Kiểm tra giá là số**: Chuỗi giá sau khi `trim()` phải khác rỗng và mọi ký tự đều nằm trong `'0'..'9'` (`trimmed.all { it in '0'..'9' }`). Không ép kiểu sang `Int` để tránh tràn số khi giá hàng chục tỷ đồng; khi hiển thị định dạng dấu phẩy hàng nghìn kèm `"đ"` (`100000` → `100,000đ`).
3. **Gửi dữ liệu qua `Intent`**: Đóng gói `name`, `description`, `price` và mã lượt gửi `submissionId` vào `Intent(this, DishListActivity::class.java)` bằng `putExtra(...)` rồi gọi `startActivity(intent)`.

### 4.2. Câu 2b — Quay lại Cửa sổ 01 mà KHÔNG HỦY Cửa sổ 02
- **Không dùng `finish()`**: Vì `finish()` sẽ hủy `DishListActivity` (gọi `onDestroy()`).
- **Cách xử lý đúng**: Dùng `Intent(this, MainActivity::class.java)` kèm cờ `Intent.FLAG_ACTIVITY_REORDER_TO_FRONT`:
  ```kotlin
  val backIntent = Intent(this, MainActivity::class.java).apply {
      addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
  }
  startActivity(backIntent)
  ```
  Cờ này đưa `MainActivity` đang nằm sẵn trong Back Stack lên trên cùng màn hình, còn `DishListActivity` chỉ lùi xuống trạng thái ẩn (`onPause()` → `onStop()`) chứ **không bị hủy**. Lần gửi món ăn kế tiếp từ Cửa sổ 01 cũng dùng `FLAG_ACTIVITY_REORDER_TO_FRONT`, khi đó `DishListActivity` nhận `Intent` mới tại hàm `onNewIntent(intent)`.

---

## 5. Câu 3 (6 điểm) — SQLite (`SQLiteOpenHelper`) & Danh sách `RecyclerView`

1. **Câu 3a (`DishDatabase.kt`)**:
   - Kế thừa `SQLiteOpenHelper`, trong `onCreate()` thực thi câu lệnh `CREATE TABLE dishes (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, description TEXT NOT NULL, price TEXT NOT NULL, image_res_id INTEGER NOT NULL)`.
   - Hàm `insertDish()` dùng `ContentValues` + `writableDatabase.insert(...)`.
   - Hàm `getAllDishes()` dùng `readableDatabase.rawQuery("SELECT * FROM dishes ORDER BY id ASC", null)` và con trỏ `Cursor` đọc từng dòng ra `List<Dish>`.
2. **Câu 3b (`DishViewHolder.kt` & `DishAdapter.kt`)**:
   - `DishViewHolder` giữ tham chiếu các View của `item_dish.xml` để tái sử dụng khi cuộn.
   - `DishAdapter` nạp `item_dish.xml` trong `onCreateViewHolder`, gán dữ liệu món ăn thứ `position` và xử lý nút *Thêm vào giỏ* trong `onBindViewHolder`.
3. **Câu 3c (`DishListActivity.handleIncomingIntent()`)**:
   - Khi nhận `Intent` có món ăn mới từ Cửa sổ 01 (ở `onCreate` lần đầu hoặc `onNewIntent` các lần sau), lưu tập hợp `handledSubmissionIds` đã xử lý vào `savedInstanceState` để xoay màn hình sau nhiều lượt gửi không bao giờ chèn trùng, gọi `database.insertDish(...)`, sau đó nạp lại `database.getAllDishes()` cập nhật lên `DishAdapter` và cuộn tới món vừa thêm.
