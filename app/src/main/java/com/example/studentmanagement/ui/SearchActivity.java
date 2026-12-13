package com.example.studentmanagement.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagement.R;
import com.example.studentmanagement.data.DatabaseHelper;
import com.example.studentmanagement.data.Student;
import com.example.studentmanagement.data.Subject;
import com.example.studentmanagement.ui.adapters.SimpleStudentAdapter;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tìm học sinh đã ghi danh vào một khóa học, có thể lọc thêm theo lớp mục tiêu (từ Assign Students).
 */
public class SearchActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private SimpleStudentAdapter adapter;
    private List<Subject> subjects;
    private long selectedSubjectId = -1L;

    private TextView tvCount, tvRankFilterLabel;
    private Spinner spinnerSubject, spRankFilter;
    private MaterialButton btnSearch;

    private final List<String> rankSpinnerLabels = new ArrayList<>();
    private List<String> subjectRanks = new ArrayList<>();
    private boolean suppressRankSpinnerCallback;

    /** Khởi tạo bộ lọc khóa học/lớp, RecyclerView và các callback tự động làm mới kết quả. */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Android Activity API: nạp file layout XML làm giao diện cho màn hình hiện tại.
        setContentView(R.layout.activity_search);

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
        adapter = new SimpleStudentAdapter();

        RecyclerView rv = findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        tvCount = findViewById(R.id.tvCount);
        tvRankFilterLabel = findViewById(R.id.tvRankFilterLabel);
        spinnerSubject = findViewById(R.id.spinnerSubject);
        spRankFilter = findViewById(R.id.spRankFilter);
        btnSearch = findViewById(R.id.btnSearch);

        subjects = db.getAllSubjects();
        if (subjects.isEmpty()) {
            tvCount.setText(R.string.search_no_subjects);
            btnSearch.setEnabled(false);
            return;
        }

        String[] names = new String[subjects.size()];
        for (int i = 0; i < subjects.size(); i++) names[i] = subjects.get(i).getSubjectName();
        spinnerSubject.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, names));
        spinnerSubject.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            /** Tải lại bộ lọc lớp và kết quả khi khóa học được chọn thay đổi. */
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                selectedSubjectId = subjects.get(pos).getSubjectId();
                rebuildRankFilterUi();
                // Android View API: đưa thao tác vào UI message queue để chạy sau khi View hoàn tất cập nhật hiện tại.
                btnSearch.post(() -> executeSearchQuery(resolveSelectedRank()));
            }

            /** Không cần xử lý gì khi chưa chọn khóa học. */
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spRankFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            /** Làm mới kết quả khi bộ lọc lớp/cấp độ mục tiêu (tùy chọn) thay đổi. */
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (suppressRankSpinnerCallback) return;
                // Android View API: đưa thao tác vào UI message queue để chạy sau khi View hoàn tất cập nhật hiện tại.
                btnSearch.post(() -> executeSearchQuery(resolveSelectedRank()));
            }

            /** Không cần xử lý gì khi chưa chọn bộ lọc lớp. */
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        selectedSubjectId = subjects.get(0).getSubjectId();
        rebuildRankFilterUi();

        // Android callback: thực hiện tìm kiếm theo điều kiện người dùng đã chọn.
        btnSearch.setOnClickListener(v -> runSearch());

        // Android View API: đưa thao tác vào UI message queue để chạy sau khi View hoàn tất cập nhật hiện tại.
        btnSearch.post(() -> executeSearchQuery(resolveSelectedRank()));
    }

    /** Dựng lại bộ lọc lớp mỗi khi chọn một khóa học khác. */
    private void rebuildRankFilterUi() {
        subjectRanks = db.getLevelNamesForSubject(selectedSubjectId);
        rankSpinnerLabels.clear();
        rankSpinnerLabels.add(getString(R.string.search_filter_all));

        if (subjectRanks.isEmpty()) {
            tvRankFilterLabel.setVisibility(View.GONE);
            spRankFilter.setVisibility(View.GONE);
            return;
        }

        tvRankFilterLabel.setVisibility(View.VISIBLE);
        spRankFilter.setVisibility(View.VISIBLE);
        rankSpinnerLabels.addAll(subjectRanks);

        suppressRankSpinnerCallback = true;
        spRankFilter.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, rankSpinnerLabels));
        spRankFilter.setSelection(0, false);
        suppressRankSpinnerCallback = false;
    }

    /** Ẩn bàn phím và làm mới kết quả theo các giá trị bộ lọc hiện tại. */
    private void runSearch() {
        if (selectedSubjectId <= 0) return;

        View focus = getCurrentFocus();
        // Android System Service API: lấy InputMethodManager để điều khiển bàn phím mềm.
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (focus != null && imm != null) {
            imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
        }

        // Android View API: đưa thao tác vào UI message queue để chạy sau khi View hoàn tất cập nhật hiện tại.
        btnSearch.post(() -> executeSearchQuery(resolveSelectedRank()));
    }

    /** Chuỗi rỗng = tất cả học sinh đã ghi danh; ngược lại là tên cấp lớp chính xác từ danh sách môn học. */
    private String resolveSelectedRank() {
        if (subjectRanks.isEmpty()) {
            return "";
        }
        int pos = spRankFilter.getSelectedItemPosition();
        if (pos <= 0) return "";
        return subjectRanks.get(pos - 1);
    }

    /** Thực thi bộ lọc khóa học/lớp đã chọn và hiển thị metadata kết quả. */
    private void executeSearchQuery(String rankFilter) {
        List<Student> result = db.searchStudentsByLevelInSubject(selectedSubjectId, rankFilter);

        // Tra cứu theo batch để tránh truy vấn SQLite một (hoặc hai) lần cho mỗi dòng kết quả.
        Map<Long, String> enrollmentLevels = db.getEnrollmentLevelsForSubject(selectedSubjectId);
        Map<String, String> teacherByLevel = db.getTeacherLabelsByLevel(selectedSubjectId);
        Map<Long, String> rankByStudent = new HashMap<>();
        Map<Long, String> teacherByStudent = new HashMap<>();
        for (Student s : result) {
            String rank = enrollmentLevels.get(s.getStudentId());
            if (rank != null && !rank.trim().isEmpty()) {
                rankByStudent.put(s.getStudentId(), rank);
                String teacherLabel = teacherByLevel.get(rank);
                if (teacherLabel != null) teacherByStudent.put(s.getStudentId(), teacherLabel);
            }
        }
        adapter.submitWithEnrollmentRank(result, rankByStudent, teacherByStudent);

        Subject chosen = subjects.get(spinnerSubject.getSelectedItemPosition());
        String summary;
        if (rankFilter.isEmpty()) {
            summary = getString(R.string.search_count_all, result.size(), chosen.getSubjectName());
        } else {
            summary = getString(R.string.search_count_match, result.size(), rankFilter, chosen.getSubjectName());
        }
        tvCount.setText(summary);
    }
}
