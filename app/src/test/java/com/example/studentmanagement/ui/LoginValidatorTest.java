package com.example.studentmanagement.ui;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit test cho việc kiểm tra thông tin đăng nhập trong {@link LoginActivity#isValidCredentials}.
 */
public class LoginValidatorTest {

    /** Kiểm tra thông tin demo đã cấu hình được chấp nhận. */
    @Test
    public void correctCredentials_areAccepted() {
        assertTrue(LoginActivity.isValidCredentials("admin", "admin"));
    }

    /** Kiểm tra username khác với username admin đã cấu hình bị từ chối. */
    @Test
    public void wrongUsername_isRejected() {
        assertFalse(LoginActivity.isValidCredentials("Admin", "admin"));
        assertFalse(LoginActivity.isValidCredentials("user", "admin"));
    }

    /** Kiểm tra mật khẩu sai bị từ chối. */
    @Test
    public void wrongPassword_isRejected() {
        assertFalse(LoginActivity.isValidCredentials("admin", "Admin"));
        assertFalse(LoginActivity.isValidCredentials("admin", "1234"));
    }

    /** Kiểm tra thông tin trống hoặc null bị từ chối an toàn. */
    @Test
    public void blankOrNull_credentialsAreRejected() {
        assertFalse(LoginActivity.isValidCredentials("", "admin"));
        assertFalse(LoginActivity.isValidCredentials("admin", ""));
        assertFalse(LoginActivity.isValidCredentials("", ""));
        assertFalse(LoginActivity.isValidCredentials(null, "admin"));
        assertFalse(LoginActivity.isValidCredentials("admin", null));
    }
}
