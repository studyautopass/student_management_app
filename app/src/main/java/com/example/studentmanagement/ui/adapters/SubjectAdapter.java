package com.example.studentmanagement.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagement.R;
import com.example.studentmanagement.data.Subject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapter RecyclerView cho các dòng khóa học. Phần xem trước lớp do Activity cung cấp để việc
 * binding dòng chỉ là thao tác UI thuần và không bao giờ thực hiện database I/O.
 */
public class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.VH> {

    public static final int LEVEL_PREVIEW_MAX_CHARS = 160;

    /** Interface callback để chuyển các hành động trên dòng khóa học về Activity chứa nó. */
    public interface Listener {
        /** Được gọi khi người dùng mở một khóa học để xem các lớp của nó. */
        void onOpen(Subject subject);

        /** Được gọi khi người dùng yêu cầu xóa khóa học. */
        void onDelete(Subject subject);
    }

    private final List<Subject> items = new ArrayList<>();
    private final Map<Long, String> previewBySubjectId = new HashMap<>();
    private final Listener listener;

    /** Tạo Adapter và chuyển các hành động mở/xóa về Activity chứa nó. */
    public SubjectAdapter(Listener listener) {
        this.listener = listener;
    }

    /** Thay thế các dòng khóa học và văn bản xem trước lớp đã tải sẵn của chúng. */
    public void submit(List<Subject> list, Map<Long, String> previews) {
        items.clear();
        items.addAll(list);
        previewBySubjectId.clear();
        if (previews != null) previewBySubjectId.putAll(previews);
        notifyDataSetChanged();
    }

    /** Inflate một view dòng khóa học cho RecyclerView. */
    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subject, parent, false);
        return new VH(v);
    }

    /** Gán tên khóa học và phần xem trước lớp đã tính sẵn. */
    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Subject s = items.get(position);
        h.tvName.setText(s.getSubjectName());

        String preview = previewBySubjectId.get(s.getSubjectId());
        if (preview == null) preview = "";
        if (preview.isEmpty()) {
            h.tvLevels.setVisibility(View.GONE);
        } else {
            h.tvLevels.setVisibility(View.VISIBLE);
            h.tvLevels.setText(h.itemView.getContext().getString(R.string.subject_levels_preview, preview));
        }

        // Android callback: mở chi tiết khi người dùng nhấn vào một dòng RecyclerView.
        h.itemView.setOnClickListener(v -> listener.onOpen(s));
        // Android callback: chuyển sự kiện nhấn nút Xóa về listener của màn hình.
        h.btnDelete.setOnClickListener(v -> listener.onDelete(s));
    }

    /** @return số dòng khóa học đang hiển thị. */
    @Override public int getItemCount() { return items.size(); }

    /** Giữ tham chiếu các view con của một dòng khóa học được tái sử dụng. */
    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvLevels;
        ImageButton btnDelete;

        /** Gán tham chiếu view một lần khi một dòng RecyclerView được tạo. */
        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvLevels = itemView.findViewById(R.id.tvLevels);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
