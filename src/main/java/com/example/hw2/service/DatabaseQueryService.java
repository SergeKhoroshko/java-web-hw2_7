package com.example.hw2.service;

import com.example.hw2.db.Database;
import com.example.hw2.db.SqlScript;
import com.example.hw2.model.ClientProject;
import com.example.hw2.model.LongestProject;
import com.example.hw2.model.MaxProjectCountClient;
import com.example.hw2.model.MaxSalaryWorker;
import com.example.hw2.model.ProjectPrice;
import com.example.hw2.model.WorkerByLevel;
import com.example.hw2.model.YoungestEldestWorker;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Runs the SELECT queries stored in the {@code sql} directory and turns the
 * rows into Java objects.
 * <p>
 * There is one method per {@code .sql} file.
 */
public class DatabaseQueryService {

    /** Maps the current row of a {@link ResultSet} to an object. */
    @FunctionalInterface
    private interface RowMapper<T> {
        T map(ResultSet resultSet) throws SQLException;
    }

    // ---------- queries without parameters ----------

    /** @return the client (or clients) with the largest number of projects */
    public List<MaxProjectCountClient> findMaxProjectsClient() {
        return query("find_max_projects_client.sql",
                rs -> new MaxProjectCountClient(rs.getString("name"), rs.getInt("project_count")));
    }

    /** @return the longest project, with its duration in months */
    public List<LongestProject> findLongestProject() {
        return query("find_longest_project.sql",
                rs -> new LongestProject(rs.getString("name"), rs.getInt("month_count")));
    }

    /** @return the worker (or workers) with the highest salary */
    public List<MaxSalaryWorker> findMaxSalaryWorker() {
        return query("find_max_salary_worker.sql",
                rs -> new MaxSalaryWorker(rs.getString("name"), rs.getInt("salary")));
    }

    /** @return the youngest and the eldest workers */
    public List<YoungestEldestWorker> findYoungestEldestWorkers() {
        return query("find_youngest_eldest_workers.sql",
                rs -> new YoungestEldestWorker(
                        rs.getString("type"),
                        rs.getString("name"),
                        rs.getObject("birthday", LocalDate.class)));
    }

    /** @return every project with its price */
    public List<ProjectPrice> printProjectPrices() {
        return query("print_project_prices.sql",
                rs -> new ProjectPrice(rs.getString("name"), rs.getLong("price")));
    }

    // ---------- queries with parameters ----------

    /**
     * @param clientName exact client name
     * @return the projects ordered by that client
     */
    public List<ClientProject> findProjectsByClient(String clientName) {
        String sql = fillPlaceholders(singleStatement("find_projects_by_client.sql"), clientName);
        return execute(sql, "find_projects_by_client.sql",
                rs -> new ClientProject(
                        rs.getString("name"),
                        rs.getObject("start_date", LocalDate.class),
                        rs.getObject("finish_date", LocalDate.class)));
    }

    /**
     * @param level     worker level: Trainee, Junior, Middle or Senior
     * @param minSalary lowest salary to include
     * @return the matching workers, highest salary first
     */
    public List<WorkerByLevel> findWorkersByLevelAndMinSalary(String level, int minSalary) {
        String sql = fillPlaceholders(
                singleStatement("find_workers_by_level_and_min_salary.sql"), level, minSalary);
        return execute(sql, "find_workers_by_level_and_min_salary.sql",
                rs -> new WorkerByLevel(
                        rs.getString("name"),
                        rs.getString("level"),
                        rs.getInt("salary")));
    }

    // ---------- shared plumbing ----------

    /** Reads a file without parameters and runs it as it is. */
    private <T> List<T> query(String fileName, RowMapper<T> mapper) {
        return execute(singleStatement(fileName), fileName, mapper);
    }

    /** Runs the statement and maps every row. */
    private <T> List<T> execute(String sql, String fileName, RowMapper<T> mapper) {
        try (Statement statement = Database.getInstance().getConnection().createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            List<T> rows = new ArrayList<>();
            while (resultSet.next()) {
                rows.add(mapper.map(resultSet));
            }
            return rows;
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot run the query from " + fileName, e);
        }
    }

    /** Puts the values into the {@code ?} placeholders of the query text. */
    private String fillPlaceholders(String sql, Object... params) {
        String result = sql;
        for (Object param : params) {
            int index = result.indexOf('?');
            if (index < 0) {
                throw new IllegalStateException("More parameters than placeholders in the query");
            }
            result = result.substring(0, index) + literal(param) + result.substring(index + 1);
        }
        return result;
    }

    private String literal(Object param) {
        if (param instanceof Number) {
            return param.toString();
        }
        return "'" + String.valueOf(param).replace("'", "''") + "'";
    }

    /** Each query file must hold exactly one statement. */
    private String singleStatement(String fileName) {
        List<String> statements = SqlScript.readStatements(fileName);
        if (statements.size() != 1) {
            throw new IllegalStateException(
                    fileName + " must contain exactly one statement, found " + statements.size());
        }
        return statements.get(0);
    }

    /**
     * Runs every query method once and prints the results, so it is easy to see
     * that all of them work and that nothing throws.
     */
    public static void main(String[] args) {
        DatabaseQueryService service = new DatabaseQueryService();

        print("Client with the most projects", service.findMaxProjectsClient());
        print("Longest project", service.findLongestProject());
        print("Worker with the highest salary", service.findMaxSalaryWorker());
        print("Youngest and eldest workers", service.findYoungestEldestWorkers());
        print("Project prices", service.printProjectPrices());
        print("Projects of Nordwind Logistics", service.findProjectsByClient("Nordwind Logistics"));
        print("Senior workers with salary >= 9000", service.findWorkersByLevelAndMinSalary("Senior", 9000));
    }

    private static void print(String title, List<?> rows) {
        System.out.println();
        System.out.println("== " + title + " (" + rows.size() + ") ==");
        rows.forEach(row -> System.out.println("   " + row));
    }
}
