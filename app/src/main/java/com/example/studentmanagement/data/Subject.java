package com.example.studentmanagement.data;

/**
 * Domain model của môn học — một khóa học tại trung tâm tiếng Anh (TOEIC, IELTS, …).
 * {@link #DEFAULT_SUBJECTS} và {@link #defaultLevelsFor(String)} được seed ở lần cài đặt đầu tiên.
 */
public class Subject {
    public static final String TOEIC     = "TOEIC";
    public static final String IELTS     = "IELTS";
    public static final String VSTEP     = "VSTEP";
    public static final String GIAO_TIEP = "Giao tiếp";

    /** Các khóa học ban đầu được thêm khi database được tạo. */
    public static final String[] DEFAULT_SUBJECTS = { TOEIC, IELTS, VSTEP, GIAO_TIEP };

    private static final int MAX_NAME_LENGTH = 120;

    private long subjectId;
    private String subjectName;

    /** Constructor rỗng để tạo object đơn giản và mapping với database. */
    public Subject() {}

    /** Tạo course model kèm khóa chính trong database. */
    public Subject(long subjectId, String subjectName) {
        this.subjectId = subjectId;
        this.subjectName = subjectName;
    }

    /** Tạo course model mới chưa lưu. */
    public Subject(String subjectName) {
        this(-1L, subjectName);
    }

    /** @return khóa chính trong database của khóa học. */
    public long getSubjectId() { return subjectId; }

    /** Cập nhật database id của khóa học mà model này đại diện. */
    public void setSubjectId(long subjectId) { this.subjectId = subjectId; }

    /** @return tên hiển thị của khóa học. */
    public String getSubjectName() { return subjectName; }

    /** Đặt tên hiển thị của khóa học. */
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    /** @return true nếu {@code name} không rỗng sau khi trim và không vượt quá độ dài tối đa. */
    public static boolean isValidName(String name) {
        if (name == null) return false;
        String t = name.trim();
        return !t.isEmpty() && t.length() <= MAX_NAME_LENGTH;
    }

    /**
     * Các lớp mục tiêu / dải điểm của một khóa học được seed.
     * Mảng rỗng nghĩa là khóa học chưa có lớp cài sẵn (người dùng có thể thêm trong form).
     */
    public static String[] defaultLevelsFor(String courseName) {
        if (courseName == null) return new String[0];
        switch (courseName) {
            case TOEIC:
                return new String[]{ "TOEIC 300", "TOEIC 450", "TOEIC 500", "TOEIC 650", "TOEIC 800" };
            case IELTS:
                return new String[]{ "IELTS 5.0", "IELTS 5.5", "IELTS 6.0", "IELTS 6.5", "IELTS 7.0" };
            case VSTEP:
                return new String[]{ "VSTEP B1", "VSTEP B2", "VSTEP C1" };
            case GIAO_TIEP:
                return new String[]{ "Starter", "Elementary", "Pre-Intermediate", "Intermediate" };
            default:
                return new String[0];
        }
    }

    /** Trả về tên khóa học để Subject có thể được hiển thị trực tiếp bởi các adapter đơn giản. */
    @Override
    public String toString() {
        return subjectName;
    }
}
