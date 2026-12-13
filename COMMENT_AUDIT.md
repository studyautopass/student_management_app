# Comment Audit - Student Management App

Tài liệu này ghi lại việc rà soát comment source code theo yêu cầu bài nộp.

## Phạm vi đã kiểm tra

- `app/src/main/java`: 23 file Java.
- 34 class/interface có comment mô tả trách nhiệm.
- 238 method/constructor/callback có comment ngay trước declaration.
- 56 lambda xử lý sự kiện giao diện có inline comment mô tả hành vi.
- 154 vị trí gọi Android SDK / SQLite API quan trọng đã được rà và có comment sát call site.
- Các unit test trong `app/src/test/java` cũng có comment cho class và test method.

## API bên ngoài

Project không sử dụng REST/HTTP API, Retrofit, OkHttp, Volley hoặc Firebase. Dữ liệu được lưu cục bộ bằng SQLite. Vì vậy các API/framework call được comment tập trung ở:

- `DatabaseHelper.java`: SQLiteDatabase, Cursor, transaction, query/insert/update/delete/rawQuery/execSQL.
- Các Activity: Intent, Toast, InputMethodManager, lifecycle và event callback.
- Các Adapter: RecyclerView/ViewHolder và các listener/callback Android.

## Quy ước comment

- `/** ... */`: mô tả class, constructor, method và callback.
- `// ...`: giải thích call site của Android/SQLite API hoặc lambda xử lý sự kiện.
- Không comment các dòng hiển nhiên như phép gán đơn giản để tránh làm code khó đọc.
