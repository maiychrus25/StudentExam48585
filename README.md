# StudentExam44858

Dự án bài kiểm tra thực hành Android **Mã số: 44858** (Quản lý Thông tin Món ăn — Kotlin + XML Views + SQLite + RecyclerView):

- **Câu 1 (2đ):** Giao diện Cửa sổ 01 (`activity_main.xml` — form nhập món ăn) và Cửa sổ 02 (`activity_dish_list.xml` + `item_dish.xml` — danh sách thẻ món ăn kèm cupcake và nút `Thêm vào giỏ`).
- **Câu 2a (1đ):** Kiểm tra nhập đầy đủ 3 trường và kiểm tra `Giá món ăn` là số hợp lệ trước khi gửi sang Cửa sổ 02.
- **Câu 2b (1đ):** Nút `Back` trên Cửa sổ 02 quay lại Cửa sổ 01 bằng `Intent.FLAG_ACTIVITY_REORDER_TO_FRONT` mà không hủy Cửa sổ 02.
- **Câu 3a (2đ):** Cơ sở dữ liệu SQLite (`DishDatabase` kế thừa `SQLiteOpenHelper`) lưu trữ thông tin Món ăn.
- **Câu 3b (3đ):** Cửa sổ 02 hiển thị danh sách Món ăn bằng `RecyclerView` (`DishAdapter` + `DishViewHolder`) theo mẫu Hình 02.
- **Câu 3c (1đ):** Khi Cửa sổ 02 nhận thông tin Món ăn từ Cửa sổ 01 thì lưu vào CSDL SQLite và hiển thị ngay trong danh sách.

Tài liệu giải thích chi tiết từng câu để ôn tập/vấn đáp: `docs/LEARNING_GUIDE.md`.

## Lệnh kiểm tra

```bash
make build
make test
make lint
```
