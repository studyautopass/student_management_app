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
import com.example.studentmanagement.data.Teacher;
import com.example.studentmanagement.ui.adapters.TeacherAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

/** Quản lý giáo viên: thêm, sửa và xóa. Xóa giáo viên sẽ gỡ các phân công lớp của họ. */
public class TeacherListActivity extends AppCompatActivity implements TeacherAdapter.Listener {

    private DatabaseHelper db;
    private TeacherAdapter adapter;
    private TextView emptyView;

    /** Cấu hình điều hướng toolbar, RecyclerView giáo viên và thao tác thêm. */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Android Activity API: nạp file layout XML làm giao diện cho màn hình hiện tại.
        setContentView(R.layout.activity_teacher_list);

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
        adapter = new TeacherAdapter(this);

        RecyclerView rv = findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        emptyView = findViewById(R.id.emptyView);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        // Android callback: mở màn hình/dialog tạo dữ liệu mới khi nhấn nút FAB.
        fab.setOnClickListener(v ->
                // Android Intent API: điều hướng sang Activity đích.
                startActivity(new Intent(this, TeacherFormActivity.class)));
    }

    /** Làm mới danh sách giáo viên sau khi đóng màn hình thêm/sửa. */
    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    /** Tải lại toàn bộ giáo viên và cập nhật thông báo trạng thái trống. */
    private void reload() {
        java.util.List<Teacher> list = db.getAllTeachers();
        adapter.submit(list);
        emptyView.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Mở form giáo viên ở chế độ sửa. */
    @Override
    public void onEdit(Teacher teacher) {
        Intent i = new Intent(this, TeacherFormActivity.class);
        i.putExtra(TeacherFormActivity.EXTRA_TEACHER_ID, teacher.getTeacherId());
        // Android Intent API: điều hướng sang Activity đích.
        startActivity(i);
    }

    /** Xác nhận xóa; logic cơ sở dữ liệu sẽ gỡ các phân công lớp bị ảnh hưởng. */
    @Override
    public void onDelete(Teacher teacher) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_teacher_title)
                .setMessage(getString(R.string.confirm_delete_teacher_message,
                        teacher.displayLabel()))
                // Android callback: xử lý khi người dùng xác nhận thao tác trong dialog.
                .setPositiveButton(R.string.action_delete, (d, w) -> {
                    db.deleteTeacher(teacher.getTeacherId());
                    reload();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }
}
