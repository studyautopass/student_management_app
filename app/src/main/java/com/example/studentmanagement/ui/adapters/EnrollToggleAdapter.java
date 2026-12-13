package com.example.studentmanagement.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagement.R;
import com.example.studentmanagement.data.Student;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Màn hình gán: checkbox ghi danh, spinner chọn lớp khi khóa học có định nghĩa lớp mục tiêu,
 * ghi chú lớp tùy chọn + nút Lưu khi không có, và Xóa khỏi khóa học cho học sinh đã ghi danh.
 */
public class EnrollToggleAdapter extends RecyclerView.Adapter<EnrollToggleAdapter.VH> {

    /** Interface callback để chuyển các hành động ghi danh về Activity chứa nó. */
    public interface Listener {
        /** Được gọi khi một học sinh được ghi danh vào khóa học đã chọn. */
        void onEnroll(Student student, String rankInSubjectNullable);

        /** Được gọi khi một học sinh bị xóa khỏi khóa học đã chọn. */
        void onUnenroll(Student student);

        /** Spinner cấp lớp thay đổi cho học sinh đã ghi danh (môn học có định nghĩa cấp lớp). */
        void onRankInSubjectChanged(Student student, String rankInSubjectNullable);

        /** Lưu cấp lớp / ghi chú tùy chọn cho các môn học không có danh sách cấp lớp cố định. */
        void onClassLevelSaveRequested(Student student, String levelNullable);
    }

    private final List<Student> items = new ArrayList<>();
    private final Set<Long> enrolled = new HashSet<>();
    private final List<String> subjectRanks = new ArrayList<>();
    private final Map<Long, String> rankByStudentId = new HashMap<>();
    private final Listener listener;

    /** Tạo Adapter và gửi các thay đổi ghi danh về Activity thông qua Listener. */
    public EnrollToggleAdapter(Listener listener) {
        this.listener = listener;
    }

    /**
     * Thay thế dữ liệu của Adapter bằng bản chụp đã tải sẵn gồm học sinh, trạng thái ghi danh và giá trị lớp.
     * Không có lệnh gọi database nào được thực hiện từ binding của RecyclerView.
     */
    public void submit(List<Student> students,
                       Set<Long> enrolledIds,
                       List<String> subjectRankNamesOrdered,
                       Map<Long, String> enrollmentRankByStudentId) {
        items.clear();
        items.addAll(students);
        enrolled.clear();
        enrolled.addAll(enrolledIds);
        subjectRanks.clear();
        if (subjectRankNamesOrdered != null) {
            subjectRanks.addAll(subjectRankNamesOrdered);
        }
        rankByStudentId.clear();
        if (enrollmentRankByStudentId != null) {
            rankByStudentId.putAll(enrollmentRankByStudentId);
        }
        notifyDataSetChanged();
    }

    /** @return true khi khóa học đã chọn có sẵn các lớp/cấp độ mục tiêu được định nghĩa. */
    private boolean subjectHasRanks() {
        return !subjectRanks.isEmpty();
    }

