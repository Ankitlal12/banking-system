package coursework;

import javax.swing.*;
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

        // 1. Add Admin Authentication Prompt Here
        if (!authenticateAdmin()) {
            return; // Exit if authentication fails
        }

        // 2. Proceed to Create Admin Panel Only if Authentication is Successful
        adminDialog = new JDialog(parent, "Admin Panel", true);
        adminDialog.getContentPane().setLayout(new BorderLayout());
        adminDialog.setSize(1022, 768);
        adminDialog.setLocationRelativeTo(parent);

        // Dark theme background for the dialog
        adminDialog.getContentPane().setBackground(new Color(40, 40, 40)); // Dark gray background

        // Change layout to 2 columns
        JPanel buttonPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        buttonPanel.setBackground(new Color(40, 40, 40)); // Dark gray background

        // Buttons with unique colors for dark theme
        JButton addPlayerBtn = createDarkThemeButton("Add Player", new Color(0, 150, 136)); // Teal
        addPlayerBtn.addActionListener(e -> addPlayer());

        JButton viewPlayersBtn = createDarkThemeButton("View Players", new Color(63, 81, 181)); // Indigo
        viewPlayersBtn.addActionListener(e -> viewPlayers());

        JButton updatePlayerBtn = createDarkThemeButton("Update Player", new Color(95, 125, 139)); 
        updatePlayerBtn.addActionListener(e -> updatePlayer());

        JButton deletePlayerBtn = createDarkThemeButton("Delete Player", new Color(0, 51, 102)); 
        deletePlayerBtn.addActionListener(e -> deletePlayer());

        JButton addQuestionBtn = createDarkThemeButton("Add Question", new Color(0, 187, 212)); 
        addQuestionBtn.addActionListener(e -> addQuestion());

        JButton viewQuizQuestionsBtn = createDarkThemeButton("View Quiz Questions", new Color(0, 150, 136)); // Teal
        viewQuizQuestionsBtn.addActionListener(e -> viewQuizQuestions());

        JButton updateQuestionBtn = createDarkThemeButton("Update Question", new Color(63, 81, 181)); 
        updateQuestionBtn.addActionListener(e -> updateQuestion());

        JButton exitBtn = createDarkThemeButton("Exit", new Color(95, 125, 139)); 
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

    // Helper method to create buttons with dark theme
    private JButton createDarkThemeButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    // 3. Add the authenticateAdmin() Method Here
    private boolean authenticateAdmin() {
        JTextField idField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        Object[] fields = {
            "Admin ID:", idField,
            "Password:", passwordField
        };
        int result = JOptionPane.showConfirmDialog(
            parentFrame,
            fields,
            "Admin Login",
            JOptionPane.OK_CANCEL_OPTION
        );
        if (result == JOptionPane.OK_OPTION) {
            String adminId = idField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            if (adminId.equals("admin") && password.equals("admin123")) {
                JOptionPane.showMessageDialog(
                    parentFrame,
                    "Login Successful!",
                    "Login Successful",
                    JOptionPane.INFORMATION_MESSAGE
                );
                return true;
            } else {
                JOptionPane.showMessageDialog(
                    parentFrame,
                    "Invalid Admin ID or Password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
                );
                return false;
            }
        }
        return false;
    }
    
    

 // Helper method to set light theme for text fields
 private void setLightThemeTextField(JTextField textField) {
     textField.setForeground(Color.BLACK); // Black text
     textField.setBackground(Color.WHITE); // White background
 }

 // Helper method to set light theme for labels
 private void setLightThemeLabel(JLabel label) {
     label.setForeground(Color.BLACK); // Black text
     label.setBackground(Color.WHITE); // White background
     label.setOpaque(true); // Make the label background visible
 }

   
    
    private void addPlayer() {
        JPanel inputPanel = new JPanel(new GridLayout(0, 1));
        inputPanel.setBackground(Color.WHITE); // White background

        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField ageField = new JTextField();
        JTextField countryField = new JTextField();

        // Set text color and background for all input fields
        setLightThemeTextField(idField);
        setLightThemeTextField(nameField);
        setLightThemeTextField(ageField);
        setLightThemeTextField(countryField);

        // Create labels with black text
        JLabel idLabel = new JLabel("Competitor ID:");
        JLabel nameLabel = new JLabel("Name:");
        JLabel ageLabel = new JLabel("Age:");
        JLabel countryLabel = new JLabel("Country:");

        setLightThemeLabel(idLabel);
        setLightThemeLabel(nameLabel);
        setLightThemeLabel(ageLabel);
        setLightThemeLabel(countryLabel);

        // Add labels and fields to the dialog
        Object[] fields = {
            idLabel, idField,
            nameLabel, nameField,
            ageLabel, ageField,
            countryLabel, countryField
        };

        // Show the dialog
        int result = JOptionPane.showConfirmDialog(adminDialog, fields, "Add Player", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String idStr = idField.getText().trim();
            String name = nameField.getText().trim();
            String ageStr = ageField.getText().trim();
            String country = countryField.getText().trim();

            // Validate inputs
            if (idStr.isEmpty() || !idStr.matches("\\d+")) {
                JOptionPane.showMessageDialog(adminDialog, "Invalid Competitor ID!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (name.isEmpty() || name.matches(".*\\d.*")) {
                JOptionPane.showMessageDialog(adminDialog, "Invalid Name!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (ageStr.isEmpty() || !ageStr.matches("\\d+")) {
                JOptionPane.showMessageDialog(adminDialog, "Invalid Age!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (country.isEmpty() || country.matches(".*\\d.*")) {
                JOptionPane.showMessageDialog(adminDialog, "Invalid Country!", "Error", JOptionPane.ERROR_MESSAGE);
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

    private void updatePlayer() {
        JPanel inputPanel = new JPanel(new GridLayout(0, 1));
        inputPanel.setBackground(Color.WHITE); // White background

        JLabel inputLabel = new JLabel("Enter Competitor ID to update:");
        setLightThemeLabel(inputLabel);
        JTextField idField = new JTextField();
        setLightThemeTextField(idField);
        inputPanel.add(inputLabel);
        inputPanel.add(idField);

        int inputResult = JOptionPane.showConfirmDialog(
            adminDialog, 
            inputPanel, 
            "Update Player", 
            JOptionPane.OK_CANCEL_OPTION
        );

        if (inputResult == JOptionPane.OK_OPTION) {
            String competitorIdStr = idField.getText().trim();
            if (competitorIdStr.isEmpty()) {
                JLabel errorLabel = new JLabel("Competitor ID is required!");
                setLightThemeLabel(errorLabel);
                JOptionPane.showMessageDialog(adminDialog, errorLabel, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                int competitorId = Integer.parseInt(competitorIdStr);
                if (!DatabaseManager.isValidCompetitor(competitorId)) {
                    JLabel notFoundLabel = new JLabel("Competitor not found!");
                    setLightThemeLabel(notFoundLabel);
                    JOptionPane.showMessageDialog(adminDialog, notFoundLabel, "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                JTextField nameField = new JTextField();
                JTextField ageField = new JTextField();
                JTextField countryField = new JTextField();

                // Set text fields to black on white background
                setLightThemeTextField(nameField);
                setLightThemeTextField(ageField);
                setLightThemeTextField(countryField);

                // Create labels with black text
                JLabel nameLabel = new JLabel("New Name:");
                JLabel ageLabel = new JLabel("New Age:");
                JLabel countryLabel = new JLabel("New Country:");

                setLightThemeLabel(nameLabel);
                setLightThemeLabel(ageLabel);
                setLightThemeLabel(countryLabel);

                Object[] fields = {
                    nameLabel, nameField,
                    ageLabel, ageField,
                    countryLabel, countryField
                };

                int result = JOptionPane.showConfirmDialog(
                    adminDialog, 
                    fields, 
                    "Update Player Details", 
                    JOptionPane.OK_CANCEL_OPTION
                );

                if (result == JOptionPane.OK_OPTION) {
                    String name = nameField.getText().trim();
                    String ageStr = ageField.getText().trim();
                    String country = countryField.getText().trim();

                    // Validate inputs
                    if (name.isEmpty() || name.matches(".*\\d.*")) {
                        JLabel invalidNameLabel = new JLabel("Invalid name!");
                        setLightThemeLabel(invalidNameLabel);
                        JOptionPane.showMessageDialog(adminDialog, invalidNameLabel, "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    if (ageStr.isEmpty() || !ageStr.matches("\\d+")) {
                        JLabel invalidAgeLabel = new JLabel("Invalid age!");
                        setLightThemeLabel(invalidAgeLabel);
                        JOptionPane.showMessageDialog(adminDialog, invalidAgeLabel, "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    int age = Integer.parseInt(ageStr);
                    if (age < 0 || age > 100) {
                        JLabel invalidAgeRangeLabel = new JLabel("Age must be 0-100!");
                        setLightThemeLabel(invalidAgeRangeLabel);
                        JOptionPane.showMessageDialog(adminDialog, invalidAgeRangeLabel, "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    if (country.isEmpty() || country.matches(".*\\d.*")) {
                        JLabel invalidCountryLabel = new JLabel("Invalid country!");
                        setLightThemeLabel(invalidCountryLabel);
                        JOptionPane.showMessageDialog(adminDialog, invalidCountryLabel, "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    // Update the player in the database
                    DatabaseManager.updatePlayer(competitorId, name, age, country);
                    JLabel successLabel = new JLabel("Player updated successfully!");
                    setLightThemeLabel(successLabel);
                    JOptionPane.showMessageDialog(adminDialog, successLabel, "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JLabel invalidIdLabel = new JLabel("Invalid Competitor ID format!");
                setLightThemeLabel(invalidIdLabel);
                JOptionPane.showMessageDialog(adminDialog, invalidIdLabel, "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException e) {
                JLabel dbErrorLabel = new JLabel("Database error: " + e.getMessage());
                setLightThemeLabel(dbErrorLabel);
                JOptionPane.showMessageDialog(adminDialog, dbErrorLabel, "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void deletePlayer() {
        JPanel inputPanel = new JPanel(new GridLayout(0, 1));
        JLabel inputLabel = new JLabel("Enter Competitor ID to delete:");
        inputLabel.setForeground(Color.WHITE);
        JTextField idField = new JTextField();
        idField.setForeground(Color.WHITE);
        idField.setBackground(new Color(60, 60, 60));
        inputPanel.add(inputLabel);
        inputPanel.add(idField);

        int inputResult = JOptionPane.showConfirmDialog(
            adminDialog, 
            inputPanel, 
            "Delete Player", 
            JOptionPane.OK_CANCEL_OPTION
        );

        if (inputResult == JOptionPane.OK_OPTION) {
            String competitorIdStr = idField.getText().trim();
            if (competitorIdStr.isEmpty()) {
                JLabel errorLabel = new JLabel("Competitor ID is required!");
                errorLabel.setForeground(Color.WHITE);
                JOptionPane.showMessageDialog(adminDialog, errorLabel, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                int competitorId = Integer.parseInt(competitorIdStr);
                if (!DatabaseManager.isValidCompetitor(competitorId)) {
                    JLabel notFoundLabel = new JLabel("Competitor not found!");
                    notFoundLabel.setForeground(Color.WHITE);
                    JOptionPane.showMessageDialog(adminDialog, notFoundLabel, "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int confirm = JOptionPane.showConfirmDialog(
                    adminDialog,
                    "Are you sure you want to delete competitor " + competitorId + "?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    DatabaseManager.deletePlayer(competitorId);
                    JLabel successLabel = new JLabel("Player deleted successfully!");
                    successLabel.setForeground(Color.WHITE);
                    JOptionPane.showMessageDialog(adminDialog, successLabel, "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JLabel invalidIdLabel = new JLabel("Invalid Competitor ID format!");
                invalidIdLabel.setForeground(Color.WHITE);
                JOptionPane.showMessageDialog(adminDialog, invalidIdLabel, "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException e) {
                JLabel dbErrorLabel = new JLabel("Database error: " + e.getMessage());
                dbErrorLabel.setForeground(Color.WHITE);
                JOptionPane.showMessageDialog(adminDialog, dbErrorLabel, "Error", JOptionPane.ERROR_MESSAGE);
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
        JPanel inputPanel = new JPanel(new GridLayout(0, 1));
        JLabel inputLabel = new JLabel("Enter Question ID to update:");
        inputLabel.setForeground(Color.BLACK);
        JTextField idField = new JTextField();
        idField.setForeground(Color.WHITE);
        idField.setBackground(new Color(40, 40, 40));
        inputPanel.add(inputLabel);
        inputPanel.add(idField);

        int inputResult = JOptionPane.showConfirmDialog(
            adminDialog, 
            inputPanel, 
            "Update Question", 
            JOptionPane.OK_CANCEL_OPTION
        );

        if (inputResult == JOptionPane.OK_OPTION) {
            String questionIdStr = idField.getText().trim();
            if (questionIdStr.isEmpty()) {
                JLabel errorLabel = new JLabel("Question ID is required!");
                errorLabel.setForeground(Color.BLACK);
                JOptionPane.showMessageDialog(adminDialog, errorLabel, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                int questionId = Integer.parseInt(questionIdStr);

                // Fetch the existing question details
                try (Connection conn = DatabaseManager.getConnection()) {
                    ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM QuizQuestions WHERE question_id = " + questionId);
                    if (!rs.next()) {
                        JLabel notFoundLabel = new JLabel("Question not found!");
                        notFoundLabel.setForeground(Color.BLACK);
                        JOptionPane.showMessageDialog(adminDialog, notFoundLabel, "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    JTextArea questionField = new JTextArea(rs.getString("question"), 3, 20);
                    JTextField opt1 = new JTextField(rs.getString("option1"));
                    JTextField opt2 = new JTextField(rs.getString("option2"));
                    JTextField opt3 = new JTextField(rs.getString("option3"));
                    JTextField opt4 = new JTextField(rs.getString("option4"));
                    JTextField correctOpt = new JTextField(String.valueOf(rs.getInt("correct_option")));

                    // Set text color and background for all input fields
                    Color textColor = Color.BLACK;
                    Color backgroundColor = new Color(60, 60, 60);
                    questionField.setForeground(textColor);
                    questionField.setBackground(backgroundColor);
                    opt1.setForeground(textColor);
                    opt1.setBackground(backgroundColor);
                    opt2.setForeground(textColor);
                    opt2.setBackground(backgroundColor);
                    opt3.setForeground(textColor);
                    opt3.setBackground(backgroundColor);
                    opt4.setForeground(textColor);
                    opt4.setBackground(backgroundColor);
                    correctOpt.setForeground(textColor);
                    correctOpt.setBackground(backgroundColor);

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

                        JLabel successLabel = new JLabel("Question updated successfully!");
                        successLabel.setForeground(Color.WHITE);
                        JOptionPane.showMessageDialog(adminDialog, successLabel, "Success", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            } catch (NumberFormatException e) {
                JLabel invalidIdLabel = new JLabel("Invalid Question ID format!");
                invalidIdLabel.setForeground(Color.WHITE);
                JOptionPane.showMessageDialog(adminDialog, invalidIdLabel, "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException e) {
                JLabel dbErrorLabel = new JLabel("Database error: " + e.getMessage());
                dbErrorLabel.setForeground(Color.WHITE);
                JOptionPane.showMessageDialog(adminDialog, dbErrorLabel, "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

   
    private void viewQuizScores() {
        try {
            JDialog scoreDialog = new JDialog(adminDialog, "Quiz Scores", true);
            scoreDialog.setSize(1200, 600);
            scoreDialog.setLocationRelativeTo(adminDialog);
            scoreDialog.setLayout(new BorderLayout());

            JTabbedPane tabbedPane = new JTabbedPane();
            
            String[] levels = {"Beginner", "Intermediate", "Advanced"};
            for (String level : levels) {
                ResultSet rs = DatabaseManager.getScoresByLevel(level);
                JTable table = new JTable(DatabaseManager.buildTableModel(rs));
                UIUtils.styleTable(table);
                
                JScrollPane scrollPane = new JScrollPane(table);
                JPanel panel = new JPanel(new BorderLayout());
                panel.add(scrollPane);
                tabbedPane.addTab(level + " Scores", panel);
            }

            scoreDialog.add(tabbedPane, BorderLayout.CENTER);
            
            JButton closeBtn = new JButton("Close");
            closeBtn.addActionListener(e -> scoreDialog.dispose());
            JPanel bottomPanel = new JPanel();
            bottomPanel.add(closeBtn);
            scoreDialog.add(bottomPanel, BorderLayout.SOUTH);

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

        // Set text color and background for all input fields
        Color textColor = Color.BLACK;
        Color backgroundColor = new Color(60, 60, 60);
        questionField.setForeground(textColor);
        questionField.setBackground(backgroundColor);
        opt1.setForeground(textColor);
        opt1.setBackground(backgroundColor);
        opt2.setForeground(textColor);
        opt2.setBackground(backgroundColor);
        opt3.setForeground(textColor);
        opt3.setBackground(backgroundColor);
        opt4.setForeground(textColor);
        opt4.setBackground(backgroundColor);
        correctOpt.setForeground(textColor);
        correctOpt.setBackground(backgroundColor);

        // Create labels with white text
        JLabel questionLabel = new JLabel("Question:");
        JLabel opt1Label = new JLabel("Option 1:");
        JLabel opt2Label = new JLabel("Option 2:");
        JLabel opt3Label = new JLabel("Option 3:");
        JLabel opt4Label = new JLabel("Option 4:");
        JLabel correctLabel = new JLabel("Correct Option (1-4):");

        questionLabel.setForeground(textColor);
        opt1Label.setForeground(textColor);
        opt2Label.setForeground(textColor);
        opt3Label.setForeground(textColor);
        opt4Label.setForeground(textColor);
        correctLabel.setForeground(textColor);

        Object[] fields = {
            questionLabel, new JScrollPane(questionField),
            opt1Label, opt1,
            opt2Label, opt2,
            opt3Label, opt3,
            opt4Label, opt4,
            correctLabel, correctOpt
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
                JLabel successLabel = new JLabel("Question added successfully!");
                successLabel.setForeground(Color.WHITE);
                JOptionPane.showMessageDialog(adminDialog, successLabel, "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException | SQLException e) {
                JLabel errorLabel = new JLabel("Invalid input: " + e.getMessage());
                errorLabel.setForeground(Color.WHITE);
                JOptionPane.showMessageDialog(adminDialog, errorLabel, "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}