package com.hongchu.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.math.BigInteger;

public class PasswordUtil {
    /**
     * 使用SHA-256加密密码（返回64位Hex字符串）
     */
    public static String encrypt(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            // 转为 64 位 Hex 字符串
            return String.format("%064x", new BigInteger(1, hash));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256算法不可用", e);
        }
    }

    /**
     * 验证密码（Hex格式比对）
     */
    public static boolean verify(String inputPassword, String storedPassword) {
        String encryptedInput = encrypt(inputPassword);
        return encryptedInput.equals(storedPassword);
    }
}