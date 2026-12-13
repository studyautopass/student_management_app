package com.example.studentmanagement.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagement.R;
import com.example.studentmanagement.data.DatabaseHelper;
import com.example.studentmanagement.data.Subject;
import com.example.studentmanagement.data.SubjectLevel;
import com.example.studentmanagement.data.SubjectLevelParser;
import com.example.studentmanagement.data.Teacher;
import com.example.studentmanagement.ui.adapters.ClassAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/**
 * Màn hình chi tiết khóa học — chỉ hiển thị danh sách lớp của một khóa học.
 * Mỗi dòng lớp (tên + giáo viên) có một nút bút mở một dialog sửa nhỏ
 * (đổi tên hoặc gán lại giáo viên). Một nút khác để thêm lớp mới.
 */
public class SubjectDetailActivity extends AppCompatActivity implements ClassAdapter.Listener {

    public static final String EXTRA_SUBJECT_ID = "subject_id";

    private DatabaseHelper db;
    private List<Teacher> teachers;
    private ClassAdapter adapter;
    private Subject subject;
    private long subjectId = -1L;
    private TextView emptyView;

    /** Tải khóa học đã chọn và khởi tạo các điều khiển quản lý lớp. */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Android Activity API: nạp file layout XML làm giao diện cho màn hình hiện tại.
        setContentView(R.layout.activity_subject_detail);

        db = DatabaseHelper.getInstance(this);
        teachers = db.getAllTeachers();

