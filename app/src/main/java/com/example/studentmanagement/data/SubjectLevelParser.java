package com.example.studentmanagement.data;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/** Phân tích các dòng level từ form môn học (ngăn cách bằng dấu phẩy và/hoặc xuống dòng). */
public final class SubjectLevelParser {

    public static final int MAX_LEVEL_NAME_LENGTH = 120;

    /** Utility class; chặn khởi tạo vì mọi thao tác đều là static. */
    private SubjectLevelParser() {}

    /**
     * Tách theo xuống dòng và dấu phẩy, trim, bỏ mục rỗng, giới hạn độ dài, loại trùng và giữ nguyên thứ tự.
     */
    public static List<String> parse(String text) {
        List<String> ordered = new ArrayList<>();
        if (text == null) return ordered;
        for (String line : text.split("\\r?\\n|\\r")) {
            for (String part : line.split(",")) {
                String t = part.trim();
                if (t.isEmpty()) continue;
                if (t.length() > MAX_LEVEL_NAME_LENGTH) {
                    t = t.substring(0, MAX_LEVEL_NAME_LENGTH);
                }
                ordered.add(t);
            }
        }
        return new ArrayList<>(new LinkedHashSet<>(ordered));
    }
}
