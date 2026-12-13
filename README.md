# Student Management App — Trung tâm tiếng Anh

Ứng dụng Android dùng để quản lý học sinh tại trung tâm tiếng Anh. Project được viết bằng **Java + XML**, lưu dữ liệu cục bộ bằng **SQLite** và sử dụng **Material Components / RecyclerView** cho giao diện.

## 1. Chức năng chính

1. **Đăng nhập** bằng tài khoản mặc định `admin / admin`.
2. **Quản lý học sinh**: thêm, sửa, xóa; mã học sinh duy nhất dạng `HS001`, `HS002`, ...
3. **Quản lý giáo viên**: thêm, sửa, xóa; mã giáo viên duy nhất dạng `GV001`, `GV002`, ...
4. **Quản lý khóa học**: TOEIC, IELTS, VSTEP, Giao tiếp và các khóa do người dùng tạo thêm.
5. **Quản lý lớp học / mức mục tiêu** trong từng khóa học, ví dụ `TOEIC 500`, `IELTS 6.5`, `VSTEP B2`.
6. **Gán giáo viên cho lớp học**.
7. **Ghi danh học sinh vào khóa học** và chọn lớp mục tiêu.
8. **Tìm kiếm học sinh theo khóa/lớp**, đồng thời hiển thị giáo viên phụ trách lớp.
9. **Tìm học sinh theo tên hoặc mã** ở màn hình ghi danh; hỗ trợ tìm không dấu tiếng Việt.
10. **Điều hướng Home / Logout** và dọn back stack phù hợp.

## 2. Công nghệ sử dụng

- **Language:** Java 17
- **UI:** XML Layout + Material Components + RecyclerView
- **Database:** SQLite thông qua `SQLiteOpenHelper`
- **Min SDK:** 24
- **Target / Compile SDK:** 34
- **Android Gradle Plugin:** 8.2.2
- **Database schema version:** 6

> Project **không gọi REST API / Internet API bên ngoài**. Dữ liệu được lưu hoàn toàn trong SQLite trên thiết bị. Các API/framework được dùng là Android SDK, AndroidX, Material Components và SQLite API.

## 3. Mô hình dữ liệu

```text
teachers
- id (PK)
- code (UNIQUE)
- name

students
- id (PK)
- code (UNIQUE index)
- name
- level
- created_date

subjects
- id (PK)
- name (UNIQUE)

subject_levels
- id (PK)
- subject_id (FK -> subjects.id)
- name
- teacher_id (FK -> teachers.id, nullable)
- UNIQUE(subject_id, name)

enrollments
- id (PK)
- student_id (FK -> students.id, ON DELETE CASCADE)
- subject_id (FK -> subjects.id, ON DELETE CASCADE)
- enrollment_level
- UNIQUE(student_id, subject_id)
```

SQLite foreign key được bật trong `DatabaseHelper.onConfigure()`.

## 4. Các tối ưu đã thực hiện

### 4.1. Giảm N+1 query trong RecyclerView

Bản cũ có một số màn hình truy vấn SQLite lặp theo từng row. Bản tối ưu chuyển sang batch query:

- `EnrollmentActivity`: tải toàn bộ enrollment của khóa bằng `getEnrollmentLevelsForSubject()`.
- `StudentListActivity`: tải summary ghi danh của tất cả học sinh bằng `getEnrollmentSummaryByStudent()`.
- `SubjectListActivity`: tải preview lớp/giáo viên cho tất cả khóa bằng `getLevelPreviewsBySubject()`.
- `SearchActivity`: tải class level và teacher lookup theo batch thay vì query từng học sinh.

Adapter chỉ render dữ liệu đã được Activity chuẩn bị, không tự truy cập database khi `onBindViewHolder()`.

### 4.2. Tối ưu SQLite

Thêm index:

```sql
CREATE INDEX IF NOT EXISTS idx_enroll_subject_level
ON enrollments(subject_id, enrollment_level);
```

Index này hỗ trợ tốt cho các thao tác:

- lấy học sinh của một khóa;
- tìm học sinh theo khóa + lớp mục tiêu;
- kiểm tra lớp đang được sử dụng trong enrollment.

### 4.3. An toàn dữ liệu

