package com.example.studentmanagement.data;

/**
 * Domain model cho một lượt đăng ký khóa học của học viên.
 *
 * <p>Database đảm bảo mỗi {@code studentId + subjectId} chỉ có một dòng. Trường tùy chọn
 * {@code enrollmentLevel} lưu lớp/mức mục tiêu đã chọn trong khóa học đó.</p>
 */
public class Enrollment {
    private long enrollmentId;
    private long studentId;
    private long subjectId;
    private String enrollmentLevel;

    /** Constructor rỗng để tạo object đơn giản / mapping. */
    public Enrollment() {}

    /** Tạo enrollment model với đầy đủ dữ liệu. */
    public Enrollment(long enrollmentId, long studentId, long subjectId, String enrollmentLevel) {
        this.enrollmentId = enrollmentId;
        this.studentId = studentId;
        this.subjectId = subjectId;
        this.enrollmentLevel = enrollmentLevel;
    }

    /** Constructor tương thích ngược cho các dòng enrollment chưa chọn lớp. */
    public Enrollment(long enrollmentId, long studentId, long subjectId) {
        this(enrollmentId, studentId, subjectId, null);
    }

    /** Tạo enrollment mới chưa lưu, có thể kèm lớp/mức mục tiêu. */
    public Enrollment(long studentId, long subjectId, String enrollmentLevel) {
        this(-1L, studentId, subjectId, enrollmentLevel);
    }

    /** Constructor tương thích ngược cho enrollment mới không có thông tin lớp. */
    public Enrollment(long studentId, long subjectId) {
        this(-1L, studentId, subjectId, null);
    }

    /** @return khóa chính trong database của dòng enrollment này. */
    public long getEnrollmentId() { return enrollmentId; }

    /** Cập nhật giá trị khóa chính trong database mà model này đại diện. */
    public void setEnrollmentId(long enrollmentId) { this.enrollmentId = enrollmentId; }

    /** @return id của học viên đã đăng ký. */
    public long getStudentId() { return studentId; }

    /** Gắn enrollment model này với một student id. */
    public void setStudentId(long studentId) { this.studentId = studentId; }

    /** @return id của khóa học/môn học. */
    public long getSubjectId() { return subjectId; }

    /** Gắn enrollment model này với một course/subject id. */
    public void setSubjectId(long subjectId) { this.subjectId = subjectId; }

    /** @return lớp/mức mục tiêu đã chọn, hoặc {@code null} nếu chưa gán. */
    public String getEnrollmentLevel() { return enrollmentLevel; }

    /** Lưu lớp/mức mục tiêu đã chọn cho enrollment model này. */
    public void setEnrollmentLevel(String enrollmentLevel) { this.enrollmentLevel = enrollmentLevel; }
}