    /** Inflate một dòng học sinh có thể chọn. */
    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student_checkable, parent, false);
        return new VH(v);
    }

    /** Gán trạng thái ghi danh và đặt lại an toàn các listener của spinner/checkbox được tái sử dụng. */
    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Student s = items.get(position);
        boolean isEnrolled = enrolled.contains(s.getStudentId());
        boolean hasRanks = subjectHasRanks();

        h.tvName.setText(s.getName());
        h.tvCode.setText(s.displayLabel());

        h.btnRemoveFromClass.setVisibility(isEnrolled ? View.VISIBLE : View.GONE);
        // Android callback: loại học sinh khỏi lớp đang được chọn.
        h.btnRemoveFromClass.setOnClickListener(v -> {
            if (!enrolled.contains(s.getStudentId())) return;
            listener.onUnenroll(s);
        });

        h.tvRankLabel.setVisibility(hasRanks ? View.VISIBLE : View.GONE);
        h.spRank.setVisibility(hasRanks ? View.VISIBLE : View.GONE);

        boolean showFreeform = !hasRanks && isEnrolled;
        h.tilClassLevel.setVisibility(showFreeform ? View.VISIBLE : View.GONE);
        h.btnSaveClassLevel.setVisibility(showFreeform ? View.VISIBLE : View.GONE);

        String globalLevel = s.getLevel();
        if (hasRanks) {
            h.tvLevel.setVisibility(View.GONE);
        } else if (globalLevel != null && !globalLevel.trim().isEmpty()) {
            h.tvLevel.setVisibility(View.VISIBLE);
            h.tvLevel.setText(h.itemView.getContext().getString(R.string.enroll_profile_level_line, globalLevel));
        } else {
            h.tvLevel.setVisibility(View.GONE);
        }

        if (hasRanks) {
            List<String> labels = new ArrayList<>();
            labels.add(h.itemView.getContext().getString(R.string.enroll_pick_rank));
            labels.addAll(subjectRanks);

            ArrayAdapter<String> spinAdapter = new ArrayAdapter<>(
                    h.itemView.getContext(),
                    android.R.layout.simple_spinner_dropdown_item,
                    labels);
            h.spRank.setOnItemSelectedListener(null);
            h.suppressSpinner = true;
            h.spRank.setAdapter(spinAdapter);
            int sel = selectionIndexFor(s.getStudentId());
            h.spRank.setSelection(sel, false);
            h.suppressSpinner = false;

            h.spRank.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                /** Xử lý thay đổi lớp/cấp độ mục tiêu cho học sinh đã ghi danh. */
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                    if (h.suppressSpinner) return;
                    if (!enrolled.contains(s.getStudentId())) return;
                    String rank = pos <= 0 ? null : subjectRanks.get(pos - 1);
                    listener.onRankInSubjectChanged(s, rank);
                }

                /** Không cần xử lý gì khi spinner không có lựa chọn. */
                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
        } else {
            h.spRank.setOnItemSelectedListener(null);
        }

        if (showFreeform) {
            String saved = rankByStudentId.get(s.getStudentId());
            h.etClassLevel.setText(saved != null ? saved : "");

            // Android callback: đọc, kiểm tra và lưu dữ liệu khi người dùng nhấn Lưu.
            h.btnSaveClassLevel.setOnClickListener(v -> saveClassLevel(h, s));

            // Android callback: xử lý hành động Done/Enter từ bàn phím mềm.
            h.etClassLevel.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    saveClassLevel(h, s);
                    return true;
                }
                return false;
            });
        } else {
            h.btnSaveClassLevel.setOnClickListener(null);
            h.etClassLevel.setOnEditorActionListener(null);
        }

        h.checkbox.setOnCheckedChangeListener(null);
        h.suppressCheck = true;
        h.checkbox.setChecked(isEnrolled);
        h.suppressCheck = false;

        // Android callback: xử lý khi trạng thái Checkbox thay đổi.
        h.checkbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (h.suppressCheck) return;
            if (subjectHasRanks() && isChecked && h.spRank.getSelectedItemPosition() <= 0) {
                // Android Toast API: hiển thị thông báo ngắn cho người dùng.
                Toast.makeText(buttonView.getContext(),
                        R.string.toast_enroll_pick_rank_first,
                        Toast.LENGTH_SHORT).show();
                h.suppressCheck = true;
                ((CheckBox) buttonView).setChecked(false);
                h.suppressCheck = false;
                return;
            }
            if (isChecked) {
                enrolled.add(s.getStudentId());
                String rank = null;
                if (subjectHasRanks()) {
                    int p = h.spRank.getSelectedItemPosition();
                    rank = p <= 0 ? null : subjectRanks.get(p - 1);
                }
                listener.onEnroll(s, rank);
            } else {
                enrolled.remove(s.getStudentId());
                listener.onUnenroll(s);
            }
        });
    }

    /** Lưu văn bản lớp nhập tự do cho các khóa học không định nghĩa sẵn cấp độ. */
    private void saveClassLevel(VH h, Student s) {
        if (!enrolled.contains(s.getStudentId())) return;
        CharSequence cs = h.etClassLevel.getText();
        String t = cs != null ? cs.toString().trim() : "";
        hideKeyboard(h);
        listener.onClassLevelSaveRequested(s, t.isEmpty() ? null : t);
    }

    /** Ẩn bàn phím mềm sau khi lưu văn bản lớp nhập tự do. */
    private void hideKeyboard(VH h) {
        Context ctx = h.itemView.getContext();
        // Android System Service API: lấy InputMethodManager để điều khiển bàn phím mềm.
        InputMethodManager imm = (InputMethodManager) ctx.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(h.etClassLevel.getWindowToken(), 0);
        }
    }

    /** Xác định vị trí spinner tương ứng với giá trị lớp đã lưu của học sinh. */
    private int selectionIndexFor(long studentId) {
        if (!subjectHasRanks()) return 0;
        String saved = rankByStudentId.get(studentId);
        if (saved == null || saved.trim().isEmpty()) return 0;
        int idx = subjectRanks.indexOf(saved.trim());
        if (idx < 0) return 0;
        return idx + 1;
    }

    /** @return số dòng học sinh đang hiển thị. */
    @Override
    public int getItemCount() {
        return items.size();
    }

    /** Giữ tất cả view con và các cờ chặn listener cho một dòng ghi danh. */
    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvCode, tvRankLabel, tvLevel;
        CheckBox checkbox;
        Spinner spRank;
        TextInputLayout tilClassLevel;
        TextInputEditText etClassLevel;
        MaterialButton btnSaveClassLevel;
        MaterialButton btnRemoveFromClass;
        boolean suppressSpinner;
        boolean suppressCheck;

        /** Gán tham chiếu view một lần khi một dòng RecyclerView được tạo. */
        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvCode = itemView.findViewById(R.id.tvCode);
            tvRankLabel = itemView.findViewById(R.id.tvRankLabel);
            tvLevel = itemView.findViewById(R.id.tvLevel);
            checkbox = itemView.findViewById(R.id.checkbox);
            spRank = itemView.findViewById(R.id.spRank);
            tilClassLevel = itemView.findViewById(R.id.tilClassLevel);
            etClassLevel = itemView.findViewById(R.id.etClassLevel);
            btnSaveClassLevel = itemView.findViewById(R.id.btnSaveClassLevel);
            btnRemoveFromClass = itemView.findViewById(R.id.btnRemoveFromClass);
        }
    }
}
