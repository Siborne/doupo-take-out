package com.doupo.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 密码哈希工具。
 *
 * <p>新密码由算法标识、盐和 MD5 哈希组成，盐随密码一起存储在
 * employee.password 字段中；同时兼容历史遗留的无盐 MD5。
 * tools/init-admin 初始化工具使用相同格式。</p>
 */
public final class PasswordUtil {

    private static final String PREFIX = "md5$";
    /**
     * employee.password 为 varchar(64)，存储格式为
     * {@code md5$<salt>$<32 位 MD5>}，因此盐最长 26 个字符。
     */
    private static final int MAX_SALT_LENGTH = 26;
    private static final int RANDOM_SALT_BYTES = 12;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /**
     * 使用随机盐生成密码哈希。
     *
     * @param rawPassword 明文密码
     * @return 可直接写入数据库的密码字符串
     */
    public static String encode(String rawPassword) {
        return encode(rawPassword, randomSalt());
    }

    /**
     * 使用指定盐生成密码哈希。
     *
     * @param rawPassword 明文密码
     * @param salt        盐，不能包含 '$'，最长 27 个字符
     * @return 可直接写入数据库的密码字符串
     */
    public static String encode(String rawPassword, String salt) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("密码不能为空");
        }

        String safeSalt = salt == null ? "" : salt;
        validateSalt(safeSalt);
        return PREFIX + safeSalt + "$" + md5Hex(rawPassword + safeSalt);
    }

    /**
     * 校验明文密码与数据库中的密码是否匹配。
     *
     * @param rawPassword     明文密码
     * @param storedPassword  数据库中的密码字符串
     * @return 是否匹配
     */
    public static boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) {
            return false;
        }

        if (!storedPassword.startsWith(PREFIX)) {
            return constantTimeEquals(md5Hex(rawPassword), storedPassword);
        }

        int separator = storedPassword.indexOf('$', PREFIX.length());
        if (separator < 0) {
            return false;
        }

        String salt = storedPassword.substring(PREFIX.length(), separator);
        String expectedHash = storedPassword.substring(separator + 1);
        if (expectedHash.length() != 32) {
            return false;
        }

        return constantTimeEquals(md5Hex(rawPassword + salt), expectedHash);
    }

    /**
     * 生成 16 位 URL 安全随机盐。
     *
     * @return 随机盐
     */
    public static String randomSalt() {
        byte[] bytes = new byte[RANDOM_SALT_BYTES];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static void validateSalt(String salt) {
        if (salt == null) {
            return;
        }
        if (salt.indexOf('$') >= 0) {
            throw new IllegalArgumentException("盐不能包含 '$'");
        }
        if (salt.length() > MAX_SALT_LENGTH) {
            throw new IllegalArgumentException("盐最长 " + MAX_SALT_LENGTH + " 个字符");
        }
    }

    private static String md5Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                builder.append(String.format("%02x", b & 0xff));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("当前 JVM 不支持 MD5", e);
        }
    }

    private static boolean constantTimeEquals(String left, String right) {
        return MessageDigest.isEqual(
                left.getBytes(StandardCharsets.UTF_8),
                right.getBytes(StandardCharsets.UTF_8)
        );
    }
}
