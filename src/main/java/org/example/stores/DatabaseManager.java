package org.example.stores;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;


public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:" + dataDir().resolve("vault.db");

    private static Path dataDir() {
        String appData = System.getenv("APPDATA");
        Path base = (appData != null && !appData.isBlank())
                ? Paths.get(appData)
                : Paths.get(System.getProperty("user.home"));
        Path dir = base.resolve("Kmanager");
        try {
            Files.createDirectories(dir);
        } catch (Exception e) {
            throw new RuntimeException("无法创建数据目录: " + dir, e);
        }
        return dir;
    }

    public static Connection getConnection() throws Exception
    {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initialize()
    {

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS vault_meta (
                    id INTEGER PRIMARY KEY CHECK (id = 1),
                    salt BLOB NOT NULL,
                    verifier BLOB NOT NULL
                )
            """);


            stmt.execute("""
                CREATE TABLE IF NOT EXISTS entries (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    username TEXT,
                    password_blob BLOB NOT NULL,
                    url TEXT,
                    note TEXT,
                    created_at INTEGER,
                    updated_at INTEGER
                )
            """);

        } catch (Exception e) {
            throw new RuntimeException("数据库初始化失败", e);
        }

    }
}