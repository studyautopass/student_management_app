package com.example.studentmanagement.data;

/**
 * Domain model của giáo viên. Tương ứng với bảng `teachers` trong SQLite.
 * {@code code} là id ngắn duy nhất hiển thị cho người dùng, ví dụ "GV001".
 */
public class Teacher {
    private long teacherId;     // INTEGER PRIMARY KEY AUTOINCREMENT
    private String code;        // duy nhất, ví dụ GV001
    private String name;        // họ tên đầy đủ

    /** Constructor rỗng để tạo object đơn giản và mapping với database. */
    public Teacher() {}

    /** Tạo teacher model đầy đủ dữ liệu, đọc từ SQLite. */
    public Teacher(long teacherId, String code, String name) {
        this.teacherId = teacherId;
        this.code = code;
        this.name = name;
    }

    /** Tạo teacher model mới chưa lưu. */
    public Teacher(String code, String name) {
        this(-1L, code, name);
    }

    /** @return khóa chính trong database của giáo viên. */
    public long getTeacherId() { return teacherId; }

    /** Cập nhật database id của giáo viên mà model này đại diện. */
    public void setTeacherId(long teacherId) { this.teacherId = teacherId; }

    /** @return mã giáo viên duy nhất hiển thị trên UI. */
    public String getCode() { return code; }

    /** Đặt mã giáo viên duy nhất. */
    public void setCode(String code) { this.code = code; }

    /** @return họ tên đầy đủ của giáo viên. */
    public String getName() { return name; }

    /** Đặt họ tên đầy đủ của giáo viên. */
    public void setName(String name) { this.name = name; }

    /** "GV001 - Nguyễn Thị Lan" — nhãn dùng trong mọi dropdown / danh sách. */
    public String displayLabel() {
        return code + " - " + name;
    }

    /** Trả về chuỗi biểu diễn thân thiện với developer, dùng khi debug. */
    @Override
    public String toString() {
        return "Teacher{" +
                "id=" + teacherId +
                ", code='" + code + '\'' +
                ", name='" + name + '\'' +
                '}';
    }
}
