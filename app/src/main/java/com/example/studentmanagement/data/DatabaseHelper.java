package com.example.studentmanagement.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * SQLiteOpenHelper quản lý toàn bộ schema của ứng dụng và cung cấp các thao tác CRUD
 * cho Student, Teacher, Subject, SubjectLevel và Enrollment.
 *
 * Schema (từ phiên bản 6):
 *   teachers       (id PK, code UNIQUE, name)                    — Giáo viên
 *   students       (id PK, code, name, level, created_date)      — code UNIQUE index
 *   subjects       (id PK, name UNIQUE)                          — TOEIC / IELTS / VSTEP / Giao tiếp (seeded)
 *   subject_levels (id PK, subject_id FK, name, teacher_id)      — lớp mục tiêu + giáo viên phụ trách
 *   enrollments    (id PK, student_id FK, subject_id FK, enrollment_level TEXT NULL,
 *                   UNIQUE(student_id, subject_id))
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "student_management.db";
    public static final int    DB_VERSION = 6;

    // --- bảng & cột ------------------------------------------------
    public static final String TBL_STUDENT = "students";
    public static final String COL_S_ID      = "id";
    public static final String COL_S_CODE    = "code";
    public static final String COL_S_NAME    = "name";
    public static final String COL_S_LEVEL   = "level";
    public static final String COL_S_CREATED = "created_date";

    public static final String TBL_TEACHER = "teachers";
    public static final String COL_T_ID   = "id";
    public static final String COL_T_CODE = "code";
    public static final String COL_T_NAME = "name";

    public static final String TBL_SUBJECT = "subjects";
    public static final String COL_SUB_ID   = "id";
    public static final String COL_SUB_NAME = "name";

    public static final String TBL_SUBJECT_LEVEL = "subject_levels";
    public static final String COL_SL_ID       = "id";
    public static final String COL_SL_SUB      = "subject_id";
    public static final String COL_SL_NAME     = "name";
    public static final String COL_SL_TEACHER  = "teacher_id";

    public static final String TBL_ENROLL = "enrollments";
    public static final String COL_E_ID    = "id";
    public static final String COL_E_SID   = "student_id";
    public static final String COL_E_SUB  = "subject_id";
    public static final String COL_E_LEVEL = "enrollment_level";

    // singleton — tránh mở nhiều kết nối cùng lúc
    private static DatabaseHelper sInstance;

    /** Trả về database helper dùng chung toàn process, dùng application context để tránh rò rỉ Activity. */
    public static synchronized DatabaseHelper getInstance(Context ctx) {
        if (sInstance == null) sInstance = new DatabaseHelper(ctx.getApplicationContext());
        return sInstance;
    }

    /** Tạo SQLite helper. Hãy dùng {@link #getInstance(Context)} thay vì khởi tạo trực tiếp. */
    private DatabaseHelper(Context ctx) { super(ctx, DB_NAME, null, DB_VERSION); }

    /** Tạo toàn bộ schema cho bản cài mới và thêm các khóa học/lớp tiếng Anh mặc định. */
    @Override
    public void onCreate(SQLiteDatabase db) {
        // SQLite API: thực thi câu lệnh SQL thay đổi schema/index không trả về Cursor.
        db.execSQL("CREATE TABLE " + TBL_TEACHER + " (" +
                COL_T_ID   + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_T_CODE + " TEXT NOT NULL UNIQUE, " +
                COL_T_NAME + " TEXT NOT NULL)");

        // SQLite API: thực thi câu lệnh SQL thay đổi schema/index không trả về Cursor.
        db.execSQL("CREATE TABLE " + TBL_STUDENT + " (" +
                COL_S_ID      + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_S_CODE    + " TEXT, " +
                COL_S_NAME    + " TEXT NOT NULL, " +
                COL_S_LEVEL   + " TEXT NOT NULL, " +
                COL_S_CREATED + " TEXT NOT NULL)");
        // SQLite API: thực thi câu lệnh SQL thay đổi schema/index không trả về Cursor.
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_students_code ON " +
                TBL_STUDENT + "(" + COL_S_CODE + ")");

        // SQLite API: thực thi câu lệnh SQL thay đổi schema/index không trả về Cursor.
        db.execSQL("CREATE TABLE " + TBL_SUBJECT + " (" +
                COL_SUB_ID   + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_SUB_NAME + " TEXT NOT NULL UNIQUE)");

        createSubjectLevelsTable(db, false);

        // SQLite API: thực thi câu lệnh SQL thay đổi schema/index không trả về Cursor.
        db.execSQL("CREATE TABLE " + TBL_ENROLL + " (" +
                COL_E_ID    + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_E_SID   + " INTEGER NOT NULL, " +
                COL_E_SUB   + " INTEGER NOT NULL, " +
                COL_E_LEVEL + " TEXT, " +
                "UNIQUE(" + COL_E_SID + ", " + COL_E_SUB + "), " +
                "FOREIGN KEY(" + COL_E_SID + ") REFERENCES " + TBL_STUDENT + "(" + COL_S_ID   + ") ON DELETE CASCADE, " +
                "FOREIGN KEY(" + COL_E_SUB + ") REFERENCES " + TBL_SUBJECT + "(" + COL_SUB_ID + ") ON DELETE CASCADE)");

        seedDefaultEnglishCourses(db);
        createPerformanceIndexes(db);
    }

    /**
     * Áp dụng các migration schema theo từng bước mà không xóa dữ liệu người dùng. Mỗi khối được bảo vệ bởi
     * phiên bản database nguồn để bản cài đặt có thể nâng cấp qua nhiều phiên bản một cách an toàn.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            createSubjectLevelsTable(db, true);
        }
        if (oldVersion < 3) {
            // SQLite API: thực thi câu lệnh SQL thay đổi schema/index không trả về Cursor.
            db.execSQL("ALTER TABLE " + TBL_ENROLL + " ADD COLUMN " + COL_E_LEVEL + " TEXT");
        }
        // Tạo bảng/cột teacher trước khi seed các level vì các bảng subject_levels kiểu v2 mới
        // tham chiếu đến teachers thông qua foreign key.
        if (oldVersion < 5) {
            migrateToV5(db);
        }
        if (oldVersion < 4) {
            seedDefaultEnglishCourses(db);
        }
        if (oldVersion < 6) {
            createPerformanceIndexes(db);
        }
    }

    /**
     * v5: bảng teachers, mã học viên duy nhất (điền bù HS001… cho các dòng hiện có),
     * gán giáo viên trên subject_levels.
     */
    private static void migrateToV5(SQLiteDatabase db) {
        // SQLite API: thực thi câu lệnh SQL thay đổi schema/index không trả về Cursor.
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TBL_TEACHER + " (" +
                COL_T_ID   + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_T_CODE + " TEXT NOT NULL UNIQUE, " +
                COL_T_NAME + " TEXT NOT NULL)");

        if (!columnExists(db, TBL_STUDENT, COL_S_CODE)) {
            // SQLite API: thực thi câu lệnh SQL thay đổi schema/index không trả về Cursor.
            db.execSQL("ALTER TABLE " + TBL_STUDENT + " ADD COLUMN " + COL_S_CODE + " TEXT");
            backfillStudentCodes(db);
        }
        // SQLite API: thực thi câu lệnh SQL thay đổi schema/index không trả về Cursor.
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_students_code ON " +
                TBL_STUDENT + "(" + COL_S_CODE + ")");

        if (!columnExists(db, TBL_SUBJECT_LEVEL, COL_SL_TEACHER)) {
            // SQLite API: thực thi câu lệnh SQL thay đổi schema/index không trả về Cursor.
            db.execSQL("ALTER TABLE " + TBL_SUBJECT_LEVEL + " ADD COLUMN " + COL_SL_TEACHER + " INTEGER");
        }
    }

    /** Dùng metadata của SQLite PRAGMA để kiểm tra cột đích của migration đã tồn tại hay chưa. */
    private static boolean columnExists(SQLiteDatabase db, String table, String column) {
        // SQLite API: chạy truy vấn SQL có tham số và nhận kết quả dưới dạng Cursor.
        Cursor c = db.rawQuery("PRAGMA table_info(" + table + ")", null);
        boolean found = false;
        while (c.moveToNext()) {
            if (column.equals(c.getString(c.getColumnIndexOrThrow("name")))) {
                found = true;
                break;
            }
        }
        c.close();
        return found;
    }

    /** Gán HS001, HS002, … cho mọi học viên chưa có mã (sắp xếp theo id). */
    private static void backfillStudentCodes(SQLiteDatabase db) {
        // SQLite API: truy vấn bảng bằng API query có tham số để tránh nối chuỗi SQL không an toàn.
        Cursor c = db.query(TBL_STUDENT, new String[]{ COL_S_ID },
                COL_S_CODE + " IS NULL OR " + COL_S_CODE + " = ''", null, null, null, COL_S_ID + " ASC");
        List<Long> ids = new ArrayList<>();
        while (c.moveToNext()) ids.add(c.getLong(c.getColumnIndexOrThrow(COL_S_ID)));
        c.close();

        int next = 1;
        for (long id : ids) {
            String code;
            do {
                code = String.format(Locale.US, "HS%03d", next++);
            } while (codeExists(db, TBL_STUDENT, COL_S_CODE, code));
            ContentValues cv = new ContentValues();
            cv.put(COL_S_CODE, code);
            // SQLite API: cập nhật bản ghi theo điều kiện khóa/WHERE đã chỉ định.
            db.update(TBL_STUDENT, cv, COL_S_ID + "=?", new String[]{ String.valueOf(id) });
        }
    }

    /** Kiểm tra mã học viên được sinh ra đã tồn tại hay chưa trong quá trình migration dữ liệu. */
    private static boolean codeExists(SQLiteDatabase db, String table, String codeColumn, String code) {
        // SQLite API: truy vấn bảng bằng API query có tham số để tránh nối chuỗi SQL không an toàn.
        Cursor c = db.query(table, new String[]{ COL_S_ID }, codeColumn + "=?",
                new String[]{ code }, null, null, null);
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    /** Thêm các khóa học tiếng Anh mặc định và các lớp mục tiêu của chúng khi chưa có. */
    private static void seedDefaultEnglishCourses(SQLiteDatabase db) {
        for (String name : Subject.DEFAULT_SUBJECTS) {
            ContentValues cv = new ContentValues();
            cv.put(COL_SUB_NAME, name);
            // SQLite API: thêm bản ghi và áp dụng chiến lược xử lý khi vi phạm ràng buộc UNIQUE.
            db.insertWithOnConflict(TBL_SUBJECT, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
        }
        // SQLite API: truy vấn bảng bằng API query có tham số để tránh nối chuỗi SQL không an toàn.
        Cursor c = db.query(TBL_SUBJECT, new String[]{ COL_SUB_ID, COL_SUB_NAME },
                null, null, null, null, null);
        while (c.moveToNext()) {
            long subjectId = c.getLong(c.getColumnIndexOrThrow(COL_SUB_ID));
            String courseName = c.getString(c.getColumnIndexOrThrow(COL_SUB_NAME));
            String[] levels = Subject.defaultLevelsFor(courseName);
            if (levels.length == 0) continue;
            // SQLite API: chạy truy vấn SQL có tham số và nhận kết quả dưới dạng Cursor.
            Cursor countCursor = db.rawQuery(
                    "SELECT COUNT(*) FROM " + TBL_SUBJECT_LEVEL + " WHERE " + COL_SL_SUB + " = ?",
                    new String[]{ String.valueOf(subjectId) });
            int existingLevels = 0;
            if (countCursor.moveToFirst()) existingLevels = countCursor.getInt(0);
            countCursor.close();
            if (existingLevels > 0) continue;
            for (String level : levels) {
                ContentValues lv = new ContentValues();
                lv.put(COL_SL_SUB, subjectId);
                lv.put(COL_SL_NAME, level);
                // SQLite API: thêm bản ghi và áp dụng chiến lược xử lý khi vi phạm ràng buộc UNIQUE.
                db.insertWithOnConflict(TBL_SUBJECT_LEVEL, null, lv, SQLiteDatabase.CONFLICT_IGNORE);
            }
        }
        c.close();
    }

    /** @param ifNotExists dùng true khi migration trên DB đã tồn tại */
    private static void createSubjectLevelsTable(SQLiteDatabase db, boolean ifNotExists) {
        String head = ifNotExists ? "CREATE TABLE IF NOT EXISTS " : "CREATE TABLE ";
        // SQLite API: thực thi câu lệnh SQL thay đổi schema/index không trả về Cursor.
        db.execSQL(head + TBL_SUBJECT_LEVEL + " (" +
                COL_SL_ID      + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_SL_SUB     + " INTEGER NOT NULL, " +
                COL_SL_NAME    + " TEXT NOT NULL, " +
                COL_SL_TEACHER + " INTEGER, " +
                "UNIQUE(" + COL_SL_SUB + ", " + COL_SL_NAME + "), " +
                "FOREIGN KEY(" + COL_SL_SUB + ") REFERENCES " + TBL_SUBJECT + "(" + COL_SUB_ID + ") ON DELETE CASCADE, " +
                "FOREIGN KEY(" + COL_SL_TEACHER + ") REFERENCES " + TBL_TEACHER + "(" + COL_T_ID + ") ON DELETE SET NULL)");
    }

    /**
     * Tạo các index phục vụ các bộ lọc enrollment thường dùng nhất. Index kết hợp giúp tăng tốc
     * tìm kiếm theo khóa học/lớp và cũng bao phủ các truy vấn chỉ lọc theo subject.
     */
    private static void createPerformanceIndexes(SQLiteDatabase db) {
        // SQLite API: thực thi câu lệnh SQL thay đổi schema/index không trả về Cursor.
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_enroll_subject_level ON "
                + TBL_ENROLL + "(" + COL_E_SUB + ", " + COL_E_LEVEL + ")");
    }

    /** Bật cưỡng chế foreign key của SQLite cho mọi kết nối được mở. */
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    // ===================================================================
    // STUDENT CRUD
    // ===================================================================
    /** Overload cũ thêm học viên mà không chỉ định mã. */
    public long insertStudent(String name, String level) {
        return insertStudent(null, name, level);
    }

    /** Thêm một học viên và ghi dấu thời gian ngày tạo. */
    public long insertStudent(String code, String name, String level) {
        // SQLite API: mở kết nối có quyền ghi để thực hiện thao tác thay đổi dữ liệu.
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_S_CODE,   code);
        cv.put(COL_S_NAME,   name);
        cv.put(COL_S_LEVEL,  level);
        cv.put(COL_S_CREATED, now());
        // SQLite API: thêm một bản ghi mới vào cơ sở dữ liệu.
        return db.insert(TBL_STUDENT, null, cv);
    }

    /** Overload cũ cập nhật học viên mà không thay đổi/đặt mã. */
    public int updateStudent(long id, String name, String level) {
        return updateStudent(id, null, name, level);
    }

    /** Cập nhật các trường hồ sơ học viên có thể chỉnh sửa theo primary key đã cho. */
    public int updateStudent(long id, String code, String name, String level) {
        // SQLite API: mở kết nối có quyền ghi để thực hiện thao tác thay đổi dữ liệu.
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_S_CODE,  code);
        cv.put(COL_S_NAME,  name);
        cv.put(COL_S_LEVEL, level);
        // SQLite API: cập nhật bản ghi theo điều kiện khóa/WHERE đã chỉ định.
        return db.update(TBL_STUDENT, cv, COL_S_ID + "=?", new String[]{ String.valueOf(id) });
    }

    /** Xóa một học viên; các dòng enrollment được xóa theo quy tắc cascade của database. */
    public int deleteStudent(long id) {
        // SQLite API: mở kết nối có quyền ghi để thực hiện thao tác thay đổi dữ liệu.
        SQLiteDatabase db = getWritableDatabase();
        // SQLite API: xóa bản ghi theo điều kiện khóa/WHERE đã chỉ định.
        return db.delete(TBL_STUDENT, COL_S_ID + "=?", new String[]{ String.valueOf(id) });
    }

    /** Trả về tất cả học viên sắp xếp theo tên theo thứ tự bảng chữ cái. */
    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        // SQLite API: truy vấn bảng bằng API query có tham số để tránh nối chuỗi SQL không an toàn.
        Cursor c = db.query(TBL_STUDENT, null, null, null, null, null, COL_S_NAME + " ASC");
        while (c.moveToNext()) list.add(readStudent(c));
        c.close();
        return list;
    }

    /** Tìm một học viên theo primary key, hoặc trả về {@code null} nếu không tìm thấy. */
    public Student getStudent(long id) {
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        // SQLite API: truy vấn bảng bằng API query có tham số để tránh nối chuỗi SQL không an toàn.
        Cursor c = db.query(TBL_STUDENT, null, COL_S_ID + "=?",
                new String[]{ String.valueOf(id) }, null, null, null);
        Student s = c.moveToFirst() ? readStudent(c) : null;
        c.close();
        return s;
    }

    /** Mã học viên trống kế tiếp, ví dụ HS001 → HS011 khi đã có HS001…HS010. */
    public String getNextStudentCode() {
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        return nextCode(getReadableDatabase(), TBL_STUDENT, COL_S_CODE, "HS");
    }

    /** True khi {@code code} đã được học viên khác dùng (rỗng/null luôn là false). */
    public boolean isStudentCodeTaken(String code, long excludeStudentId) {
        return isCodeTaken(TBL_STUDENT, COL_S_CODE, COL_S_ID, code, excludeStudentId);
    }

    // ===================================================================
    // TEACHER CRUD
    // ===================================================================
    /** Thêm giáo viên khi mã/tên hợp lệ; mã trùng sẽ bị SQLite bỏ qua. */
    public long insertTeacher(String code, String name) {
        if (code == null || code.trim().isEmpty() || name == null || name.trim().isEmpty()) return -1;
        // SQLite API: mở kết nối có quyền ghi để thực hiện thao tác thay đổi dữ liệu.
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_T_CODE, code.trim());
        cv.put(COL_T_NAME, name.trim());
        // SQLite API: thêm bản ghi và áp dụng chiến lược xử lý khi vi phạm ràng buộc UNIQUE.
        return db.insertWithOnConflict(TBL_TEACHER, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    /** Cập nhật một giáo viên sau khi xác thực mã vẫn là duy nhất. */
    public int updateTeacher(long id, String code, String name) {
        if (code == null || code.trim().isEmpty() || name == null || name.trim().isEmpty()) return 0;
        Teacher other = getTeacherByCode(code.trim());
        if (other != null && other.getTeacherId() != id) return 0;
        // SQLite API: mở kết nối có quyền ghi để thực hiện thao tác thay đổi dữ liệu.
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_T_CODE, code.trim());
        cv.put(COL_T_NAME, name.trim());
        // SQLite API: cập nhật bản ghi theo điều kiện khóa/WHERE đã chỉ định.
        return db.update(TBL_TEACHER, cv, COL_T_ID + "=?", new String[]{ String.valueOf(id) });
    }

    /** Xóa một giáo viên và bỏ phân công trên mọi lớp mà họ đã dạy. */
    public int deleteTeacher(long id) {
        // SQLite API: mở kết nối có quyền ghi để thực hiện thao tác thay đổi dữ liệu.
        SQLiteDatabase db = getWritableDatabase();
        // SQLite API: bắt đầu transaction để nhóm nhiều thay đổi thành một thao tác nguyên tử.
        db.beginTransaction();
        try {
            ContentValues cv = new ContentValues();
            cv.putNull(COL_SL_TEACHER);
            // SQLite API: cập nhật bản ghi theo điều kiện khóa/WHERE đã chỉ định.
            db.update(TBL_SUBJECT_LEVEL, cv, COL_SL_TEACHER + "=?", new String[]{ String.valueOf(id) });
            // SQLite API: xóa bản ghi theo điều kiện khóa/WHERE đã chỉ định.
            int rows = db.delete(TBL_TEACHER, COL_T_ID + "=?", new String[]{ String.valueOf(id) });
            // SQLite API: đánh dấu transaction thành công để các thay đổi được commit.
            db.setTransactionSuccessful();
            return rows;
        } finally {
            // SQLite API: kết thúc transaction; tự rollback nếu chưa được đánh dấu thành công.
            db.endTransaction();
        }
    }

    /** Trả về tất cả giáo viên sắp xếp theo mã hiển thị. */
    public List<Teacher> getAllTeachers() {
        List<Teacher> list = new ArrayList<>();
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        // SQLite API: truy vấn bảng bằng API query có tham số để tránh nối chuỗi SQL không an toàn.
        Cursor c = db.query(TBL_TEACHER, null, null, null, null, null, COL_T_CODE + " ASC");
        while (c.moveToNext()) list.add(readTeacher(c));
        c.close();
        return list;
    }

    /** Tìm một giáo viên theo primary key, hoặc trả về {@code null}. */
    public Teacher getTeacher(long id) {
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        // SQLite API: truy vấn bảng bằng API query có tham số để tránh nối chuỗi SQL không an toàn.
        Cursor c = db.query(TBL_TEACHER, null, COL_T_ID + "=?",
                new String[]{ String.valueOf(id) }, null, null, null);
        Teacher t = c.moveToFirst() ? readTeacher(c) : null;
        c.close();
        return t;
    }

    /** Tìm một giáo viên theo mã chính xác, hoặc trả về {@code null}. */
    public Teacher getTeacherByCode(String code) {
        if (code == null) return null;
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        // SQLite API: truy vấn bảng bằng API query có tham số để tránh nối chuỗi SQL không an toàn.
        Cursor c = db.query(TBL_TEACHER, null, COL_T_CODE + "=?",
                new String[]{ code.trim() }, null, null, null);
        Teacher t = c.moveToFirst() ? readTeacher(c) : null;
        c.close();
        return t;
    }

    /** Mã giáo viên trống kế tiếp, ví dụ GV001 → GV004 khi đã có GV001…GV003. */
    public String getNextTeacherCode() {
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        return nextCode(getReadableDatabase(), TBL_TEACHER, COL_T_CODE, "GV");
    }

    /** True khi {@code code} đã được giáo viên khác dùng (rỗng/null luôn là false). */
    public boolean isTeacherCodeTaken(String code, long excludeTeacherId) {
        return isCodeTaken(TBL_TEACHER, COL_T_CODE, COL_T_ID, code, excludeTeacherId);
    }

    /** Ánh xạ dòng Cursor hiện tại sang đối tượng domain Teacher. */
    private static Teacher readTeacher(Cursor c) {
        return new Teacher(
                c.getLong(c.getColumnIndexOrThrow(COL_T_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_T_CODE)),
                c.getString(c.getColumnIndexOrThrow(COL_T_NAME)));
    }

    // ===================================================================
    // SUBJECT CRUD
    // ===================================================================
    /** Thêm một tên khóa học duy nhất sau khi xác thực domain. */
    public long insertSubject(String name) {
        if (!Subject.isValidName(name)) return -1;
        String trimmed = name.trim();
        // SQLite API: mở kết nối có quyền ghi để thực hiện thao tác thay đổi dữ liệu.
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_SUB_NAME, trimmed);
        // SQLite API: thêm bản ghi và áp dụng chiến lược xử lý khi vi phạm ràng buộc UNIQUE.
        return db.insertWithOnConflict(TBL_SUBJECT, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    /** Đổi tên khóa học trong khi vẫn giữ quy tắc tên duy nhất. */
    public int updateSubject(long id, String newName) {
        if (!Subject.isValidName(newName)) return 0;
        String trimmed = newName.trim();
        Subject other = getSubjectByName(trimmed);
        if (other != null && other.getSubjectId() != id) return 0;
        // SQLite API: mở kết nối có quyền ghi để thực hiện thao tác thay đổi dữ liệu.
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_SUB_NAME, trimmed);
        // SQLite API: cập nhật bản ghi theo điều kiện khóa/WHERE đã chỉ định.
        return db.update(TBL_SUBJECT, cv, COL_SUB_ID + "=?", new String[]{ String.valueOf(id) });
    }

    /** Xóa một khóa học; nơi gọi cần đảm bảo trước là không còn học viên nào đăng ký. */
    public int deleteSubject(long id) {
        // SQLite API: mở kết nối có quyền ghi để thực hiện thao tác thay đổi dữ liệu.
        SQLiteDatabase db = getWritableDatabase();
        // SQLite API: xóa bản ghi theo điều kiện khóa/WHERE đã chỉ định.
        return db.delete(TBL_SUBJECT, COL_SUB_ID + "=?", new String[]{ String.valueOf(id) });
    }

    /** Trả về tất cả khóa học sắp xếp theo tên theo thứ tự bảng chữ cái. */
    public List<Subject> getAllSubjects() {
        List<Subject> list = new ArrayList<>();
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        // SQLite API: truy vấn bảng bằng API query có tham số để tránh nối chuỗi SQL không an toàn.
        Cursor c = db.query(TBL_SUBJECT, null, null, null, null, null, COL_SUB_NAME + " ASC");
        while (c.moveToNext()) {
            list.add(new Subject(
                    c.getLong(c.getColumnIndexOrThrow(COL_SUB_ID)),
                    c.getString(c.getColumnIndexOrThrow(COL_SUB_NAME))));
        }
        c.close();
        return list;
    }

    /** Tra cứu khóa học theo tên đã lưu chính xác. */
    public Subject getSubjectByName(String name) {
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        // SQLite API: truy vấn bảng bằng API query có tham số để tránh nối chuỗi SQL không an toàn.
        Cursor c = db.query(TBL_SUBJECT, null, COL_SUB_NAME + "=?",
                new String[]{ name }, null, null, null);
        Subject s = null;
        if (c.moveToFirst()) {
            s = new Subject(
                    c.getLong(c.getColumnIndexOrThrow(COL_SUB_ID)),
                    c.getString(c.getColumnIndexOrThrow(COL_SUB_NAME)));
        }
        c.close();
        return s;
    }

    /** Tra cứu khóa học theo primary key. */
    public Subject getSubjectById(long subjectId) {
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        // SQLite API: truy vấn bảng bằng API query có tham số để tránh nối chuỗi SQL không an toàn.
        Cursor c = db.query(TBL_SUBJECT, null, COL_SUB_ID + "=?",
                new String[]{ String.valueOf(subjectId) }, null, null, null);
        Subject s = null;
        if (c.moveToFirst()) {
            s = new Subject(
                    c.getLong(c.getColumnIndexOrThrow(COL_SUB_ID)),
                    c.getString(c.getColumnIndexOrThrow(COL_SUB_NAME)));
        }
        c.close();
        return s;
    }

    /** Số học viên đã đăng ký subject này (không thể xóa khi số lượng lớn hơn 0). */
    public int getEnrollmentCountForSubject(long subjectId) {
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        // SQLite API: chạy truy vấn SQL có tham số và nhận kết quả dưới dạng Cursor.
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TBL_ENROLL + " WHERE " + COL_E_SUB + " = ?",
                new String[]{ String.valueOf(subjectId) });
        int n = 0;
        if (c.moveToFirst()) n = c.getInt(0);
        c.close();
        return n;
    }

    // ===================================================================
    // SUBJECT LEVELS (lớp / band điểm theo từng khóa + giáo viên)
    // ===================================================================

    /** Các level đã sắp xếp của một subject, mỗi level kèm giáo viên được phân công (đã join). */
    public List<SubjectLevel> getLevelsForSubject(long subjectId) {
        List<SubjectLevel> list = new ArrayList<>();
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT lv." + COL_SL_ID + ", lv." + COL_SL_SUB + ", lv." + COL_SL_NAME + ", " +
                "lv." + COL_SL_TEACHER + ", t." + COL_T_CODE + " AS t_code, t." + COL_T_NAME + " AS t_name " +
                "FROM " + TBL_SUBJECT_LEVEL + " lv " +
                "LEFT JOIN " + TBL_TEACHER + " t ON t." + COL_T_ID + " = lv." + COL_SL_TEACHER + " " +
                "WHERE lv." + COL_SL_SUB + " = ? " +
                "ORDER BY lv." + COL_SL_ID + " ASC";
        // SQLite API: chạy truy vấn SQL có tham số và nhận kết quả dưới dạng Cursor.
        Cursor c = db.rawQuery(sql, new String[]{ String.valueOf(subjectId) });
        while (c.moveToNext()) {
            long teacherId = c.getLong(c.getColumnIndexOrThrow(COL_SL_TEACHER));
            String tCode = c.isNull(c.getColumnIndexOrThrow("t_code")) ? null : c.getString(c.getColumnIndexOrThrow("t_code"));
            String tName = c.isNull(c.getColumnIndexOrThrow("t_name")) ? null : c.getString(c.getColumnIndexOrThrow("t_name"));
            list.add(new SubjectLevel(
                    c.getLong(c.getColumnIndexOrThrow(COL_SL_ID)),
                    c.getLong(c.getColumnIndexOrThrow(COL_SL_SUB)),
                    c.getString(c.getColumnIndexOrThrow(COL_SL_NAME)),
                    teacherId, tCode, tName));
        }
        c.close();
        return list;
    }

    /** Tên các level đã sắp xếp của một subject (rỗng nếu không có). */
    public List<String> getLevelNamesForSubject(long subjectId) {
        List<String> list = new ArrayList<>();
        for (SubjectLevel lv : getLevelsForSubject(subjectId)) list.add(lv.getName());
        return list;
    }

    /** Giáo viên được phân công cho một lớp cụ thể của subject, hoặc null. */
    public Teacher getTeacherForLevel(long subjectId, String levelName) {
        if (levelName == null || levelName.trim().isEmpty()) return null;
        for (SubjectLevel lv : getLevelsForSubject(subjectId)) {
            if (levelName.trim().equals(lv.getName()) && lv.hasTeacher()) {
                return new Teacher(lv.getTeacherId(), lv.getTeacherCode(), lv.getTeacherName());
            }
        }
        return null;
    }

    /**
     * Tải bản xem trước các lớp của tất cả subject trong một truy vấn để RecyclerView subject không
     * phải truy vấn SQLite cho từng dòng. Thông tin giáo viên được join trong cùng truy vấn.
     *
     * @param maxChars độ dài xem trước tối đa cho mỗi subject; giá trị dài hơn sẽ bị cắt bớt kèm dấu ba chấm
     * @return subject id -> bản xem trước lớp đã định dạng
     */
    public Map<Long, String> getLevelPreviewsBySubject(int maxChars) {
        int safeMaxChars = Math.max(1, maxChars);
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT lv." + COL_SL_SUB + ", lv." + COL_SL_NAME + ", "
                + "t." + COL_T_CODE + ", t." + COL_T_NAME + " "
                + "FROM " + TBL_SUBJECT_LEVEL + " lv "
                + "LEFT JOIN " + TBL_TEACHER + " t ON t." + COL_T_ID + " = lv." + COL_SL_TEACHER + " "
                + "ORDER BY lv." + COL_SL_SUB + " ASC, lv." + COL_SL_ID + " ASC";

        Map<Long, StringBuilder> builders = new LinkedHashMap<>();
        // SQLite API: chạy truy vấn SQL có tham số và nhận kết quả dưới dạng Cursor.
        Cursor c = db.rawQuery(sql, null);
        while (c.moveToNext()) {
            long subjectId = c.getLong(0);
            String levelName = c.getString(1);
            String teacherCode = c.isNull(2) ? null : c.getString(2);
            String teacherName = c.isNull(3) ? null : c.getString(3);

            StringBuilder sb = builders.get(subjectId);
            if (sb == null) {
                sb = new StringBuilder();
                builders.put(subjectId, sb);
            }
            if (sb.length() > 0) sb.append(", ");
            sb.append(levelName);
            if (teacherCode != null && teacherName != null) {
                sb.append(" (").append(teacherCode).append(" - ").append(teacherName).append(')');
            }
        }
        c.close();

        Map<Long, String> result = new HashMap<>();
        for (Map.Entry<Long, StringBuilder> entry : builders.entrySet()) {
            String full = entry.getValue().toString();
            if (full.length() > safeMaxChars) {
                full = safeMaxChars == 1 ? "…" : full.substring(0, safeMaxChars - 1) + "…";
            }
            result.put(entry.getKey(), full);
        }
        return result;
    }

    /**
     * Trả về bảng tra cứu từ tên lớp sang nhãn giáo viên cho một subject. Phương thức thực hiện một
     * truy vấn join thông qua {@link #getLevelsForSubject(long)} và hữu ích khi hiển thị kết quả tìm kiếm.
     *
     * @param subjectId subject/khóa học được chọn
     * @return tên lớp -> nhãn hiển thị giáo viên; các lớp chưa phân công sẽ bị bỏ qua
     */
    public Map<String, String> getTeacherLabelsByLevel(long subjectId) {
        Map<String, String> result = new HashMap<>();
        for (SubjectLevel level : getLevelsForSubject(subjectId)) {
            String teacherLabel = level.teacherLabel();
            if (teacherLabel != null && !teacherLabel.trim().isEmpty()) {
                result.put(level.getName(), teacherLabel);
            }
        }
        return result;
    }

    /** Một dòng cho UI danh sách, ví dụ "TOEIC 300, TOEIC 500 (GV001 - Lan)" (bị cắt bớt nếu quá dài). */
    public String getLevelsPreviewLine(long subjectId, int maxChars) {
        List<SubjectLevel> levels = getLevelsForSubject(subjectId);
        if (levels.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < levels.size(); i++) {
            if (i > 0) sb.append(", ");
            SubjectLevel lv = levels.get(i);
            sb.append(lv.getName());
            String t = lv.teacherLabel();
            if (t != null) sb.append(" (").append(t).append(')');
        }
        String full = sb.toString();
        if (full.length() <= maxChars) return full;
        if (maxChars <= 1) return "…";
        return full.substring(0, maxChars - 1) + "…";
    }

    /** Thay thế toàn bộ level (và phân công giáo viên của chúng) của một subject (transaction). */
    public void replaceSubjectLevels(long subjectId, List<SubjectLevel> levels) {
        // SQLite API: mở kết nối có quyền ghi để thực hiện thao tác thay đổi dữ liệu.
        SQLiteDatabase db = getWritableDatabase();
        // SQLite API: bắt đầu transaction để nhóm nhiều thay đổi thành một thao tác nguyên tử.
        db.beginTransaction();
        try {
            // SQLite API: xóa bản ghi theo điều kiện khóa/WHERE đã chỉ định.
            db.delete(TBL_SUBJECT_LEVEL, COL_SL_SUB + "=?",
                    new String[]{ String.valueOf(subjectId) });
            if (levels != null) {
                for (SubjectLevel lv : levels) {
                    if (lv == null) continue;
                    String n = lv.getName();
                    if (n == null) continue;
                    n = n.trim();
                    if (n.isEmpty() || n.length() > SubjectLevelParser.MAX_LEVEL_NAME_LENGTH) continue;
                    ContentValues cv = new ContentValues();
                    cv.put(COL_SL_SUB, subjectId);
                    cv.put(COL_SL_NAME, n);
                    if (lv.getTeacherId() > 0) cv.put(COL_SL_TEACHER, lv.getTeacherId());
                    else cv.putNull(COL_SL_TEACHER);
                    // SQLite API: thêm bản ghi và áp dụng chiến lược xử lý khi vi phạm ràng buộc UNIQUE.
                    db.insertWithOnConflict(TBL_SUBJECT_LEVEL, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
                }
            }
            // SQLite API: đánh dấu transaction thành công để các thay đổi được commit.
            db.setTransactionSuccessful();
        } finally {
            // SQLite API: kết thúc transaction; tự rollback nếu chưa được đánh dấu thành công.
            db.endTransaction();
        }
    }

    /**
     * Thêm một lớp vào subject.
     * @return id dòng mới, hoặc -1 khi tên rỗng/quá dài hoặc đã được dùng trong subject
     */
    public long insertSubjectLevel(long subjectId, String name, long teacherId) {
        if (name == null) return -1;
        String n = name.trim();
        if (n.isEmpty() || n.length() > SubjectLevelParser.MAX_LEVEL_NAME_LENGTH) return -1;
        // SQLite API: mở kết nối có quyền ghi để thực hiện thao tác thay đổi dữ liệu.
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_SL_SUB, subjectId);
        cv.put(COL_SL_NAME, n);
        if (teacherId > 0) cv.put(COL_SL_TEACHER, teacherId);
        else cv.putNull(COL_SL_TEACHER);
        // SQLite API: thêm bản ghi và áp dụng chiến lược xử lý khi vi phạm ràng buộc UNIQUE.
        return db.insertWithOnConflict(TBL_SUBJECT_LEVEL, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    /**
     * Cập nhật một dòng lớp (tên và/hoặc giáo viên).
     * @return số dòng bị ảnh hưởng, hoặc 0 khi tên rỗng hoặc quá dài
     */
    public int updateSubjectLevel(long levelId, String newName, long teacherId) {
        if (newName == null) return 0;
        String n = newName.trim();
        if (n.isEmpty() || n.length() > SubjectLevelParser.MAX_LEVEL_NAME_LENGTH) return 0;
        // SQLite API: mở kết nối có quyền ghi để thực hiện thao tác thay đổi dữ liệu.
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_SL_NAME, n);
        if (teacherId > 0) cv.put(COL_SL_TEACHER, teacherId);
        else cv.putNull(COL_SL_TEACHER);
        // SQLite API: cập nhật bản ghi theo điều kiện khóa/WHERE đã chỉ định.
        return db.update(TBL_SUBJECT_LEVEL, cv, COL_SL_ID + "=?",
                new String[]{ String.valueOf(levelId) });
    }

    /**
     * True nếu có ít nhất một enrollment của subject này có {@code enrollment_level} bằng
     * {@code rankName} (sau khi trim; rank name rỗng trả về false).
     */
    public boolean isClassRankAssignedToStudent(long subjectId, String rankName) {
        if (rankName == null || rankName.trim().isEmpty()) return false;
        String t = rankName.trim();
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        // SQLite API: chạy truy vấn SQL có tham số và nhận kết quả dưới dạng Cursor.
        Cursor c = db.rawQuery(
                "SELECT 1 FROM " + TBL_ENROLL + " WHERE " + COL_E_SUB + " = ? "
                        + "AND TRIM(COALESCE(" + COL_E_LEVEL + ", '')) = ? LIMIT 1",
                new String[]{ String.valueOf(subjectId), t });
        boolean found = c.moveToFirst();
        c.close();
        return found;
    }

    /**
     * Nếu việc thay thế các rank của subject bằng {@code newLevelNames} sẽ làm mất một rank vẫn đang được lưu
     * trên một enrollment, trả về tên rank đó; ngược lại trả về null.
     */
    public String findSubjectLevelRemovalBlocked(long subjectId, List<String> newLevelNames) {
        List<String> oldLevels = getLevelNamesForSubject(subjectId);
        Set<String> newSet = new HashSet<>();
        if (newLevelNames != null) {
            for (String n : newLevelNames) {
                if (n == null) continue;
                String x = n.trim();
                if (!x.isEmpty()) newSet.add(x);
            }
        }
        for (String old : oldLevels) {
            if (old == null) continue;
            String ot = old.trim();
            if (ot.isEmpty()) continue;
            if (newSet.contains(ot)) continue;
            if (isClassRankAssignedToStudent(subjectId, ot)) return ot;
        }
        return null;
    }

    // ===================================================================
    // ENROLLMENT
    // ===================================================================

    /**
     * Đăng ký một học viên vào một subject.
     * {@code enrollmentLevel} có thể là null khi subject chưa định nghĩa rank hoặc rank không xác định.
     */
    public long enroll(long studentId, long subjectId, String enrollmentLevel) {
        // SQLite API: mở kết nối có quyền ghi để thực hiện thao tác thay đổi dữ liệu.
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_E_SID, studentId);
        cv.put(COL_E_SUB, subjectId);
        if (enrollmentLevel != null && !enrollmentLevel.trim().isEmpty()) {
            cv.put(COL_E_LEVEL, enrollmentLevel.trim());
        } else {
            cv.putNull(COL_E_LEVEL);
        }
        // SQLite API: thêm bản ghi và áp dụng chiến lược xử lý khi vi phạm ràng buộc UNIQUE.
        return db.insertWithOnConflict(TBL_ENROLL, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    /**
     * Tải mọi enrollment của một subject trong một truy vấn SQLite duy nhất.
     *
     * <p>Key của map là student id. Một key tồn tại với giá trị {@code null} nghĩa là
     * học viên đã đăng ký nhưng chưa chọn lớp/level mục tiêu. Việc giữ trạng thái enrollment
     * và dữ liệu level trong một lần tải giúp tránh hai truy vấn database cho mỗi dòng RecyclerView.</p>
     *
     * @param subjectId subject/khóa học cần tải enrollment
     * @return student id -> lớp/level mục tiêu đã lưu (có thể null)
     */
    public Map<Long, String> getEnrollmentLevelsForSubject(long subjectId) {
        Map<Long, String> levelsByStudent = new HashMap<>();
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        // SQLite API: truy vấn bảng bằng API query có tham số để tránh nối chuỗi SQL không an toàn.
        Cursor c = db.query(
                TBL_ENROLL,
                new String[]{ COL_E_SID, COL_E_LEVEL },
                COL_E_SUB + "=?",
                new String[]{ String.valueOf(subjectId) },
                null, null, null);
        while (c.moveToNext()) {
            long studentId = c.getLong(c.getColumnIndexOrThrow(COL_E_SID));
            int levelIndex = c.getColumnIndexOrThrow(COL_E_LEVEL);
            String level = null;
            if (!c.isNull(levelIndex)) {
                String raw = c.getString(levelIndex);
                if (raw != null && !raw.trim().isEmpty()) level = raw.trim();
            }
            levelsByStudent.put(studentId, level);
        }
        c.close();
        return levelsByStudent;
    }

    /** @return rank đã lưu của enrollment này, hoặc null nếu không có */
    public String getEnrollmentLevel(long studentId, long subjectId) {
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        // SQLite API: truy vấn bảng bằng API query có tham số để tránh nối chuỗi SQL không an toàn.
        Cursor c = db.query(TBL_ENROLL, new String[]{ COL_E_LEVEL },
                COL_E_SID + "=? AND " + COL_E_SUB + "=?",
                new String[]{ String.valueOf(studentId), String.valueOf(subjectId) },
                null, null, null);
        String out = null;
        if (c.moveToFirst()) {
            int idx = c.getColumnIndex(COL_E_LEVEL);
            if (idx >= 0 && !c.isNull(idx)) {
                String v = c.getString(idx);
                if (v != null && !v.trim().isEmpty()) out = v.trim();
            }
        }
        c.close();
        return out;
    }

    /** Cập nhật rank cho một enrollment đã có (không làm gì nếu chưa đăng ký). */
    public int setEnrollmentLevel(long studentId, long subjectId, String enrollmentLevel) {
        // SQLite API: mở kết nối có quyền ghi để thực hiện thao tác thay đổi dữ liệu.
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        if (enrollmentLevel == null || enrollmentLevel.trim().isEmpty()) {
            cv.putNull(COL_E_LEVEL);
        } else {
            cv.put(COL_E_LEVEL, enrollmentLevel.trim());
        }
        // SQLite API: cập nhật bản ghi theo điều kiện khóa/WHERE đã chỉ định.
        return db.update(TBL_ENROLL, cv,
                COL_E_SID + "=? AND " + COL_E_SUB + "=?",
                new String[]{ String.valueOf(studentId), String.valueOf(subjectId) });
    }

    /** Xóa cặp đăng ký học viên-khóa học. */
    public int unenroll(long studentId, long subjectId) {
        // SQLite API: mở kết nối có quyền ghi để thực hiện thao tác thay đổi dữ liệu.
        SQLiteDatabase db = getWritableDatabase();
        // SQLite API: xóa bản ghi theo điều kiện khóa/WHERE đã chỉ định.
        return db.delete(TBL_ENROLL,
                COL_E_SID + "=? AND " + COL_E_SUB + "=?",
                new String[]{ String.valueOf(studentId), String.valueOf(subjectId) });
    }

    /** Trả về việc học viên hiện có dòng enrollment cho khóa học hay không. */
    public boolean isEnrolled(long studentId, long subjectId) {
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        // SQLite API: truy vấn bảng bằng API query có tham số để tránh nối chuỗi SQL không an toàn.
        Cursor c = db.query(TBL_ENROLL, new String[]{ COL_E_ID },
                COL_E_SID + "=? AND " + COL_E_SUB + "=?",
                new String[]{ String.valueOf(studentId), String.valueOf(subjectId) },
                null, null, null);
        boolean res = c.moveToFirst();
        c.close();
        return res;
    }

    /** @return tất cả học viên đang học subject đã cho. */
    public List<Student> getStudentsBySubject(long subjectId) {
        List<Student> list = new ArrayList<>();
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        String sql =
                "SELECT s.* FROM " + TBL_STUDENT + " s " +
                "INNER JOIN " + TBL_ENROLL + " e ON e." + COL_E_SID + " = s." + COL_S_ID + " " +
                "WHERE e." + COL_E_SUB + " = ? " +
                "ORDER BY s." + COL_S_NAME + " ASC";
        // SQLite API: chạy truy vấn SQL có tham số và nhận kết quả dưới dạng Cursor.
        Cursor c = db.rawQuery(sql, new String[]{ String.valueOf(subjectId) });
        while (c.moveToNext()) list.add(readStudent(c));
        c.close();
        return list;
    }

    /**
     * Tìm kiếm: học viên đã đăng ký {@code subjectId}. Khi {@code enrollmentRank} không rỗng,
     * chỉ lấy các dòng có rank lớp đã lưu ({@code enrollments.enrollment_level}) khớp sau khi trim.
     */
    public List<Student> searchStudentsByLevelInSubject(long subjectId, String enrollmentRank) {
        List<Student> list = new ArrayList<>();
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        StringBuilder sql = new StringBuilder(
                "SELECT s.* FROM " + TBL_STUDENT + " s " +
                "INNER JOIN " + TBL_ENROLL + " e ON e." + COL_E_SID + " = s." + COL_S_ID + " " +
                "WHERE e." + COL_E_SUB + " = ? ");
        List<String> args = new ArrayList<>();
        args.add(String.valueOf(subjectId));
        if (enrollmentRank != null && !enrollmentRank.trim().isEmpty()) {
            sql.append("AND TRIM(COALESCE(e.").append(COL_E_LEVEL).append(", '')) = ? ");
            args.add(enrollmentRank.trim());
        }
        sql.append("ORDER BY s.").append(COL_S_NAME).append(" ASC");
        // SQLite API: chạy truy vấn SQL có tham số và nhận kết quả dưới dạng Cursor.
        Cursor c = db.rawQuery(sql.toString(), args.toArray(new String[0]));
        while (c.moveToNext()) list.add(readStudent(c));
        c.close();
        return list;
    }

    /**
     * Dựng tóm tắt enrollment cho mọi học viên bằng một truy vấn join.
     *
     * <p>Phương thức này dành cho màn hình danh sách học viên. Nó thay thế mẫu N+1 trước đây
     * trong đó adapter truy vấn lại SQLite mỗi lần bind một dòng.</p>
     *
     * @return student id -> chuỗi như {@code "IELTS (IELTS 6.5), TOEIC (TOEIC 650)"}
     */
    public Map<Long, String> getEnrollmentSummaryByStudent() {
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT e." + COL_E_SID + ", sub." + COL_SUB_NAME + ", e." + COL_E_LEVEL
                + " FROM " + TBL_ENROLL + " e "
                + "INNER JOIN " + TBL_SUBJECT + " sub ON sub." + COL_SUB_ID + " = e." + COL_E_SUB + " "
                + "ORDER BY e." + COL_E_SID + " ASC, sub." + COL_SUB_NAME + " ASC";

        Map<Long, StringBuilder> builders = new LinkedHashMap<>();
        // SQLite API: chạy truy vấn SQL có tham số và nhận kết quả dưới dạng Cursor.
        Cursor c = db.rawQuery(sql, null);
        while (c.moveToNext()) {
            long studentId = c.getLong(0);
            String subjectName = c.getString(1);
            String level = null;
            if (!c.isNull(2)) {
                String raw = c.getString(2);
                if (raw != null && !raw.trim().isEmpty()) level = raw.trim();
            }

            StringBuilder sb = builders.get(studentId);
            if (sb == null) {
                sb = new StringBuilder();
                builders.put(studentId, sb);
            }
            if (sb.length() > 0) sb.append(", ");
            sb.append(subjectName);
            if (level != null) sb.append(" (").append(level).append(')');
        }
        c.close();

        Map<Long, String> result = new HashMap<>();
        for (Map.Entry<Long, StringBuilder> entry : builders.entrySet()) {
            result.put(entry.getKey(), entry.getValue().toString());
        }
        return result;
    }

    /** @return danh sách tên subject (kèm rank nếu có) mà học viên đã đăng ký, dùng để hiển thị. */
    public String getEnrolledSubjectsText(long studentId) {
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT sub." + COL_SUB_NAME + ", e." + COL_E_LEVEL + " FROM " + TBL_SUBJECT + " sub " +
                "INNER JOIN " + TBL_ENROLL + " e ON e." + COL_E_SUB + " = sub." + COL_SUB_ID + " " +
                "WHERE e." + COL_E_SID + " = ? ORDER BY sub." + COL_SUB_NAME;
        // SQLite API: chạy truy vấn SQL có tham số và nhận kết quả dưới dạng Cursor.
        Cursor c = db.rawQuery(sql, new String[]{ String.valueOf(studentId) });
        StringBuilder sb = new StringBuilder();
        while (c.moveToNext()) {
            if (sb.length() > 0) sb.append(", ");
            String subName = c.getString(0);
            String rank = null;
            if (!c.isNull(1)) {
                String r = c.getString(1);
                if (r != null && !r.trim().isEmpty()) rank = r.trim();
            }
            if (rank != null) sb.append(subName).append(" (").append(rank).append(')');
            else sb.append(subName);
        }
        c.close();
        return sb.toString();
    }

    // ===================================================================
    // các hàm hỗ trợ
    // ===================================================================
    /** Ánh xạ dòng Cursor hiện tại sang đối tượng domain Student. */
    private static Student readStudent(Cursor c) {
        int codeIdx = c.getColumnIndex(COL_S_CODE);
        return new Student(
                c.getLong  (c.getColumnIndexOrThrow(COL_S_ID)),
                codeIdx >= 0 && !c.isNull(codeIdx) ? c.getString(codeIdx) : null,
                c.getString(c.getColumnIndexOrThrow(COL_S_NAME)),
                c.getString(c.getColumnIndexOrThrow(COL_S_LEVEL)),
                c.getString(c.getColumnIndexOrThrow(COL_S_CREATED)));
    }

    /** Mã trống kế tiếp với prefix đã cho, ví dụ HS001 khi đã có HS001…HS010. */
    private static String nextCode(SQLiteDatabase db, String table, String codeColumn, String prefix) {
        int max = 0;
        // SQLite API: chạy truy vấn SQL có tham số và nhận kết quả dưới dạng Cursor.
        Cursor c = db.rawQuery(
                "SELECT " + codeColumn + " FROM " + table + " WHERE " + codeColumn + " LIKE ?",
                new String[]{ prefix + "%" });
        while (c.moveToNext()) {
            String raw = c.getString(0);
            if (raw == null || raw.length() <= prefix.length()) continue;
            try {
                int n = Integer.parseInt(raw.substring(prefix.length()));
                if (n > max) max = n;
            } catch (NumberFormatException ignored) {
                // hậu tố không phải số — không thuộc dãy HS### / GV###
            }
        }
        c.close();
        return String.format(Locale.US, "%s%03d", prefix, max + 1);
    }

    /** Kiểm tra tính duy nhất dùng chung cho mã học viên và giáo viên khi chỉnh sửa các bản ghi hiện có. */
    private boolean isCodeTaken(String table, String codeColumn, String idColumn,
                                String code, long excludeId) {
        if (code == null || code.trim().isEmpty()) return false;
        // SQLite API: mở kết nối đọc để truy vấn dữ liệu cục bộ.
        SQLiteDatabase db = getReadableDatabase();
        // SQLite API: truy vấn bảng bằng API query có tham số để tránh nối chuỗi SQL không an toàn.
        Cursor c = db.query(table, new String[]{ idColumn },
                codeColumn + "=? AND " + idColumn + " != ?",
                new String[]{ code.trim(), String.valueOf(excludeId) },
                null, null, null);
        boolean taken = c.moveToFirst();
        c.close();
        return taken;
    }

    /** Trả về timestamp cục bộ hiện tại theo định dạng lưu trong bảng student. */
    private static String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
    }
}
