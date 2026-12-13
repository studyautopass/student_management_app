# Mô tả nội dung cá nhân thực hiện

Tài liệu này mô tả các phần code liên quan trực tiếp đến phạm vi cá nhân trong bản project đã được tối ưu. Có thể dùng nội dung này để đưa vào báo cáo môn học hoặc phần mô tả khi nộp link GitHub.

## 1. Quản lý dữ liệu SQLite

### File chính

`app/src/main/java/com/example/studentmanagement/data/DatabaseHelper.java`

### Nội dung thực hiện

- Thiết kế và quản lý các bảng `students`, `teachers`, `subjects`, `subject_levels`, `enrollments`.
- Bật SQLite foreign key.
- CRUD học sinh, giáo viên, khóa học, lớp học và enrollment.
- Sinh mã học sinh `HSxxx` và mã giáo viên `GVxxx`.
- Kiểm tra trùng mã.
- Seed các khóa học tiếng Anh mặc định.
- Gán giáo viên cho lớp học.
- Chặn đổi tên lớp đang được học sinh sử dụng.
- Transaction khi xóa giáo viên.
- Batch query phục vụ RecyclerView và tìm kiếm.
- Index `idx_enroll_subject_level` để tăng tốc truy vấn theo khóa/lớp.

### Các model liên quan

- `data/Student.java`: model học sinh.
- `data/Teacher.java`: model giáo viên.
- `data/Subject.java`: model khóa học và danh sách khóa mặc định.
- `data/SubjectLevel.java`: model lớp học/mức mục tiêu + giáo viên phụ trách.
- `data/Enrollment.java`: model quan hệ ghi danh.
- `data/SubjectLevelParser.java`: chuẩn hóa danh sách tên lớp.

---

## 2. Chức năng quản lý học sinh

### File Java

- `ui/StudentListActivity.java`
- `ui/StudentFormActivity.java`
- `ui/adapters/StudentAdapter.java`

### File XML

- `res/layout/activity_student_list.xml`
- `res/layout/activity_student_form.xml`
- `res/layout/item_student.xml`

### Luồng xử lý

1. `StudentListActivity` gọi `DatabaseHelper.getAllStudents()` để lấy danh sách học sinh.
2. Activity gọi `getEnrollmentSummaryByStudent()` một lần để lấy toàn bộ thông tin ghi danh.
3. Dữ liệu được truyền cho `StudentAdapter` để render; adapter không query SQLite trong `onBindViewHolder()`.
4. Nút `+` mở `StudentFormActivity`.
5. Form kiểm tra mã trùng/tên rỗng rồi gọi insert/update trong `DatabaseHelper`.
6. Xóa học sinh dùng SQLite cascade để tự xóa enrollment liên quan.

---

## 3. Chức năng quản lý giáo viên

### File Java

- `ui/TeacherListActivity.java`
- `ui/TeacherFormActivity.java`
- `ui/adapters/TeacherAdapter.java`

### File XML

- `res/layout/activity_teacher_list.xml`
- `res/layout/activity_teacher_form.xml`
- `res/layout/item_teacher.xml`

### Luồng xử lý

- Thêm/sửa giáo viên với mã duy nhất `GVxxx`.
- Khi xóa giáo viên, `DatabaseHelper.deleteTeacher()` chạy transaction để bỏ `teacher_id` khỏi lớp trước khi xóa record giáo viên.

---

## 4. Chức năng quản lý khóa học và lớp học

### File Java

- `ui/SubjectListActivity.java`
- `ui/SubjectDetailActivity.java`
- `ui/adapters/SubjectAdapter.java`
- `ui/adapters/ClassAdapter.java`

### File XML

- `res/layout/activity_subject_list.xml`
- `res/layout/activity_subject_detail.xml`
- `res/layout/dialog_subject_form.xml`
- `res/layout/dialog_class_form.xml`
- `res/layout/item_subject.xml`
- `res/layout/item_class_row.xml`

