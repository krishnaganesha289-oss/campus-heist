import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class Main extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;

    private int score = 0;
    private final int totalClues = 4;
    private final String correctSuspect = "Campus Assistant";

    private Set<String> collectedClues = new HashSet<>();
    private Set<String> visitedLocations = new HashSet<>();

    private JLabel scoreLabel;
    private JLabel progressLabel;
    private JProgressBar progressBar;
    private JTextArea evidenceArea;
    private JPanel locationsPanel;

    private ArrayList<JButton> locationButtons = new ArrayList<>();

    private String selectedSuspect = "";

    private final Color BACKGROUND = new Color(18, 25, 38);
    private final Color PANEL = new Color(29, 40, 58);
    private final Color BLUE = new Color(52, 152, 219);
    private final Color GREEN = new Color(46, 204, 113);
    private final Color WHITE = Color.WHITE;

    public Main() {
        setTitle("CAMPUS HEIST - Detective Investigation");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createStartScreen(), "START");
        mainPanel.add(createGameScreen(), "GAME");
        mainPanel.add(createFinalScreen(), "FINAL");

        add(mainPanel);
        cardLayout.show(mainPanel, "START");
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(WHITE);
        button.setBackground(BLUE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 18, 12, 18));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JLabel createTitle(String text, int size) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, size));
        label.setForeground(WHITE);
        return label;
    }

    private JPanel createStartScreen() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(80, 80, 80, 80));

        JLabel title = createTitle("CAMPUS HEIST", 42);
        JLabel subtitle = createTitle("THE MISSING ACCESS CARD", 22);

        JPanel heading = new JPanel(new GridLayout(2, 1, 10, 10));
        heading.setBackground(BACKGROUND);
        heading.add(title);
        heading.add(subtitle);

        JTextArea description = new JTextArea(
            "A valuable campus administration access card has disappeared.\n\n" +
            "Four campus locations may contain important evidence.\n" +
            "Three suspects are connected to the incident.\n\n" +
            "Your task is to investigate the locations, collect clues,\n" +
            "examine the suspects and identify the culprit.\n\n" +
            "Collect all four clues before making your final accusation."
        );

        description.setFont(new Font("Arial", Font.PLAIN, 17));
        description.setForeground(WHITE);
        description.setBackground(PANEL);
        description.setEditable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setBorder(new EmptyBorder(25, 25, 25, 25));

        JButton startButton = createButton("START INVESTIGATION");
        startButton.addActionListener(e -> {
            startGame();
            cardLayout.show(mainPanel, "GAME");
        });

        JPanel bottom = new JPanel();
        bottom.setBackground(BACKGROUND);
        bottom.add(startButton);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(description, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createGameScreen() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = createTitle("INVESTIGATION DASHBOARD", 28);
        panel.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 15, 15));
        center.setBackground(BACKGROUND);

        locationsPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        locationsPanel.setBackground(PANEL);
        locationsPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        String[] locations = {
            "LIBRARY",
            "COMPUTER LAB",
            "CLASSROOM",
            "CANTEEN"
        };

        for (String location : locations) {
            JButton button = createButton("EXPLORE | " + location);
            button.addActionListener(e -> exploreLocation(location, button));
            locationButtons.add(button);
            locationsPanel.add(button);
        }

        JButton reviewButton = createButton("REVIEW EVIDENCE");
        reviewButton.addActionListener(e -> reviewEvidence());
        locationsPanel.add(reviewButton);

        // FIX: This button opens the final investigation screen.
        JButton finalButton = createButton("FINAL INVESTIGATION");
        finalButton.setBackground(new Color(39, 174, 96));
        finalButton.addActionListener(e -> openFinalInvestigation());
        locationsPanel.add(finalButton);

        JPanel evidencePanel = new JPanel(new BorderLayout(10, 10));
        evidencePanel.setBackground(PANEL);
        evidencePanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel evidenceTitle = createTitle("COLLECTED EVIDENCE", 20);

        evidenceArea = new JTextArea(
            "No evidence collected yet.\n\nExplore the campus locations to find clues."
        );
        evidenceArea.setFont(new Font("Arial", Font.PLAIN, 15));
        evidenceArea.setForeground(WHITE);
        evidenceArea.setBackground(BACKGROUND);
        evidenceArea.setEditable(false);
        evidenceArea.setLineWrap(true);
        evidenceArea.setWrapStyleWord(true);
        evidenceArea.setBorder(new EmptyBorder(15, 15, 15, 15));

        evidencePanel.add(evidenceTitle, BorderLayout.NORTH);
        evidencePanel.add(new JScrollPane(evidenceArea), BorderLayout.CENTER);

        center.add(locationsPanel);
        center.add(evidencePanel);

        JPanel bottom = new JPanel(new GridLayout(3, 1, 5, 5));
        bottom.setBackground(BACKGROUND);

        scoreLabel = new JLabel("SCORE: 0", SwingConstants.CENTER);
        scoreLabel.setForeground(GREEN);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 18));

        progressLabel = new JLabel("CLUES FOUND: 0 / 4", SwingConstants.CENTER);
        progressLabel.setForeground(WHITE);

        progressBar = new JProgressBar(0, totalClues);
        progressBar.setValue(0);
        progressBar.setStringPainted(true);
        progressBar.setForeground(GREEN);

        bottom.add(scoreLabel);
        bottom.add(progressLabel);
        bottom.add(progressBar);

        panel.add(center, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private void startGame() {
        score = 0;
        collectedClues.clear();
        visitedLocations.clear();
        selectedSuspect = "";

        for (JButton button : locationButtons) {
            String text = button.getText();
            String location = text.substring(text.indexOf("|") + 1).trim();
            button.setText("EXPLORE | " + location);
            button.setEnabled(true);
        }

        evidenceArea.setText(
            "No evidence collected yet.\n\nExplore the campus locations to find clues."
        );

        updateDashboard();
    }

    private void exploreLocation(String location, JButton button) {
        if (visitedLocations.contains(location)) {
            return;
        }

        visitedLocations.add(location);
        collectedClues.add(location);
        score += 25;

        button.setText("VISITED | " + location);
        button.setEnabled(false);

        String clue = getClue(location);

        evidenceArea.append(
            "\n\n[" + location + "]\n" + clue
        );

        updateDashboard();

        JOptionPane.showMessageDialog(
            this,
            "CLUE DISCOVERED!\n\n" + clue,
            location,
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private String getClue(String location) {
        switch (location) {
            case "LIBRARY":
                return "A torn note says: 'Return the administration access card before the annual event.'";

            case "COMPUTER LAB":
                return "System records show that the access card was used through a staff account after college hours.";

            case "CLASSROOM":
                return "A student reports seeing Alex carrying a blue administration folder near the office.";

            case "CANTEEN":
                return "A receipt bearing the campus assistant's name was found near the administration block.";

            default:
                return "No clue found.";
        }
    }

    private void updateDashboard() {
        scoreLabel.setText("SCORE: " + score);
        progressLabel.setText(
            "CLUES FOUND: " + collectedClues.size() + " / " + totalClues
        );
        progressBar.setValue(collectedClues.size());
    }

    private void reviewEvidence() {
        if (collectedClues.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "You have not collected any evidence yet."
            );
            return;
        }

        StringBuilder report = new StringBuilder();
        report.append("EVIDENCE REVIEW\n\n");

        String[] locations = {
            "LIBRARY",
            "COMPUTER LAB",
            "CLASSROOM",
            "CANTEEN"
        };

        for (String location : locations) {
            if (collectedClues.contains(location)) {
                report.append(location).append(":\n");
                report.append(getClue(location)).append("\n\n");
            }
        }

        JOptionPane.showMessageDialog(
            this,
            report.toString(),
            "Evidence Report",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void openFinalInvestigation() {
        if (collectedClues.size() < totalClues) {
            int remaining = totalClues - collectedClues.size();

            JOptionPane.showMessageDialog(
                this,
                "Final investigation is locked.\n\n" +
                "Collect all four clues first.\n" +
                "Remaining clues: " + remaining,
                "Investigation Incomplete",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        createFinalScreen();
        cardLayout.show(mainPanel, "FINAL");
    }

    private JPanel createFinalScreen() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = createTitle("FINAL INVESTIGATION", 30);
        panel.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(3, 1, 15, 15));
        center.setBackground(BACKGROUND);

        String[] suspects = {
            "Student Alex",
            "Student Blake",
            "Campus Assistant"
        };

        String[] profiles = {
            "STUDENT ALEX\n\n" +
            "Role: Student Volunteer\n" +
            "Evidence: Seen carrying a blue administration folder.\n" +
            "Possible motive: Could have accessed campus documents.",

            "STUDENT BLAKE\n\n" +
            "Role: Computer Lab User\n" +
            "Evidence: Frequently uses the computer laboratory.\n" +
            "Possible motive: Could have accessed computer records.",

            "CAMPUS ASSISTANT\n\n" +
            "Role: Administration Staff\n" +
            "Evidence: Receipt found near the administration block.\n" +
            "Access: Has authorised access to the administration card system."
        };

        for (int i = 0; i < suspects.length; i++) {
            final String suspect = suspects[i];
            final String profile = profiles[i];

            JButton suspectButton = createButton(
                "EXAMINE | " + suspect.toUpperCase()
            );

            suspectButton.addActionListener(e -> examineSuspect(suspect, profile));
            center.add(suspectButton);
        }

        panel.add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout());
        bottom.setBackground(BACKGROUND);

        JButton backButton = createButton("RETURN TO INVESTIGATION");
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "GAME"));

        bottom.add(backButton);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private void examineSuspect(String suspect, String profile) {
        selectedSuspect = suspect;

        int choice = JOptionPane.showConfirmDialog(
            this,
            profile + "\n\nDo you want to accuse this suspect?",
            "Suspect Examination",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            checkSuspect();
        }
    }

    private void checkSuspect() {
        if (selectedSuspect.equals(correctSuspect)) {
            score += 50;

            JOptionPane.showMessageDialog(
                this,
                "CASE SOLVED!\n\n" +
                "You correctly identified the Campus Assistant.\n\n" +
                "The staff account record and the receipt near the " +
                "administration block connect the assistant to the incident.",
                "Investigation Successful",
                JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            score -= 20;

            JOptionPane.showMessageDialog(
                this,
                "INCORRECT ACCUSATION!\n\n" +
                "The evidence does not sufficiently connect this suspect " +
                "to the missing access card.\n\n" +
                "Review the clues and investigate again.",
                "Wrong Suspect",
                JOptionPane.WARNING_MESSAGE
            );

            updateDashboard();
            return;
        }

        updateDashboard();
        showFinalReport();
    }

    private void showFinalReport() {
        String rank;

        if (score >= 140) {
            rank = "MASTER DETECTIVE";
        } else if (score >= 100) {
            rank = "SENIOR DETECTIVE";
        } else {
            rank = "JUNIOR DETECTIVE";
        }

        String report =
            "CAMPUS HEIST - FINAL REPORT\n\n" +
            "Case: Missing Administration Access Card\n" +
            "Status: SOLVED\n\n" +
            "Culprit: " + correctSuspect + "\n" +
            "Clues collected: " + collectedClues.size() + " / 4\n" +
            "Final score: " + score + "\n" +
            "Detective rank: " + rank + "\n\n" +
            "CASE EXPLANATION:\n" +
            "The access card was used through a staff account after college " +
            "hours. A receipt bearing the campus assistant's name was found " +
            "near the administration block. Together, these clues point " +
            "towards the campus assistant.";

        Object[] options = {
            "PLAY AGAIN",
            "EXIT"
        };

        int choice = JOptionPane.showOptionDialog(
            this,
            report,
            "Final Detective Report",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[0]
        );

        if (choice == 0) {
            startGame();
            cardLayout.show(mainPanel, "GAME");
        } else {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Main game = new Main();
            game.setVisible(true);
        });
    }
}