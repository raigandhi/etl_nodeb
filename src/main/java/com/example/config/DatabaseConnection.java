package com.example.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.Properties;

public class DatabaseConnection {

    private static final Logger logger =
            LoggerFactory.getLogger(DatabaseConnection.class);

    private static HikariDataSource dataSource;

    public static synchronized HikariDataSource getDataSource() {

        if (dataSource == null) {

            try {
                Properties properties = new Properties();

                try (InputStream input =
                             DatabaseConnection.class
                                     .getClassLoader()
                                     .getResourceAsStream("application.properties")) {

                    if (input == null) {
                        throw new RuntimeException(
                                "application.properties not found"
                        );
                    }

                    properties.load(input);
                }

                String url = System.getenv("DB_URL");
                String user = System.getenv("DB_USER");
                String password = System.getenv("DB_PASSWORD");

                if (url == null || user == null || password == null) {
                    throw new RuntimeException(
                            "DB_URL, DB_USER, or DB_PASSWORD not set"
                    );
                }

                HikariConfig config = new HikariConfig();

                config.setJdbcUrl(url);
                config.setUsername(user);
                config.setPassword(password);

                config.setMaximumPoolSize(Integer.parseInt(properties.getProperty("db.pool.maximum-pool-size")));
                config.setMinimumIdle(Integer.parseInt(properties.getProperty("db.pool.minimum-idle")));
                config.setConnectionTimeout(Long.parseLong(properties.getProperty("db.pool.connection-timeout")));
                config.setIdleTimeout(Long.parseLong(properties.getProperty("db.pool.idle-timeout")));
                config.setMaxLifetime(Long.parseLong(properties.getProperty("db.pool.max-lifetime")));

                dataSource = new HikariDataSource(config);

                logger.info("Database Connection Created");

            } catch (Exception e) {
                logger.error("Failed to Create Database Connection", e);
                throw new RuntimeException(e);
            }
        }

        return dataSource;
    }

    public static synchronized void close() {

        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("Database Connection Pool Closed");
        }
    }
}
