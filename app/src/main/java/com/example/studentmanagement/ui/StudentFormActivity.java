package com.example.studentmanagement.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.studentmanagement.R;
import com.example.studentmanagement.data.DatabaseHelper;
import com.example.studentmanagement.data.Student;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Form đa năng: tạo HOẶC sửa học sinh.
 * Mỗi học sinh có một mã duy nhất (HS001…) để phân biệt các học sinh trùng tên.
 * Chế độ sửa được kích hoạt khi truyền {@link #EXTRA_STUDENT_ID}.
 */
public class StudentFormActivity extends AppCompatActivity {

    public static final String EXTRA_STUDENT_ID = "student_id";

    private DatabaseHelper db;
    private long studentId = -1L;

    /** Khởi tạo chế độ thêm/sửa, kiểm tra form và lưu bản ghi học sinh. */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Android Activity API: nạp file layout XML làm giao diện cho màn hình hiện tại.
        setContentView(R.layout.activity_student_form);

        db = DatabaseHelper.getInstance(this);
        studentId = getIntent().getLongExtra(EXTRA_STUDENT_ID, -1L);
        boolean editMode = studentId > 0;

        Toolbar toolbar = findViewById(R.id.toolbar);
        if (editMode) {
            toolbar.setTitle(R.string.student_form_edit);
        }
        // Android callback: xử lý nút Back trên Toolbar.
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.inflateMenu(R.menu.menu_common);
        // Android callback: xử lý thao tác chọn item trên menu Toolbar.
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_home) {
                Intent homeIntent = new Intent(this, MainActivity.class);
                homeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                // Android Intent API: điều hướng sang Activity đích.
                startActivity(homeIntent);
                return true;
            }
            return false;
        });

        TextInputEditText etCode = findViewById(R.id.etStudentCode);
        TextInputEditText etName = findViewById(R.id.etName);

        if (editMode) {
            Student s = db.getStudent(studentId);
            if (s != null) {
                etCode.setText(s.getCode());
                etName.setText(s.getName());
            }
        } else {
            etCode.setText(db.getNextStudentCode());
        }

        MaterialButton btnSave = findViewById(R.id.btnSave);
        // Android callback: đọc, kiểm tra và lưu dữ liệu khi người dùng nhấn Lưu.
        btnSave.setOnClickListener(v -> {
            btnSave.setEnabled(false);

            // Đóng IME và bỏ focus để phần đang soạn / buffer được ghi nhận
            // trước khi đọc các trường (tránh phải nhấn Lưu lần thứ hai).
            View focused = getCurrentFocus();
            InputMethodManager imm =
                    // Android System Service API: lấy InputMethodManager để điều khiển bàn phím mềm.
                    (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (focused != null && imm != null) {
                imm.hideSoftInputFromWindow(focused.getWindowToken(), 0);
                focused.clearFocus();
            } else {
                etName.clearFocus();
                etCode.clearFocus();
            }

            // Android View API: đưa thao tác vào UI message queue để chạy sau khi View hoàn tất cập nhật hiện tại.
            v.post(() -> {
                String code = etCode.getText() == null ? "" : etCode.getText().toString().trim();
                String name = etName.getText() == null ? "" : etName.getText().toString().trim();

                if (code.isEmpty()) {
                    etCode.setError(getString(R.string.error_student_code_required));
                    etCode.requestFocus();
                    btnSave.setEnabled(true);
                    return;
                }
                if (db.isStudentCodeTaken(code, studentId)) {
                    etCode.setError(getString(R.string.toast_student_code_exists));
                    etCode.requestFocus();
                    btnSave.setEnabled(true);
                    return;
                }
                if (name.isEmpty()) {
                    etName.setError(getString(R.string.error_student_name_required));
                    etName.requestFocus();
                    btnSave.setEnabled(true);
                    return;
                }

                if (editMode) {
                    Student current = db.getStudent(studentId);
                    String keepLevel = "";
                    if (current != null && current.getLevel() != null) {
                        keepLevel = current.getLevel();
                    }
                    db.updateStudent(studentId, code, name, keepLevel);
                    // Android Toast API: hiển thị thông báo ngắn cho người dùng.
                    Toast.makeText(this, R.string.toast_student_updated, Toast.LENGTH_SHORT).show();
                } else {
                    db.insertStudent(code, name, "");
                    // Android Toast API: hiển thị thông báo ngắn cho người dùng.
                    Toast.makeText(this, R.string.toast_student_added, Toast.LENGTH_SHORT).show();
                }
                finish();
            });
        });
    }
}
