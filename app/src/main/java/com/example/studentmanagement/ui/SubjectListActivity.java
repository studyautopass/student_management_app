package com.example.studentmanagement.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagement.R;
import com.example.studentmanagement.data.DatabaseHelper;
import com.example.studentmanagement.data.Subject;
import com.example.studentmanagement.ui.adapters.SubjectAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Liệt kê các khóa học tiếng Anh, mở màn hình chi tiết khóa học và bảo vệ các khóa học đã có ghi danh khỏi
 * việc xóa nhầm. Bản xem trước các lớp được tải bằng một truy vấn batch.
 */
public class SubjectListActivity extends AppCompatActivity implements SubjectAdapter.Listener {

    private DatabaseHelper db;
    private SubjectAdapter adapter;
    private TextView emptyView;

    /** Cấu hình điều hướng toolbar, RecyclerView khóa học và thao tác thêm khóa học. */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Android Activity API: nạp file layout XML làm giao diện cho màn hình hiện tại.
        setContentView(R.layout.activity_subject_list);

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
        adapter = new SubjectAdapter(this);

        RecyclerView rv = findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        emptyView = findViewById(R.id.emptyView);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        // Android callback: mở màn hình/dialog tạo dữ liệu mới khi nhấn nút FAB.
        fab.setOnClickListener(v -> showAddSubjectDialog());
    }

    /** Mở màn hình chi tiết cho khóa học đã chọn. */
    @Override
    public void onOpen(Subject subject) {
        Intent i = new Intent(this, SubjectDetailActivity.class);
        i.putExtra(SubjectDetailActivity.EXTRA_SUBJECT_ID, subject.getSubjectId());
        // Android Intent API: điều hướng sang Activity đích.
        startActivity(i);
    }

    /** Làm mới các dòng khóa học sau khi quay lại từ màn hình chi tiết. */
    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    /** Tải lại khóa học cùng toàn bộ chuỗi xem trước lớp/giáo viên mà không cần truy vấn theo từng dòng. */
    private void reload() {
        java.util.List<Subject> list = db.getAllSubjects();
        adapter.submit(list, db.getLevelPreviewsBySubject(SubjectAdapter.LEVEL_PREVIEW_MAX_CHARS));
        emptyView.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Dialog "thêm khóa học" nhanh — các lớp sẽ được thêm sau ở màn hình chi tiết. */
    private void showAddSubjectDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_subject_form, null);
        TextInputEditText etName = view.findViewById(R.id.etSubjectName);
        etName.requestFocus();

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.subject_form_add)
                .setView(view)
                .setPositiveButton(R.string.action_save, null)
                .setNegativeButton(R.string.action_cancel, null)
                .create();

        // Android callback: chạy sau khi dialog được hiển thị để tùy biến nút xác nhận.
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                // Android callback: xử lý thao tác nhấn của người dùng trên thành phần giao diện.
                .setOnClickListener(v -> {
                    String name = etName.getText() == null ? "" : etName.getText().toString().trim();
                    if (!Subject.isValidName(name)) {
                        etName.setError(getString(R.string.error_subject_name_required));
                        etName.requestFocus();
                        return;
                    }
                    long id = db.insertSubject(name);
                    if (id == -1) {
                        // Android Toast API: hiển thị thông báo ngắn cho người dùng.
                        Toast.makeText(this, R.string.toast_subject_already_exists,
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    // Android Toast API: hiển thị thông báo ngắn cho người dùng.
                    Toast.makeText(this, R.string.toast_subject_added, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();

                    Intent i = new Intent(this, SubjectDetailActivity.class);
                    i.putExtra(SubjectDetailActivity.EXTRA_SUBJECT_ID, id);
                    // Android Intent API: điều hướng sang Activity đích.
                    startActivity(i);
                }));
        dialog.show();
    }

    /** Chặn xóa khi còn ghi danh; nếu không thì yêu cầu xác nhận. */
    @Override
    public void onDelete(Subject subject) {
        if (db.getEnrollmentCountForSubject(subject.getSubjectId()) > 0) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.subject_delete_blocked_title)
                    .setMessage(getString(R.string.subject_delete_blocked_message,
                            subject.getSubjectName()))
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_subject_title)
                .setMessage(getString(R.string.confirm_delete_subject_message,
                        subject.getSubjectName()))
                // Android callback: xử lý khi người dùng xác nhận thao tác trong dialog.
                .setPositiveButton(R.string.action_delete, (d, w) -> {
                    db.deleteSubject(subject.getSubjectId());
                    reload();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }
}
