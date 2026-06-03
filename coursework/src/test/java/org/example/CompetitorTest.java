package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CompetitorTest {

    @Test
    void testGetFullDetails() {
        Name name = new Name("John", "Doe", "Smith");
        int[] scores = {80, 85, 90, 95, 100};
        Competitor competitor = new Competitor(1, name, "Intermediate", "USA", 25, scores);

        String expected = "ID: 1\n" +
                "Name: John Doe Smith\n" +
                "Competition Level: Intermediate\n" +
                "Country: USA\n" +
                "Age: 25\n" +
                "Scores: [80, 85, 90, 95, 100]";
        assertEquals(expected, competitor.getFullDetails());
    }

    @Test
    void testGetOverallScore() {
        Name name = new Name("John", "Doe", "Smith");
        int[] scores = {80, 85, 90, 95, 100};
        Competitor competitor = new Competitor(1, name, "Intermediate", "USA", 25, scores);

        assertEquals(90.0, competitor.getOverallScore());
    }

    @Test
    void testGetShortDetails() {
        Name name = new Name("John", "Doe", "Smith");
        int[] scores = {80, 85, 90, 95, 100};
        Competitor competitor = new Competitor(1, name, "Intermediate", "USA", 25, scores);

        String expected = "ID: 1\n" +
                "Name: John Doe Smith\n" +
                "Overall Score: 90.0";
        assertEquals(expected, competitor.getShortDetails());
    }
}