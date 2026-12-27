package com.obsidian.core.database;

import com.obsidian.core.core.EnvKeys;
import com.obsidian.core.core.EnvLoader;
import com.obsidian.core.core.Obsidian;
import com.obsidian.core.database.orm.query.grammar.GrammarFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Database connection loader.
 * Initializes the database connection based on environment configuration.
 * Supports SQLite, MySQL, and PostgreSQL.
 */
public class DatabaseLoader
{
    public final static Logger logger = LoggerFactory.getLogger(DatabaseLoader.class);

    /**
     * Reads environment configuration and initializes the appropriate database connection.
     */
    public static void loadDatabase()
    {
        logger.info("Loading database...");
        EnvLoader env = Obsidian.loadConfigAndEnv();

        DatabaseType dbType = DatabaseType.fromString(env.get(EnvKeys.DB_TYPE));

        GrammarFactory.initialize(dbType.value());

        switch (dbType)
        {
            case SQLITE:
                loadDriver("org.sqlite.JDBC", "SQLite");
                String dbPath = env.get(EnvKeys.DB_PATH);
                if (dbPath == null || dbPath.isEmpty()) {
                    dbPath = "data.db";
                }
                DB.initSQLite(dbPath, logger);
                break;
            case MYSQL:
                loadDriver("com.mysql.cj.jdbc.Driver", "MySQL");
                DB.initMySQL(
                        resolveHost(env, "localhost"),
                        resolvePort(env, 3306),
                        requireEnv(env, EnvKeys.DB_NAME, "DB_NAME"),
                        requireEnv(env, EnvKeys.DB_USER, "DB_USER"),
                        requireEnv(env, EnvKeys.DB_PASSWORD, "DB_PASSWORD"),
                        resolveSsl(env),
                        logger
                );
                break;
            case POSTGRESQL:
                loadDriver("org.postgresql.Driver", "PostgreSQL");
                DB.initPostgreSQL(
                        resolveHost(env, "localhost"),
                        resolvePort(env, 5432),
                        requireEnv(env, EnvKeys.DB_NAME, "DB_NAME"),
                        requireEnv(env, EnvKeys.DB_USER, "DB_USER"),
                        requireEnv(env, EnvKeys.DB_PASSWORD, "DB_PASSWORD"),
                        resolveSsl(env),
                        logger
                );
                break;
        }
    }

    private static void loadDriver(String className, String driverName)
    {
        try {
            Class.forName(className);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(driverName + " driver not found: " + className, e);
        }
    }

    private static boolean resolveSsl(EnvLoader env) {
        String ssl = env.get(EnvKeys.DB_SSL);
        if (ssl == null || ssl.isEmpty()) return false;
        return "true".equalsIgnoreCase(ssl);
    }

    private static String resolveHost(EnvLoader env, String defaultHost) {
        String host = env.get(EnvKeys.DB_HOST);
        return (host != null && !host.isEmpty()) ? host : defaultHost;
    }

    private static int resolvePort(EnvLoader env, int defaultPort)
    {
        String port = env.get(EnvKeys.DB_PORT);
        if (port == null || port.isEmpty()) return defaultPort;
        try {
            return Integer.parseInt(port.trim());
        } catch (NumberFormatException e) {
            logger.warn("Invalid DB_PORT value '{}', using default {}", port, defaultPort);
            return defaultPort;
        }
    }

    private static String requireEnv(EnvLoader env, String key, String label)
    {
        String value = env.get(key);
        if (value == null || value.isEmpty()) {
            throw new IllegalStateException(
                    "Missing required environment variable: " + label + ". " + "Set it in your .env file or environment before starting the application."
            );
        }
        return value;
    }
}