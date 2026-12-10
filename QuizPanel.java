package smartquiztutor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.*;
import java.time.LocalDate;

/**
 * Student quiz screen (lilac style) with custom pop-up messages. Uses Question
 * objects created from MCQQuestion and TrueFalseQuestion.
 */
public class QuizPanel extends JPanel {

    // ----- Colours (change the look here) -----
    private static final Color BG_TOP       = new Color(0xFAF8FD);
    private static final Color BG_BOTTOM    = new Color(0xEFE8FA);
    private static final Color WAVE         = new Color(0xE4D8F7);
    private static final Color WAVE_2       = new Color(0xD8C5F5);
    private static final Color NAVY         = new Color(0x1B1640);
    private static final Color GREY         = new Color(0x6B6880);
    private static final Color LILAC        = new Color(0xF6E3FF);
    private static final Color SELECTED_BG  = new Color(0xF1EAFD);
    private static final Color PURPLE       = new Color(0x8A4FE3);
    private static final Color PURPLE_LIGHT = new Color(0xA46CF2);
    private static final Color PURPLE_DARK  = new Color(0x7C4DDB);
    private static final Color GREEN        = new Color(0x2E9B5F);   // "Correct!" heading
    private static final Color RED          = new Color(0xD64545);   // "Incorrect" heading
    private static final Color BORDER       = new Color(0xEAE4F4);
    private static final Color TRACK        = new Color(0xE3DCF0);
    private static final Color RING         = new Color(0xC9C0DD);

    // Questions received from the application
    private final Question[] questions;
    private final String username;
    private final DataManager dataManager;

    // Quiz progress
    private int currentQuestion = 0;
    private int score = 0;

    // GUI components
    private final JLabel progressLabel;
    private final ProgressLine progressLine;
    private final JLabel typeLabel;
    private final JLabel questionLabel;
    private final JPanel answerPanel;
    private final JRadioButton[] answerButtons;
    private final JPanel[] rowHolders;
    private final OptionRow[] optionRows;
    private final ButtonGroup answerGroup;
    private final PillButton nextButton;
    private final PillButton aiTutorButton;

    // Stores questions answered incorrectly
    private final StringBuilder wrongQuestions = new StringBuilder();

    // Stores the completed quiz result
    private QuizAttempt quizAttempt;

    // Constructor
    public QuizPanel(Question[] questions, String username,
            DataManager dataManager) {

        if (questions == null || questions.length == 0) {
            throw new IllegalArgumentException(
                    "The quiz must contain at least one question."
            );
        }

        this.questions = questions;
        this.username = username;
        this.dataManager = dataManager;

        setLayout(new BorderLayout(0, 16));
        setOpaque(true);
        setBorder(new EmptyBorder(26, 48, 26, 48));

        // ----- Top: tag, "Question 1 of 6", brand badge and progress bar -----
        RoundedPanel tag = new RoundedPanel(LILAC, 13);
        tag.setLayout(new BorderLayout());
        tag.setBorder(new EmptyBorder(5, 13, 5, 13));
        tag.add(smallLabel("STUDENT QUIZ", PURPLE_DARK), BorderLayout.CENTER);

        progressLabel = new JLabel(" ");
        progressLabel.setFont(new Font("Arial", Font.BOLD, 32));
        progressLabel.setForeground(NAVY);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);
        tag.setAlignmentX(Component.LEFT_ALIGNMENT);
        tag.setMaximumSize(tag.getPreferredSize());
        progressLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBox.add(tag);
        titleBox.add(Box.createVerticalStrut(10));
        titleBox.add(progressLabel);

        RoundedPanel badge = new RoundedPanel(Color.WHITE, 16);
        badge.setLayout(new FlowLayout(FlowLayout.LEFT, 9, 0));
        badge.setBorder(new EmptyBorder(8, 14, 8, 16));
        badge.add(new Dot());
        JLabel brand = new JLabel("Smart Quiz & Study Tutor");
        brand.setFont(new Font("Arial", Font.BOLD, 13));
        brand.setForeground(NAVY);
        badge.add(brand);

