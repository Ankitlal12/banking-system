package org.example;

import java.sql.*;
import java.util.*;

public class CompetitorList {
    private List<Competitor> competitors = new ArrayList<>();

    // Add this method to access the competitors list
    public List<Competitor> getCompetitors() {
        return competitors;
    }

    public void loadCompetitorsFromDatabase(Connection conn) throws SQLException {
        String sql = "SELECT * FROM Competitors";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        while (rs.next()) {
            Name name = new Name(
                    rs.getString("first_name"),
                    rs.getString("middle_name"),
                    rs.getString("last_name")
            );
            competitors.add(new Competitor(
                    rs.getInt("competitor_id"),
                    name,
                    rs.getString("competition_level"),
                    rs.getString("country"),
                    rs.getInt("age"),
                    parseScores(rs.getString("scores"))
            ));
        }
    }

    private int[] parseScores(String scores) {
        if (scores == null || scores.isEmpty()) return new int[0];
        String[] parts = scores.split(",");
        int[] result = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Integer.parseInt(parts[i].trim());
        }
        return result;
    }

    public Competitor getCompetitorById(int id) {
        for (Competitor c : competitors) {
            if (c.getCompetitorId() == id) return c;
        }
        return null;
    }

    public String generateReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== FULL REPORT ===\n\n");

        sb.append("--- All Competitors ---\n");
        for (Competitor c : competitors) {
            sb.append(c.getFullDetails()).append("\n\n");
        }

        sb.append("--- Top Performer ---\n");
        Competitor top = getTopPerformer();
        sb.append(top != null ? top.getFullDetails() : "No competitors").append("\n\n");

        sb.append("--- Score Frequencies ---\n");
        Map<Integer, Integer> frequencies = getScoreFrequencies();
        for (Map.Entry<Integer, Integer> entry : frequencies.entrySet()) {
            sb.append("Score ").append(entry.getKey()).append(": ").append(entry.getValue()).append(" times\n");
        }

        return sb.toString();
    }

    // Make this method public
    public Competitor getTopPerformer() {
        return competitors.stream()
                .max((c1, c2) -> Double.compare(c1.getOverallScore(), c2.getOverallScore()))
                .orElse(null);
    }

    // Make this method public
    public Map<Integer, Integer> getScoreFrequencies() {
        Map<Integer, Integer> freq = new HashMap<>();
        for (Competitor c : competitors) {
            for (int score : c.getScores()) {
                freq.put(score, freq.getOrDefault(score, 0) + 1);
            }
        }
        return freq;
    }
}