package coursework;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Represents a quiz question with four answer options and the correct answer.
 */
public class Question {
    public String question, option1, option2, option3, option4;
    public int correctOption;

    /**
     * Constructs a Question object.
     *
     * @param question      The question text.
     * @param option1       The first answer option.
     * @param option2       The second answer option.
     * @param option3       The third answer option.
     * @param option4       The fourth answer option.
     * @param correctOption The number (1-4) representing the correct option.
     */
    public Question(String question, String option1, String option2,
                    String option3, String option4, int correctOption) {
        this.question = question;
        this.option1 = option1;
        this.option2 = option2;
        this.option3 = option3;
        this.option4 = option4;
        this.correctOption = correctOption;
    }
}