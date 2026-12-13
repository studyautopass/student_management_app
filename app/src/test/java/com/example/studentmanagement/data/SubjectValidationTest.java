package com.example.studentmanagement.data;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Unit test cho việc kiểm tra hợp lệ tên khóa học trong {@link Subject}. */
public class SubjectValidationTest {

    /** Tên khóa học hợp lệ, không rỗng, phải được chấp nhận sau khi trim. */
    @Test
    public void validName_isAccepted() {
        assertTrue(Subject.isValidName("IELTS Academic"));
        assertTrue(Subject.isValidName("  TOEIC  "));
    }

    /** Tên rỗng, null hoặc quá dài phải bị từ chối. */
    @Test
    public void invalidName_isRejected() {
        assertFalse(Subject.isValidName(null));
        assertFalse(Subject.isValidName("   "));
        assertFalse(Subject.isValidName("x".repeat(121)));
    }
}
