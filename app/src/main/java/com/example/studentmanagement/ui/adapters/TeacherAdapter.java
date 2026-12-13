package com.example.studentmanagement.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagement.R;
import com.example.studentmanagement.data.Teacher;

import java.util.ArrayList;
import java.util.List;

/** Dòng danh sách giáo viên — "GV001 - Nguyễn Thị Lan" kèm các nút Sửa / Xóa. */
public class TeacherAdapter extends RecyclerView.Adapter<TeacherAdapter.VH> {

    /** Interface callback để chuyển các hành động trên dòng giáo viên về Activity chứa nó. */
    public interface Listener {
        /** Được gọi khi người dùng yêu cầu sửa giáo viên. */
        void onEdit(Teacher teacher);

        /** Được gọi khi người dùng yêu cầu xóa giáo viên. */
        void onDelete(Teacher teacher);
    }

    private final List<Teacher> items = new ArrayList<>();
    private final Listener listener;

    /** Tạo Adapter và chuyển sự kiện nhấn sửa/xóa về màn hình chứa nó. */
    public TeacherAdapter(Listener listener) {
        this.listener = listener;
    }

    /** Thay thế các dòng giáo viên đang hiển thị. */
    public void submit(List<Teacher> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    /** Inflate một dòng giáo viên. */
    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_teacher, parent, false);
        return new VH(v);
    }

    /** Gán nhãn giáo viên và các hành động của dòng. */
    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Teacher t = items.get(position);
        h.tvName.setText(t.displayLabel());

        // Android callback: chuyển sự kiện nhấn nút Sửa về listener của màn hình.
        h.btnEdit.setOnClickListener(v -> listener.onEdit(t));
        // Android callback: chuyển sự kiện nhấn nút Xóa về listener của màn hình.
        h.btnDelete.setOnClickListener(v -> listener.onDelete(t));
    }

    /** @return số dòng giáo viên đang được hiển thị. */
    @Override public int getItemCount() { return items.size(); }

    /** Giữ tham chiếu các view con của một dòng giáo viên được tái sử dụng. */
    static class VH extends RecyclerView.ViewHolder {
        TextView tvName;
        ImageButton btnEdit, btnDelete;

        /** Gán tham chiếu view một lần khi một dòng RecyclerView được tạo. */
        VH(@NonNull View itemView) {
            super(itemView);
            tvName    = itemView.findViewById(R.id.tvName);
            btnEdit   = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
