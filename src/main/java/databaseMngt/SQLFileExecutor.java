package databaseMngt;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Utility class for executing SQL scripts stored in external files.
 * Provides methods to read SQL statements from a file, parse them,
 * and execute them using a JDBC connection.
 *
 * <p>
 * All methods are static, and the class cannot be instantiated.
 * </p>
 */
public final class SQLFileExecutor {

    /**
     * Executes all SQL statements contained in a given script file.
     * Each statement is executed sequentially, and any result-producing
     * queries return their rows as a list of maps.
     *
     * @param conn   an active JDBC connection
     * @param script the path to the SQL script file
     * @return a list of result rows from all executed queries
     * @throws IOException  if reading the script file fails
     * @throws SQLException if executing any statement fails
     */
    public static List<Map<String, Object>> executeScript(Connection conn, String script)
            throws IOException, SQLException {

        List<String> queriesToExecute = readSQLFile(script);
        List<Map<String, Object>> result = new ArrayList<>();

        for (String query : queriesToExecute) {
            result.addAll(executeQuery(conn, query));
        }

        return result;
    }

    private static Object processNestedRowsAndMerge(List<Map<String, Object>> nestedRows,
            String parentColName,
            Map<String, Object> parentRow) {
        if (nestedRows == null || nestedRows.isEmpty()) {
            return Collections.emptyList();
        }

        Set<String> keys = nestedRows.stream()
                .flatMap(m -> m.keySet().stream())
                .collect(Collectors.toCollection(LinkedHashSet::new));

        if (keys.size() == 1) {
            String singleKey = keys.iterator().next();
            List<Object> flatList = nestedRows.stream()
                    .map(r -> r.get(singleKey))
                    .collect(Collectors.toList());

            String targetKey = singleKey;
            if (parentRow.containsKey(singleKey))
                targetKey = parentColName + "." + singleKey;
            parentRow.put(targetKey, flatList);

            return flatList;
        }

        Map<String, Object> aggregated = new LinkedHashMap<>();
        for (String k : keys) {
            List<Object> vals = nestedRows.stream()
                    .map(r -> r.get(k))
                    .collect(Collectors.toList());

            long nonNullCount = vals.stream().filter(Objects::nonNull).count();
            Object putVal = vals;
            if (nestedRows.size() == 1) {
                putVal = vals.get(0);
            } else if (nonNullCount == 1) {
                putVal = vals.stream().filter(Objects::nonNull).findFirst().orElse(null);
            }

            aggregated.put(k, putVal);

            String targetKey = k;
            if (parentRow.containsKey(k))
                targetKey = parentColName + "." + k;
            parentRow.put(targetKey, putVal);
        }

        return aggregated;
    }

    private static List<Map<String, Object>> readResultSet(ResultSet rs) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        ResultSetMetaData meta = rs.getMetaData();
        int cols = meta.getColumnCount();

        while (rs.next()) {
            Map<String, Object> row = new HashMap<>();

            for (int i = 1; i <= cols; i++) {
                String colName = meta.getColumnLabel(i);
                Object value = rs.getObject(i);

                if (value instanceof ResultSet) {
                    try (ResultSet nestedRs = (ResultSet) value) {
                        List<Map<String, Object>> nestedList = readResultSet(nestedRs);
                        Object processed = processNestedRowsAndMerge(nestedList, colName, row);
                        row.put(colName, processed);
                    }
                } else {
                    row.put(colName, value);
                }
            }

            rows.add(row);
        }

