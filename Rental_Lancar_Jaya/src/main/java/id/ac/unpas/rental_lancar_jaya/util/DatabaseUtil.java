package id.ac.unpas.rental_lancar_jaya.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.Properties;

public class DatabaseUtil {

    private static final List<Path> CANDIDATE_CONFIGS = List.of(
            Paths.get("config", "db.properties"),
            Paths.get("..", "config", "db.properties"),
            Paths.get("C:\\kelompok5_PP2\\config\\db.properties"),
            Paths.get("config", "db.properties.example"),
            Paths.get("..", "config", "db.properties.example"),
            Paths.get("C:\\kelompok5_PP2\\config\\db.properties.example")
    );

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Driver MySQL JDBC (com.mysql.cj.jdbc.Driver) tidak ditemukan.", e);
        }
    }

    private DatabaseUtil() {
    }

    public static Connection getConnection() throws SQLException {
        Properties props = loadDatabaseProperties();

        String url = props.getProperty("db.url", "").trim();
        String user = props.getProperty("db.user", "").trim();
        String password = props.getProperty("db.password", "");

        if (url.isEmpty() || user.isEmpty()) {
            throw new SQLException("Konfigurasi db.url atau db.user belum lengkap di file properties.");
        }

        return DriverManager.getConnection(url, user, password);
    }

    private static Properties loadDatabaseProperties() throws SQLException {
        Path configPath = resolveConfigPath();
        Properties props = new Properties();

        try (InputStream input = Files.newInputStream(configPath)) {
            props.load(input);
            return props;
        } catch (IOException e) {
            throw new SQLException("Gagal membaca file konfigurasi database: " + configPath, e);
        }
    }

    private static Path resolveConfigPath() throws SQLException {
        for (Path candidate : CANDIDATE_CONFIGS) {
            Path normalized = candidate.toAbsolutePath().normalize();
            if (Files.isRegularFile(normalized)) {
                return normalized;
            }
        }
        throw new SQLException("File config/db.properties maupun config/db.properties.example tidak ditemukan.");
    }
}