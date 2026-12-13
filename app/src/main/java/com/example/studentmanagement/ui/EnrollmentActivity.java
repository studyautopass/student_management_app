package com.example.studentmanagement.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagement.R;
import com.example.studentmanagement.data.DatabaseHelper;
import com.example.studentmanagement.data.Student;
import com.example.studentmanagement.data.Subject;
import com.example.studentmanagement.ui.adapters.EnrollToggleAdapter;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Chọn một khóa học, sau đó ghi danh học sinh và đặt lớp mục tiêu khi khóa học có lớp.
 * Ô tìm kiếm lọc danh sách học sinh theo tên hoặc mã duy nhất (không phân biệt dấu),
 * giúp danh sách lớn vẫn dễ thao tác.
 */
public class EnrollmentActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private EnrollToggleAdapter adapter;
    private List<Subject> subjects;
    private long selectedSubjectId = -1L;
    private String searchQuery = "";

    /** Khởi tạo điều hướng, chọn khóa học, lọc tìm kiếm và các callback ghi danh. */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Android Activity API: nạp file layout XML làm giao diện cho màn hình hiện tại.
        setContentView(R.layout.activity_enrollment);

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

        adapter = new EnrollToggleAdapter(new EnrollToggleAdapter.Listener() {
            /** Lưu một ghi danh mới được chọn từ giao diện dòng. */
            @Override
            public void onEnroll(Student student, String rankInSubjectNullable) {
                if (selectedSubjectId <= 0) return;
                db.enroll(student.getStudentId(), selectedSubjectId, rankInSubjectNullable);
                // Android Toast API: hiển thị thông báo ngắn cho người dùng.
                Toast.makeText(EnrollmentActivity.this,
                        getString(R.string.toast_enrolled, student.displayLabel()),
                        Toast.LENGTH_SHORT).show();
                refreshList();
            }

            /** Xóa ghi danh đã chọn khỏi SQLite. */
            @Override
            public void onUnenroll(Student student) {
                if (selectedSubjectId <= 0) return;
                db.unenroll(student.getStudentId(), selectedSubjectId);
                // Android Toast API: hiển thị thông báo ngắn cho người dùng.
                Toast.makeText(EnrollmentActivity.this,
                        getString(R.string.toast_unenrolled, student.displayLabel()),
                        Toast.LENGTH_SHORT).show();
                refreshList();
            }

            /** Lưu thay đổi lớp/cấp độ mục tiêu được định nghĩa sẵn. */
            @Override
            public void onRankInSubjectChanged(Student student, String rankInSubjectNullable) {
                if (selectedSubjectId <= 0) return;
                db.setEnrollmentLevel(student.getStudentId(), selectedSubjectId, rankInSubjectNullable);
                refreshList();
            }

            /** Lưu văn bản lớp tự do cho các khóa học không có cấp độ định sẵn. */
            @Override
            public void onClassLevelSaveRequested(Student student, String levelNullable) {
                if (selectedSubjectId <= 0) return;
                db.setEnrollmentLevel(student.getStudentId(), selectedSubjectId, levelNullable);
                // Android Toast API: hiển thị thông báo ngắn cho người dùng.
                Toast.makeText(EnrollmentActivity.this,
                        getString(R.string.toast_class_level_saved, student.displayLabel()),
                        Toast.LENGTH_SHORT).show();
                refreshList();
            }
        });

        RecyclerView rv = findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        Spinner spinner = findViewById(R.id.spinnerSubject);
        subjects = db.getAllSubjects();

        String[] names = new String[subjects.size()];
        for (int i = 0; i < subjects.size(); i++) names[i] = subjects.get(i).getSubjectName();
        spinner.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, names));

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            /**
             * Callback của Android Spinner khi người dùng chọn một mục; cập nhật bộ lọc/dữ liệu tương ứng.
             */
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedSubjectId = subjects.get(position).getSubjectId();
                refreshList();
            }
            /**
             * Callback của Android Spinner khi không có mục nào được chọn.
             */
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        EditText etSearch = findViewById(R.id.etSearchStudent);
        etSearch.addTextChangedListener(new TextWatcher() {
            /**
             * Callback TextWatcher trước khi nội dung ô nhập thay đổi.
             */
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            /**
             * Callback TextWatcher trong lúc nội dung ô nhập đang thay đổi.
             */
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            /**
             * Callback TextWatcher sau khi nội dung ô nhập thay đổi; dùng để cập nhật tìm kiếm/lọc.
             */
            @Override public void afterTextChanged(Editable s) {
                searchQuery = s.toString().trim();
                refreshList();
            }
        });

        if (!subjects.isEmpty()) {
            selectedSubjectId = subjects.get(0).getSubjectId();
            refreshList();
        }
    }

    /** Tải lại học sinh, trạng thái ghi danh và các lựa chọn lớp bằng cách đọc cơ sở dữ liệu theo batch. */
    private void refreshList() {
        if (selectedSubjectId <= 0) return;
        List<Student> all = db.getAllStudents();

        // Một truy vấn SQLite trả về cả danh sách ghi danh (các key của map) lẫn cấp lớp đã lưu.
        Map<Long, String> rankByStudent = db.getEnrollmentLevelsForSubject(selectedSubjectId);
        Set<Long> enrolledIds = new HashSet<>(rankByStudent.keySet());

        List<Student> visible = filterStudents(all);
        List<String> ranks = db.getLevelNamesForSubject(selectedSubjectId);
        adapter.submit(visible, enrolledIds, ranks, rankByStudent);
    }

    /** Giữ lại các học sinh có tên hoặc mã khớp với ô tìm kiếm (không phân biệt dấu). */
    private List<Student> filterStudents(List<Student> all) {
        if (searchQuery.isEmpty()) return all;
        String q = foldAccents(searchQuery);
        List<Student> result = new ArrayList<>();
        for (Student s : all) {
            String name = foldAccents(s.getName() == null ? "" : s.getName());
            String code = foldAccents(s.getCode() == null ? "" : s.getCode());
            if (name.contains(q) || code.contains(q)) result.add(s);
        }
        return result;
    }

    /** Chuyển về chữ thường và bỏ dấu tiếng Việt để "nguyen van an" khớp với "Nguyễn Văn An". */
    private static String foldAccents(String text) {
        if (text == null) return "";
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        return decomposed.replace('đ', 'd').replace('Đ', 'd')
                .toLowerCase(Locale.ROOT);
    }
}
