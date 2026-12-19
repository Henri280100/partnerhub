package com.example.partnerhub_api.config;

import java.io.File;
import java.nio.file.Path;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

@Configuration
public class DataSourceConfig {

    private static final Logger log = LoggerFactory.getLogger(DataSourceConfig.class);

    @Bean
    public DataSource dataSource() {
        File dataDir = resolveDataDir();
        if (!dataDir.exists() && !dataDir.mkdirs()) {
            throw new IllegalStateException("Could not create SQLite directory: " + dataDir.getAbsolutePath());
        }

        File dbFile = new File(dataDir, "partnerhub.db");
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:sqlite:" + dbFile.getAbsolutePath().replace('\\', '/'));
        config.setDriverClassName("org.sqlite.JDBC");
        config.setPoolName("partnerhub-sqlite");
        // SQLite allows one writer. A larger pool surfaces "database is locked" on startup.
        config.setMaximumPoolSize(1);
        config.setMinimumIdle(1);
        config.setConnectionInitSql("PRAGMA busy_timeout=5000");
        config.setConnectionTestQuery("SELECT 1");
        log.info("Using SQLite database at {}", dbFile.getAbsolutePath());
        return new HikariDataSource(config);
    }

    /**
     * Always use partnerhub-api/data, whether the process starts from the module
     * directory or the workspace root.
     */
    static File resolveDataDir() {
        Path cwd = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
        if (isApiModule(cwd.toFile())) {
            return cwd.resolve("data").toFile();
        }
        Path nested = cwd.resolve("partnerhub-api");
        if (isApiModule(nested.toFile())) {
            return nested.resolve("data").toFile();
        }
        return cwd.resolve("data").toFile();
    }

    private static boolean isApiModule(File dir) {
        return new File(dir, "pom.xml").isFile() && "partnerhub-api".equals(dir.getName());
    }
}
