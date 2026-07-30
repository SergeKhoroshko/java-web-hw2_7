package com.example.hw2.service;

import com.example.hw2.db.Database;
import com.example.hw2.db.SqlScript;

import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/**
 * Fills the tables with data.
 * <p>
 * Reads {@code sql/populate_db.sql} and runs every statement from it. The
 * script first clears the tables, so it can be run more than once and the
 * result stays the same.
 */
public final class DatabasePopulateService {

    private static final String SCRIPT = "populate_db.sql";

    private DatabasePopulateService() {
    }

    public static void main(String[] args) {
        List<String> statements = SqlScript.readStatements(SCRIPT);

        try (Statement statement = Database.getInstance().getConnection().createStatement()) {
            int affectedRows = 0;
            for (String sql : statements) {
                affectedRows += statement.executeUpdate(sql);
            }
            System.out.println("Tables populated: " + statements.size() + " statement(s) executed from "
                    + SCRIPT + ", " + affectedRows + " row(s) affected");
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot populate the database from " + SCRIPT, e);
        }
    }
}
