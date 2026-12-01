package com.doupo.tool;

import java.io.Console;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 初始化或更新管理员账号。
 *
 * <p>该工具不依赖 Spring 容器，直接通过 JDBC 操作数据库。密码使用
 * MD5 加盐后写入 employee.password，盐会随密码一起保存，因此重新执行
 * 工具即可更换密码或盐，后端无需额外配置。</p>
 */
public final class InitAdmin {

    private static final String DEFAULT_DB_URL =
            "jdbc:mysql://localhost:3306/doupo_take_out"
                    + "?useUnicode=true&characterEncoding=utf-8"
                    + "&serverTimezone=Asia/Shanghai&useSSL=false"
                    + "&allowPublicKeyRetrieval=true";
    private static final String PASSWORD_PREFIX = "md5$";
    /**
     * employee.password 为 varchar(64)，存储格式为
     * {@code md5$<salt>$<32 位 MD5>}，因此盐最长 26 个字符。
     */
    private static final int MAX_SALT_LENGTH = 26;
    private static final int RANDOM_SALT_BYTES = 12;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Set<String> SUPPORTED_OPTIONS = new HashSet<>(Arrays.asList(
            "help", "db-url", "db-user", "db-password", "username", "password",
            "salt", "name", "phone", "sex", "id-number"
    ));
    private static final String UPSERT_SQL =
            "INSERT INTO employee "
                    + "(name, username, password, phone, sex, id_number, status, "
                    + "create_time, update_time, create_user, update_user) "
                    + "VALUES (?, ?, ?, ?, ?, ?, 1, NOW(), NOW(), 1, 1) "
                    + "ON DUPLICATE KEY UPDATE "
                    + "name = VALUES(name), password = VALUES(password), "
                    + "phone = VALUES(phone), sex = VALUES(sex), "
                    + "id_number = VALUES(id_number), status = 1, "
                    + "update_time = NOW(), update_user = 1";

    private InitAdmin() {
    }

