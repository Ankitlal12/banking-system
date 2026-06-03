package org.example;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class Testing {

    @Test
    void testFetchQuestions_NoQuestions() {
        // Create an empty list (simulating no questions in the database)
        List<Question> questions = QuizManager.fetchQuestions(List.of()); // Pass an empty list

        assertTrue(questions.isEmpty());
    }

    @Test
    void testFetchQuestions_SomeQuestions() {
        // Create a list of sample questions
        List<Question> sampleQuestions = List.of(
                new Question("Question 1", "A", "B", "C", "D", 1),
                new Question("Question 2", "A", "B", "C", "D", 2),
                new Question("Question 3", "A", "B", "C", "D", 3)
        );

        List<Question> questions = QuizManager.fetchQuestions(sampleQuestions);

        assertEquals(sampleQuestions.size(), questions.size()); // Check the size
        // Optionally, you can check that the questions are in a different order
        // (if you expect shuffling) but this can make tests brittle.
    }

    @Test
    void testCalculateScore_AllCorrect() {
        List<Question> questions = List.of(
                new Question("Q1", "A", "B", "C", "D", 1),
                new Question("Q2", "A", "B", "C", "D", 2),
                new Question("Q3", "A", "B", "C", "D", 3)
        );
        int score = QuizManager.calculateScore(questions, List.of(1, 2, 3)); // Answers 1, 2, 3

        assertEquals(3, score);
    }


    @Test
    void testCalculateScore_AllIncorrect() {
        List<Question> questions = List.of(
                new Question("Q1", "A", "B", "C", "D", 1),
                new Question("Q2", "A", "B", "C", "D", 2),
                new Question("Q3", "A", "B", "C", "D", 3)
        );
        int score = QuizManager.calculateScore(questions, List.of(2, 3, 1)); // Incorrect answers

        assertEquals(0, score);
    }

    @Test
    void testCalculateScore_Mixed() {
        List<Question> questions = List.of(
                new Question("Q1", "A", "B", "C", "D", 1),
                new Question("Q2", "A", "B", "C", "D", 2),
                new Question("Q3", "A", "B", "C", "D", 3)
        );
        int score = QuizManager.calculateScore(questions, List.of(1, 3, 3)); // Correct, Incorrect, Correct

        assertEquals(2, score);
    }


    // Example of how you would test the startQuiz logic (without GUI/DB)
    @Test
    void testStartQuiz_Logic() {
        List<Question> questions = List.of(
                new Question("Q1", "A", "B", "C", "D", 1),
                new Question("Q2", "A", "B", "C", "D", 2)
        );

        List<Integer> userAnswers = List.of(1, 2); // Example user answers

        int score = QuizManager.startQuizLogic(questions, userAnswers);

        assertEquals(2, score);
    }


}