package learn.common;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** 只负责打开连接。表结构、查询和事务仍由具体课程负责。 */
public final class 练习数据库 {
    private 练习数据库() {}

    public static Connection open(boolean useMysql) throws SQLException {
        if (!useMysql) {
            // 未命名的内存库归当前连接独享。
            return DriverManager.getConnection("jdbc:h2:mem:;MODE=MySQL");
        }
        String url = required("MYSQL_URL");
        if (!url.startsWith("jdbc:mysql://") || url.contains("@") || url.contains("?")) {
            throw new IllegalArgumentException("MYSQL_URL 请只填写 jdbc:mysql://主机:端口/练习库");
        }
        return DriverManager.getConnection(url, required("MYSQL_USER"), required("MYSQL_PASSWORD"));
    }

    private static String required(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("请设置 " + key);
        return value;
    }
}
