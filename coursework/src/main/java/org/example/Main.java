package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Arrays;

public class Main {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/CompetitionDB";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";
    private static final Color PRIMARY_COLOR = new Color(30, 136, 229);
    private static final Color BACKGROUND_COLOR = new Color(245, 248, 250);
    private static final Color ERROR_COLOR = new Color(255, 87, 87);
    private static final Color SUCCESS_COLOR = new Color(76, 175, 80);
    private static final Font DEFAULT_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::createAndShowGUI);
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Competition Manager");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 650);
        frame.setLocationRelativeTo(null);

        // Main content panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        mainPanel.setBackground(BACKGROUND_COLOR);

        // Header panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        JLabel titleLabel = new JLabel("Competition Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);

        // Button panel
        JPanel buttonPanel = new JPanel(new GridLayout(0, 1, 15, 15));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(30, 100, 30, 100));
        buttonPanel.setBackground(BACKGROUND_COLOR);

        String[] buttonLabels = {
                "Add New Competitor", "View Competitor Details",
                "Update Competitor Info", "Remove Competitor",
                "Show All Competitors", "Exit System"
        };

        for (String label : buttonLabels) {
            JButton btn = createModernButton(label);
            btn.addActionListener(e -> handleButtonClick(label, frame));
            buttonPanel.add(btn);
        }

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        frame.add(mainPanel);
        frame.setVisible(true);
    }

    private static JButton createModernButton(String text) {
        JButton button = new JButton(text);
        button.setFont(DEFAULT_FONT.deriveFont(Font.BOLD, 16));
        button.setForeground(Color.WHITE);
        button.setBackground(PRIMARY_COLOR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(21, 101, 192), 2),
                BorderFactory.createEmptyBorder(12, 25, 12, 25)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(21, 101, 192));
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(PRIMARY_COLOR);
            }
        });
        return button;
    }

    private static void handleButtonClick(String command, JFrame parent) {
        switch (command) {
            case "Add New Competitor": showAddDialog(parent); break;
            case "View Competitor Details": showViewDialog(parent); break;
            case "Update Competitor Info": showUpdateDialog(parent); break;
            case "Remove Competitor": showDeleteDialog(parent); break;
            case "Show All Competitors": showAllCompetitors(parent); break;
            case "Exit System": System.exit(0);
        }
    }

    private static void showAddDialog(JFrame parent) {
        JDialog dialog = new JDialog(parent, "Register New Competitor", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(parent);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        contentPanel.setBackground(BACKGROUND_COLOR);

        String[] fields = {"Competitor ID:", "First Name:", "Middle Name:",
                "Last Name:", "Country:", "Age:"};

        JTextField[] inputs = new JTextField[6];
        for (int i = 0; i < 6; i++) {
            JPanel fieldPanel = new JPanel(new BorderLayout(10, 10));
            fieldPanel.setBackground(BACKGROUND_COLOR);
            fieldPanel.add(createInputLabel(fields[i]), BorderLayout.WEST);
            inputs[i] = createStyledTextField();
            fieldPanel.add(inputs[i], BorderLayout.CENTER);
            contentPanel.add(fieldPanel);
            contentPanel.add(Box.createVerticalStrut(10)); // Add spacing between fields
        }

        // Score inputs
        JPanel scorePanel = new JPanel(new GridLayout(1, 5, 10, 10));
        scorePanel.setBackground(BACKGROUND_COLOR);
        JTextField[] scoreFields = new JTextField[5];
        for (int i = 0; i < 5; i++) {
            scoreFields[i] = createStyledTextField();
            scorePanel.add(createInputGroup("Score " + (i + 1), scoreFields[i]));
        }
        contentPanel.add(createInputLabel("Scores:"));
        contentPanel.add(Box.createVerticalStrut(10)); // Add spacing
        contentPanel.add(scorePanel);

        JButton submit = createModernButton("Save Competitor");
        submit.addActionListener(e -> saveCompetitor(dialog, inputs, scoreFields));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        buttonPanel.add(submit);

        dialog.add(contentPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private static void showViewDialog(JFrame parent) {
        String id = JOptionPane.showInputDialog(parent, "Enter Competitor ID:");
        if (id == null || id.trim().isEmpty()) return;

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            Competitor c = getCompetitor(conn, Integer.parseInt(id));
            if (c == null) {
                showErrorDialog(parent, "Competitor not found!");
                return;
            }

            JDialog dialog = new JDialog(parent, "Competitor Details", true);
            dialog.setLayout(new BorderLayout());
            dialog.setSize(500, 400);
            dialog.setLocationRelativeTo(parent);

            JTextArea textArea = new JTextArea(c.getFullDetails());
            textArea.setEditable(false);
            textArea.setFont(DEFAULT_FONT);
            textArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            dialog.add(scrollPane, BorderLayout.CENTER);

            dialog.setVisible(true);
        } catch (Exception e) {
            showErrorDialog(parent, "Error: " + e.getMessage());
        }
    }

    private static void showUpdateDialog(JFrame parent) {
        String id = JOptionPane.showInputDialog(parent, "Enter Competitor ID to update:");
        if (id == null || id.trim().isEmpty()) return;

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            Competitor existing = getCompetitor(conn, Integer.parseInt(id));
            if (existing == null) {
                showErrorDialog(parent, "Competitor not found! ❌");
                return;
            }

            JDialog dialog = new JDialog(parent, "Update Competitor ✏️", true);
            dialog.setLayout(new BorderLayout());
            dialog.setSize(600, 500);
            dialog.setLocationRelativeTo(parent);

            JPanel contentPanel = new JPanel();
            contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
            contentPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
            contentPanel.setBackground(BACKGROUND_COLOR);

            String[] fields = {"First Name:", "Middle Name:", "Last Name:",
                    "Country:", "Age:"};

            JTextField[] inputs = new JTextField[5];
            inputs[0] = createStyledTextField(existing.getCompetitorName().getFirstName());
            inputs[1] = createStyledTextField(existing.getCompetitorName().getMiddleName());
            inputs[2] = createStyledTextField(existing.getCompetitorName().getLastName());
            inputs[3] = createStyledTextField(existing.getCountry());
            inputs[4] = createStyledTextField(String.valueOf(existing.getAge()));

            for (int i = 0; i < 5; i++) {
                JPanel fieldPanel = new JPanel(new BorderLayout(10, 10));
                fieldPanel.setBackground(BACKGROUND_COLOR);
                fieldPanel.add(createInputLabel(fields[i]), BorderLayout.WEST);
                fieldPanel.add(inputs[i], BorderLayout.CENTER);
                contentPanel.add(fieldPanel);
                contentPanel.add(Box.createVerticalStrut(10)); // Add spacing
            }

            // Score inputs
            JPanel scorePanel = new JPanel(new GridLayout(1, 5, 10, 10));
            scorePanel.setBackground(BACKGROUND_COLOR);
            JTextField[] scoreFields = new JTextField[5];
            for (int i = 0; i < 5; i++) {
                scoreFields[i] = createStyledTextField(String.valueOf(existing.getScores()[i]));
                scorePanel.add(createInputGroup("Score " + (i + 1), scoreFields[i]));
            }
            contentPanel.add(createInputLabel("Scores:"));
            contentPanel.add(Box.createVerticalStrut(10)); // Add spacing
            contentPanel.add(scorePanel);

            // Competition level label
            JLabel levelLabel = new JLabel("Competition Level: " + existing.getCompetitionLevel());
            levelLabel.setFont(DEFAULT_FONT.deriveFont(Font.BOLD, 14));
            levelLabel.setForeground(PRIMARY_COLOR);
            contentPanel.add(levelLabel);
            contentPanel.add(Box.createVerticalStrut(10)); // Add spacing

            JButton submit = createModernButton("Update Competitor 💾");
            submit.addActionListener(e -> {
                updateCompetitor(dialog, conn, existing, inputs, scoreFields);
                // Update the level label dynamically
                int[] scores = new int[5];
                for (int i = 0; i < 5; i++) {
                    scores[i] = Integer.parseInt(scoreFields[i].getText().trim());
                }
                String newLevel = calculateCompetitionLevel(scores);
                levelLabel.setText("Competition Level: " + newLevel);
            });

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            buttonPanel.setBackground(BACKGROUND_COLOR);
            buttonPanel.add(submit);

            dialog.add(contentPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);
        } catch (Exception e) {
            showErrorDialog(parent, "Error: " + e.getMessage() + " ❌");
        }
    }

    private static void showDeleteDialog(JFrame parent) {
        String id = JOptionPane.showInputDialog(parent, "Enter Competitor ID to delete:");
        if (id == null || id.trim().isEmpty()) return;

        int confirm = JOptionPane.showConfirmDialog(parent,
                "<html><b>Are you sure you want to delete this competitor?</b></html>",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                int rows = conn.createStatement().executeUpdate("DELETE FROM Competitors WHERE competitor_id=" + id);
                if (rows > 0) {
                    showSuccessDialog(parent, "Competitor deleted successfully!");
                } else {
                    showErrorDialog(parent, "Competitor not found!");
                }
            } catch (Exception e) {
                showErrorDialog(parent, "Error: " + e.getMessage());
            }
        }
    }

    private static void showAllCompetitors(JFrame parent) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM Competitors");
            JTable table = new JTable(buildTableModel(rs));
            table.setFont(DEFAULT_FONT);
            table.setRowHeight(25);
            table.setSelectionBackground(PRIMARY_COLOR);
            table.setSelectionForeground(Color.WHITE);

            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());

            JDialog dialog = new JDialog(parent, "All Competitors", true);
            dialog.setLayout(new BorderLayout());
            dialog.setSize(800, 500);
            dialog.setLocationRelativeTo(parent);
            dialog.add(scrollPane, BorderLayout.CENTER);
            dialog.setVisible(true);
        } catch (Exception e) {
            showErrorDialog(parent, "Error: " + e.getMessage());
        }
    }

    private static javax.swing.table.DefaultTableModel buildTableModel(ResultSet rs) throws SQLException {
        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();
        String[] columnNames = new String[columnCount];
        for (int i = 1; i <= columnCount; i++) {
            columnNames[i - 1] = metaData.getColumnName(i);
        }

        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(columnNames, 0);
        while (rs.next()) {
            Object[] row = new Object[columnCount];
            for (int i = 1; i <= columnCount; i++) {
                row[i - 1] = rs.getObject(i);
            }
            model.addRow(row);
        }
        return model;
    }

    private static JLabel createInputLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(DEFAULT_FONT);
        return label;
    }

    private static JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(DEFAULT_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        return field;
    }

    private static JTextField createStyledTextField(String text) {
        JTextField field = createStyledTextField();
        field.setText(text);
        return field;
    }

    private static JPanel createInputGroup(String labelText, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JLabel label = new JLabel(labelText);
        label.setFont(DEFAULT_FONT.deriveFont(Font.PLAIN, 12));
        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private static void saveCompetitor(JDialog dialog, JTextField[] inputs, JTextField[] scoreFields) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            int[] scores = new int[5];
            for (int i = 0; i < 5; i++) {
                scores[i] = Integer.parseInt(scoreFields[i].getText().trim());
            }

            Competitor competitor = new Competitor(
                    Integer.parseInt(inputs[0].getText()),
                    new Name(inputs[1].getText(), inputs[2].getText(), inputs[3].getText()),
                    calculateCompetitionLevel(scores),
                    inputs[4].getText(),
                    Integer.parseInt(inputs[5].getText()),
                    scores
            );

            competitor.saveToDatabase(conn);
            showSuccessDialog(dialog, "Competitor registered successfully!");
            dialog.dispose();
        } catch (Exception ex) {
            showErrorDialog(dialog, "Error: " + ex.getMessage());
        }
    }

    private static void updateCompetitor(JDialog dialog, Connection conn, Competitor existing, JTextField[] inputs, JTextField[] scoreFields) {
        try {
            // Update competitor details
            existing.setCompetitorName(new Name(
                    inputs[0].getText(),
                    inputs[1].getText(),
                    inputs[2].getText()
            ));
            existing.setCountry(inputs[3].getText());
            existing.setAge(Integer.parseInt(inputs[4].getText()));

            // Update scores
            int[] scores = new int[5];
            for (int i = 0; i < 5; i++) {
                scores[i] = Integer.parseInt(scoreFields[i].getText().trim());
            }
            existing.setScores(scores);

            // Recalculate competition level based on new scores
            String newLevel = calculateCompetitionLevel(scores);
            existing.setCompetitionLevel(newLevel);

            // Update in the database
            existing.updateInDatabase(conn);

            // Show success message
            showSuccessDialog(dialog, "Competitor updated successfully! ✅");
            dialog.dispose();
        } catch (Exception ex) {
            showErrorDialog(dialog, "Error: " + ex.getMessage() + " ❌");
        }
    }

    private static Competitor getCompetitor(Connection conn, int id) throws SQLException {
        String sql = "SELECT * FROM Competitors WHERE competitor_id=?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, id);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            return new Competitor(
                    rs.getInt("competitor_id"),
                    new Name(
                            rs.getString("first_name"),
                            rs.getString("middle_name"),
                            rs.getString("last_name")
                    ),
                    rs.getString("competition_level"),
                    rs.getString("country"),
                    rs.getInt("age"),
                    parseScores(rs.getString("scores"))
            );
        }
        return null;
    }

    private static String calculateCompetitionLevel(int[] scores) {
        double average = Arrays.stream(scores).average().orElse(0);
        if (average < 50) return "Beginner 🌱";
        if (average < 80) return "Intermediate ⚡";
        return "Advanced 🏆";
    }

    private static int[] parseScores(String scores) {
        if (scores == null || scores.isEmpty()) return new int[0];
        String[] parts = scores.split(",");
        int[] result = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Integer.parseInt(parts[i].trim());
        }
        return result;
    }

    private static void showErrorDialog(Component parent, String message) {
        JOptionPane.showMessageDialog(parent,
                "<html><b>Error:</b> " + message + "</html>",
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static void showSuccessDialog(Component parent, String message) {
        JOptionPane.showMessageDialog(parent,
                "<html><b>Success:</b> " + message + "</html>",
                "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}