### Luồng xử lý

- Danh sách khóa học hiển thị preview các lớp + giáo viên.
- `getLevelPreviewsBySubject()` tải preview cho tất cả khóa bằng một query thay vì query theo từng row.
- Mỗi khóa có thể thêm/sửa lớp học và gán giáo viên.
- Không cho đổi tên một lớp nếu học sinh vẫn đang được gán vào lớp đó.
- Không cho xóa khóa học nếu vẫn còn enrollment.

---

## 5. Chức năng ghi danh học sinh

### File Java

- `ui/EnrollmentActivity.java`
- `ui/adapters/EnrollToggleAdapter.java`

### File XML

- `res/layout/activity_enrollment.xml`
- `res/layout/item_student_checkable.xml`

### Luồng xử lý

1. Chọn khóa học.
2. `EnrollmentActivity` tải toàn bộ học sinh.
3. `getEnrollmentLevelsForSubject()` trả về enrollment của cả khóa bằng một query.
4. Adapter hiển thị trạng thái đã ghi danh, class/target level và cho phép thay đổi.
5. Có thể tìm học sinh theo tên hoặc mã; chuỗi được normalize để hỗ trợ tìm tiếng Việt không dấu.

### Tối ưu nổi bật

Bản cũ có thể gọi `isEnrolled()` và `getEnrollmentLevel()` cho từng học sinh. Bản mới dùng một batch query nên số query không tăng tuyến tính theo số học sinh.

---

## 6. Chức năng tìm kiếm học sinh theo lớp

### File Java

- `ui/SearchActivity.java`
- `ui/adapters/SimpleStudentAdapter.java`

### File XML

- `res/layout/activity_search.xml`
- `res/layout/item_student_simple.xml`

### Luồng xử lý

- Chọn khóa học.
- Chọn tất cả hoặc một lớp cụ thể.
- Query danh sách học sinh phù hợp.
- Dùng batch lookup để lấy class level và giáo viên phụ trách.
- Hiển thị số lượng kết quả và thông tin lớp/giáo viên.

---

## 7. Đăng nhập và điều hướng

### File Java

- `ui/LoginActivity.java`
- `ui/MainActivity.java`

### File XML

- `res/layout/activity_login.xml`
- `res/layout/activity_main.xml`

### Nội dung

- Kiểm tra trường bắt buộc và credential `admin/admin` cho mục đích bài tập.
- Điều hướng từ màn hình Home đến các module.
- Logout dùng `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK` để không quay lại màn hình quản lý bằng Back.
- Các màn con có nút Home dùng `FLAG_ACTIVITY_CLEAR_TOP | FLAG_ACTIVITY_SINGLE_TOP`.

---

## 8. Comment và API sử dụng

Code đã được bổ sung comment/Javadoc cho các class và hàm xử lý chính.

Project không dùng API mạng bên ngoài. Các API/framework chính:

- `SQLiteOpenHelper`, `SQLiteDatabase`, `Cursor`, `ContentValues`: thao tác database local.
- `RecyclerView`: hiển thị danh sách dữ liệu.
- `Intent`: điều hướng Activity.
- `MaterialButton`, `TextInputEditText`, `TextInputLayout`, `MaterialCardView`: UI Material.
- `Normalizer`: hỗ trợ tìm kiếm tiếng Việt không dấu.

Các vị trí gọi SQLite phức tạp hoặc có mục đích tối ưu đều được comment trực tiếp trong code.

---

## 9. Unit test liên quan

- `app/src/test/java/com/example/studentmanagement/ui/LoginValidatorTest.java`
- `app/src/test/java/com/example/studentmanagement/data/SubjectLevelParserTest.java`
- `app/src/test/java/com/example/studentmanagement/data/SubjectValidationTest.java`

Các test này kiểm tra logic thuần Java có thể tách khỏi giao diện Android: credential, parse class level, validation tên khóa.
