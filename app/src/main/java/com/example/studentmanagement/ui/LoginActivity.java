package com.example.studentmanagement.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagement.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Màn hình đăng nhập — chặn truy cập ứng dụng bằng một tài khoản nhân viên mặc định.
 * Thông tin đăng nhập được hardcode cho ứng dụng bài tập này: admin / admin.
 */
public class LoginActivity extends AppCompatActivity {

    /** Tài khoản nhân viên mặc định (chỉ dùng cho bài tập — không an toàn cho môi trường production). */
    static final String DEFAULT_USERNAME = "admin";
    static final String DEFAULT_PASSWORD = "admin";

    private TextInputLayout usernameLayout;
    private TextInputLayout passwordLayout;
    private TextInputEditText usernameInput;
    private TextInputEditText passwordInput;

    /** Gắn các view đăng nhập và thiết lập hành động gửi. */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Android Activity API: nạp file layout XML làm giao diện cho màn hình hiện tại.
        setContentView(R.layout.activity_login);

        usernameLayout = findViewById(R.id.usernameLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        usernameInput = findViewById(R.id.usernameInput);
        passwordInput = findViewById(R.id.passwordInput);
        MaterialButton loginButton = findViewById(R.id.loginButton);

        // Android callback: xử lý thao tác nhấn của người dùng trên thành phần giao diện.
        loginButton.setOnClickListener(v -> attemptLogin());
    }

    /** Kiểm tra các trường bắt buộc, xác thực thông tin đăng nhập và mở màn hình chính khi thành công. */
    private void attemptLogin() {
        String username = usernameInput.getText() == null ? "" : usernameInput.getText().toString().trim();
        String password = passwordInput.getText() == null ? "" : passwordInput.getText().toString();

        boolean valid = true;
        if (TextUtils.isEmpty(username)) {
            usernameLayout.setError(getString(R.string.login_error_username_required));
            valid = false;
        } else {
            usernameLayout.setError(null);
        }
        if (TextUtils.isEmpty(password)) {
            passwordLayout.setError(getString(R.string.login_error_password_required));
            valid = false;
        } else {
            passwordLayout.setError(null);
        }
        if (!valid) {
            return;
        }

        if (isValidCredentials(username, password)) {
            // Android Intent API: điều hướng sang Activity đích.
            startActivity(new Intent(this, MainActivity.class));
            finish();
        } else {
            // Android Toast API: hiển thị thông báo ngắn cho người dùng.
            Toast.makeText(this, R.string.login_error_invalid, Toast.LENGTH_SHORT).show();
        }
    }

    /** Kiểm tra thông tin đăng nhập thuần túy, để static để có thể unit test mà không cần Android. */
    static boolean isValidCredentials(String username, String password) {
        return DEFAULT_USERNAME.equals(username) && DEFAULT_PASSWORD.equals(password);
    }
}
