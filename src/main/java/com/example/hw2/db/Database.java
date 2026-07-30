package com.example.hw2.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Single entry point to the database.
 * <p>
 * The class is a singleton: the connection is opened once, when the instance is
 * created, and every caller reuses it:
 * <pre>{@code
 * Connection conn = Database.getInstance().getConnection();
 * }</pre>
 * <p>
 * Connection settings are read from {@code database.properties} on the
 * classpath, so the URL and the credentials are not hard-coded here.
 */
public final class Database {

    private static final String PROPERTIES_FILE = "/database.properties";

    private final String url;
    private final String user;
    private final String password;

    private Connection connection;

    /** Opens the connection right away, as the task requires. */
    private Database() {
        Properties properties = loadProperties();
        this.url = properties.getProperty("db.url");
        this.user = properties.getProperty("db.user", "");
        this.password = properties.getProperty("db.password", "");
        this.connection = openConnection();
    }

    /**
     * Initialization-on-demand holder. The class loader guarantees that
     * {@code INSTANCE} is created once and safely published to all threads,
     * without the cost of synchronising every call.
     */
    private static final class Holder {
        private static final Database INSTANCE = new Database();
    }

    public static Database getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * @return the open connection to the database. If the previous connection
     *         was closed, a new one is opened, so the singleton stays usable.
     */
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = openConnection();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot check the database connection state", e);
        }
        return connection;
    }

    private Connection openConnection() {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot connect to the database at " + url, e);
        }
    }

    private Properties loadProperties() {
        try (InputStream in = Database.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (in == null) {
                throw new IllegalStateException(PROPERTIES_FILE + " not found on the classpath");
            }
            Properties properties = new Properties();
            properties.load(in);
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + PROPERTIES_FILE, e);
        }
    }
}
