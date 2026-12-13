package com.example.studentmanagement.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagement.R;
import com.example.studentmanagement.data.DatabaseHelper;
import com.example.studentmanagement.data.Student;
import com.example.studentmanagement.ui.adapters.StudentAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

/**
 * Hiển thị tất cả học sinh và điều hướng các thao tác thêm/sửa/xóa. Việc đọc cơ sở dữ liệu chỉ thực hiện một lần
 * trong {@link #reload()} và dữ liệu kết quả được truyền cho adapter.
 */
public class StudentListActivity extends AppCompatActivity implements StudentAdapter.Listener {

    private DatabaseHelper db;
    private StudentAdapter adapter;
    private TextView emptyView;

    /** Cấu hình điều hướng toolbar, RecyclerView và thao tác thêm học sinh. */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Android Activity API: nạp file layout XML làm giao diện cho màn hình hiện tại.
        setContentView(R.layout.activity_student_list);

        Toolbar toolbar = findViewById(R.id.toolbar);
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

        db = DatabaseHelper.getInstance(this);
        adapter = new StudentAdapter(this);

        RecyclerView rv = findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        emptyView = findViewById(R.id.emptyView);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        // Android callback: mở màn hình/dialog tạo dữ liệu mới khi nhấn nút FAB.
        fab.setOnClickListener(v ->
                // Android Intent API: điều hướng sang Activity đích.
                startActivity(new Intent(this, StudentFormActivity.class)));
    }

    /** Làm mới danh sách sau khi quay lại từ màn hình thêm/sửa. */
    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    /** Tải lại học sinh và toàn bộ tóm tắt ghi danh bằng hai truy vấn batch. */
    private void reload() {
        java.util.List<Student> list = db.getAllStudents();
        adapter.submit(list, db.getEnrollmentSummaryByStudent());
        emptyView.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Mở form học sinh ở chế độ sửa. */
    @Override
    public void onEdit(Student student) {
        Intent i = new Intent(this, StudentFormActivity.class);
        i.putExtra(StudentFormActivity.EXTRA_STUDENT_ID, student.getStudentId());
        // Android Intent API: điều hướng sang Activity đích.
        startActivity(i);
    }

    /** Xác nhận và xóa học sinh đã chọn; FK cascade sẽ xóa các ghi danh của học sinh đó. */
    @Override
    public void onDelete(Student student) {
        new AlertDialog.Builder(this)
                .setTitle(student.getName())
                .setMessage(R.string.confirm_delete_student)
                // Android callback: xử lý khi người dùng xác nhận thao tác trong dialog.
                .setPositiveButton(R.string.action_delete, (d, w) -> {
                    db.deleteStudent(student.getStudentId());
                    reload();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }
}
