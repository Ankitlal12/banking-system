package coursework;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Manages the quiz process, including question retrieval, user interaction, and score storage.
 */
public class QuizManager {

    /**
     * Starts the quiz by prompting the user for their competitor ID and difficulty level,
     * then conducting the quiz based on selected difficulty.
     *
     * @param parent The parent JFrame to display dialog boxes.
     */
    public static void startQuiz(JFrame parent) {
        // Set up the light gray theme for the input dialog
        try {
            UIManager.put("OptionPane.background", new Color(240, 240, 240)); // Light gray background
            UIManager.put("Panel.background", new Color(240, 240, 240)); // Light gray background
            UIManager.put("OptionPane.messageForeground", Color.BLACK); // Black text for contrast
        } catch (Exception e) {
            e.printStackTrace();
        }

        String competitorIdStr = JOptionPane.showInputDialog(parent, "Enter Competitor ID:");
        if (competitorIdStr == null || competitorIdStr.trim().isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Competitor ID is required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int competitorId = Integer.parseInt(competitorIdStr);
            if (!DatabaseManager.isValidCompetitor(competitorId)) {
                JOptionPane.showMessageDialog(parent, "Competitor not found!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String[] levels = {"Beginner", "Intermediate", "Advanced"};
            String level = (String) JOptionPane.showInputDialog(parent, "Select Difficulty Level:",
                    "Quiz", JOptionPane.QUESTION_MESSAGE, null, levels, levels[0]);

            if (level == null) return;

            List<Question> questions = fetchQuestions();
            if (questions.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "No questions available!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int numQuestions = switch (level) {
                case "Beginner" -> 5;
                case "Intermediate" -> 7;
                case "Advanced" -> 10;
                default -> 5;
            };

            numQuestions = Math.min(numQuestions, questions.size());
            int score = 0;

            for (int i = 0; i < numQuestions; i++) {
                Question q = questions.get(i);
                String[] options = {q.option1, q.option2, q.option3, q.option4};

                // Create custom dialog with light gray background
                JDialog quizDialog = new JDialog(parent, "Quiz Question", true);
                quizDialog.getContentPane().setBackground(new Color(240, 240, 240)); // Light gray background
                quizDialog.setLayout(new BorderLayout());
                quizDialog.setSize(600, 300);
                quizDialog.setLocationRelativeTo(parent);

                // Question label
                JLabel questionLabel = new JLabel("<html>Question " + (i + 1) + ": " + q.question + "</html>");
                questionLabel.setForeground(Color.BLACK); // Black text for contrast
                questionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
                questionLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 20, 10));
                quizDialog.add(questionLabel, BorderLayout.NORTH);

                // Options panel
                JPanel optionsPanel = new JPanel(new GridLayout(0, 1, 10, 10));
                optionsPanel.setBackground(new Color(240, 240, 240)); // Light gray background
                optionsPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

                final int[] userAnswer = {-1};
                for (int j = 0; j < options.length; j++) {
                    JButton optionBtn = UIUtils.createModernButton(options[j]);
                    optionBtn.setBackground(new Color(63, 81, 181)); // Indigo
                    optionBtn.setForeground(Color.WHITE);
                    optionBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
                    optionBtn.setFocusPainted(false);
                    optionBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                    // Add hover effect
                    optionBtn.addMouseListener(new java.awt.event.MouseAdapter() {
                        public void mouseEntered(java.awt.event.MouseEvent evt) {
                            optionBtn.setBackground(new Color(83, 101, 201));
                        }

                        public void mouseExited(java.awt.event.MouseEvent evt) {
                            optionBtn.setBackground(new Color(63, 81, 181));
                        }
                    });

                    final int optionIndex = j;
                    optionBtn.addActionListener(e -> {
                        userAnswer[0] = optionIndex;
                        quizDialog.dispose();
                    });
                    optionsPanel.add(optionBtn);
                }

                quizDialog.add(optionsPanel, BorderLayout.CENTER);
                quizDialog.setVisible(true);

                // Process answer
                if (userAnswer[0] + 1 == q.correctOption) {
                    score++;
                    showStyledMessage(parent, "Correct Answer!", "Result", JOptionPane.INFORMATION_MESSAGE, true);
                } else {
                    String correctText = "Wrong Answer! The correct answer was: " + options[q.correctOption - 1];
                    showStyledMessage(parent, correctText, "Result", JOptionPane.ERROR_MESSAGE, false);
                }
            }

            saveQuizScore(competitorId, score, numQuestions, level);
            JOptionPane.showMessageDialog(parent, "Quiz Over!\nYour Score: " + score + "/" + numQuestions);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(parent, "Invalid Competitor ID!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Fetches a list of quiz questions from the database.
     *
     * @return A shuffled list of quiz questions.
     */
    static List<Question> fetchQuestions() {
        List<Question> questions = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM QuizQuestions");
            while (rs.next()) {
                questions.add(new Question(
                        rs.getString("question"),
                        rs.getString("option1"),
                        rs.getString("option2"),
                        rs.getString("option3"),
                        rs.getString("option4"),
                        rs.getInt("correct_option")
                ));
            }
            Collections.shuffle(questions, new Random());
        } catch (Exception e) {
            System.out.println("Error fetching questions: " + e.getMessage());
        }
        return questions;
    }

    /**
     * Saves the competitor's quiz score into the database.
     *
     * @param competitorId  The ID of the competitor.
     * @param score         The score achieved in the quiz.
     * @param totalQuestions The total number of questions answered.
     * @param level         The difficulty level of the quiz.
     */
    private static void saveQuizScore(int competitorId, int score, int totalQuestions, String level) {
        try (Connection conn = DatabaseManager.getConnection()) {
            String sql = "INSERT INTO QuizScores (competitor_id, score, total_questions, level) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, competitorId);
            stmt.setInt(2, score);
            stmt.setInt(3, totalQuestions);
            stmt.setString(4, level);
            stmt.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error saving score: " + e.getMessage());
        }
    }

    /**
     * Helper method for styled messages with icons.
     *
     * @param parent     The parent component.
     * @param message    The message to display.
     * @param title      The title of the dialog.
     * @param messageType The type of message (e.g., INFORMATION_MESSAGE, ERROR_MESSAGE).
     * @param isCorrect  Whether the answer is correct (true for green tick, false for red cross).
     */
    private static void showStyledMessage(Component parent, String message, String title, int messageType, boolean isCorrect) {
        // Create a panel for the message
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 240, 240)); // Light gray background

        // Create the message label
        JLabel label = new JLabel(message);
        label.setForeground(Color.BLACK); // Black text for contrast
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setHorizontalAlignment(SwingConstants.CENTER);

        // Add icon (green tick or red cross)
        Icon icon;
        if (isCorrect) {
            icon = UIManager.getIcon("OptionPane.informationIcon"); // Green tick
        } else {
            icon = UIManager.getIcon("OptionPane.errorIcon"); // Red cross
        }
        label.setIcon(icon);
        label.setIconTextGap(10); // Space between icon and text

        panel.add(label, BorderLayout.CENTER);

        // Create the OK button
        JButton okButton = new JButton("OK");
        okButton.setBackground(new Color(63, 81, 181)); // Indigo
        okButton.setForeground(Color.WHITE);
        okButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        okButton.setFocusPainted(false);

        // Create a panel for the button to center it
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(new Color(240, 240, 240)); // Light gray background
        buttonPanel.add(okButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // Create the dialog
        JDialog dialog = new JDialog((Frame) null, title, true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.getContentPane().add(panel);
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(parent);

        // Add action listener to the OK button
        okButton.addActionListener(e -> dialog.dispose());

        // Show the dialog
        dialog.setVisible(true);
    }

    public static <E> List<Question> fetchQuestions(List<E> questions) {
        // Create a copy to avoid modifying the original list
        List<Question> questionList = new ArrayList<>();
        if (questions instanceof List<?>) {
            for (Object question : questions) {
                if (question instanceof Question) {
                    questionList.add((Question) question);
                }
            }
        }

        Collections.shuffle(questionList); // Shuffle the questions
        return questionList;
    }

    /**
     * Calculates the quiz score based on the user's answers.
     *
     * @param questions   The list of quiz questions.
     * @param userAnswers The list of user's answers (corresponding to the questions).
     * @return The calculated quiz score.
     */
    public static int calculateScore(List<Question> questions, List<Integer> userAnswers) {
        if (questions == null || userAnswers == null || questions.size() != userAnswers.size()) {
            throw new IllegalArgumentException("Invalid input: questions and userAnswers must be non-null and have the same size.");
        }

        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (userAnswers.get(i) >= 1 && userAnswers.get(i) <= 4 && userAnswers.get(i) == questions.get(i).correctOption) {
                score++;
            }
        }
        return score;
    }

    /**
     * Contains the core quiz logic (without GUI or database interaction).
     *
     * @param questions   The list of quiz questions.
     * @param userAnswers The list of user's answers.
     * @return The quiz score.
     */
    public static int startQuizLogic(List<Question> questions, List<Integer> userAnswers) {
        if (questions == null || userAnswers == null || questions.size() != userAnswers.size()) {
            throw new IllegalArgumentException("Invalid input: questions and userAnswers must be non-null and have the same size.");
        }

        return calculateScore(questions, userAnswers); // Just calculate the score here
    }
}