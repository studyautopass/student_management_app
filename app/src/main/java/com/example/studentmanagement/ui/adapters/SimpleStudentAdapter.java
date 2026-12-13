package com.example.studentmanagement.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagement.R;
import com.example.studentmanagement.data.Student;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Thẻ học sinh chỉ đọc — dùng trong danh sách "tìm kiếm trong lớp". */
public class SimpleStudentAdapter extends RecyclerView.Adapter<SimpleStudentAdapter.VH> {

    private final List<Student> items = new ArrayList<>();
    /** Khi khác null, hiển thị lớp ghi danh (và giáo viên) trong môn học được chọn. */
    private Map<Long, String> enrollmentRankByStudentId;
    private Map<Long, String> teacherLabelByStudentId;

    /** Hiển thị học sinh chỉ dựa trên thông tin hồ sơ. */
    public void submit(List<Student> list) {
        enrollmentRankByStudentId = null;
        teacherLabelByStudentId = null;
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    /**
     * Truyền các cấp lớp của môn học hiện tại (từ ghi danh) cùng giáo viên của
     * lớp của từng học sinh để kết quả cho biết ai học lớp nào dưới giáo viên nào.
     */
    public void submitWithEnrollmentRank(List<Student> list,
                                         Map<Long, String> enrollmentRankByStudentId,
                                         Map<Long, String> teacherLabelByStudentId) {
        this.enrollmentRankByStudentId =
                enrollmentRankByStudentId == null ? null : new HashMap<>(enrollmentRankByStudentId);
        this.teacherLabelByStudentId =
                teacherLabelByStudentId == null ? null : new HashMap<>(teacherLabelByStudentId);
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    /** Inflate một dòng kết quả học sinh chỉ đọc. */
    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student_simple, parent, false);
        return new VH(v);
    }

    /** Gán thông tin học sinh cùng ngữ cảnh lớp/giáo viên khi có. */
    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Student s = items.get(position);
        h.tvName.setText(s.displayLabel());

        if (enrollmentRankByStudentId != null) {
            String rank = enrollmentRankByStudentId.get(s.getStudentId());
            String teacher = teacherLabelByStudentId == null
                    ? null : teacherLabelByStudentId.get(s.getStudentId());
            if (rank != null && !rank.trim().isEmpty()) {
                h.tvLevel.setVisibility(View.VISIBLE);
                String ctx = teacher != null
                        ? h.itemView.getContext().getString(R.string.search_class_teacher_line, rank.trim(), teacher)
                        : h.itemView.getContext().getString(R.string.by_subject_rank_line, rank.trim());
                h.tvLevel.setText(ctx);
            } else {
                h.tvLevel.setVisibility(View.GONE);
            }
        } else {
            String level = s.getLevel();
            if (level == null || level.trim().isEmpty()) {
                h.tvLevel.setVisibility(View.GONE);
            } else {
                h.tvLevel.setVisibility(View.VISIBLE);
                h.tvLevel.setText(h.itemView.getContext().getString(R.string.student_card_level, level));
            }
        }
        h.tvCreated.setText(h.itemView.getContext().getString(R.string.student_card_added, s.getCreatedDate()));
    }

    /** @return số dòng học sinh chỉ đọc đang được hiển thị. */
    @Override public int getItemCount() { return items.size(); }

    /** Giữ tham chiếu các view con của một dòng học sinh chỉ đọc được tái sử dụng. */
    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvLevel, tvCreated;
        /** Gán tham chiếu view một lần khi một dòng RecyclerView được tạo. */
        VH(@NonNull View itemView) {
            super(itemView);
            tvName    = itemView.findViewById(R.id.tvName);
            tvLevel   = itemView.findViewById(R.id.tvLevel);
            tvCreated = itemView.findViewById(R.id.tvCreated);
        }
    }
}
