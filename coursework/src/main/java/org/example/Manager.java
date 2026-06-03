package org.example;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class Manager {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/CompetitionDB";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> createAndShowGUI());
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Competition Manager");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);

        CompetitorList competitorList = new CompetitorList();
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            competitorList.loadCompetitorsFromDatabase(conn);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Error loading competitors: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

        JTextArea reportArea = new JTextArea();
        reportArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(reportArea);

        JButton reportButton = new JButton("Generate Report");
        reportButton.addActionListener(e -> reportArea.setText(competitorList.generateReport()));

        JPanel inputPanel = new JPanel();
        JTextField idField = new JTextField(10);
        JButton detailsButton = new JButton("View Short Details");
        detailsButton.addActionListener(e -> {
            Competitor c = competitorList.getCompetitorById(Integer.parseInt(idField.getText()));
            if (c != null) {
                JOptionPane.showMessageDialog(frame, c.getShortDetails(), "Details", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(frame, "Competitor not found!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        inputPanel.add(new JLabel("Competitor ID:"));
        inputPanel.add(idField);
        inputPanel.add(detailsButton);

        frame.add(reportButton, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(inputPanel, BorderLayout.SOUTH);
        frame.setVisible(true);
    }
}