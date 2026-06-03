package org.example;

import javax.swing.*;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;

//import Coursework.MainWindow.UIUtils;

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminPanel {
    private JDialog adminDialog;
    private JFrame parentFrame; // Store the parent frame for later use

    public AdminPanel(JFrame parent) {
        this.parentFrame = parent; // Store the parent frame
        adminDialog = new JDialog(parent, "Admin Panel", true);
        adminDialog.getContentPane().setLayout(new BorderLayout());
        adminDialog.setSize(1022, 768);
        adminDialog.setLocationRelativeTo(parent);

        // Change layout to 2 columns
        JPanel buttonPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        buttonPanel.setBackground(new Color(204, 204, 204));

        try {
            UIManager.setLookAndFeel(new NimbusLookAndFeel());
            UIManager.put("control", new Color(204, 204, 204));
            SwingUtilities.updateComponentTreeUI(adminDialog);
        } catch (UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }

        // Buttons with unique colors
        JButton addPlayerBtn = UIUtils.createModernButton("Add Player");
        addPlayerBtn.setBackground(new Color(173, 216, 230)); // Light Blue
        addPlayerBtn.setForeground(Color.BLACK);
        addPlayerBtn.addActionListener(e -> addPlayer());

        JButton viewPlayersBtn = UIUtils.createModernButton("View Players");
        viewPlayersBtn.setBackground(new Color(144, 238, 144)); // Light Green
        viewPlayersBtn.setForeground(Color.BLACK);
        viewPlayersBtn.addActionListener(e -> viewPlayers());

        JButton updatePlayerBtn = UIUtils.createModernButton("Update Player");
        updatePlayerBtn.setBackground(new Color(255, 215, 0)); // Light Yellow
        updatePlayerBtn.setForeground(Color.BLACK);
        updatePlayerBtn.addActionListener(e -> updatePlayer());

        JButton deletePlayerBtn = UIUtils.createModernButton("Delete Player");
        deletePlayerBtn.setBackground(new Color(220, 20, 60)); // Light Red
        deletePlayerBtn.setForeground(Color.BLACK);
        deletePlayerBtn.addActionListener(e -> deletePlayer());

        JButton addQuestionBtn = UIUtils.createModernButton("Add Question");
        addQuestionBtn.setBackground(new Color(173, 216, 230));
        addQuestionBtn.setForeground(Color.BLACK);
        addQuestionBtn.addActionListener(e -> addQuestion());

        // New Button: View Quiz Questions
        JButton viewQuizQuestionsBtn = UIUtils.createModernButton("View Quiz Questions");
        viewQuizQuestionsBtn.setBackground(new Color(144, 238, 144)); // Light Green
        viewQuizQuestionsBtn.setForeground(Color.BLACK);
        viewQuizQuestionsBtn.addActionListener(e -> viewQuizQuestions());

        // New Button: Update Question
        JButton updateQuestionBtn = UIUtils.createModernButton("Update Question");
        updateQuestionBtn.setBackground(new Color(255, 255, 153)); // Light Yellow
        updateQuestionBtn.setForeground(Color.BLACK);
        updateQuestionBtn.addActionListener(e -> updateQuestion());

        // New Exit Button
        JButton exitBtn = UIUtils.createModernButton("Exit");
        exitBtn.setBackground(new Color(255, 160, 122)); // Light Coral
        exitBtn.setForeground(Color.BLACK);
        exitBtn.addActionListener(e -> {
            adminDialog.dispose(); // Close the admin dialog
            parentFrame.setVisible(true); // Show the main window
        });

        // Add buttons to panel
        buttonPanel.add(addPlayerBtn);
        buttonPanel.add(viewPlayersBtn);
        buttonPanel.add(updatePlayerBtn);
        buttonPanel.add(deletePlayerBtn);
        buttonPanel.add(addQuestionBtn);
        buttonPanel.add(viewQuizQuestionsBtn);
        buttonPanel.add(updateQuestionBtn);
        buttonPanel.add(exitBtn);

        adminDialog.getContentPane().add(buttonPanel, BorderLayout.CENTER);
        adminDialog.setVisible(true);
    }

    private Object updatePlayer() {

        return null;
    }

    public static boolean authenticateAdmin() {
        JTextField idField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        Object[] fields = {
                "Admin ID:", idField,
                "Password:", passwordField
        };
        int result = JOptionPane.showConfirmDialog(
                null,
                fields,
                "Admin Login",
                JOptionPane.OK_CANCEL_OPTION
        );
        if (result == JOptionPane.OK_OPTION) {
            String adminId = idField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            if (adminId.equals("admin") && password.equals("admin123")) {
                // Display welcome message
                JOptionPane.showMessageDialog(
                        null,
                        "Login Successful!",
                        "Login Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return true;
            } else {
                // Show error message for invalid credentials
                JOptionPane.showMessageDialog(
                        null,
                        "Invalid Admin ID or Password.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE
                );
                return false;
            }
        }
        return false;
    }

    private void addPlayer() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField ageField = new JTextField();
        JTextField countryField = new JTextField();
        Object[] fields = {
                "Competitor ID:", idField,
                "Name:", nameField,
                "Age:", ageField,
                "Country:", countryField
        };
        int result = JOptionPane.showConfirmDialog(adminDialog, fields, "Add Player", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String idStr = idField.getText().trim();
            String name = nameField.getText().trim();
            String ageStr = ageField.getText().trim();
            String country = countryField.getText().trim();

            // Validate Competitor ID
            if (idStr.isEmpty()) {
                JOptionPane.showMessageDialog(adminDialog, "Competitor ID cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!idStr.matches("\\d+")) {
                JOptionPane.showMessageDialog(adminDialog, "Invalid input!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validate Name
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(adminDialog, "Name cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (name.matches(".*\\d.*")) {
                JOptionPane.showMessageDialog(adminDialog, "Invalid input!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validate Age
            if (ageStr.isEmpty()) {
                JOptionPane.showMessageDialog(adminDialog, "Age cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!ageStr.matches("\\d+")) {
                JOptionPane.showMessageDialog(adminDialog, "Invalid input!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validate Country
            if (country.isEmpty()) {
                JOptionPane.showMessageDialog(adminDialog, "Country cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (country.matches(".*\\d.*")) {
                JOptionPane.showMessageDialog(adminDialog, "Invalid input!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                int id = Integer.parseInt(idStr);
                int age = Integer.parseInt(ageStr);
                if (age < 0 || age > 100) {
                    JOptionPane.showMessageDialog(adminDialog, "Age must be between 0-100", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                DatabaseManager.addPlayer(id, name, age, country);
                JOptionPane.showMessageDialog(adminDialog, "Player added successfully!");
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(adminDialog, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    private void viewPlayers() {
        try (Connection conn = DatabaseManager.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM Competitors");
            JTable table = new JTable(DatabaseManager.buildTableModel(rs));
            JOptionPane.showMessageDialog(adminDialog, new JScrollPane(table), "Player List", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(adminDialog, "Error: " + ex.getMessage());
        }
    }

    private void viewQuizQuestions() {
        try (Connection conn = DatabaseManager.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM QuizQuestions");
            JTable table = new JTable(DatabaseManager.buildTableModel(rs));

            JDialog questionDialog = new JDialog(adminDialog, "Quiz Questions", true);
            questionDialog.setSize(800, 600);
            questionDialog.add(new JScrollPane(table));
            questionDialog.setLocationRelativeTo(adminDialog);
            questionDialog.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(adminDialog, "Error: " + ex.getMessage());
        }
    }

    private void updateQuestion() {
        String questionIdStr = JOptionPane.showInputDialog(adminDialog, "Enter Question ID to update:");
        if (questionIdStr == null || questionIdStr.trim().isEmpty()) {
            JOptionPane.showMessageDialog(adminDialog, "Question ID is required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int questionId = Integer.parseInt(questionIdStr);

            // Fetch the existing question details
            try (Connection conn = DatabaseManager.getConnection()) {
                ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM QuizQuestions WHERE question_id = " + questionId);
                if (!rs.next()) {
                    JOptionPane.showMessageDialog(adminDialog, "Question not found!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                JTextArea questionField = new JTextArea(rs.getString("question"), 3, 20);
                JTextField opt1 = new JTextField(rs.getString("option1"));
                JTextField opt2 = new JTextField(rs.getString("option2"));
                JTextField opt3 = new JTextField(rs.getString("option3"));
                JTextField opt4 = new JTextField(rs.getString("option4"));
                JTextField correctOpt = new JTextField(String.valueOf(rs.getInt("correct_option")));

                Object[] fields = {
                        "Question:", new JScrollPane(questionField),
                        "Option 1:", opt1,
                        "Option 2:", opt2,
                        "Option 3:", opt3,
                        "Option 4:", opt4,
                        "Correct Option (1-4):", correctOpt
                };

                int result = JOptionPane.showConfirmDialog(adminDialog, fields, "Update Question", JOptionPane.OK_CANCEL_OPTION);
                if (result == JOptionPane.OK_OPTION) {
                    String sql = "UPDATE QuizQuestions SET question = ?, option1 = ?, option2 = ?, option3 = ?, option4 = ?, correct_option = ? WHERE question_id = ?";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setString(1, questionField.getText().trim());
                    stmt.setString(2, opt1.getText().trim());
                    stmt.setString(3, opt2.getText().trim());
                    stmt.setString(4, opt3.getText().trim());
                    stmt.setString(5, opt4.getText().trim());
                    stmt.setInt(6, Integer.parseInt(correctOpt.getText().trim()));
                    stmt.setInt(7, questionId);
                    stmt.executeUpdate();

                    JOptionPane.showMessageDialog(adminDialog, "Question updated successfully!");
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(adminDialog, "Invalid Question ID format!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(adminDialog, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void deletePlayer() {
        String competitorIdStr = JOptionPane.showInputDialog(adminDialog, "Enter Competitor ID to delete:");
        if (competitorIdStr == null || competitorIdStr.trim().isEmpty()) {
            JOptionPane.showMessageDialog(adminDialog, "Competitor ID is required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int competitorId = Integer.parseInt(competitorIdStr);
            if (!DatabaseManager.isValidCompetitor(competitorId)) {
                JOptionPane.showMessageDialog(adminDialog, "Competitor not found!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(adminDialog,
                    "Are you sure you want to delete competitor " + competitorId + "?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                DatabaseManager.deletePlayer(competitorId);
                JOptionPane.showMessageDialog(adminDialog, "Player deleted successfully!");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(adminDialog, "Invalid Competitor ID format!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(adminDialog, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewQuizScores() {
        try (Connection conn = DatabaseManager.getConnection()) {
            String sql = "SELECT C.competitor_id, C.name, C.age, C.country, Q.score, Q.total_questions, Q.level " +
                    "FROM QuizScores Q " +
                    "JOIN Competitors C ON Q.competitor_id = C.competitor_id";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            JTable table = new JTable(DatabaseManager.buildTableModel(rs));

            // Create a custom dialog for wider display
            JDialog scoreDialog = new JDialog(adminDialog, "Quiz Scores", true);
            scoreDialog.getContentPane().setLayout(new BorderLayout());
            scoreDialog.setSize(1800, 600); // Wider width (1200px) and height (600px)
            scoreDialog.setLocationRelativeTo(adminDialog);

            // Add the table to a scroll pane
            JScrollPane scrollPane = new JScrollPane(table);
            scoreDialog.getContentPane().add(scrollPane, BorderLayout.CENTER);

            // Add a close button at the bottom
            JButton closeButton = new JButton("Close");
            closeButton.addActionListener(e -> scoreDialog.dispose());
            JPanel buttonPanel = new JPanel();
            buttonPanel.add(closeButton);
            scoreDialog.getContentPane().add(buttonPanel, BorderLayout.SOUTH);

            // Display the dialog
            scoreDialog.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(adminDialog, "Error: " + ex.getMessage());
        }
    }



    private void addQuestion() {
        JTextArea questionField = new JTextArea(3, 20);
        JTextField opt1 = new JTextField();
        JTextField opt2 = new JTextField();
        JTextField opt3 = new JTextField();
        JTextField opt4 = new JTextField();
        JTextField correctOpt = new JTextField();

        Object[] fields = {
                "Question:", new JScrollPane(questionField),
                "Option 1:", opt1,
                "Option 2:", opt2,
                "Option 3:", opt3,
                "Option 4:", opt4,
                "Correct Option (1-4):", correctOpt
        };

        int result = JOptionPane.showConfirmDialog(adminDialog, fields, "Add Question", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                DatabaseManager.addQuestion(
                        questionField.getText().trim(),
                        opt1.getText().trim(),
                        opt2.getText().trim(),
                        opt3.getText().trim(),
                        opt4.getText().trim(),
                        Integer.parseInt(correctOpt.getText().trim())
                );
                JOptionPane.showMessageDialog(adminDialog, "Question added successfully!");
            } catch (NumberFormatException | SQLException e) {
                JOptionPane.showMessageDialog(adminDialog, "Invalid input: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}