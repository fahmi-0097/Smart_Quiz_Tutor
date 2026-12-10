package smartquiztutor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.geom.*;

// Educator dashboard: pill tabs (Add Question, View Scores, Generate Report)
// inside one white rounded card, with Logout at the bottom.
public class EducatorPanel extends JPanel {

    // ----- Colours and sizes (change the look here) -----
    private static final Color BG_TOP        = new Color(0xFAF8FD);
    private static final Color BG_BOTTOM     = new Color(0xEFE8FA);
    private static final Color WAVE          = new Color(0xE4D8F7);
    private static final Color WAVE_2        = new Color(0xD8C5F5);
    private static final Color NAVY          = new Color(0x1B1640);
    private static final Color PURPLE_DARK   = new Color(0x7C4DDB);
    private static final Color PURPLE        = new Color(0x8A4FE3);
    private static final Color PURPLE_LIGHT  = new Color(0xA46CF2);
    private static final Color GREY          = new Color(0x6B6880);
    private static final Color LILAC         = new Color(0xF6E3FF);
    private static final Color CARD_BORDER   = new Color(0xE6E1F0);
    private static final Color FIELD_BORDER  = new Color(0xCFC5E3);
    private static final Color REPORT_BG     = new Color(0xF7F3FC);
    private static final Color REPORT_CARD   = new Color(0xFFFFFF);
    private static final Color REPORT_RULE   = new Color(0xE8E1F5);
    private static final Color RED           = new Color(0xD64545);
    private static final Color GREEN         = new Color(0x2E9B5F);
    private static final int COLUMN_WIDTH    = 1040;

    private final DataManager dm;
    private final MainAppGUI app;

