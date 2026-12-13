package com.example.studentmanagement.data;

/**
 * Một lớp / dải điểm mục tiêu trong khóa học (ví dụ "TOEIC 500" trong TOEIC),
 * có thể do một giáo viên giảng dạy. Tương ứng với `subject_levels` join với `teachers`.
 */
public class SubjectLevel {
    private long id;            // INTEGER PRIMARY KEY AUTOINCREMENT
    private long subjectId;     // FK subjects.id
    private String name;        // tên lớp / dải điểm, duy nhất trong mỗi môn
    private long teacherId;     // FK teachers.id — 0 nghĩa là chưa gán
    private String teacherCode; // join từ teachers (null khi chưa gán)
    private String teacherName; // join từ teachers (null khi chưa gán)

    /** Constructor rỗng để tạo object đơn giản và mapping với database. */
    public SubjectLevel() {}

    /** Tạo model lớp/mức mục tiêu đầy đủ dữ liệu, gồm cả dữ liệu giáo viên (nếu có). */
    public SubjectLevel(long id, long subjectId, String name, long teacherId,
                        String teacherCode, String teacherName) {
        this.id = id;
        this.subjectId = subjectId;
        this.name = name;
        this.teacherId = teacherId;
        this.teacherCode = teacherCode;
        this.teacherName = teacherName;
    }

    /** Level đơn giản không gán giáo viên — dùng khi lưu từ form. */
    public SubjectLevel(long subjectId, String name, long teacherId) {
        this(-1L, subjectId, name, teacherId, null, null);
    }

    /** @return khóa chính trong database của dòng lớp/mức mục tiêu. */
    public long getId() { return id; }

    /** Cập nhật database id mà model này đại diện. */
    public void setId(long id) { this.id = id; }

    /** @return id của khóa học chứa lớp này. */
    public long getSubjectId() { return subjectId; }

    /** Đặt id của khóa học chứa lớp này. */
    public void setSubjectId(long subjectId) { this.subjectId = subjectId; }

    /** @return tên lớp/mức mục tiêu. */
    public String getName() { return name; }

    /** Đặt tên lớp/mức mục tiêu. */
    public void setName(String name) { this.name = name; }

    /** @return id giáo viên được gán, hoặc {@code 0} nếu chưa gán. */
    public long getTeacherId() { return teacherId; }

    /** Đặt id giáo viên được gán; dùng {@code 0} để biểu thị chưa gán. */
    public void setTeacherId(long teacherId) { this.teacherId = teacherId; }

    /** @return mã giáo viên được join, hoặc {@code null} nếu chưa gán giáo viên. */
    public String getTeacherCode() { return teacherCode; }

    /** Đặt mã giáo viên (join/hiển thị) cho model này. */
    public void setTeacherCode(String teacherCode) { this.teacherCode = teacherCode; }

    /** @return tên giáo viên được join, hoặc {@code null} nếu chưa gán giáo viên. */
    public String getTeacherName() { return teacherName; }

    /** Đặt tên giáo viên (join/hiển thị) cho model này. */
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }

    /** True khi lớp này đã được gán giáo viên. */
    public boolean hasTeacher() { return teacherId > 0; }

    /** "GV001 - Nguyễn Thị Lan" hoặc null khi chưa gán. */
    public String teacherLabel() {
        if (!hasTeacher()) return null;
        return teacherCode + " - " + teacherName;
    }

    /** Trả về chuỗi biểu diễn thân thiện với developer, dùng khi debug. */
    @Override
    public String toString() {
        return "SubjectLevel{" +
                "id=" + id +
                ", subjectId=" + subjectId +
                ", name='" + name + '\'' +
                ", teacherId=" + teacherId +
                '}';
    }
}
