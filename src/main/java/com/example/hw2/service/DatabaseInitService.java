package com.example.hw2.service;

import com.example.hw2.db.Database;
import com.example.hw2.db.SqlScript;

import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/**
 * Creates the database structure.
 * <p>
 * Reads {@code sql/init_db.sql} and runs every statement from it. After a
 * successful run the database holds the empty tables and the links between them.
 */
public final class DatabaseInitService {

    private static final String SCRIPT = "init_db.sql";

    private DatabaseInitService() {
    }

    public static void main(String[] args) {
        List<String> statements = SqlScript.readStatements(SCRIPT);

        try (Statement statement = Database.getInstance().getConnection().createStatement()) {
            for (String sql : statements) {
                statement.execute(sql);
            }
            System.out.println("Schema created: " + statements.size() + " statement(s) executed from " + SCRIPT);
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot initialise the database from " + SCRIPT, e);
        }
    }
}