    // Tabs: one card layout, with a pill button for each tab
    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);
    private final PillButton[] tabButtons = new PillButton[4];

    // ----- Add Question tab -----
    private final JComboBox<String> typeBox =
            new JComboBox<>(new String[]{"Multiple Choice", "True/False"});
    private final JTextField questionField = new JTextField(30);
    private final JLabel optionALabel = textLabel("Option A", Font.BOLD, 13, NAVY);
    private final JLabel optionBLabel = textLabel("Option B", Font.BOLD, 13, NAVY);
    private final JLabel optionCLabel = textLabel("Option C", Font.BOLD, 13, NAVY);
    private final JLabel optionDLabel = textLabel("Option D", Font.BOLD, 13, NAVY);
    private final JTextField optionAField = new JTextField(30);
    private final JTextField optionBField = new JTextField(30);
    private final JTextField optionCField = new JTextField(30);
    private final JTextField optionDField = new JTextField(30);
    private final JPanel optionsGrid = new JPanel(new GridLayout(2, 2, 18, 16));
    // The soft lilac rounded container that holds Options A-D (no shadow)
    private final RoundedPanel optionsBox = new RoundedPanel(REPORT_BG, 18, false, CARD_BORDER);
    private final JComboBox<String> correctBox = new JComboBox<>(new String[]{"A", "B", "C", "D"});
    private final JTextField explanationField = new JTextField(30);
    private final JLabel messageLabel = new JLabel(" ");

    // ----- View Scores and Report tabs -----
    private final JPanel scoreList = plainColumn();
    private final JPanel reportContent = plainColumn();
    private String rawReportText = "";

    // ----- Manage Questions tab (search and delete) -----
    private final JPanel questionList = plainColumn();
    private final JTextField searchField = new JTextField(30);
    private final JLabel countLabel = textLabel(" ", Font.PLAIN, 13, GREY);
    private final JLabel manageMessage = new JLabel(" ");

    public EducatorPanel(DataManager dm, MainAppGUI app, Educator educator) {
        this.dm = dm;
        this.app = app;

        setLayout(new BorderLayout());
        setOpaque(true);

        // The centred column (always COLUMN_WIDTH wide)
        JPanel column = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                return new Dimension(COLUMN_WIDTH, d.height);
            }
        };
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setOpaque(false);

        // ----- Header: tag, welcome and department on the left, brand badge on the right -----
        RoundedPanel tag = new RoundedPanel(LILAC, 13);
        tag.setLayout(new BorderLayout());
        tag.setBorder(new EmptyBorder(6, 14, 6, 14));
        tag.add(textLabel(educator.getDashboardTitle().toUpperCase(), Font.BOLD, 12, PURPLE_DARK),
                BorderLayout.CENTER);

        // The tag sits in a left-aligned row so it always keeps its full width
        JPanel tagRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tagRow.setOpaque(false);
        tagRow.add(tag);

        String dept = educator.getDepartment();
        if (dept == null || dept.equalsIgnoreCase("Computer Science Educator")) {
            dept = "Computer Science";
        }

        JPanel greeting = plainColumn();
        greeting.add(fit(tagRow));
        greeting.add(Box.createVerticalStrut(12));
        greeting.add(left(textLabel("Welcome, " + educator.getName(), Font.BOLD, 32, NAVY)));
        greeting.add(Box.createVerticalStrut(4));
        greeting.add(left(textLabel(dept, Font.PLAIN, 15, GREY)));

        RoundedPanel badge = new RoundedPanel(Color.WHITE, 18);
        badge.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        badge.setBorder(new EmptyBorder(10, 16, 10, 18));
        badge.add(new Dot());
        badge.add(textLabel("Smart Quiz & Study Tutor", Font.BOLD, 14, NAVY));

        JPanel header = new JPanel(new GridBagLayout());
        header.setOpaque(false);
        GridBagConstraints hc = new GridBagConstraints();
        hc.gridx = 0;
        hc.gridy = 0;
        hc.weightx = 1;
        hc.anchor = GridBagConstraints.NORTHWEST;
        header.add(greeting, hc);
        hc.gridx = 1;
        hc.weightx = 0;
        hc.anchor = GridBagConstraints.NORTHEAST;
        header.add(badge, hc);

        // ----- Pill tab bar -----
        String[] names = {"+ Add Question", "View Scores", "Generate Report", "Manage Questions"};
        JPanel tabBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tabBar.setOpaque(false);
        for (int i = 0; i < names.length; i++) {
            final int index = i;
            tabButtons[i] = new PillButton(names[i], PillButton.Style.SECONDARY);
            tabButtons[i].setPreferredSize(new Dimension(190, 44));
            tabButtons[i].addActionListener(e -> showTab(index));
            tabBar.add(tabButtons[i]);
        }

        // ----- The white card holding the active tab -----
        cardPanel.setOpaque(false);
        cardPanel.add(buildAddQuestionTab(), "add");
        cardPanel.add(buildScoresTab(), "scores");
        cardPanel.add(buildReportTab(), "report");
        cardPanel.add(buildManageTab(), "manage");

        RoundedPanel card = new RoundedPanel(Color.WHITE, 24);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(28, 32, 28, 32));
        card.add(cardPanel, BorderLayout.CENTER);

        // ----- Bottom: logout -----
        PillButton logoutButton = new PillButton("Logout", PillButton.Style.DANGER);
        logoutButton.setPreferredSize(new Dimension(160, 44));
        logoutButton.addActionListener(e -> {
            dm.saveAll();                    // save, then back to the login screen
            app.showLogin();
        });

        column.add(fit(header));
        column.add(Box.createVerticalStrut(30));
        column.add(fit(tabBar));
        column.add(Box.createVerticalStrut(18));
        column.add(left(card));
        column.add(Box.createVerticalStrut(22));
        column.add(centred(logoutButton));

        JPanel page = new JPanel(new GridBagLayout());
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(32, 40, 32, 40));
        page.add(column);

        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        add(scroll, BorderLayout.CENTER);

        showTab(0);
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
        back.moveTo(0, h * 0.80);
        back.curveTo(w * 0.35, h * 0.72, w * 0.65, h * 0.98, w, h * 0.82);
        back.lineTo(w, h);
        back.lineTo(0, h);
        back.closePath();
        g2.setColor(WAVE_2);
        g2.fill(back);

        Path2D front = new Path2D.Double();
        front.moveTo(0, h * 0.88);
        front.curveTo(w * 0.30, h * 0.84, w * 0.60, h * 1.02, w, h * 0.92);
        front.lineTo(w, h);
        front.lineTo(0, h);
        front.closePath();
        g2.setColor(WAVE);
        g2.fill(front);
        g2.dispose();
    }

    // Shows one tab and highlights its pill. Opening Scores refreshes the list.
    private void showTab(int index) {
        String[] keys = {"add", "scores", "report", "manage"};
        cards.show(cardPanel, keys[index]);
        for (int i = 0; i < tabButtons.length; i++) {
            tabButtons[i].setStyle(i == index ? PillButton.Style.PRIMARY : PillButton.Style.SECONDARY);
        }
        if (index == 1) {
            refreshScores();
        }
        if (index == 3) {
            refreshQuestions();     // always show the latest question list
        }
    }

    // ================= CUSTOM POP-UP MESSAGE =================
    private void showPopup(String heading, Color headingColor, boolean successIcon, String body) {
        if (body == null || body.trim().isEmpty()) {
            body = " ";
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Smart Quiz",
                Dialog.ModalityType.APPLICATION_MODAL);

        JLabel titleLabel = new JLabel("Smart Quiz");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(NAVY);

        JPanel badge = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int size = Math.min(getWidth(), getHeight()) - 2;
                g2.setColor(successIcon ? PURPLE : RED);
                g2.fill(new Ellipse2D.Float(1, 1, size, size));

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                if (successIcon) {
                    g2.draw(new Line2D.Float(size * 0.28f, size * 0.52f, size * 0.45f, size * 0.68f));
                    g2.draw(new Line2D.Float(size * 0.45f, size * 0.68f, size * 0.74f, size * 0.34f));
                } else {
                    g2.draw(new Line2D.Float(size * 0.35f, size * 0.35f, size * 0.65f, size * 0.65f));
                    g2.draw(new Line2D.Float(size * 0.65f, size * 0.35f, size * 0.35f, size * 0.65f));
                }
                g2.dispose();
            }
        };
        badge.setOpaque(false);
        badge.setPreferredSize(new Dimension(42, 42));

        JLabel headingLabel = new JLabel(heading);
        headingLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headingLabel.setForeground(headingColor);

        JLabel bodyLabel = new JLabel(escapeHtml(body));
        bodyLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        bodyLabel.setForeground(GREY);

        JPanel textStack = new JPanel();
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.setOpaque(false);
        headingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        bodyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        textStack.add(headingLabel);
        textStack.add(Box.createVerticalStrut(4));
        textStack.add(bodyLabel);

        JPanel messageRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        messageRow.setOpaque(false);
        messageRow.add(badge);
        messageRow.add(textStack);

        PillButton okButton = new PillButton("OK", PillButton.Style.PRIMARY);
        okButton.setPreferredSize(new Dimension(78, 34));
        okButton.setFont(new Font("Arial", Font.BOLD, 13));
        okButton.addActionListener(e -> dialog.dispose());

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(okButton);

        RoundedPanel popupCard = new RoundedPanel(Color.WHITE, 20);
        popupCard.setLayout(new BorderLayout(0, 18));
        popupCard.setBorder(new EmptyBorder(20, 24, 20, 24));
        popupCard.add(titleLabel, BorderLayout.NORTH);
        popupCard.add(messageRow, BorderLayout.CENTER);
        popupCard.add(buttonRow, BorderLayout.SOUTH);

        JPanel backdrop = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, BG_TOP, 0, getHeight(), BG_BOTTOM));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        backdrop.setOpaque(true);
        backdrop.setBorder(new EmptyBorder(14, 16, 14, 16));
        backdrop.add(popupCard, BorderLayout.CENTER);

        dialog.setContentPane(backdrop);
        dialog.getRootPane().setDefaultButton(okButton);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(330, 195));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private static String escapeHtml(String s) {
        return "<html>" + s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\n", "<br>") + "</html>";
    }

    // ================= TAB 1: ADD QUESTION =================

    private JPanel buildAddQuestionTab() {
        JTextField[] fields = {questionField, optionAField, optionBField,
                optionCField, optionDField, explanationField};
        for (JTextField f : fields) {
            styleField(f);
        }
        for (JComboBox<String> box : new JComboBox[]{typeBox, correctBox}) {
            box.setFont(new Font("Arial", Font.PLAIN, 14));
            box.setBackground(Color.WHITE);
            box.setForeground(NAVY);
            box.setPreferredSize(new Dimension(220, 40));
        }

        JPanel p = plainColumn();

        // Heading and subtitle
        p.add(left(textLabel("Create New Question", Font.BOLD, 22, NAVY)));
        p.add(Box.createVerticalStrut(4));
        p.add(left(textLabel("Add multiple-choice or true/false questions with answers and explanations.",
                Font.PLAIN, 14, GREY)));
        p.add(Box.createVerticalStrut(20));

        p.add(labelled("Question Type", typeBox));
        p.add(Box.createVerticalStrut(16));
        p.add(labelled("Question", inputBox(questionField)));
        p.add(Box.createVerticalStrut(16));

        // Options A-D: 2x2 grid inside a soft lilac rounded container
        optionsGrid.setOpaque(false);
        optionsGrid.add(labelledWithComponent(optionALabel, inputBox(optionAField)));
        optionsGrid.add(labelledWithComponent(optionBLabel, inputBox(optionBField)));
        optionsGrid.add(labelledWithComponent(optionCLabel, inputBox(optionCField)));
        optionsGrid.add(labelledWithComponent(optionDLabel, inputBox(optionDField)));

        optionsBox.setLayout(new BorderLayout());
        optionsBox.setBorder(new EmptyBorder(16, 18, 16, 18));
        optionsBox.add(optionsGrid, BorderLayout.CENTER);
        p.add(fit(optionsBox));
        p.add(Box.createVerticalStrut(16));

        p.add(labelled("Correct Answer", correctBox));
        p.add(Box.createVerticalStrut(16));
        p.add(labelled("Explanation", inputBox(explanationField)));
        p.add(Box.createVerticalStrut(22));

        PillButton addButton = new PillButton("+ Add Question", PillButton.Style.PRIMARY);
        addButton.setPreferredSize(new Dimension(190, 44));
        addButton.addActionListener(e -> addQuestion());
        p.add(hug(addButton));
        p.add(Box.createVerticalStrut(12));

        messageLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        p.add(left(messageLabel));

        // When the type changes: switch the answer choices and hide/show Options A-D
        typeBox.addActionListener(e -> updateType());
        updateType();
        return p;
    }

    // Multiple Choice: A/B/C/D and the lilac options box. True/False: options box hidden.
    private void updateType() {
        boolean mcq = typeBox.getSelectedIndex() == 0;
        optionsBox.setVisible(mcq);
        if (mcq) {
            correctBox.setModel(new DefaultComboBoxModel<>(new String[]{"A", "B", "C", "D"}));
        } else {
            correctBox.setModel(new DefaultComboBoxModel<>(new String[]{"True", "False"}));
        }
        Container parent = optionsBox.getParent();
        if (parent != null) {
            parent.revalidate();
            parent.repaint();
        }
    }

    // Reads the form, builds a question and gives it to DataManager.
    // DataManager throws InvalidInputException if something is wrong.
    private void addQuestion() {
        try {
            String text = questionField.getText().trim();
            String explanation = explanationField.getText().trim();
            String correct = (String) correctBox.getSelectedItem();

            Question q;
            if (typeBox.getSelectedIndex() == 0) {
                q = new MCQQuestion(text,
                        optionAField.getText().trim(), optionBField.getText().trim(),
                        optionCField.getText().trim(), optionDField.getText().trim(),
                        correct, explanation);
            } else {
                q = new TrueFalseQuestion(text, correct, explanation);
            }

            dm.addQuestion(q);        // may throw InvalidInputException
            dm.saveQuestions();       // save to questions.txt right away

            messageLabel.setForeground(GREEN);
            messageLabel.setText("Question added. Total questions: " + dm.getQuestionCount());
            clearForm();
            refreshQuestions();       // keep the Manage Questions list up to date
        } catch (InvalidInputException ex) {
            messageLabel.setForeground(RED);
            messageLabel.setText(ex.getMessage());   // show the error, no crash
        }
    }

    private void clearForm() {
        questionField.setText("");
        optionAField.setText("");
        optionBField.setText("");
        optionCField.setText("");
        optionDField.setText("");
        explanationField.setText("");
    }

    // ================= TAB 4: MANAGE QUESTIONS (search and delete) =================

    private JPanel buildManageTab() {
        JPanel p = plainColumn();
        p.add(left(textLabel("Manage Questions", Font.BOLD, 22, NAVY)));
        p.add(Box.createVerticalStrut(4));
        p.add(left(textLabel("Search the question bank and delete questions you no longer need.",
                Font.PLAIN, 14, GREY)));
        p.add(Box.createVerticalStrut(18));

        // Search box: the list updates while you type
        styleField(searchField);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshQuestions();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshQuestions();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshQuestions();
            }
        });
        p.add(labelled("Search", inputBox(searchField)));
        p.add(Box.createVerticalStrut(10));
        p.add(left(countLabel));
        p.add(Box.createVerticalStrut(10));

        JScrollPane scroll = new JScrollPane(questionList);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setPreferredSize(new Dimension(COLUMN_WIDTH, 300));
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(scroll);
        p.add(Box.createVerticalStrut(10));

        manageMessage.setFont(new Font("Arial", Font.PLAIN, 14));
        p.add(left(manageMessage));

        refreshQuestions();
        return p;
    }

    // Loops through all questions in DataManager and shows the ones that contain the search text
    // (same rule as DataManager.searchQuestion: not case sensitive).
    // Each row remembers its real position in the array, so Delete removes the right question.
    private void refreshQuestions() {
        String keyword = searchField.getText().trim().toLowerCase();
        questionList.removeAll();

        int shown = 0;
        for (int i = 0; i < dm.getQuestionCount(); i++) {
            Question q = dm.getQuestion(i);
            if (keyword.isEmpty() || q.getQuestionText().toLowerCase().contains(keyword)) {
                questionList.add(fit(questionRow(i, q)));
                questionList.add(Box.createVerticalStrut(10));
                shown++;
            }
        }

        if (shown == 0) {
            String text = (dm.getQuestionCount() == 0)
                    ? "No questions yet." : "No questions match your search.";
            questionList.add(left(textLabel(text, Font.PLAIN, 15, GREY)));
        }

        countLabel.setText("Showing " + shown + " of " + dm.getQuestionCount() + " questions");
        questionList.revalidate();
        questionList.repaint();
    }

    // One white row: type tag, question number and text, correct answer, and a Delete button
    private RoundedPanel questionRow(int index, Question q) {
        RoundedPanel row = new RoundedPanel(Color.WHITE, 18);
        row.setLayout(new BorderLayout(14, 0));
        row.setBorder(new EmptyBorder(12, 18, 12, 14));

        // Left: small lilac tag (MCQ or T/F)
        String type = q.getType().equals("MCQ") ? "MCQ" : "T/F";
        RoundedPanel tag = new RoundedPanel(LILAC, 12, false, CARD_BORDER);
        tag.setLayout(new BorderLayout());
        tag.setBorder(new EmptyBorder(4, 10, 4, 10));
        tag.add(textLabel(type, Font.BOLD, 12, PURPLE_DARK), BorderLayout.CENTER);
        JPanel tagWrap = new JPanel(new GridBagLayout());      // keeps the tag at its natural size
        tagWrap.setOpaque(false);
        tagWrap.add(tag);
        tagWrap.setPreferredSize(new Dimension(58, tagWrap.getPreferredSize().height));   // same width for MCQ and T/F

        // Middle: question number and text (shortened if long) + correct answer
        String text = q.getQuestionText();
        String shortText = (text.length() > 90) ? text.substring(0, 87) + "..." : text;
        JLabel title = textLabel((index + 1) + ".  " + shortText, Font.BOLD, 15, NAVY);
        title.setToolTipText(escapeHtml(text));                 // hover to read the full question
        JLabel answer = textLabel("Correct answer: " + q.getCorrectAnswer(), Font.PLAIN, 13, GREY);

        JPanel textStack = plainColumn();
        textStack.add(left(title));
        textStack.add(Box.createVerticalStrut(3));
        textStack.add(left(answer));

        // Right: Delete button
        PillButton deleteButton = new PillButton("Delete", PillButton.Style.DANGER);
        deleteButton.setPreferredSize(new Dimension(110, 38));
        deleteButton.setFont(new Font("Arial", Font.BOLD, 14));
        deleteButton.addActionListener(e -> deleteQuestionAt(index));
        JPanel buttonWrap = new JPanel(new GridBagLayout());
        buttonWrap.setOpaque(false);
        buttonWrap.add(deleteButton);

        row.add(tagWrap, BorderLayout.WEST);
        row.add(textStack, BorderLayout.CENTER);
        row.add(buttonWrap, BorderLayout.EAST);
        return row;
    }

    // Asks for confirmation, then deletes the question and saves questions.txt.
    // DataManager throws InvalidInputException if the position is not valid.
    private void deleteQuestionAt(int index) {
        // Students need at least one question to take a quiz
        if (dm.getQuestionCount() <= 1) {
            manageMessage.setForeground(RED);
            manageMessage.setText("At least one question must remain so students can take a quiz.");
            return;
        }

        Question q = dm.getQuestion(index);
        String text = (q == null) ? "" : q.getQuestionText();
        if (text.length() > 80) {
            text = text.substring(0, 77) + "...";
        }

        boolean sure = showConfirm("Delete this question?",
                "\"" + text + "\"\n\nThis cannot be undone.");
        if (!sure) {
            return;
        }

        try {
            dm.deleteQuestion(index);     // shifts the later questions one place to the left
            dm.saveQuestions();           // save to questions.txt right away
            manageMessage.setForeground(GREEN);
            manageMessage.setText("Question deleted. Total questions: " + dm.getQuestionCount());
        } catch (InvalidInputException ex) {
            manageMessage.setForeground(RED);
            manageMessage.setText(ex.getMessage());      // show the error, no crash
        }
        refreshQuestions();
    }

    // A styled Yes/No window (same look as showPopup). Returns true if the user clicked Delete.
    private boolean showConfirm(String heading, String body) {
        final boolean[] result = {false};

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Smart Quiz",
                Dialog.ModalityType.APPLICATION_MODAL);

        JLabel titleLabel = textLabel("Smart Quiz", Font.BOLD, 16, NAVY);
        JLabel headingLabel = textLabel(heading, Font.BOLD, 18, RED);

        String html = escapeHtml(body)
                .replace("<html>", "<html><div style='width:320px'>")
                .replace("</html>", "</div></html>");
        JLabel bodyLabel = new JLabel(html);
        bodyLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        bodyLabel.setForeground(GREY);

        JPanel textStack = plainColumn();
        textStack.add(left(headingLabel));
        textStack.add(Box.createVerticalStrut(8));
        textStack.add(left(bodyLabel));

        PillButton cancelButton = new PillButton("Cancel", PillButton.Style.SECONDARY);
        cancelButton.setPreferredSize(new Dimension(110, 38));
        cancelButton.setFont(new Font("Arial", Font.BOLD, 14));
        cancelButton.addActionListener(e -> dialog.dispose());

        PillButton deleteButton = new PillButton("Delete", PillButton.Style.DANGER);
        deleteButton.setPreferredSize(new Dimension(110, 38));
        deleteButton.setFont(new Font("Arial", Font.BOLD, 14));
        deleteButton.addActionListener(e -> {
            result[0] = true;
            dialog.dispose();
        });

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(cancelButton);
        buttonRow.add(deleteButton);

        RoundedPanel popupCard = new RoundedPanel(Color.WHITE, 20);
        popupCard.setLayout(new BorderLayout(0, 16));
        popupCard.setBorder(new EmptyBorder(20, 24, 20, 24));
        popupCard.add(titleLabel, BorderLayout.NORTH);
        popupCard.add(textStack, BorderLayout.CENTER);
        popupCard.add(buttonRow, BorderLayout.SOUTH);

        JPanel backdrop = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, BG_TOP, 0, getHeight(), BG_BOTTOM));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        backdrop.setOpaque(true);
        backdrop.setBorder(new EmptyBorder(14, 16, 14, 16));
        backdrop.add(popupCard, BorderLayout.CENTER);

        dialog.setContentPane(backdrop);
        dialog.getRootPane().setDefaultButton(cancelButton);   // Enter = Cancel (the safe choice)
        dialog.setResizable(false);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);                               // waits here until a button is clicked
        return result[0];
    }

    // ================= TAB 2: VIEW SCORES =================

    private JPanel buildScoresTab() {
        JPanel p = plainColumn();
        p.add(left(textLabel("Student Scores", Font.BOLD, 22, NAVY)));
        p.add(Box.createVerticalStrut(4));
        p.add(left(textLabel("View recent student quiz attempts and performance results.",
                Font.PLAIN, 14, GREY)));
        p.add(Box.createVerticalStrut(18));

        // Column titles, lined up with the score rows below
        JPanel header = new JPanel(new GridLayout(1, 4, 12, 0));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 22, 0, 22));
        header.add(textLabel("Student", Font.BOLD, 13, GREY));
        header.add(textLabel("Date", Font.BOLD, 13, GREY));
        header.add(textLabel("Score", Font.BOLD, 13, GREY));
        header.add(textLabel("Percentage", Font.BOLD, 13, GREY));
        p.add(fit(header));
        p.add(Box.createVerticalStrut(10));

        JScrollPane scroll = new JScrollPane(scoreList);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setPreferredSize(new Dimension(COLUMN_WIDTH, 280));
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(scroll);
        p.add(Box.createVerticalStrut(18));

        PillButton refreshButton = new PillButton("Refresh", PillButton.Style.SECONDARY);
        refreshButton.setPreferredSize(new Dimension(170, 42));
        refreshButton.addActionListener(e -> refreshScores());
        p.add(centred(refreshButton));

        refreshScores();
        return p;
    }

    // Loops through all attempts in DataManager and shows them as rows (no avatars)
    private void refreshScores() {
        scoreList.removeAll();
        if (dm.getAttemptCount() == 0) {
            scoreList.add(left(textLabel("No quiz attempts yet.", Font.PLAIN, 15, GREY)));
        } else {
            for (int i = 0; i < dm.getAttemptCount(); i++) {
                QuizAttempt a = dm.getAttempt(i);
                User u = dm.findUser(a.getUsername());
                String name = (u == null) ? a.getUsername()
                        : a.getUsername() + " - " + u.getName();
                scoreList.add(fit(scoreRow(name, a.getDate(),
                        a.getScore() + "/" + a.getTotalQuestions(), a.getPercentage())));
                scoreList.add(Box.createVerticalStrut(10));
            }
        }
        scoreList.revalidate();
        scoreList.repaint();
    }

    // One white row: student, date, score and percentage (green at 50% or more, red below)
    private RoundedPanel scoreRow(String student, String date, String score, double pct) {
        RoundedPanel row = new RoundedPanel(Color.WHITE, 18);
        row.setLayout(new GridLayout(1, 4, 12, 0));
        row.setBorder(new EmptyBorder(14, 22, 14, 22));
        row.add(textLabel(student, Font.PLAIN, 15, NAVY));
        row.add(textLabel(date, Font.PLAIN, 15, NAVY));
        row.add(textLabel(score, Font.PLAIN, 15, NAVY));
        row.add(textLabel(String.format("%.1f%%", pct), Font.BOLD, 15, pct >= 50 ? GREEN : RED));
        return row;
    }

    // ================= TAB 3: GENERATE REPORT =================

    private JPanel buildReportTab() {
        JPanel p = plainColumn();
        p.add(left(textLabel("Generate Report", Font.BOLD, 22, NAVY)));
        p.add(Box.createVerticalStrut(4));
        p.add(left(textLabel("Generate and export student performance summaries and quiz statistics.",
                Font.PLAIN, 14, GREY)));
        p.add(Box.createVerticalStrut(18));

        reportContent.setBorder(new EmptyBorder(18, 22, 18, 22));
        renderReportPreview("");

        JPanel surface = new JPanel(new BorderLayout());
        surface.setBackground(REPORT_BG);
        surface.setBorder(new EmptyBorder(16, 18, 16, 18));

        JScrollPane scroll = new JScrollPane(reportContent);
        scroll.setBorder(BorderFactory.createLineBorder(CARD_BORDER, 1));
        scroll.getViewport().setBackground(REPORT_CARD);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        surface.add(scroll, BorderLayout.CENTER);

        surface.setPreferredSize(new Dimension(COLUMN_WIDTH, 310));
        surface.setMaximumSize(new Dimension(Integer.MAX_VALUE, 310));
        surface.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(surface);
        p.add(Box.createVerticalStrut(18));

        PillButton reportButton = new PillButton("Generate report.txt", PillButton.Style.PRIMARY);
        reportButton.setPreferredSize(new Dimension(240, 44));
        reportButton.addActionListener(e -> {
            try {
                rawReportText = dm.generateReport();
                renderReportPreview(rawReportText);
                showPopup("Success!", NAVY, true, "report.txt was created successfully.");
            } catch (InvalidInputException ex) {
                showPopup("Error", RED, false, ex.getMessage());
            }
        });
        p.add(centred(reportButton));
        return p;
    }

    // Formats the generated report text into clean, legible UI rows and summary lines
    private void renderReportPreview(String text) {
        reportContent.removeAll();
        reportContent.setBackground(REPORT_CARD);

        if (text == null || text.trim().isEmpty()) {
            JLabel placeholder = textLabel(
                    "Click \"Generate report.txt\" to generate and preview the report.",
                    Font.PLAIN, 14, GREY);
            reportContent.add(left(placeholder));
            reportContent.revalidate();
            reportContent.repaint();
            return;
        }

        String[] lines = text.split("\\R");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty() || line.matches("[-=]+")) {
                continue;
            }

            if (i == 0 || line.equalsIgnoreCase("CLASS PERFORMANCE REPORT")) {
                reportContent.add(left(textLabel(line.toUpperCase(), Font.BOLD, 16, NAVY)));
                reportContent.add(Box.createVerticalStrut(4));
            } else if (line.toLowerCase().startsWith("date:")) {
                reportContent.add(left(textLabel(line, Font.PLAIN, 14, GREY)));
                reportContent.add(Box.createVerticalStrut(12));
                reportContent.add(fit(divider()));
                reportContent.add(Box.createVerticalStrut(10));
            } else if (line.toLowerCase().startsWith("total ")) {
                if (reportContent.getComponentCount() > 0
                        && !(reportContent.getComponent(reportContent.getComponentCount() - 1) instanceof JSeparator)) {
                    reportContent.add(Box.createVerticalStrut(8));
                    reportContent.add(fit(divider()));
                    reportContent.add(Box.createVerticalStrut(12));
                }
                reportContent.add(left(textLabel(line, Font.PLAIN, 14, NAVY)));
                reportContent.add(Box.createVerticalStrut(6));
            } else {
                JLabel rowLabel = new JLabel(escapeHtml(line));
                rowLabel.setFont(new Font("Arial", Font.PLAIN, 14));
                rowLabel.setForeground(NAVY);
                reportContent.add(left(rowLabel));
                reportContent.add(Box.createVerticalStrut(8));
            }
        }

        reportContent.revalidate();
        reportContent.repaint();
    }

    private static JComponent divider() {
        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setForeground(REPORT_RULE);
        sep.setBackground(REPORT_RULE);
        return sep;
    }

    // ----- Small helper methods for building the screen -----

    // A label above a field, stretched to the width of its column
    private JPanel labelled(String text, JComponent field) {
        return labelledWithComponent(textLabel(text, Font.BOLD, 13, NAVY), field);
    }

    private JPanel labelledWithComponent(JLabel label, JComponent field) {
        JPanel p = plainColumn();
        p.add(left(label));
        p.add(Box.createVerticalStrut(6));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (field instanceof JComboBox) {
            field.setMaximumSize(field.getPreferredSize());          // dropdowns keep their size
        } else {
            field.setMaximumSize(new Dimension(Integer.MAX_VALUE, field.getPreferredSize().height));
        }
        p.add(field);
        return p;
    }

    // Puts a text field inside a white rounded box with a crisp lilac border
    private static JComponent inputBox(JTextField field) {
        RoundedPanel box = new RoundedPanel(Color.WHITE, 12, false, FIELD_BORDER);
        box.setLayout(new BorderLayout());
        box.setBorder(new EmptyBorder(3, 4, 3, 4));
        box.add(field, BorderLayout.CENTER);
        return box;
    }

    private static void styleField(JTextField f) {
        f.setFont(new Font("Arial", Font.PLAIN, 15));
        f.setForeground(NAVY);
        f.setBackground(Color.WHITE);
        f.setPreferredSize(new Dimension(300, 36));
        f.setBorder(new EmptyBorder(7, 10, 7, 10));   // the rounded border comes from inputBox()
    }

    // A transparent vertical stack
    private static JPanel plainColumn() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        return p;
    }

    // Aligns a component to the left inside the column
    private static JComponent left(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    // Full width, natural height (so rows don't stretch tall)
    private static JComponent fit(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    // Natural size, aligned to the left (for buttons and tags)
    private static JComponent hug(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(c.getPreferredSize());
        return c;
    }

    // Centred across the column
    private static JComponent centred(JComponent c) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        row.setOpaque(false);
        row.add(c);
        return fit(row);
    }

    private static JLabel textLabel(String text, int style, int size, Color colour) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", style, size));
        l.setForeground(colour);
        return l;
    }

    // ================= Inner classes =================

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

    // A panel with a rounded, filled background, an optional soft purple shadow and a thin border
    private static class RoundedPanel extends JPanel {

        private final Color fill;
        private final int radius;
        private final boolean shadow;
        private final Color border;

        // Normal card: with shadow and the standard border colour
        RoundedPanel(Color fill, int radius) {
            this(fill, radius, true, CARD_BORDER);
        }

        // Custom card: choose the shadow and the border colour
        RoundedPanel(Color fill, int radius, boolean shadow, Color border) {
            this.fill = fill;
            this.radius = radius;
            this.shadow = shadow;
            this.border = border;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 1;
            int h = getHeight() - 1;

            // Soft shadow: a few faint layers, slightly lower than the card
            if (shadow) {
                for (int i = 6; i >= 1; i--) {
                    g2.setColor(new Color(0x5B3FA0));
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.014f));
                    g2.fill(new RoundRectangle2D.Float(-i, 4 - i + 2, w + 2 * i, h + 2 * i, radius * 2, radius * 2));
                }
                g2.setComposite(AlphaComposite.SrcOver);
            }

            RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, w, h, radius * 2, radius * 2);
            g2.setColor(fill);
            g2.fill(shape);
            g2.setColor(border);
            g2.draw(shape);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // A pill button: gradient (primary), white with coloured edge (secondary), or red edge (logout)
    private static class PillButton extends JButton {

        enum Style { PRIMARY, SECONDARY, DANGER }

        private Style style;

        PillButton(String text, Style style) {
            super(text);
            this.style = style;
            setUI(new BasicButtonUI());    // plain look, so our colours always show
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setFont(new Font("Arial", Font.BOLD, 15));
            setForeground(textColour());
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(170, 46));
        }

        // Changes the look of the button (used by the tab bar)
        void setStyle(Style s) {
            this.style = s;
            setForeground(textColour());
            repaint();
        }

        private Color textColour() {
            if (style == Style.PRIMARY) {
                return Color.WHITE;
            }
            return style == Style.DANGER ? RED : PURPLE_DARK;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 1;
            int h = getHeight() - 1;
            boolean hover = getModel().isRollover();

            if (style == Style.PRIMARY) {
                Color a = hover ? PURPLE_LIGHT.brighter() : PURPLE_LIGHT;
                Color b = hover ? PURPLE.brighter() : PURPLE;
                if (getModel().isPressed()) {
                    a = PURPLE_LIGHT.darker();
                    b = PURPLE.darker();
                }
                g2.setPaint(new GradientPaint(0, 0, a, w, 0, b));
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
            } else {
                Color edge = style == Style.DANGER ? RED : PURPLE;
                g2.setColor(hover ? LILAC : Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
                g2.setColor(edge);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new RoundRectangle2D.Float(0.75f, 0.75f, w - 1.5f, h - 1.5f, h, h));
            }
            g2.dispose();
            super.paintComponent(g);       // draws the text on top
        }
    }
}