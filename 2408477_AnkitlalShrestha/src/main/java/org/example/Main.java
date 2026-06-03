package org.example;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;

/**
 * The Main class serves as the entry point for the Competition Management System.
 */
public class Main {
    /**
     * The main method initializes the application.
     *
     * @param args Command-line arguments (not used).
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainWindow());
    }
}

/**
 * The MainWindow class sets up the graphical user interface for the Competition Management System.
 */
class MainWindow {
    private Component adminDialog;

    /**
     * Constructs the main window and initializes its components.
     */
    public MainWindow() {
        JFrame frame = new JFrame("Competition Manager");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 650);
        frame.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        mainPanel.setBackground(UIUtils.BACKGROUND_COLOR);

        JPanel headerPanel = new JPanel();
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 30, 0));
        headerPanel.setBackground(UIUtils.PRIMARY_COLOR);
        JLabel titleLabel = new JLabel("Competition Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 20, 20));
        buttonPanel.setBackground(UIUtils.BACKGROUND_COLOR);

        JButton viewScoresBtn = UIUtils.createModernButton("View Scores");
        viewScoresBtn.setPreferredSize(new Dimension(300, 325));
        viewScoresBtn.addActionListener(e -> viewQuizScores());

        JButton adminPanelBtn = UIUtils.createModernButton("Admin Panel");
        adminPanelBtn.setPreferredSize(new Dimension(450, 325));
        adminPanelBtn.addActionListener(e -> {
            if (AdminPanel.authenticateAdmin()) {
                new AdminPanel(frame);
            }
        });

        JButton playQuizBtn = UIUtils.createModernButton("Play Quiz");
        playQuizBtn.setPreferredSize(new Dimension(450, 325));
        playQuizBtn.addActionListener(e -> QuizManager.startQuiz(frame));

        buttonPanel.add(adminPanelBtn);
        buttonPanel.add(playQuizBtn);
        buttonPanel.add(viewScoresBtn);

        JPanel buttonContainer = new JPanel(new BorderLayout());
        buttonContainer.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        buttonContainer.add(buttonPanel, BorderLayout.CENTER);
        buttonContainer.setBackground(UIUtils.BACKGROUND_COLOR);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(buttonContainer, BorderLayout.CENTER);

        frame.getContentPane().add(mainPanel);
        frame.setVisible(true);
    }

    /**
     * Displays quiz scores in a table format.
     */
    private void viewQuizScores() {
        try (Connection conn = DatabaseManager.getConnection()) {
            String sql = "SELECT C.competitor_id, C.name, C.age, C.country, Q.score, Q.total_questions, Q.level " +
                    "FROM QuizScores Q " +
                    "JOIN Competitors C ON Q.competitor_id = C.competitor_id " +
                    "ORDER BY C.competitor_id ASC";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            JTable table = new JTable(DatabaseManager.buildTableModel(rs));

            JDialog scoreDialog = new JDialog();
            scoreDialog.getContentPane().setLayout(new BorderLayout());
            scoreDialog.setSize(1800, 600);
            scoreDialog.setLocationRelativeTo(adminDialog);

            JScrollPane scrollPane = new JScrollPane(table);
            scoreDialog.getContentPane().add(scrollPane, BorderLayout.CENTER);

            JButton closeButton = new JButton("Close");
            closeButton.addActionListener(e -> scoreDialog.dispose());
            JPanel buttonPanel = new JPanel();
            buttonPanel.add(closeButton);
            scoreDialog.getContentPane().add(buttonPanel, BorderLayout.SOUTH);

            scoreDialog.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(adminDialog, "Error: " + ex.getMessage());
        }
    }
}

/**
 * Utility class containing UI-related constants and helper methods.
 */
class UIUtils {
    public static final Color PRIMARY_COLOR = new Color(56, 73, 44);
    public static final Color BACKGROUND_COLOR = new Color(245, 248, 250);

    /**
     * Creates a styled button with predefined UI settings.
     *
     * @param text The text to display on the button.
     * @return A JButton with customized styling.
     */
    public static JButton createModernButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setForeground(Color.WHITE);
        button.setBackground(PRIMARY_COLOR);
        button.setFocusPainted(false);
        return button;
    }
}