        subjectId = getIntent().getLongExtra(EXTRA_SUBJECT_ID, -1L);
        subject = db.getSubjectById(subjectId);
        if (subject == null) {
            // Android Toast API: hiển thị thông báo ngắn cho người dùng.
            Toast.makeText(this, R.string.toast_subject_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(subject.getSubjectName());
        // Android callback: xử lý nút Back trên Toolbar.
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.inflateMenu(R.menu.menu_subject_detail);
        toolbar.inflateMenu(R.menu.menu_common);
        // Android callback: xử lý thao tác chọn item trên menu Toolbar.
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_edit_subject) {
                showRenameSubjectDialog();
                return true;
            }
            if (item.getItemId() == R.id.action_home) {
                Intent homeIntent = new Intent(this, MainActivity.class);
                homeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                // Android Intent API: điều hướng sang Activity đích.
                startActivity(homeIntent);
                return true;
            }
            return false;
        });

        adapter = new ClassAdapter(this);

        RecyclerView rv = findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        emptyView = findViewById(R.id.emptyView);
        emptyView.setText(R.string.subject_no_levels);

        MaterialButton btnAddClass = findViewById(R.id.btnAddClass);
        btnAddClass.setText(R.string.action_add_new_level);
        // Android callback: mở dialog thêm lớp học mới.
        btnAddClass.setOnClickListener(v -> showClassDialog(null));
    }

    /** Tải lại các dòng lớp khi màn hình hoạt động trở lại. */
    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    /** Đọc toàn bộ lớp của khóa học hiện tại và cập nhật view trạng thái trống. */
    private void reload() {
        List<SubjectLevel> levels = db.getLevelsForSubject(subjectId);
        adapter.submit(levels);
        emptyView.setVisibility(levels.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Mở dialog lớp ở chế độ sửa cho dòng đã chọn. */
    @Override
    public void onEditClass(@NonNull SubjectLevel level) {
        showClassDialog(level);
    }

    // ===================================================================
    // Dialog thêm / sửa lớp
    // ===================================================================

    /** Hiển thị dialog thêm/sửa lớp, bao gồm việc gán giáo viên (tùy chọn). */
    private void showClassDialog(@Nullable SubjectLevel existing) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_class_form, null);
        TextInputEditText etName = view.findViewById(R.id.etClassName);
        Spinner spTeacher = view.findViewById(R.id.spTeacher);

        List<String> labels = new ArrayList<>();
        labels.add(getString(R.string.teacher_spinner_none));
        for (Teacher t : teachers) labels.add(t.displayLabel());
        spTeacher.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, labels));

        if (existing != null) {
            etName.setText(existing.getName());
            for (int i = 0; i < teachers.size(); i++) {
                if (teachers.get(i).getTeacherId() == existing.getTeacherId()) {
                    spTeacher.setSelection(i + 1, false);
                    break;
                }
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? R.string.class_add_title : R.string.class_edit_title)
                .setView(view)
                .setPositiveButton(R.string.action_save, null)
                .setNegativeButton(R.string.action_cancel, null)
                .create();

        long editLevelId = existing != null ? existing.getId() : -1L;
        String editOldName = existing != null ? existing.getName() : null;

        // Android callback: chạy sau khi dialog được hiển thị để tùy biến nút xác nhận.
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                // Android callback: xử lý thao tác nhấn của người dùng trên thành phần giao diện.
                .setOnClickListener(v -> {
                    String name = etName.getText() == null ? "" : etName.getText().toString().trim();
                    if (name.isEmpty()) {
                        etName.setError(getString(R.string.error_class_name_required));
                        etName.requestFocus();
                        return;
                    }
                    if (name.length() > SubjectLevelParser.MAX_LEVEL_NAME_LENGTH) {
                        name = name.substring(0, SubjectLevelParser.MAX_LEVEL_NAME_LENGTH);
                    }

                    long teacherId = selectedTeacherId(spTeacher);

                    if (existing == null) {
                        if (classNameExists(name, -1L)
                                || db.insertSubjectLevel(subjectId, name, teacherId) == -1) {
                            // Android Toast API: hiển thị thông báo ngắn cho người dùng.
                            Toast.makeText(this, R.string.toast_class_name_exists,
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }
                        // Android Toast API: hiển thị thông báo ngắn cho người dùng.
                        Toast.makeText(this, R.string.toast_class_added, Toast.LENGTH_SHORT).show();
                    } else {
                        // Đổi tên một lớp đang có học sinh được gán sẽ làm hỏng
                        // cấp lớp ghi danh đã lưu của họ — cùng cơ chế bảo vệ như form cũ.
                        if (editOldName != null && !name.equals(editOldName)
                                && db.isClassRankAssignedToStudent(subjectId, editOldName)) {
                            showRenameBlockedDialog(editOldName);
                            return;
                        }
                        if (classNameExists(name, editLevelId)
                                || db.updateSubjectLevel(editLevelId, name, teacherId) == 0) {
                            // Android Toast API: hiển thị thông báo ngắn cho người dùng.
                            Toast.makeText(this, R.string.toast_class_name_exists,
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }
                        // Android Toast API: hiển thị thông báo ngắn cho người dùng.
                        Toast.makeText(this, R.string.toast_class_updated, Toast.LENGTH_SHORT).show();
                    }
                    dialog.dismiss();
                    reload();
                }));
        dialog.show();
    }

    /** Chuyển vị trí trong spinner giáo viên thành id cơ sở dữ liệu; 0 nghĩa là chưa gán. */
    private long selectedTeacherId(Spinner spTeacher) {
        int pos = spTeacher.getSelectedItemPosition();
        if (pos > 0 && pos <= teachers.size()) return teachers.get(pos - 1).getTeacherId();
        return 0L;
    }

    /** True khi một lớp khác của môn học này đã dùng {@code name}. */
    private boolean classNameExists(String name, long excludeLevelId) {
        for (SubjectLevel lv : db.getLevelsForSubject(subjectId)) {
            if (lv.getId() != excludeLevelId && name.equals(lv.getName())) return true;
        }
        return false;
    }

    /** Giải thích vì sao lớp đang có ghi danh không thể đổi tên. */
    private void showRenameBlockedDialog(String oldName) {
        new AlertDialog.Builder(this)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setTitle(R.string.subject_level_remove_blocked_title)
                .setMessage(getString(R.string.subject_level_remove_blocked_message, oldName))
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    // ===================================================================
    // Dialog đổi tên khóa học (biểu tượng bút trên toolbar)
    // ===================================================================

    /** Hiển thị dialog có kiểm tra dữ liệu để đổi tên khóa học hiện tại. */
    private void showRenameSubjectDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_subject_form, null);
        TextInputEditText etName = view.findViewById(R.id.etSubjectName);
        etName.setText(subject.getSubjectName());
        etName.requestFocus();

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.subject_form_edit)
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
                    Subject other = db.getSubjectByName(name);
                    if (other != null && other.getSubjectId() != subjectId) {
                        // Android Toast API: hiển thị thông báo ngắn cho người dùng.
                        Toast.makeText(this, R.string.toast_subject_already_exists,
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    db.updateSubject(subjectId, name);
                    subject = db.getSubjectById(subjectId);
                    ((Toolbar) findViewById(R.id.toolbar)).setTitle(subject.getSubjectName());
                    // Android Toast API: hiển thị thông báo ngắn cho người dùng.
                    Toast.makeText(this, R.string.toast_subject_updated, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }));
        dialog.show();
    }
}