        return rows;
    }

    public static List<Map<String, Object>> executeFunction(Connection conn, String functionName, Object... parameters)
            throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("{ ? = call ").append(functionName).append("(");
        for (int i = 0; i < parameters.length; i++) {
            sql.append("?");
            if (i < parameters.length - 1)
                sql.append(", ");
        }
        sql.append(") }");

        try (CallableStatement cstmt = conn.prepareCall(sql.toString())) {
            cstmt.registerOutParameter(1, -10); // OracleTypes.CURSOR

            for (int i = 0; i < parameters.length; i++) {
                cstmt.setObject(i + 2, parameters[i]);
            }

            cstmt.execute();

            try (ResultSet rs = (ResultSet) cstmt.getObject(1)) {
                return readResultSet(rs);
            }
        }
    }

    /**
     * Reads a .sql file and extracts SQL statements split by semicolons.
     * Supports multi-line queries and removes both line and block comments.
     *
     * @param filePath the path to the SQL file
     * @return a list of SQL statements ready for execution
     * @throws IOException if the file cannot be opened or read
     */
    private static List<String> readSQLFile(String filePath) throws IOException {
        List<String> queries = new ArrayList<>();
        StringBuilder currentQuery = new StringBuilder();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean insideBlockComment = false;

            while ((line = br.readLine()) != null) {
                line = line.trim();

                if (insideBlockComment) {
                    if (line.contains("*/")) {
                        insideBlockComment = false;
                    }
                    continue;
                }
                if (line.startsWith("/*")) {
                    insideBlockComment = true;
                    continue;
                }

                if (line.startsWith("--") || line.isEmpty()) {
                    continue;
                }

                if (line.endsWith(";")) {
                    currentQuery.append(line, 0, line.length() - 1).append(" ");
                    queries.add(currentQuery.toString().trim());
                    currentQuery.setLength(0);
                } else {
                    currentQuery.append(line).append(" ");
                }
            }
        }

        if (queries.isEmpty()) {
            queries.add(currentQuery.toString().trim());
        }

        return queries;
    }

    /**
     * Executes a single SQL query and returns all rows as a list of maps.
     * Each row is represented as a map where the key is the column label
     * and the value is the corresponding column value.
     *
     * @param conn     a valid JDBC connection
     * @param sqlQuery the SQL statement to execute
     * @return a list of rows returned by the query
     * @throws SQLException if execution fails
     */
    public static List<Map<String, Object>> executeQuery(Connection conn, String sqlQuery)
            throws SQLException {

        List<Map<String, Object>> results = new ArrayList<>();

        try (PreparedStatement pstmt = conn.prepareStatement(sqlQuery);
                ResultSet rs = pstmt.executeQuery()) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();

                for (int i = 1; i <= columnCount; i++) {
                    String columnName = metaData.getColumnLabel(i);
                    Object value = rs.getObject(i);
                    row.put(columnName, value);
                }

                results.add(row);
            }

        } catch (SQLException e) {
            throw new SQLException("Error executing query: " + sqlQuery, e);
        }

        return results;
    }

    /**
     * Executes a PL/SQL script where blocks are terminated by a forward slash (/).
     *
     * @param conn   an active JDBC connection
     * @param script the path to the PL/SQL script file
     * @throws IOException  if reading the script file fails
     * @throws SQLException if executing any statement fails
     */
    public static void executePLSQLScript(Connection conn, String script) throws IOException, SQLException {
        List<String> queries = readPLSQLFile(script);
        try (Statement stmt = conn.createStatement()) {
            for (String query : queries) {
                // PL/SQL blocks should not end with / when sent to JDBC usually
                stmt.execute(query);
            }
        }
    }

    private static List<String> readPLSQLFile(String filePath) throws IOException {
        List<String> queries = new ArrayList<>();
        StringBuilder currentQuery = new StringBuilder();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String trimmed = line.trim();

                if (trimmed.startsWith("--"))
                    continue;

                if (trimmed.equals("/")) {
                    if (currentQuery.length() > 0) {
                        queries.add(currentQuery.toString());
                        currentQuery.setLength(0);
                    }
                } else {
                    currentQuery.append(line).append("\n");
                }
            }
        }
        if (currentQuery.length() > 0) {
            queries.add(currentQuery.toString());
        }
        return queries;
    }
}
