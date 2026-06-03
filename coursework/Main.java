package coursework;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;

public class Main {
	public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainWindow());
    }
}

   
/**
 * The MainWindow class sets up the graphical user interface for the Competition Management System.
 */
class MainWindow {
   private Component adminDialog;

    public MainWindow() {
        JFrame frame = new JFrame("Competition Manager");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 650);
        frame.setLocationRelativeTo(null);

        // Main panel with dark background
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        mainPanel.setBackground(new Color(30, 30, 30)); // Dark background

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 30, 0));
        headerPanel.setBackground(new Color(45, 45, 45)); // Slightly lighter dark shade
        JLabel titleLabel = new JLabel("Competition Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(255, 255, 255)); // White text
        headerPanel.add(titleLabel);

        // Button Panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 20, 20));
        buttonPanel.setBackground(new Color(30, 30, 30)); // Dark background

        // View Scores Button
        JButton viewScoresBtn = UIUtils.createModernButton("View Scores");
        viewScoresBtn.setPreferredSize(new Dimension(300, 325));
        viewScoresBtn.setBackground(new Color(0, 150, 136)); // Teal
        viewScoresBtn.setForeground(Color.WHITE);
        viewScoresBtn.addActionListener(e -> viewQuizScores());

        // Admin Panel Button
        JButton adminPanelBtn = UIUtils.createModernButton("Admin Panel");
        adminPanelBtn.setPreferredSize(new Dimension(450, 325));
        adminPanelBtn.setBackground(new Color(63, 81, 181)); // Indigo
        adminPanelBtn.setForeground(Color.WHITE);
        adminPanelBtn.addActionListener(e -> new AdminPanel(frame));

        // Play Quiz Button
        JButton playQuizBtn = UIUtils.createModernButton("Play Quiz");
        playQuizBtn.setPreferredSize(new Dimension(450, 325));
        playQuizBtn.setBackground(new Color(156, 39, 176)); // Purple
        playQuizBtn.setForeground(Color.WHITE);
        playQuizBtn.addActionListener(e -> QuizManager.startQuiz(frame));

        buttonPanel.add(adminPanelBtn);
        buttonPanel.add(playQuizBtn);
        buttonPanel.add(viewScoresBtn);

        JPanel buttonContainer = new JPanel(new BorderLayout());
        buttonContainer.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        buttonContainer.add(buttonPanel, BorderLayout.CENTER);
        buttonContainer.setBackground(new Color(30, 30, 30)); // Dark background

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(buttonContainer, BorderLayout.CENTER);

        // Bottom Panel: Add "Highest Scores" and "Exit" buttons
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(30, 30, 30)); // Dark background

        // Highest Scores Button
        JButton highestScoresBtn = UIUtils.createModernButton("Highest Scores");
        highestScoresBtn.setBackground(new Color(0, 188, 212)); // Deep Orange
        highestScoresBtn.setForeground(Color.WHITE);
        highestScoresBtn.addActionListener(e -> showHighestScores());
        bottomPanel.add(highestScoresBtn);

        // Exit Button (Logout)
        JButton exitBtn = UIUtils.createModernButton("Logout");
        exitBtn.setBackground(new Color(95, 125, 139)); // Red
        exitBtn.setForeground(Color.WHITE);
        exitBtn.addActionListener(e -> frame.dispose()); // Close the main window
        bottomPanel.add(exitBtn);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        frame.getContentPane().add(mainPanel);
        frame.setVisible(true);
    }

 


    /**
     * Displays the highest scores for each quiz level, including ties.
     */
    private void showHighestScores() {
        JDialog dialog = new JDialog();
        dialog.setTitle("Leaderboards");
        dialog.setSize(1000, 600);
        dialog.setLocationRelativeTo(null);
        dialog.setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Create tabs for each level
        String[] levels = {"Beginner", "Intermediate", "Advanced"};
        for (String level : levels) {
            try (Connection conn = DatabaseManager.getConnection()) {
                ResultSet rs = DatabaseManager.getScoresByLevel(level);
                JTable table = new JTable(DatabaseManager.buildTableModel(rs));
                JScrollPane scrollPane = new JScrollPane(table);
                
                // Customize table appearance
                table.setRowHeight(25);
                table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
                
                JPanel levelPanel = new JPanel(new BorderLayout());
                levelPanel.add(scrollPane, BorderLayout.CENTER);
                
                // Add header
                JLabel header = new JLabel(level + " Leaderboard", SwingConstants.CENTER);
                header.setFont(new Font("Segoe UI", Font.BOLD, 18));
                levelPanel.add(header, BorderLayout.NORTH);
                
                tabbedPane.addTab(level, levelPanel);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error loading " + level + " scores: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        // Add close button
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(closeButton);

        dialog.add(tabbedPane, BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

     /* Displays quiz scores in a table format.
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
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(PRIMARY_COLOR);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }
    public static void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.setRowHeight(25);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 220, 220));
        table.setIntercellSpacing(new Dimension(0, 1));
    }
}