- Dùng transaction khi xóa giáo viên để đồng thời bỏ gán giáo viên khỏi các lớp liên quan.
- Dùng `ON DELETE CASCADE` cho enrollment khi xóa học sinh/khóa học.
- Dùng `ON DELETE SET NULL` cho `teacher_id` ở database tạo mới.
- Chặn xóa khóa học khi vẫn còn học sinh ghi danh.
- Chặn đổi tên lớp nếu lớp đó đang được lưu trong enrollment của học sinh.
- Kiểm tra mã học sinh / giáo viên trùng trước khi lưu.

### 4.4. Git hygiene

Không commit file/cache phụ thuộc máy cá nhân:

- `.gradle/`
- `.idea/`
- `local.properties`
- `build/`

Xem `.gitignore` ở root project.

## 5. Nội dung cá nhân thực hiện / file liên quan

Danh sách chi tiết được mô tả trong file:

**`INDIVIDUAL_CONTRIBUTION.md`**

File này có thể dùng trực tiếp để đưa vào báo cáo hoặc phần mô tả GitHub, gồm:

- chức năng cá nhân;
- file Java/XML liên quan;
- nhiệm vụ của từng file;
- phần tối ưu đã thực hiện;
- luồng xử lý chính.

## 6. Cấu trúc project

```text
StudentManagementApp/
├── README.md
├── INDIVIDUAL_CONTRIBUTION.md
├── .gitignore
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradle/wrapper/
├── testdata/
└── app/
    ├── build.gradle
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/example/studentmanagement/
        │   │   ├── data/
        │   │   │   ├── DatabaseHelper.java
        │   │   │   ├── Student.java
        │   │   │   ├── Teacher.java
        │   │   │   ├── Subject.java
        │   │   │   ├── SubjectLevel.java
        │   │   │   ├── Enrollment.java
        │   │   │   └── SubjectLevelParser.java
        │   │   └── ui/
        │   │       ├── LoginActivity.java
        │   │       ├── MainActivity.java
        │   │       ├── StudentListActivity.java
        │   │       ├── StudentFormActivity.java
        │   │       ├── TeacherListActivity.java
        │   │       ├── TeacherFormActivity.java
        │   │       ├── SubjectListActivity.java
        │   │       ├── SubjectDetailActivity.java
        │   │       ├── EnrollmentActivity.java
        │   │       ├── SearchActivity.java
        │   │       └── adapters/
        │   └── res/
        │       ├── layout/
        │       ├── menu/
        │       ├── drawable/
        │       └── values/
        └── test/
```

## 7. Cách chạy project

1. Mở Android Studio.
2. Chọn **File → Open** và mở thư mục `StudentManagementApp`.
3. Chờ Gradle Sync hoàn tất.
4. Nếu Android Studio yêu cầu SDK path, IDE sẽ tự tạo `local.properties` trên máy local.
5. Chạy app trên emulator hoặc thiết bị Android API 24+.
6. Đăng nhập bằng:
   - Username: `admin`
   - Password: `admin`

## 8. Test data

File `testdata/seed_test_data.sql` chứa dữ liệu mẫu cho học sinh, giáo viên, khóa học và enrollment.

Có thể import vào database trên emulator bằng `adb` + `sqlite3` nếu môi trường hỗ trợ.

## 9. Unit test hiện có

- `LoginValidatorTest`: kiểm tra credential hợp lệ/không hợp lệ.
- `SubjectLevelParserTest`: kiểm tra parse danh sách lớp, trim và loại bỏ trùng.
- `SubjectValidationTest`: kiểm tra validation tên khóa học.

## 10. Lưu ý khi push GitHub

Sau khi giải nén project:

```bash
git add .
git commit -m "Optimize student management app and document individual contribution"
git push
```

Không cần commit `local.properties`; Android Studio sẽ tạo lại file này theo SDK path của từng máy.

## Comment source code

Source code đã được rà soát theo yêu cầu bài nộp: class, method/constructor/callback, lambda xử lý sự kiện và các vị trí gọi Android SDK/SQLite API quan trọng đều có comment. Xem `COMMENT_AUDIT.md` để biết phạm vi kiểm tra. Project không gọi REST/HTTP API bên ngoài; dữ liệu được lưu cục bộ bằng SQLite.
