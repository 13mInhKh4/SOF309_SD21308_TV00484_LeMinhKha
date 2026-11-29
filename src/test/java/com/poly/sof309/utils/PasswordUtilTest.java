package com.poly.sof309.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import util.PasswordUtil;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("hash: null hoặc rỗng -> null")
    void hash_emptyReturnsNull(String input) {
        assertNull(PasswordUtil.hash(input));
    }

    @Test
    @DisplayName("hash rồi verify: đúng mật khẩu -> true, sai -> false, mỗi lần băm khác nhau (salt)")
    void hashAndVerify() {
        String h1 = PasswordUtil.hash("123456");
        String h2 = PasswordUtil.hash("123456");
        assertTrue(h1.startsWith("$2a$12$"));
        assertNotEquals(h1, h2);
        assertTrue(PasswordUtil.verify("123456", h1));
        assertTrue(PasswordUtil.verify("123456", h2));
        assertFalse(PasswordUtil.verify("1234567", h1));
        assertFalse(PasswordUtil.verify("123456 ", h1));
    }

    @ParameterizedTest(name = "[{index}] verify(plain=[{0}], hash=[{1}]) = false")
    @CsvSource(value = {
            ", $2a$12$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ0123",
            "123456, ",
            "123456, ''",
            "123456, 123456",
            "123456, $2a$12$tooshort"
    })
    @DisplayName("verify: dữ liệu null / không phải BCrypt / hash hỏng đều trả false (không ném lỗi)")
    void verify_invalidInputs(String plain, String hash) {
        assertFalse(PasswordUtil.verify(plain, hash));
    }
}