        JPanel topRow = new JPanel(new GridBagLayout());
        topRow.setOpaque(false);
        GridBagConstraints tc = new GridBagConstraints();
        tc.gridx = 0;
        tc.weightx = 1;
        tc.anchor = GridBagConstraints.NORTHWEST;
        topRow.add(titleBox, tc);
        tc.gridx = 1;
        tc.weightx = 0;
        tc.anchor = GridBagConstraints.NORTHEAST;
        topRow.add(badge, tc);

        progressLine = new ProgressLine();
        progressLine.setPreferredSize(new Dimension(100, 12));

        JPanel header = new JPanel(new BorderLayout(0, 16));
        header.setOpaque(false);
        header.add(topRow, BorderLayout.NORTH);
        header.add(progressLine, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // ----- Middle: question card + answer card -----
        typeLabel = smallLabel("MULTIPLE CHOICE", PURPLE_DARK);
        RoundedPanel typePill = new RoundedPanel(LILAC, 12);
        typePill.setLayout(new BorderLayout());
        typePill.setBorder(new EmptyBorder(4, 11, 4, 11));
        typePill.add(typeLabel, BorderLayout.CENTER);

        questionLabel = new JLabel(" ");
        questionLabel.setFont(new Font("Arial", Font.BOLD, 24));
        questionLabel.setForeground(NAVY);

        JPanel typeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        typeRow.setOpaque(false);
        typeRow.add(typePill);

        RoundedPanel questionCard = new RoundedPanel(Color.WHITE, 24);
        questionCard.setLayout(new BorderLayout(0, 12));
        questionCard.setBorder(new EmptyBorder(20, 26, 22, 26));
        questionCard.add(typeRow, BorderLayout.NORTH);
        questionCard.add(questionLabel, BorderLayout.CENTER);

        RoundedPanel answerCard = new RoundedPanel(Color.WHITE, 24);
        answerCard.setLayout(new BoxLayout(answerCard, BoxLayout.Y_AXIS));
        answerCard.setBorder(new EmptyBorder(20, 22, 10, 22));
        answerPanel = answerCard;

        answerButtons = new JRadioButton[4];
        rowHolders = new JPanel[4];
        optionRows = new OptionRow[4];
        answerGroup = new ButtonGroup();

        for (int i = 0; i < 4; i++) {
            answerButtons[i] = new JRadioButton();
            answerButtons[i].setFont(new Font("Arial", Font.PLAIN, 17));
            answerButtons[i].setForeground(NAVY);
            answerButtons[i].setOpaque(false);
            answerButtons[i].setFocusPainted(false);
            answerButtons[i].setBorder(null);
            answerButtons[i].setIconTextGap(14);
            RadioIcon icon = new RadioIcon();
            answerButtons[i].setIcon(icon);
            answerButtons[i].setSelectedIcon(icon);
            answerButtons[i].setDisabledIcon(icon);
            answerButtons[i].setDisabledSelectedIcon(icon);
            answerButtons[i].setCursor(new Cursor(Cursor.HAND_CURSOR));
            answerButtons[i].addItemListener(e -> refreshRows());

            answerGroup.add(answerButtons[i]);

            optionRows[i] = new OptionRow(answerButtons[i]);
            rowHolders[i] = new JPanel(new BorderLayout());
            rowHolders[i].setOpaque(false);
            rowHolders[i].setBorder(new EmptyBorder(0, 0, 12, 0));
            rowHolders[i].add(optionRows[i], BorderLayout.CENTER);
            answerPanel.add(rowHolders[i]);
        }

        JPanel answerWrap = new JPanel(new BorderLayout());
        answerWrap.setOpaque(false);
        answerWrap.add(answerCard, BorderLayout.NORTH);

        JPanel centre = new JPanel(new BorderLayout(0, 18));
        centre.setOpaque(false);
        centre.add(questionCard, BorderLayout.NORTH);
        centre.add(answerWrap, BorderLayout.CENTER);

        // Scrolls if the window is small, so nothing gets cut off
        JScrollPane scroll = new JScrollPane(centre);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);

