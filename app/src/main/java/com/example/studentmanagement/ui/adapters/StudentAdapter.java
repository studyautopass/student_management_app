package com.example.studentmanagement.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagement.R;
import com.example.studentmanagement.data.Student;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapter cho danh sách "Quản lý học sinh" đầy đủ — gồm các nút Sửa / Xóa.
 * Hiển thị mã học sinh duy nhất và các lớp mà học sinh đã ghi danh.
 */
public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.VH> {

    /** Interface callback để chuyển các hành động trên dòng học sinh về Activity chứa nó. */
    public interface Listener {
        /** Được gọi khi người dùng yêu cầu sửa học sinh. */
        void onEdit(Student student);

        /** Được gọi khi người dùng yêu cầu xóa học sinh. */
        void onDelete(Student student);
    }

    private final List<Student> items = new ArrayList<>();
    private final Map<Long, String> enrollmentSummaryByStudentId = new HashMap<>();
    private final Listener listener;

    /** Tạo Adapter và chuyển các hành động sửa/xóa về Activity chứa nó. */
    public StudentAdapter(Listener listener) {
        this.listener = listener;
    }

    /**
     * Thay thế danh sách đang hiển thị và các tóm tắt ghi danh đã được tải sẵn. Việc giữ truy cập database
     * bên ngoài Adapter giúp việc binding của RecyclerView không kích hoạt các truy vấn SQLite.
     */
    public void submit(List<Student> list, Map<Long, String> enrollmentSummaries) {
        items.clear();
        items.addAll(list);
        enrollmentSummaryByStudentId.clear();
        if (enrollmentSummaries != null) enrollmentSummaryByStudentId.putAll(enrollmentSummaries);
        notifyDataSetChanged();
    }

    /** Inflate một view dòng học sinh cho RecyclerView. */
    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new VH(v);
    }

    /** Gán dữ liệu hồ sơ và tóm tắt ghi danh đã tải sẵn vào một dòng. */
    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Student s = items.get(position);
        h.tvName.setText(s.displayLabel());

        String level = s.getLevel();
        if (level == null || level.trim().isEmpty()) {
            h.tvLevel.setVisibility(View.GONE);
        } else {
            h.tvLevel.setVisibility(View.VISIBLE);
            h.tvLevel.setText(h.itemView.getContext().getString(R.string.student_card_level, level));
        }

        String enrolled = enrollmentSummaryByStudentId.get(s.getStudentId());
        if (enrolled == null || enrolled.trim().isEmpty()) {
            h.tvEnrolled.setVisibility(View.GONE);
        } else {
            h.tvEnrolled.setVisibility(View.VISIBLE);
            h.tvEnrolled.setText(
                    h.itemView.getContext().getString(R.string.student_enrolled_line, enrolled));
        }

        h.tvCreated.setText(h.itemView.getContext().getString(R.string.student_card_added, s.getCreatedDate()));

        // Android callback: chuyển sự kiện nhấn nút Sửa về listener của màn hình.
        h.btnEdit.setOnClickListener(v -> listener.onEdit(s));
        // Android callback: chuyển sự kiện nhấn nút Xóa về listener của màn hình.
        h.btnDelete.setOnClickListener(v -> listener.onDelete(s));
    }

    /** @return số dòng học sinh đang hiển thị. */
    @Override public int getItemCount() { return items.size(); }

    /** Giữ tham chiếu các view con của một dòng học sinh được tái sử dụng. */
    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvLevel, tvEnrolled, tvCreated;
        ImageButton btnEdit, btnDelete;

        /** Gán tham chiếu view một lần khi một dòng RecyclerView được tạo. */
        VH(@NonNull View itemView) {
            super(itemView);
            tvName     = itemView.findViewById(R.id.tvName);
            tvLevel    = itemView.findViewById(R.id.tvLevel);
            tvEnrolled = itemView.findViewById(R.id.tvEnrolled);
            tvCreated  = itemView.findViewById(R.id.tvCreated);
            btnEdit    = itemView.findViewById(R.id.btnEdit);
            btnDelete  = itemView.findViewById(R.id.btnDelete);
        }
    }
}
