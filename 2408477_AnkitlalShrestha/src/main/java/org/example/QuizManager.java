package org.example;


import javax.swing.*;
import java.sql.*;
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
                int answer = JOptionPane.showOptionDialog(parent,
                        "Question " + (i + 1) + ": " + q.question,
                        "Quiz Question",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        options,
                        null);

                if (answer + 1 == q.correctOption) {
                    score++;
                    JOptionPane.showMessageDialog(parent, "Correct Answer!", "Result", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(parent, "Wrong Answer! The correct answer was: " + options[q.correctOption - 1], "Result", JOptionPane.ERROR_MESSAGE);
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
            if (userAnswers.get(i) >= 1 && userAnswers.get(i) <= 4 && userAnswers.get(i) == questions.get(i).correctOption) { // Check valid range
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