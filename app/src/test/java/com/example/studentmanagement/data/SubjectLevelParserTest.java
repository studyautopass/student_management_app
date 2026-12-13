package com.example.studentmanagement.data;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

/** Unit test cho việc chuẩn hóa tên lớp do {@link SubjectLevelParser}. */
public class SubjectLevelParserTest {

    /** Kiểm tra việc tách theo dấu phẩy/xuống dòng, trim và loại trùng giữ nguyên thứ tự chèn. */
    @Test
    public void parse_mixedSeparators_trimsAndDeduplicates() {
        List<String> actual = SubjectLevelParser.parse(
                " TOEIC 300, TOEIC 500\nTOEIC 300\n IELTS 5.0 ");

        assertEquals(Arrays.asList("TOEIC 300", "TOEIC 500", "IELTS 5.0"), actual);
    }

    /** Input null hoặc chỉ có khoảng trắng phải trả về kết quả rỗng thay vì ném exception. */
    @Test
    public void parse_emptyInput_returnsEmptyList() {
        assertEquals(0, SubjectLevelParser.parse(null).size());
        assertEquals(0, SubjectLevelParser.parse("  \n,  ").size());
    }
}
