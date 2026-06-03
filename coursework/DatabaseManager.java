package coursework;

import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages database interactions for the Competition Management System.
 */
public class DatabaseManager {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/CompetitionDB";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    /**
     * Establishes a connection to the database.
     *
     * @return A Connection object.
     * @throws SQLException If a database access error occurs.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    /**
     * Converts a ResultSet into a DefaultTableModel for UI representation.
     *
     * @param rs The ResultSet to convert.
     * @return A DefaultTableModel representing the result set.
     * @throws SQLException If a database access error occurs.
     */
    public static DefaultTableModel buildTableModel(ResultSet rs) throws SQLException {
        ResultSetMetaData metaData = rs.getMetaData();
        List<String> columnNames = new ArrayList<>();
        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            columnNames.add(metaData.getColumnName(i));
        }

        List<List<Object>> data = new ArrayList<>();
        while (rs.next()) {
            List<Object> row = new ArrayList<>();
            for (int i = 1; i <= metaData.getColumnCount(); i++) {
                row.add(rs.getObject(i));
            }
            data.add(row);
        }

        // Convert List<String> to String[] for column names
        String[] columnNamesArray = columnNames.toArray(new String[0]);

        // Convert List<List<Object>> to Object[][] for data
        Object[][] dataArray = new Object[data.size()][];
        for (int i = 0; i < data.size(); i++) {
            List<Object> row = data.get(i);
            dataArray[i] = row.toArray(new Object[0]);
        }

        return new DefaultTableModel(dataArray, columnNamesArray);
    }

    /**
     * Checks if a competitor exists in the database.
     *
     * @param competitorId The ID of the competitor to validate.
     * @return True if the competitor exists, false otherwise.
     */
    public static boolean isValidCompetitor(int competitorId) {
        try (Connection conn = getConnection()) {
            String sql = "SELECT 1 FROM Competitors WHERE competitor_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, competitorId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.out.println("Error validating competitor: " + e.getMessage());
            return false;
        }
    }

    /**
     * Adds a new competitor to the database.
     *
     * @param id      The competitor's ID.
     * @param name    The competitor's name.
     * @param age     The competitor's age.
     * @param country The competitor's country.
     * @throws SQLException If a database access error occurs.
     */
    public static void addPlayer(int id, String name, int age, String country) throws SQLException {
        try (Connection conn = getConnection()) {
            String sql = "INSERT INTO Competitors (competitor_id, name, age, country) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            stmt.setString(2, name);
            stmt.setInt(3, age);
            stmt.setString(4, country);
            stmt.executeUpdate();
        }
    }

    /**
     * Updates competitor details in the database.
     *
     * @param competitorId The competitor's ID.
     * @param name         The new name.
     * @param age          The new age.
     * @param country      The new country.
     * @throws SQLException If a database access error occurs.
     */
    public static void updatePlayer(int competitorId, String name, int age, String country) throws SQLException {
        try (Connection conn = getConnection()) {
            String sql = "UPDATE Competitors SET name = ?, age = ?, country = ? WHERE competitor_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setInt(2, age);
            stmt.setString(3, country);
            stmt.setInt(4, competitorId);
            stmt.executeUpdate();
        }
    }

    /**
     * Deletes a competitor from the database.
     *
     * @param competitorId The competitor's ID.
     * @throws SQLException If a database access error occurs.
     */
    public static void deletePlayer(int competitorId) throws SQLException {
        try (Connection conn = getConnection()) {
            String sql = "DELETE FROM Competitors WHERE competitor_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, competitorId);
            stmt.executeUpdate();
        }
    }

    /**
     * Retrieves the highest scores for each quiz level along with competitor names.
     *
     * @return ResultSet containing level, score, and competitor name.
     * @throws SQLException If a database error occurs.
     */
    public static ResultSet getScoresByLevel(String level) throws SQLException {
        Connection conn = getConnection();
        String sql = "SELECT C.competitor_id, C.name, C.country, Q.score, Q.total_questions " +
                     "FROM QuizScores Q " +
                     "JOIN Competitors C ON Q.competitor_id = C.competitor_id " +
                     "WHERE Q.level = ? " +
                     "ORDER BY Q.score DESC, Q.total_questions DESC";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, level);
        return stmt.executeQuery();
    }

    /**
     * Adds a new quiz question to the database.
     *
     * @param question The text of the question.
     * @param opt1     The first answer option.
     * @param opt2     The second answer option.
     * @param opt3     The third answer option.
     * @param opt4     The fourth answer option.
     * @param correct  The index (1-4) of the correct answer.
     * @throws SQLException If a database access error occurs.
     */
    public static void addQuestion(String question, String opt1, String opt2,
                                   String opt3, String opt4, int correct) throws SQLException {
        try (Connection conn = getConnection()) {
            String sql = "INSERT INTO QuizQuestions (question, option1, option2, option3, option4, correct_option) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, question);
            stmt.setString(2, opt1);
            stmt.setString(3, opt2);
            stmt.setString(4, opt3);
            stmt.setString(5, opt4);
            stmt.setInt(6, correct);
            stmt.executeUpdate();
        }
    }
}