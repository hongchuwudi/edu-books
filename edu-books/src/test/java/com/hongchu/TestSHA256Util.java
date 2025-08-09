package com.hongchu;

import com.hongchu.utils.PasswordUtil;
import org.junit.jupiter.api.Test;

import java.util.Objects;

public class TestSHA256Util {

    @Test
    public void testSHA256(){
        String admin123 = PasswordUtil.encrypt("admin123");
        System.out.println(admin123);
        assert Objects.equals(admin123, "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9");

        String user123 = PasswordUtil.encrypt("user123");
        System.out.println(user123);
//        assert Objects.equals(user123,"82e271a3cb7efc7e353a80f212a2ebab4a6478f79620dcd60f83261453f67573");
    }
}
