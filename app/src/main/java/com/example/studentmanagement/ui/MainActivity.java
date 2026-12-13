package com.example.studentmanagement.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.studentmanagement.R;

/**
 * Màn hình chính — menu đơn giản điều hướng người dùng đến các chức năng.
 */
public class MainActivity extends AppCompatActivity {

    /** Tạo menu chính và điều hướng từng thẻ đến Activity chức năng tương ứng. */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Android Activity API: nạp file layout XML làm giao diện cho màn hình hiện tại.
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Android callback: xử lý thao tác nhấn của người dùng trên thành phần giao diện.
        findViewById(R.id.btnStudents).setOnClickListener(v ->
                // Android Intent API: điều hướng sang Activity đích.
                startActivity(new Intent(this, StudentListActivity.class)));
        findViewById(R.id.btnStudents).setContentDescription(
                getString(R.string.menu_students) + ". " + getString(R.string.menu_students_desc));

        // Android callback: xử lý thao tác nhấn của người dùng trên thành phần giao diện.
        findViewById(R.id.btnSubjects).setOnClickListener(v ->
                // Android Intent API: điều hướng sang Activity đích.
                startActivity(new Intent(this, SubjectListActivity.class)));
        findViewById(R.id.btnSubjects).setContentDescription(
                getString(R.string.menu_subjects) + ". " + getString(R.string.menu_subjects_desc));

        // Android callback: xử lý thao tác nhấn của người dùng trên thành phần giao diện.
        findViewById(R.id.btnEnroll).setOnClickListener(v ->
                // Android Intent API: điều hướng sang Activity đích.
                startActivity(new Intent(this, EnrollmentActivity.class)));
        findViewById(R.id.btnEnroll).setContentDescription(
                getString(R.string.menu_enroll) + ". " + getString(R.string.menu_enroll_desc));

        // Android callback: xử lý thao tác nhấn của người dùng trên thành phần giao diện.
        findViewById(R.id.btnTeachers).setOnClickListener(v ->
                // Android Intent API: điều hướng sang Activity đích.
                startActivity(new Intent(this, TeacherListActivity.class)));
        findViewById(R.id.btnTeachers).setContentDescription(
                getString(R.string.menu_teachers) + ". " + getString(R.string.menu_teachers_desc));

        // Android callback: thực hiện tìm kiếm theo điều kiện người dùng đã chọn.
        findViewById(R.id.btnSearch).setOnClickListener(v ->
                // Android Intent API: điều hướng sang Activity đích.
                startActivity(new Intent(this, SearchActivity.class)));
        findViewById(R.id.btnSearch).setContentDescription(
                getString(R.string.menu_search) + ". " + getString(R.string.menu_search_desc));

        // Android callback: xử lý đăng xuất và quay lại màn hình đăng nhập.
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            Intent logoutIntent = new Intent(this, LoginActivity.class);
            logoutIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            // Android Intent API: điều hướng sang Activity đích.
            startActivity(logoutIntent);
        });
    }
}
