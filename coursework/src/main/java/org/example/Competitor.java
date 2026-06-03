package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;

public class Competitor {
    private int competitorId;
    private Name competitorName;
    private String competitionLevel;
    private String country;
    private int age;
    private int[] scores;

    // Constructor
    public Competitor(int competitorId, Name competitorName, String competitionLevel, String country, int age, int[] scores) {
        this.competitorId = competitorId;
        this.competitorName = competitorName;
        this.competitionLevel = competitionLevel;
        this.country = country;
        this.age = age;
        this.scores = scores;
    }

    // Getter and Setter methods
    public int getCompetitorId() {
        return competitorId;
    }

    public void setCompetitorId(int competitorId) {
        this.competitorId = competitorId;
    }

    public Name getCompetitorName() {
        return competitorName;
    }

    public void setCompetitorName(Name competitorName) {
        this.competitorName = competitorName;
    }

    public String getCompetitionLevel() {
        return competitionLevel;
    }

    public void setCompetitionLevel(String competitionLevel) {
        this.competitionLevel = competitionLevel;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public int[] getScores() {
        return scores;
    }

    public void setScores(int[] scores) {
        this.scores = scores;
    }

    // Save competitor to database
    public void saveToDatabase(Connection conn) throws SQLException {
        String sql = "INSERT INTO Competitors (competitor_id, first_name, middle_name, last_name, competition_level, country, age, scores, overall) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, competitorId);
            stmt.setString(2, competitorName.getFirstName());
            stmt.setString(3, competitorName.getMiddleName());
            stmt.setString(4, competitorName.getLastName());
            stmt.setString(5, competitionLevel);
            stmt.setString(6, country);
            stmt.setInt(7, age);
            stmt.setString(8, arrayToString(scores));
            stmt.setDouble(9, getOverallScore()); // Add overall score
            stmt.executeUpdate();
        }
    }

    // Update database with overall score
    public void updateInDatabase(Connection conn) throws SQLException {
        String sql = "UPDATE Competitors SET first_name=?, middle_name=?, last_name=?, competition_level=?, country=?, age=?, scores=?, overall=? WHERE competitor_id=?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, competitorName.getFirstName());
            stmt.setString(2, competitorName.getMiddleName());
            stmt.setString(3, competitorName.getLastName());
            stmt.setString(4, competitionLevel); // Updated competition level
            stmt.setString(5, country);
            stmt.setInt(6, age);
            stmt.setString(7, arrayToString(scores));
            stmt.setDouble(8, getOverallScore());
            stmt.setInt(9, competitorId);
            stmt.executeUpdate();
        }
    }

    // Delete competitor from database
    public void deleteFromDatabase(Connection conn) throws SQLException {
        String sql = "DELETE FROM Competitors WHERE competitor_id=?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, competitorId);
            stmt.executeUpdate();
        }
    }

    // Convert scores array to string
    private String arrayToString(int[] array) {
        if (array == null || array.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int score : array) {
            sb.append(score).append(",");
        }
        return sb.toString();
    }

    // Get full details of the competitor
    public String getFullDetails() {
        return "ID: " + competitorId + "\n" +
                "Name: " + competitorName.getFullName() + "\n" +
                "Competition Level: " + competitionLevel + "\n" +
                "Country: " + country + "\n" +
                "Age: " + age + "\n" +
                "Scores: " + Arrays.toString(scores);
    }

    // Get overall score of the competitor
    public double getOverallScore() {
        int sum = 0;
        for (int score : scores) {
            sum += score;
        }
        return (double) sum / scores.length;
    }

    // Get scores as an array
    public int[] getScoreArray() {
        return scores;
    }

    // Get short details of the competitor
    public String getShortDetails() {
        return "ID: " + competitorId + "\n" +
                "Name: " + competitorName.getFullName() + "\n" +
                "Overall Score: " + getOverallScore();
    }

    // Convenience method to get full name
    public String getFullName() {
        return competitorName.getFullName();
    }
}