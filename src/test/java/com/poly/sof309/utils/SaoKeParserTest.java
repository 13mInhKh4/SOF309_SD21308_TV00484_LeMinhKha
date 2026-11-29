package com.poly.sof309.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import util.SaoKeParser;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

/** [Y3] assertThrows: kiểm thử ngoại lệ nghiệp vụ khi đọc file sao kê ngân hàng (kế toán đối soát). */
class SaoKeParserTest {

    private static InputStream stream(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("assertThrows: file rỗng")
    void emptyFile() {
        Exception ex = assertThrows(Exception.class, () -> SaoKeParser.parse(stream("")));
        assertTrue(ex.getMessage().contains("File sao kê rỗng"), ex.getMessage());
    }

    @ParameterizedTest(name = "[{index}] header [{0}] -> thiếu cột [{1}]")
    @CsvSource(delimiter = '|', value = {
            "Mô tả,Số tiền,Ghi chú|Ngày giao dịch",
            "Ngày,Nội dung,Tham chiếu|Số tiền",
            "Ngày,Số tiền,Tham chiếu|Nội dung chuyển khoản",
            "Date;Amount;Reference|Nội dung chuyển khoản",
            "Ngay;Noi dung;Ma GD|Số tiền"
    })
    @DisplayName("assertThrows: header thiếu cột bắt buộc")
    void missingRequiredColumn(String header, String missing) {
        Exception ex = assertThrows(Exception.class, () -> SaoKeParser.parse(stream(header + "\n")));
        assertTrue(ex.getMessage().contains(missing), ex.getMessage());
    }

    @Test
    @DisplayName("Header hợp lệ có BOM + chỉ có header -> không ném lỗi")
    void validHeaderWithBom_noThrow() {
        assertDoesNotThrow(() -> SaoKeParser.parse(stream("\uFEFFNgày giao dịch,Ghi có,Nội dung\n")));
    }
}
