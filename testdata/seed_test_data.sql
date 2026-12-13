-- =====================================================================
-- Dữ liệu test seed — StudentManagementApp (trung tâm tiếng Anh)
-- 10 dòng mỗi phần: students / subjects / enrollments
-- Idempotent: chạy nhiều lần vẫn an toàn (INSERT OR IGNORE + tra cứu theo tên)
-- Áp dụng trên emulator:
--   adb root
--   adb push testdata/seed_test_data.sql /data/local/tmp/
--   adb shell "sqlite3 /data/data/com.example.studentmanagement/databases/student_management.db < /data/local/tmp/seed_test_data.sql"
-- Sau đó force-stop và mở lại ứng dụng.
-- =====================================================================
PRAGMA foreign_keys = ON;
BEGIN TRANSACTION;

-- Dọn dẹp an toàn: học sinh không có mã (tạo trước khi nâng DB v6) bị trùng khi re-seed
DELETE FROM students WHERE code IS NULL OR code = '';

-- =====================================================================
-- 1) STUDENTS — 10 học viên (mã duy nhất HS001…, level, created_date ISO-8601)
-- =====================================================================
INSERT OR IGNORE INTO students (code, name, level, created_date) VALUES ('HS001', 'Nguyễn Văn An',  'TOEIC 500',   '2026-09-01 08:30:00');
INSERT OR IGNORE INTO students (code, name, level, created_date) VALUES ('HS002', 'Trần Thị Bích',  'IELTS 5.5',   '2026-09-03 09:00:00');
INSERT OR IGNORE INTO students (code, name, level, created_date) VALUES ('HS003', 'Lê Hoàng Duy',   'VSTEP B1',    '2026-09-05 14:20:00');
INSERT OR IGNORE INTO students (code, name, level, created_date) VALUES ('HS004', 'Phạm Minh Khoa', 'TOEIC 650',   '2026-09-08 10:45:00');
INSERT OR IGNORE INTO students (code, name, level, created_date) VALUES ('HS005', 'Vũ Ngọc Lan',    'IELTS 6.0',   '2026-09-10 16:10:00');
INSERT OR IGNORE INTO students (code, name, level, created_date) VALUES ('HS006', 'Đặng Thanh Tùng','Starter',     '2026-09-12 07:55:00');
INSERT OR IGNORE INTO students (code, name, level, created_date) VALUES ('HS007', 'Bùi Quang Huy',  'TOEIC 450',   '2026-09-15 13:30:00');
INSERT OR IGNORE INTO students (code, name, level, created_date) VALUES ('HS008', 'Hồ Thu Hà',      'IELTS 6.5',   '2026-09-18 09:05:00');
INSERT OR IGNORE INTO students (code, name, level, created_date) VALUES ('HS009', 'Ngô Đức Anh',    'VSTEP B2',    '2026-09-20 15:40:00');
INSERT OR IGNORE INTO students (code, name, level, created_date) VALUES ('HS010', 'Lý Mai Chi',     'Intermediate','2026-09-22 11:25:00');

-- =====================================================================
-- 2) SUBJECTS — 10 khóa học bổ sung (4 khóa mặc định đã seed sẵn:
--    TOEIC / IELTS / VSTEP / Giao tiếp)
-- =====================================================================
INSERT OR IGNORE INTO subjects (name) VALUES ('TOEIC Listening & Reading');
INSERT OR IGNORE INTO subjects (name) VALUES ('TOEIC Speaking & Writing');
INSERT OR IGNORE INTO subjects (name) VALUES ('IELTS Academic Writing');
INSERT OR IGNORE INTO subjects (name) VALUES ('IELTS Speaking');
INSERT OR IGNORE INTO subjects (name) VALUES ('VSTEP Writing');
INSERT OR IGNORE INTO subjects (name) VALUES ('Business English');
INSERT OR IGNORE INTO subjects (name) VALUES ('Pronunciation');
INSERT OR IGNORE INTO subjects (name) VALUES ('English Grammar Master');
INSERT OR IGNORE INTO subjects (name) VALUES ('Academic Vocabulary');
INSERT OR IGNORE INTO subjects (name) VALUES ('English for Kids');

