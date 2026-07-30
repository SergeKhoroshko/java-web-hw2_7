# HW2 — JDBC and H2

A small Java application for the course *Розробка веб-застосунків на Java*.
It connects to an H2 database, creates the schema, fills the tables and runs
SELECT queries that are stored as `.sql` files, returning the rows as Java objects.

The repository holds both stages of the homework:

| Tag | Content |
|---|---|
| `hw2-task5` | Tasks 1–5: `Database`, `DatabaseInitService`, `DatabasePopulateService`, `DatabaseQueryService` on plain `Statement` |
| `hw2-task7` | Tasks 6–7: every parameterised query moved to `PreparedStatement` |

The tip of `main` is the final state.

## Stack

- Java 21
- Gradle (Groovy DSL)
- H2 2.3.232, embedded file mode

## Project layout

```
sql/                     SQL scripts, read at runtime
  init_db.sql            schema
  populate_db.sql        test data
  find_*.sql             one SELECT per file
src/main/java/com/example/hw2/
  db/Database.java       singleton, holds the Connection
  db/SqlScript.java      reads a .sql file and splits it into statements
  model/                 one record per query result
  service/               the three services
src/main/resources/
  database.properties    connection settings
```

## Database

Four tables. Clients order projects, workers are assigned to projects,
`project_worker` is the many-to-many link.

```
client 1---* project *---* worker
```

## How to run

Order matters: the schema must exist before the data, and the data before the queries.

```bash
./gradlew initDb        # creates the tables from sql/init_db.sql
./gradlew populateDb    # fills them from sql/populate_db.sql
./gradlew runQueries    # runs every query method and prints the results
```

From IntelliJ IDEA, run the `main` method of `DatabaseInitService`,
`DatabasePopulateService` and `DatabaseQueryService` in that order. Keep the
working directory at the project root, otherwise the `sql` folder is not found.

The database file appears in `data/hw2.mv.db`. It is ignored by git — the schema
and the data are reproducible from the scripts.

## Queries

| File | Method | Returns |
|---|---|---|
| `find_max_projects_client.sql` | `findMaxProjectsClient()` | `List<MaxProjectCountClient>` |
| `find_longest_project.sql` | `findLongestProject()` | `List<LongestProject>` |
| `find_max_salary_worker.sql` | `findMaxSalaryWorker()` | `List<MaxSalaryWorker>` |
| `find_youngest_eldest_workers.sql` | `findYoungestEldestWorkers()` | `List<YoungestEldestWorker>` |
| `print_project_prices.sql` | `printProjectPrices()` | `List<ProjectPrice>` |
| `find_projects_by_client.sql` | `findProjectsByClient(String)` | `List<ClientProject>` |
| `find_workers_by_level_and_min_salary.sql` | `findWorkersByLevelAndMinSalary(String, int)` | `List<WorkerByLevel>` |

Example:

```java
List<MaxProjectCountClient> clients = new DatabaseQueryService().findMaxProjectsClient();
```

## Notes on the implementation

- **Why file mode and not in-memory.** The three services run as separate
  programs. An in-memory H2 database disappears when the JVM exits, so
  `DatabasePopulateService` would not find the tables that
  `DatabaseInitService` had just created. The database therefore lives in a
  file, and `AUTO_SERVER=TRUE` lets a second process — the IDE database viewer,
  for example — open it at the same time.
- **Why the scripts are parsed instead of split on `;`.** A semicolon can sit
  inside a string literal or inside a comment. `SqlScript` walks the text and
  tracks quotes and comments, so such a semicolon does not cut a statement in
  half.
- **`PreparedStatement` everywhere.** Task 6 only asks for it where a query
  takes parameters. Using the same path for the queries without parameters
  keeps one code style instead of two, at no cost. Before this change the two
  parameterised queries built their SQL by string concatenation — see the
  `hw2-task5` tag — which is exactly the pattern task 6 asks you to remove.
- **Records for the results.** The task shows a result class with private
  fields as an example. Java 21 records express the same thing — a name and a
  set of typed components — with no boilerplate.
- **Reading dates.** `resultSet.getObject("birthday", LocalDate.class)` returns
  a `LocalDate` directly, without going through a string.
- **Connection settings** live in `src/main/resources/database.properties`, not
  in the code.
