package com.intelligentvmplacement.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConfig {

    private static final String ENV_DATABASE_URL = "INTELLIGENT_VM_DATABASE_URL";

    private final String jdbcUrl;
    private final String username;
    private final String password;

    private DatabaseConfig(String jdbcUrl, String username, String password) {
        this.jdbcUrl = jdbcUrl;
        this.username = username;
        this.password = password;
    }

    public static DatabaseConfig load() {
        String rawUrl = System.getenv(ENV_DATABASE_URL);
        if (rawUrl == null || rawUrl.isBlank()) {
            throw new IllegalStateException(
                    "Database URL is not configured. Set the " + ENV_DATABASE_URL + " environment variable.");
        }
        return fromRawUrl(rawUrl.trim());
    }

    public Connection openConnection() throws SQLException {
        Properties properties = new Properties();
        properties.setProperty("user", username);
        properties.setProperty("password", password);
        return DriverManager.getConnection(jdbcUrl, properties);
    }

    private static DatabaseConfig fromRawUrl(String rawUrl) {
        if (!rawUrl.startsWith("postgresql://")) {
            throw new IllegalArgumentException("Database URL must start with postgresql://");
        }

        String remainder = rawUrl.substring("postgresql://".length());
        int atIndex = remainder.indexOf('@');

        if (atIndex < 0) {
            throw new IllegalArgumentException("Database URL must include credentials and host.");
        }

        String credentialsPart = remainder.substring(0, atIndex);
        String hostAndPath = remainder.substring(atIndex + 1);

        int slashIndex = hostAndPath.indexOf('/');
        if (slashIndex < 0) {
            throw new IllegalArgumentException("Database URL must include a database name.");
        }

        String hostPort = hostAndPath.substring(0, slashIndex);
        String pathAndQuery = hostAndPath.substring(slashIndex);

        int colonIndex = credentialsPart.indexOf(':');
        if (colonIndex < 0) {
            throw new IllegalArgumentException("Database URL must include username and password.");
        }

        String username = credentialsPart.substring(0, colonIndex);
        String password = credentialsPart.substring(colonIndex + 1);

        String query = null;
        String path = pathAndQuery;
        int pathQueryIndex = pathAndQuery.indexOf('?');
        if (pathQueryIndex >= 0) {
            path = pathAndQuery.substring(0, pathQueryIndex);
            query = normalizeQuery(pathAndQuery.substring(pathQueryIndex + 1));
        }

        String jdbcUrl = "jdbc:postgresql://" + hostPort + path
                + (query == null || query.isBlank() ? "" : "?" + query);

        return new DatabaseConfig(jdbcUrl, username, password);
    }

    private static String normalizeQuery(String query) {
        if (query == null || query.isBlank()) {
            return query;
        }
        return query.replace("channel_binding=", "channelBinding=");
    }
}
