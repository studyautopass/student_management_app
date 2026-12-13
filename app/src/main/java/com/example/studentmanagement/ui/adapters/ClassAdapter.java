package com.example.studentmanagement.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagement.R;
import com.example.studentmanagement.data.SubjectLevel;

import java.util.ArrayList;
import java.util.List;

/** Các dòng của màn hình chi tiết khóa học: tên lớp + giáo viên, kèm nút sửa hình cây bút. */
public class ClassAdapter extends RecyclerView.Adapter<ClassAdapter.VH> {

    /** Interface callback để Adapter chuyển các hành động trên dòng về màn hình chứa nó. */
    public interface Listener {
        /** Được gọi khi người dùng yêu cầu sửa một dòng lớp/cấp độ mục tiêu. */
        void onEditClass(@NonNull SubjectLevel level);
    }

    private final List<SubjectLevel> items = new ArrayList<>();
    private final Listener listener;

    /** Tạo Adapter và chuyển sự kiện nhấn sửa dòng về màn hình chứa nó. */
    public ClassAdapter(Listener listener) {
        this.listener = listener;
    }

    /** Thay thế các dòng lớp đang hiển thị. */
    public void submit(List<SubjectLevel> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    /** Inflate một dòng lớp. */
    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_class_row, parent, false);
        return new VH(v);
    }

    /** Gán tên lớp, giáo viên phụ trách và hành động sửa. */
    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        SubjectLevel level = items.get(position);
        h.tvClassName.setText(level.getName());

        String teacher = level.teacherLabel();
        if (teacher == null) {
            h.tvTeacher.setText(R.string.teacher_unassigned);
        } else {
            h.tvTeacher.setText(h.itemView.getContext()
                    .getString(R.string.class_teacher_line, teacher));
        }

        // Android callback: chuyển sự kiện nhấn nút Sửa về listener của màn hình.
        h.btnEdit.setOnClickListener(v -> listener.onEditClass(level));
    }

    /** @return số dòng lớp đang được hiển thị. */
    @Override public int getItemCount() { return items.size(); }

    /** Giữ tham chiếu tới các view con của một dòng lớp được tái sử dụng. */
    static class VH extends RecyclerView.ViewHolder {
        TextView tvClassName, tvTeacher;
        ImageButton btnEdit;

        /** Gán tham chiếu view một lần khi một dòng RecyclerView được tạo. */
        VH(@NonNull View itemView) {
            super(itemView);
            tvClassName = itemView.findViewById(R.id.tvClassName);
            tvTeacher = itemView.findViewById(R.id.tvTeacher);
            btnEdit = itemView.findViewById(R.id.btnEditClass);
        }
    }
}