    public static void main(String[] args) {
        try {
            Map<String, String> options = parseOptions(args);
            if (options.containsKey("help")) {
                printUsage();
                return;
            }

            String dbUrl = resolve(options, "db-url", "DOUPO_DB_URL", DEFAULT_DB_URL);
            String dbUser = resolve(options, "db-user", "DOUPO_DB_USERNAME", "root");
            String dbPassword = resolveSecret(options, "db-password", "DOUPO_DB_PASSWORD", "数据库密码: ");
            String username = resolve(options, "username", "DOUPO_ADMIN_USERNAME", "admin");
            String password = resolveRequiredSecret(options, "password", "DOUPO_ADMIN_PASSWORD", "管理员密码: ");
            String name = resolve(options, "name", "DOUPO_ADMIN_NAME", "管理员");
            String phone = resolve(options, "phone", "DOUPO_ADMIN_PHONE", "13812312312");
            String sex = resolve(options, "sex", "DOUPO_ADMIN_SEX", "1");
            String idNumber = resolve(options, "id-number", "DOUPO_ADMIN_ID_NUMBER", "110101199001010047");
            String salt = resolve(options, "salt", "DOUPO_PASSWORD_SALT", null);
            if (salt == null || salt.isEmpty()) {
                salt = randomSalt();
            }

            validateInputs(username, name, phone, sex, idNumber, salt);
            String passwordHash = encodePassword(password, salt);

            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
                 PreparedStatement statement = connection.prepareStatement(UPSERT_SQL)) {
                statement.setString(1, name);
                statement.setString(2, username);
                statement.setString(3, passwordHash);
                statement.setString(4, phone);
                statement.setString(5, sex);
                statement.setString(6, idNumber);
                statement.executeUpdate();
            }

            System.out.println("管理员初始化完成: " + username);
            System.out.println("密码已使用 MD5 加盐写入，盐: " + salt);
            System.out.println("如需更换密码或盐，重新执行本工具即可。");
        } catch (IllegalArgumentException e) {
            System.err.println("参数错误: " + e.getMessage());
            System.err.println();
            printUsage();
            System.exit(2);
        } catch (ClassNotFoundException e) {
            System.err.println("未找到 MySQL JDBC 驱动，请确认 Maven 依赖已下载");
            System.exit(1);
        } catch (SQLException e) {
            System.err.println("数据库操作失败: " + e.getMessage());
            System.exit(1);
        }
    }

    private static Map<String, String> parseOptions(String[] args) {
        Map<String, String> options = new HashMap<>();
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (!arg.startsWith("--")) {
                throw new IllegalArgumentException("无法识别的参数: " + arg);
            }

            String key;
            String value;
            int equalsIndex = arg.indexOf('=');
            if (equalsIndex >= 0) {
                key = arg.substring(2, equalsIndex);
                value = arg.substring(equalsIndex + 1);
            } else {
                key = arg.substring(2);
                if (i + 1 < args.length && !args[i + 1].startsWith("--")) {
                    value = args[++i];
                } else {
                    value = "";
                }
            }

            if (!SUPPORTED_OPTIONS.contains(key)) {
                throw new IllegalArgumentException("未知参数: --" + key);
            }
            options.put(key, value);
        }
        return options;
    }

    private static String resolve(Map<String, String> options, String option,
                                  String environment, String defaultValue) {
        if (options.containsKey(option)) {
            return options.get(option);
        }
        String value = System.getenv(environment);
        return value == null || value.isEmpty() ? defaultValue : value;
    }

    private static String resolveSecret(Map<String, String> options, String option,
                                        String environment, String prompt) {
        if (options.containsKey(option)) {
            return options.get(option);
        }
        String value = System.getenv(environment);
        if (value != null) {
            return value;
        }
        return readPassword(prompt);
    }

    private static String resolveRequiredSecret(Map<String, String> options, String option,
                                                String environment, String prompt) {
        String value = resolveSecret(options, option, environment, prompt);
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("管理员密码不能为空");
        }
        return value;
    }

    private static String readPassword(String prompt) {
        Console console = System.console();
        if (console == null) {
            throw new IllegalArgumentException(
                    "当前环境无法交互输入密码，请通过参数或环境变量提供"
            );
        }
        char[] password = console.readPassword("%s", prompt);
        return password == null ? null : new String(password);
    }

    private static void validateInputs(String username, String name, String phone,
                                       String sex, String idNumber, String salt) {
        validateLength(username, 1, 32, "管理员用户名");
        validateLength(name, 1, 32, "管理员姓名");
        validateLength(phone, 1, 11, "手机号");
        validateLength(sex, 1, 2, "性别");
        validateLength(idNumber, 1, 18, "身份证号");
        if (salt.indexOf('$') >= 0) {
            throw new IllegalArgumentException("盐不能包含 '$'");
        }
        if (salt.length() > MAX_SALT_LENGTH) {
            throw new IllegalArgumentException("盐最长 " + MAX_SALT_LENGTH + " 个字符");
        }
    }

    private static void validateLength(String value, int min, int max, String label) {
        if (value == null || value.length() < min || value.length() > max) {
            throw new IllegalArgumentException(label + "长度必须在 " + min + "-" + max + " 之间");
        }
    }

    /**
     * 与 com.doupo.utils.PasswordUtil 保持相同的密码存储格式。
     */
    private static String encodePassword(String password, String salt) {
        return PASSWORD_PREFIX + salt + "$" + md5Hex(password + salt);
    }

    private static String randomSalt() {
        byte[] bytes = new byte[RANDOM_SALT_BYTES];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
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

    private static void printUsage() {
        System.out.println("用法:");
        System.out.println("  cd tools/init-admin");
        System.out.println("  $env:DOUPO_DB_PASSWORD=\"数据库密码\"");
        System.out.println("  $env:DOUPO_ADMIN_PASSWORD=\"管理员密码\"");
        System.out.println("  $env:DOUPO_PASSWORD_SALT=\"自定义盐\"");
        System.out.println("  mvn -q compile exec:java");
        System.out.println();
        System.out.println("参数:");
        System.out.println("  --db-url        JDBC 地址，默认 " + DEFAULT_DB_URL);
        System.out.println("  --db-user       数据库用户名，默认 root");
        System.out.println("  --db-password   数据库密码，未提供时读取环境变量或交互输入");
        System.out.println("  --username      管理员用户名，默认 admin");
        System.out.println("  --password      管理员密码，未提供时读取环境变量或交互输入");
        System.out.println("  --salt          自定义盐（最长 " + MAX_SALT_LENGTH + " 个字符）；不传时自动生成随机盐");
        System.out.println("  --name          管理员姓名，默认 管理员");
        System.out.println("  --phone         手机号，默认 13812312312");
        System.out.println("  --sex           性别，默认 1");
        System.out.println("  --id-number     身份证号，默认 110101199001010047");
        System.out.println();
        System.out.println("环境变量:");
        System.out.println("  DOUPO_DB_URL, DOUPO_DB_USERNAME, DOUPO_DB_PASSWORD");
        System.out.println("  DOUPO_ADMIN_USERNAME, DOUPO_ADMIN_PASSWORD, DOUPO_PASSWORD_SALT");
        System.out.println();
        System.out.println("说明:");
        System.out.println("  - 盐会随密码一起写入数据库，重新执行即可更新管理员密码或更换盐。");
        System.out.println("  - 盐最长 " + MAX_SALT_LENGTH + " 个字符；后端兼容历史无盐 MD5。");
    }
}
