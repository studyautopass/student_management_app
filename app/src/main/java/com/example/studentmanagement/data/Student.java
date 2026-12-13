package com.example.studentmanagement.data;

/**
 * Domain model của học viên.
 * Tương ứng với bảng `students` trong SQLite.
 * {@code code} là id ngắn duy nhất hiển thị cho người dùng, ví dụ "HS001" — hiển thị
 * ở mọi nơi có học viên để phân biệt các học viên trùng tên.
 */
public class Student {
    private long studentId;     // INTEGER PRIMARY KEY AUTOINCREMENT
    private String code;        // duy nhất, ví dụ HS001
    private String name;        // họ tên đầy đủ
    private String level;       // ví dụ "TOEIC 500", "IELTS 5.0", "Beginner", ...
    private String createdDate; // ISO-8601 (yyyy-MM-dd HH:mm:ss)

    /** Constructor rỗng để tạo object đơn giản và mapping với database. */
    public Student() {}

    /** Tạo student model đầy đủ dữ liệu, đọc từ SQLite. */
    public Student(long studentId, String code, String name, String level, String createdDate) {
        this.studentId = studentId;
        this.code = code;
        this.name = name;
        this.level = level;
        this.createdDate = createdDate;
    }

    /** Constructor cũ không có code (code được gán riêng). */
    public Student(long studentId, String name, String level, String createdDate) {
        this(studentId, null, name, level, createdDate);
    }

    /** Tạo student model mới chưa lưu. */
    public Student(String code, String name, String level, String createdDate) {
        this(-1L, code, name, level, createdDate);
    }

    /** @return khóa chính trong database của học viên. */
    public long getStudentId() { return studentId; }

    /** Cập nhật database id của học viên mà model này đại diện. */
    public void setStudentId(long studentId) { this.studentId = studentId; }

    /** @return mã học viên duy nhất hiển thị trên UI. */
    public String getCode() { return code; }

    /** Đặt mã học viên duy nhất. */
    public void setCode(String code) { this.code = code; }

    /** @return họ tên đầy đủ của học viên. */
    public String getName() { return name; }

    /** Đặt họ tên đầy đủ của học viên. */
    public void setName(String name) { this.name = name; }

    /** @return trình độ/mức xếp lớp chung lưu trong hồ sơ học viên. */
    public String getLevel() { return level; }

    /** Đặt trình độ/mức xếp lớp chung của học viên. */
    public void setLevel(String level) { this.level = level; }

    /** @return timestamp tạo được lưu trong SQLite. */
    public String getCreatedDate() { return createdDate; }

    /** Đặt timestamp tạo được lưu trong model này. */
    public void setCreatedDate(String createdDate) { this.createdDate = createdDate; }

    /** "HS001 - Nguyễn Văn An" — nhãn dùng trong mọi danh sách / dropdown. */
    public String displayLabel() {
        if (code == null || code.trim().isEmpty()) return name;
        return code + " - " + name;
    }

    /** Trả về chuỗi biểu diễn thân thiện với developer, dùng khi debug. */
    @Override
    public String toString() {
        return "Student{" +
                "id=" + studentId +
                ", code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", level='" + level + '\'' +
                ", createdDate='" + createdDate + '\'' +
                '}';
    }
}
