package com.metoo.sqlite.utils.probe;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * @className: SqlFileExecutor
 * @description: 生成probe_final数据
 * @author: hkk
 * @date: 2026/5/12 16:46
 * @version: 1.0
 */
@Component
public class SqlFileExecutor {


    @Autowired
    private DataSource dataSource;
    private final static String FILENAME = "metoo_probe_tag.sql";

    /**
     * 执行 resources/sql/ 目录下的 SQL 文件（SQLite 优化版）
     * @param fileName 文件名，如 "migrate.sql"
     */
    public void executeSqlFile() {
        String classpathPath = "sql/" + FILENAME;
        ClassPathResource resource = new ClassPathResource(classpathPath);

        if (!resource.exists()) {
            throw new RuntimeException("SQL 文件不存在: " + classpathPath);
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8));
             Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {

            // 读取整个文件
            String sql = reader.lines().collect(Collectors.joining("\n"));

            // 按分号分割 SQL 语句（忽略注释和空语句）
            String[] statements = sql.split(";");

            for (String statement : statements) {
                String trimmed = statement.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                    continue;
                }
                // 执行单条 SQL
                stmt.execute(trimmed);
                System.out.println("执行: " + trimmed.substring(0, Math.min(50, trimmed.length())) + "...");
            }

            System.out.println("SQL 文件执行成功: ");
        } catch (Exception e) {
            throw new RuntimeException("执行 SQL 文件失败: " + e.getMessage(), e);
        }
    }

    public static void main(String[] args) {
        // SQLite 数据库连接路径（根据实际修改）
        String url = "jdbc:sqlite:C:\\Users\\hkk\\Desktop\\temp\\init\\otbj1aaxy";  // 修改为你的数据库路径

        try (Connection conn = DriverManager.getConnection(url)) {
            ClassPathResource resource = new ClassPathResource("sql/metoo_probe_tag.sql");

            if (!resource.exists()) {
                System.err.println("文件不存在");
                return;
            }

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8));
                 Statement stmt = conn.createStatement()) {

                String sql = reader.lines().collect(Collectors.joining("\n"));
                String[] statements = sql.split(";");
                int count = 0;

                for (String statement : statements) {
                    String trimmed = statement.trim();
                    if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                        continue;
                    }
                    stmt.execute(trimmed);
                    count++;
                    System.out.println("✓ 执行第 " + count + " 条: " +
                            trimmed.substring(0, Math.min(30, trimmed.length())) + "...");
                }

                System.out.println("\n✅ 执行完成！共执行 " + count + " 条 SQL");
            }
        } catch (Exception e) {
            System.err.println("❌ 执行失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
