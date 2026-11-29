package com.poly.sof309.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import util.NFCTheUtil;

import static org.junit.jupiter.api.Assertions.*;

class NFCTheUtilTest {

    @Test
    @DisplayName("sinhToken: 8 ký tự hex, ổn định, bỏ qua khoảng trắng đầu/cuối, null = rỗng")
    void sinhToken_format() {
        String t = NFCTheUtil.sinhToken("THE001");
        assertTrue(t.matches("[0-9a-f]{8}"), t);
        assertEquals(t, NFCTheUtil.sinhToken("THE001"));
        assertEquals(t, NFCTheUtil.sinhToken("  THE001  "));
        assertNotEquals(t, NFCTheUtil.sinhToken("THE002"));
        assertEquals(NFCTheUtil.sinhToken(""), NFCTheUtil.sinhToken(null));
    }

    @Test
    @DisplayName("kiemTraToken: token đúng (kể cả viết hoa) -> true")
    void kiemTraToken_valid() {
        String t = NFCTheUtil.sinhToken("THE001");
        assertTrue(NFCTheUtil.kiemTraToken("THE001", t));
        assertTrue(NFCTheUtil.kiemTraToken(" THE001 ", t.toUpperCase()));
    }

    @ParameterizedTest(name = "[{index}] soThe=[{0}] token=[{1}] -> false")
    @CsvSource(value = {
            ", abcd1234",
            "THE001, ",
            "THE001, ''",
            "THE001, '   '",
            "THE001, 00000000"
    })
    void kiemTraToken_invalid(String soThe, String token) {
        assertFalse(NFCTheUtil.kiemTraToken(soThe, token));
    }

    @Test
    @DisplayName("buildLoginUrl: bỏ dấu / cuối, mã hóa số thẻ, đính kèm token đúng")
    void buildLoginUrl() {
        String url = NFCTheUtil.buildLoginUrl("http://localhost:8080/chungcu//", "A B");
        assertEquals("http://localhost:8080/chungcu/dang-nhap-the?soThe=A+B&token=" + NFCTheUtil.sinhToken("A B"), url);
    }
}