        // ----- Bottom: buttons -----
        // Next question button
        nextButton = new PillButton("Next Question \u2192", true);
        nextButton.setPreferredSize(new Dimension(220, 46));
        nextButton.addActionListener(e -> checkAnswer());

        // AI Tutor button
        aiTutorButton = new PillButton("Ask AI Tutor", false);
        aiTutorButton.setPreferredSize(new Dimension(170, 46));
        aiTutorButton.addActionListener(e -> askAITutor());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(0, 0, 16, 0));
        buttonPanel.add(nextButton);
        buttonPanel.add(aiTutorButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Display the first question
        displayQuestion();
    }

    // Soft lilac background with two gentle waves along the bottom
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, BG_TOP, 0, h, BG_BOTTOM));
        g2.fillRect(0, 0, w, h);

        Path2D back = new Path2D.Double();
        back.moveTo(0, h * 0.82);
        back.curveTo(w * 0.35, h * 0.75, w * 0.65, h * 0.99, w, h * 0.84);
        back.lineTo(w, h);
        back.lineTo(0, h);
        back.closePath();
        g2.setColor(WAVE_2);
        g2.fill(back);

        Path2D front = new Path2D.Double();
        front.moveTo(0, h * 0.89);
        front.curveTo(w * 0.30, h * 0.85, w * 0.60, h * 1.02, w, h * 0.93);
        front.lineTo(w, h);
        front.lineTo(0, h);
        front.closePath();
        g2.setColor(WAVE);
        g2.fill(front);
        g2.dispose();
    }

    // Repaints the option rows so the selected one is highlighted
    private void refreshRows() {
        for (int i = 0; i < 4; i++) {
            optionRows[i].update();
        }
    }

    // A small bold label (for tags)
    private static JLabel smallLabel(String text, Color colour) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.BOLD, 11));
        l.setForeground(colour);
        return l;
    }

    // ================= CUSTOM POP-UP MESSAGE =================
    // Shows a styled message window instead of the plain JOptionPane.
    // heading = big coloured title, body = the message text.
    private void showPopup(String heading, Color headingColor, String body) {

        if (body == null || body.trim().isEmpty()) {
            body = " ";
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Smart Quiz",
                Dialog.ModalityType.APPLICATION_MODAL);

        // Big coloured heading
        JLabel headingLabel = new JLabel(heading);
        headingLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headingLabel.setForeground(headingColor);

        // Clean up markdown symbols the AI sometimes adds (**bold**, ## headings)
        String cleanBody = body.replace("**", "").replace("__", "")
                .replaceAll("(?m)^\\s*#+\\s*", "")
                .replaceAll("(?m)^\\s*[-*]\\s+", "\u2022 ")
                .replaceAll("(?m)^\\s*>\\s?", "")
                .replaceAll("\\*(\\S[^*\\n]*?)\\*", "$1");

        // Message text: a wrapping text area so every word is visible
        JTextArea bodyArea = new JTextArea(cleanBody);
        bodyArea.setFont(new Font("Arial", Font.PLAIN, 16));
        bodyArea.setForeground(NAVY);
        bodyArea.setEditable(false);
        bodyArea.setOpaque(false);
        bodyArea.setLineWrap(true);          // wrap long lines to the window width
        bodyArea.setWrapStyleWord(true);     // wrap at spaces, not in the middle of a word
        bodyArea.setBorder(new EmptyBorder(0, 0, 0, 8));
        bodyArea.setCaretPosition(0);        // start reading from the top

        // Long messages (for example AI answers) scroll instead of growing forever
        JScrollPane scroll = new JScrollPane(bodyArea);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        // Bigger window for longer messages
        int len = cleanBody.length();
        int width = len > 350 ? 640 : 480;
        int height = len > 700 ? 380 : (len > 350 ? 300 : (len > 150 ? 180 : 110));
        scroll.setPreferredSize(new Dimension(width, height));

        // White rounded card around the scroll area
        RoundedPanel card = new RoundedPanel(Color.WHITE, 20);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(16, 18, 16, 10));
        card.add(scroll, BorderLayout.CENTER);

        // Pill OK button
        PillButton okButton = new PillButton("OK", true);
        okButton.setPreferredSize(new Dimension(140, 44));
        okButton.addActionListener(e -> dialog.dispose());

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonRow.setOpaque(false);
        buttonRow.add(okButton);

        JPanel content = new JPanel(new BorderLayout(0, 14)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, BG_TOP, 0, getHeight(), BG_BOTTOM));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        content.setOpaque(true);
        content.setBorder(new EmptyBorder(24, 30, 20, 30));
        content.add(headingLabel, BorderLayout.NORTH);
        content.add(card, BorderLayout.CENTER);
        content.add(buttonRow, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(okButton);   // Enter key = OK
        dialog.setResizable(true);                         // user can drag to enlarge
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);                           // waits here until OK is clicked
    }

    // Makes text safe to show inside HTML
    private static String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // ================= QUIZ LOGIC (unchanged) =================
    // Displays the current question
    private void displayQuestion() {

        Question question = questions[currentQuestion];

        progressLabel.setText("Question " + (currentQuestion + 1)
                + " of " + questions.length);
        progressLine.setValue((currentQuestion + 1) / (double) questions.length);

        questionLabel.setText("<html><div style='width:620px'>"
                + escapeHtml(question.getQuestionText())
                + "</div></html>");

        answerGroup.clearSelection();

        // Display MCQ choices
        if (question instanceof MCQQuestion) {

            MCQQuestion mcq = (MCQQuestion) question;

            typeLabel.setText("MULTIPLE CHOICE");

            answerButtons[0].setText("A) " + mcq.getOptionA());
            answerButtons[1].setText("B) " + mcq.getOptionB());
            answerButtons[2].setText("C) " + mcq.getOptionC());
            answerButtons[3].setText("D) " + mcq.getOptionD());

            for (int i = 0; i < 4; i++) {
                answerButtons[i].setVisible(true);
                rowHolders[i].setVisible(true);
            }

        } else if (question instanceof TrueFalseQuestion) {

            typeLabel.setText("TRUE / FALSE");

            answerButtons[0].setText("True");
            answerButtons[1].setText("False");

            answerButtons[0].setVisible(true);
            answerButtons[1].setVisible(true);
            answerButtons[2].setVisible(false);
            answerButtons[3].setVisible(false);
            rowHolders[0].setVisible(true);
            rowHolders[1].setVisible(true);
            rowHolders[2].setVisible(false);
            rowHolders[3].setVisible(false);
        }

        // Update the button text
        if (currentQuestion == questions.length - 1) {
            nextButton.setText("Finish Quiz");
        } else {
            nextButton.setText("Next Question \u2192");
        }

        refreshRows();
        answerPanel.revalidate();
        answerPanel.repaint();
    }

    // Checks the selected answer
    private void checkAnswer() {

        String selectedAnswer = null;

        // Get the selected answer
        for (int i = 0; i < 4; i++) {

            if (answerButtons[i].isSelected()) {

                selectedAnswer = answerButtons[i].getText();

                // Remove A), B), C), or D) from MCQ answers
                if (selectedAnswer.startsWith("A) ")
                        || selectedAnswer.startsWith("B) ")
                        || selectedAnswer.startsWith("C) ")
                        || selectedAnswer.startsWith("D) ")) {

                    selectedAnswer = selectedAnswer.substring(3);
                }

                break;
            }
        }

        if (selectedAnswer == null) {
            showPopup("Select an answer", PURPLE_DARK,
                    "Please select an answer first.");
            return;
        }

        Question question = questions[currentQuestion];

        // Convert the selected MCQ option into its letter
        if (question instanceof MCQQuestion) {

            for (int i = 0; i < 4; i++) {

                if (answerButtons[i].isSelected()) {
                    selectedAnswer = String.valueOf((char) ('A' + i));
                    break;
                }
            }
        }

        // Check the answer using the Question method (polymorphism)
        if (question.checkAnswer(selectedAnswer)) {

            score++;

            String explanation = question.getExplanation();
            if (explanation == null || explanation.trim().isEmpty()) {
                explanation = "Well done!";
            }
            showPopup("Correct!", GREEN, explanation);

        } else {

            wrongQuestions.append("Q").append(currentQuestion + 1)
                    .append(" - ")
                    .append(question.getQuestionText())
                    .append("; ");

            showPopup("Incorrect", RED,
                    "Correct answer: " + question.getCorrectAnswer()
                    + "\n\nExplanation: " + question.getExplanation());
        }

        // Move to the next question or finish
        if (currentQuestion < questions.length - 1) {

            currentQuestion++;
            displayQuestion();

        } else {

            finishQuiz();
        }
    }

    // Creates and displays the final quiz result
    private void finishQuiz() {

        String wrongAnswers = wrongQuestions.toString();

        quizAttempt = new QuizAttempt(
                username,
                score,
                questions.length,
                LocalDate.now().toString(),
                wrongAnswers
        );

        if (dataManager != null) {
            try {
                dataManager.addAttempt(quizAttempt);
                dataManager.saveAttempts();

            } catch (InvalidInputException ex) {
                showPopup("Could not save", RED,
                        "Could not save quiz result: " + ex.getMessage());
            }
        }

        showPopup("Quiz completed!", PURPLE_DARK,
                "Score: " + score + " / " + questions.length
                + "\nPercentage: "
                + String.format("%.1f", quizAttempt.getPercentage())
                + "%");

        // Disable the quiz after completion
        nextButton.setEnabled(false);

        for (int i = 0; i < 4; i++) {
            answerButtons[i].setEnabled(false);
        }
    }

    // Gets an explanation from the AI Tutor
    private void askAITutor() {

        Question question = questions[currentQuestion];

        String prompt = "Explain the following question "
                + "in simple words for a beginner student. "
                + "Do not just give the answer. "
                + "Help the student understand the concept.\n\n"
                + "Question: " + question.getQuestionText();

        try {

            String explanation = AIHelper.ask(prompt);

            // Save every AI answer shown to the user in ai_log.txt
            if (dataManager != null) {
                dataManager.logAI(explanation);
            }

            showPopup("AI Tutor", PURPLE_DARK, explanation);

        } catch (AIServiceException e) {

            showPopup("AI Tutor unavailable", RED,
                    "AI Tutor is unavailable: " + e.getMessage());
        }
    }

    // Returns the completed quiz attempt
    public QuizAttempt getQuizAttempt() {
        return quizAttempt;
    }

    // ================= Inner classes for the rounded look =================

    // A thin rounded progress bar (value from 0.0 to 1.0)
    private static class ProgressLine extends JPanel {

        private double value = 0;

        ProgressLine() {
            setOpaque(false);
        }

        void setValue(double value) {
            this.value = value;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(TRACK);
            g2.fillRoundRect(0, 0, w, h, h, h);
            int filled = Math.max(h, (int) (w * value));
            g2.setPaint(new GradientPaint(0, 0, PURPLE_LIGHT, filled, 0, PURPLE_DARK));
            g2.fillRoundRect(0, 0, filled, h, h, h);
            g2.dispose();
        }
    }

    // A small gradient dot for the brand badge
    private static class Dot extends JComponent {
        Dot() {
            setPreferredSize(new Dimension(14, 14));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, PURPLE_LIGHT, 14, 14, PURPLE));
            g2.fill(new Ellipse2D.Float(0, 0, 13, 13));
            g2.dispose();
        }
    }

    // The round radio circle: grey ring when empty, purple ring and dot when selected
    private static class RadioIcon implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean on = c instanceof AbstractButton && ((AbstractButton) c).isSelected();
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(on ? PURPLE_DARK : RING);
            g2.draw(new Ellipse2D.Float(x + 1, y + 1, 20, 20));
            if (on) {
                g2.setColor(PURPLE_DARK);
                g2.fill(new Ellipse2D.Float(x + 6, y + 6, 10, 10));
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 22;
        }

        @Override
        public int getIconHeight() {
            return 22;
        }
    }

    // The small "Selected" pill with a tick, drawn by hand
    private static class SelectedBadge extends JComponent {
        SelectedBadge() {
            setPreferredSize(new Dimension(98, 28));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0xE4D8F7));
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1,
                    getHeight(), getHeight()));
            g2.setColor(PURPLE_DARK);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Line2D.Float(14, 14, 18, 18));
            g2.draw(new Line2D.Float(18, 18, 24, 10));
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.drawString("Selected", 31, 18);
            g2.dispose();
        }
    }

    // One answer row: white with a thin border, or lilac with a purple border when selected.
    // Clicking anywhere on the row selects its radio button.
    private static class OptionRow extends JPanel {

        private final JRadioButton radio;
        private final SelectedBadge badge = new SelectedBadge();

        OptionRow(JRadioButton radio) {
            this.radio = radio;
            setOpaque(false);
            setLayout(new BorderLayout(12, 0));
            setBorder(new EmptyBorder(15, 20, 15, 20));
            add(radio, BorderLayout.CENTER);
            add(badge, BorderLayout.EAST);
            badge.setVisible(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (OptionRow.this.radio.isEnabled()) {
                        OptionRow.this.radio.setSelected(true);
                    }
                }
            });
        }

        void update() {
            badge.setVisible(radio.isSelected());
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean on = radio.isSelected();
            RoundRectangle2D shape = new RoundRectangle2D.Float(1, 1,
                    getWidth() - 3, getHeight() - 3, 26, 26);
            g2.setColor(on ? SELECTED_BG : Color.WHITE);
            g2.fill(shape);
            g2.setColor(on ? PURPLE_DARK : BORDER);
            g2.setStroke(new BasicStroke(on ? 2f : 1.2f));
            g2.draw(shape);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // A panel with a rounded, filled background, a soft purple shadow and a thin border
    private static class RoundedPanel extends JPanel {

        private final Color fill;
        private final int radius;

        RoundedPanel(Color fill, int radius) {
            this.fill = fill;
            this.radius = radius;
            setOpaque(false);              // we paint the background ourselves
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 1;
            int h = getHeight() - 1;

            // Soft shadow: a few faint layers, slightly lower than the card
            for (int i = 6; i >= 1; i--) {
                g2.setColor(new Color(0x5B3FA0));
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.014f));
                g2.fill(new RoundRectangle2D.Float(-i, 4 - i + 2, w + 2 * i, h + 2 * i, radius * 2, radius * 2));
            }
            g2.setComposite(AlphaComposite.SrcOver);

            RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, w, h, radius * 2, radius * 2);
            g2.setColor(fill);
            g2.fill(shape);
            g2.setColor(BORDER);
            g2.draw(shape);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // A pill-shaped button: purple gradient (primary) or white with a purple edge (secondary)
    private static class PillButton extends JButton {

        private final boolean primary;

        PillButton(String text, boolean primary) {
            super(text);
            this.primary = primary;
            setUI(new BasicButtonUI());    // plain look, so our colours always show
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setForeground(primary ? Color.WHITE : PURPLE_DARK);
            setFont(new Font("Arial", Font.BOLD, 15));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(190, 44));
        }

        @Override
        public void setEnabled(boolean enabled) {
            super.setEnabled(enabled);
            setForeground(enabled ? (primary ? Color.WHITE : PURPLE_DARK) : GREY);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 1;
            int h = getHeight() - 1;
            boolean hover = isEnabled() && getModel().isRollover();

            if (primary) {
                if (!isEnabled()) {
                    g2.setColor(new Color(0xD9D3E6));
                } else {
                    Color a = hover ? PURPLE_LIGHT.brighter() : PURPLE_LIGHT;
                    Color b = hover ? PURPLE.brighter() : PURPLE;
                    if (getModel().isPressed()) {
                        a = PURPLE_LIGHT.darker();
                        b = PURPLE.darker();
                    }
                    g2.setPaint(new GradientPaint(0, 0, a, w, 0, b));
                }
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
            } else {
                g2.setColor(hover ? LILAC : Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
                g2.setColor(isEnabled() ? PURPLE : new Color(0xD9D3E6));
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new RoundRectangle2D.Float(0.75f, 0.75f, w - 1.5f, h - 1.5f, h, h));
            }
            g2.dispose();
            super.paintComponent(g);       // draws the text on top
        }
    }
}