-- =====================================================================
-- 3) ENROLLMENTS — 10 lượt đăng ký học
--    (UNIQUE(student_id, subject_id) → OR IGNORE tránh đăng ký trùng)
--    enrollment_level = lớp/band đích; NULL cho khóa mới chưa có band
-- =====================================================================
INSERT OR IGNORE INTO enrollments (student_id, subject_id, enrollment_level) VALUES
    ((SELECT id FROM students WHERE name = 'Nguyễn Văn An'),   (SELECT id FROM subjects WHERE name = 'TOEIC'),                   'TOEIC 500'),
    ((SELECT id FROM students WHERE name = 'Phạm Minh Khoa'),  (SELECT id FROM subjects WHERE name = 'TOEIC'),                   'TOEIC 650'),
    ((SELECT id FROM students WHERE name = 'Bùi Quang Huy'),   (SELECT id FROM subjects WHERE name = 'TOEIC'),                   'TOEIC 450'),
    ((SELECT id FROM students WHERE name = 'Trần Thị Bích'),   (SELECT id FROM subjects WHERE name = 'IELTS'),                   'IELTS 5.5'),
    ((SELECT id FROM students WHERE name = 'Vũ Ngọc Lan'),     (SELECT id FROM subjects WHERE name = 'IELTS'),                   'IELTS 6.0'),
    ((SELECT id FROM students WHERE name = 'Hồ Thu Hà'),       (SELECT id FROM subjects WHERE name = 'IELTS'),                   'IELTS 6.5'),
    ((SELECT id FROM students WHERE name = 'Lê Hoàng Duy'),    (SELECT id FROM subjects WHERE name = 'VSTEP'),                   'VSTEP B1'),
    ((SELECT id FROM students WHERE name = 'Ngô Đức Anh'),     (SELECT id FROM subjects WHERE name = 'VSTEP'),                   'VSTEP B2'),
    ((SELECT id FROM students WHERE name = 'Đặng Thanh Tùng'), (SELECT id FROM subjects WHERE name = 'Giao tiếp'),               'Starter'),
    ((SELECT id FROM students WHERE name = 'Lý Mai Chi'),      (SELECT id FROM subjects WHERE name = 'Business English'),        NULL);

-- =====================================================================
-- 4) TEACHERS — 10 giáo viên (chạy SAU khi app đã mở 1 lần để migrate DB v6)
-- =====================================================================
INSERT OR IGNORE INTO teachers (code, name) VALUES ('GV001', 'Nguyễn Thị Lan');
INSERT OR IGNORE INTO teachers (code, name) VALUES ('GV002', 'Trần Văn Hùng');
INSERT OR IGNORE INTO teachers (code, name) VALUES ('GV003', 'Phạm Thu Trang');
INSERT OR IGNORE INTO teachers (code, name) VALUES ('GV004', 'Lê Quốc Bảo');
INSERT OR IGNORE INTO teachers (code, name) VALUES ('GV005', 'Hoàng Minh Tâm');
INSERT OR IGNORE INTO teachers (code, name) VALUES ('GV006', 'Đỗ Khánh Linh');
INSERT OR IGNORE INTO teachers (code, name) VALUES ('GV007', 'Vũ Đình Phúc');
INSERT OR IGNORE INTO teachers (code, name) VALUES ('GV008', 'Bùi Thị Hồng');
INSERT OR IGNORE INTO teachers (code, name) VALUES ('GV009', 'Cao Thanh Sơn');
INSERT OR IGNORE INTO teachers (code, name) VALUES ('GV010', 'Đinh Nhật Minh');

-- =====================================================================
-- 5) TEACHER ASSIGNMENTS — gán giáo viên cho các lớp mục tiêu
-- =====================================================================
UPDATE subject_levels SET teacher_id = (SELECT id FROM teachers WHERE code = 'GV001') WHERE name = 'TOEIC 500';
UPDATE subject_levels SET teacher_id = (SELECT id FROM teachers WHERE code = 'GV002') WHERE name = 'TOEIC 650';
UPDATE subject_levels SET teacher_id = (SELECT id FROM teachers WHERE code = 'GV003') WHERE name = 'TOEIC 450';
UPDATE subject_levels SET teacher_id = (SELECT id FROM teachers WHERE code = 'GV004') WHERE name = 'IELTS 5.5';
UPDATE subject_levels SET teacher_id = (SELECT id FROM teachers WHERE code = 'GV005') WHERE name = 'IELTS 6.0';
UPDATE subject_levels SET teacher_id = (SELECT id FROM teachers WHERE code = 'GV006') WHERE name = 'IELTS 6.5';
UPDATE subject_levels SET teacher_id = (SELECT id FROM teachers WHERE code = 'GV007') WHERE name = 'VSTEP B1';
UPDATE subject_levels SET teacher_id = (SELECT id FROM teachers WHERE code = 'GV008') WHERE name = 'VSTEP B2';
UPDATE subject_levels SET teacher_id = (SELECT id FROM teachers WHERE code = 'GV009') WHERE name = 'Starter';

COMMIT;
