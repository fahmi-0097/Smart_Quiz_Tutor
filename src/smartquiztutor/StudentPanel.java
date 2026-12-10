package smartquiztutor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.*;

// Student dashboard: same look as the login screen. Header with greeting and brand,
// a lilac hero card and stats on the left, latest activity on the right, pill buttons along the bottom.
public class StudentPanel extends JPanel {

    // ----- Colours and sizes (change the look here) -----
    private static final Color BG_TOP       = new Color(0xFAF8FD);
    private static final Color BG_BOTTOM    = new Color(0xEFE8FA);
    private static final Color WAVE         = new Color(0xE4D8F7);
    private static final Color NAVY         = new Color(0x1B1640);  // main text
    private static final Color PURPLE_DARK  = new Color(0x7C4DDB);  // headings, accents
    private static final Color PURPLE       = new Color(0x8A4FE3);  // main buttons
    private static final Color PURPLE_LIGHT = new Color(0xA46CF2);
    private static final Color GREY         = new Color(0x6B6880);  // small text
    private static final Color LILAC        = new Color(0xF6E3FF);  // hero card and hover
    private static final Color CARD_BORDER  = new Color(0xEAE4F4);  // thin card border
    private static final Color RED          = new Color(0xC82828);  // logout
    private static final int COLUMN_WIDTH = 1040;                   // width of the centred column

    private DataManager dm;
    private Student student;
    private MainAppGUI app;

    public StudentPanel(DataManager dm, Student student, MainAppGUI app) {
        this.dm = dm;
        this.student = student;
        this.app = app;

        setLayout(new BorderLayout());
        setOpaque(true);
        buildContent();
    }

    // Builds (or rebuilds) everything on the screen.
    // It is called again after a quiz window closes, so the numbers stay up to date.
    private void buildContent() {
        removeAll();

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

        // ----- Header: tag + greeting on the left, brand badge on the right -----
        JPanel greeting = new JPanel();
        greeting.setLayout(new BoxLayout(greeting, BoxLayout.Y_AXIS));
        greeting.setOpaque(false);

        RoundedPanel tag = new RoundedPanel(LILAC, 13);
        tag.setLayout(new BorderLayout());
        tag.setBorder(new EmptyBorder(6, 14, 6, 14));
        tag.add(new JLabel(student.getDashboardTitle().toUpperCase()) {{
            setFont(new Font("Arial", Font.BOLD, 12));
            setForeground(PURPLE_DARK);
        }}, BorderLayout.CENTER);

        JLabel name = new JLabel("Hi, " + student.getName() + "!");
        name.setFont(new Font("Arial", Font.BOLD, 34));
        name.setForeground(NAVY);

        greeting.add(left(tag));
        greeting.add(Box.createVerticalStrut(10));
        greeting.add(left(name));

        RoundedPanel badge = new RoundedPanel(Color.WHITE, 18);
        badge.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        badge.setBorder(new EmptyBorder(10, 16, 10, 18));
        badge.add(new Dot());
        JLabel brand = new JLabel("Smart Quiz & Study Tutor");
        brand.setFont(new Font("Arial", Font.BOLD, 14));
        brand.setForeground(NAVY);
        badge.add(brand);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(greeting, BorderLayout.WEST);
        header.add(badge, BorderLayout.EAST);
        column.add(left(header));
        column.add(Box.createVerticalStrut(36));

        // ----- Body: hero and stats on the left, latest activity on the right -----
        JPanel leftCol = plainColumn();

        // Lilac card with the Start Quiz button and the open book
        RoundedPanel hero = new RoundedPanel(LILAC, 28);
        hero.setLayout(new BorderLayout());
        hero.setBorder(new EmptyBorder(30, 34, 30, 24));

        JPanel heroText = plainColumn();
        JLabel heroTitle = new JLabel("Ready for a quiz?");
        heroTitle.setFont(new Font("Arial", Font.BOLD, 28));
        heroTitle.setForeground(NAVY);

        JLabel heroDesc = new JLabel("<html><div style='width:300px'>"
                + "Test yourself and get AI help on tricky questions.</div></html>");
        heroDesc.setFont(new Font("Arial", Font.PLAIN, 15));
        heroDesc.setForeground(GREY);

        PillButton startButton = new PillButton("Start Quiz", PillButton.Style.PRIMARY);
        startButton.setPreferredSize(new Dimension(180, 48));
        startButton.setMaximumSize(new Dimension(180, 48));
        startButton.addActionListener(e -> startQuiz());

        heroText.add(left(heroTitle));
        heroText.add(Box.createVerticalStrut(8));
        heroText.add(left(heroDesc));
        heroText.add(Box.createVerticalStrut(24));
        heroText.add(left(startButton));

        hero.add(heroText, BorderLayout.CENTER);
        hero.add(new BookIcon(), BorderLayout.EAST);

        leftCol.add(left(hero));
        leftCol.add(Box.createVerticalStrut(20));

        // Two white stat cards side by side
        JPanel stats = new JPanel(new GridLayout(1, 2, 16, 0));
        stats.setOpaque(false);
        stats.add(statCard("Quizzes taken", String.valueOf(student.getQuizzesTaken())));
        stats.add(statCard("Average score",
                String.format("%.1f%%", student.getAverageScore())));
        leftCol.add(left(stats));

        // Right: latest activity (last 3 attempts, newest first)
        JPanel rightCol = plainColumn();
        JLabel activityTitle = new JLabel("Latest activity");
        activityTitle.setFont(new Font("Arial", Font.BOLD, 20));
        activityTitle.setForeground(PURPLE_DARK);
        rightCol.add(left(activityTitle));
        rightCol.add(Box.createVerticalStrut(16));

        QuizAttempt[] attempts = dm.getAttemptsForUser(student.getUserId());
        if (attempts.length == 0) {
            JLabel none = new JLabel("No quizzes yet");
            none.setFont(new Font("Arial", Font.PLAIN, 15));
            none.setForeground(GREY);
            rightCol.add(left(none));
        } else {
            int shown = 0;
            for (int i = attempts.length - 1; i >= 0 && shown < 3; i--) {
                rightCol.add(left(activityRow(attempts[i])));
                rightCol.add(Box.createVerticalStrut(12));
                shown++;
            }
        }

        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0;
        g.anchor = GridBagConstraints.NORTH;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;
        g.weightx = 0.6;
        g.insets = new Insets(0, 0, 0, 14);
        body.add(leftCol, g);
        g.gridx = 1;
        g.weightx = 0.4;
        g.insets = new Insets(0, 14, 0, 0);
        body.add(rightCol, g);

        column.add(left(body));

        // ----- Bottom bar: History, Mistakes, Logout as pill buttons -----
        column.add(Box.createVerticalStrut(32));
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 22, 0));
        nav.setOpaque(false);
        nav.setAlignmentX(Component.LEFT_ALIGNMENT);

        PillButton historyButton = new PillButton("History", PillButton.Style.SECONDARY);
        PillButton mistakesButton = new PillButton("Mistakes", PillButton.Style.SECONDARY);
        PillButton logoutButton = new PillButton("Logout", PillButton.Style.DANGER);

        historyButton.addActionListener(e -> showHistory());
        mistakesButton.addActionListener(e -> reviewMistakes());
        logoutButton.addActionListener(e -> {
            dm.saveAll();
            app.showLogin();
        });

        nav.add(historyButton);
        nav.add(mistakesButton);
        nav.add(logoutButton);
        column.add(left(nav));

        // ----- Put the column in the middle of the page (with scrolling if the window is small) -----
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
        revalidate();
        repaint();
    }

    // Soft lilac background with the same gentle wave as the login screen
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, BG_TOP, 0, h, BG_BOTTOM));
        g2.fillRect(0, 0, w, h);

        Path2D wave = new Path2D.Double();
        wave.moveTo(0, h * 0.84);
        wave.curveTo(w * 0.30, h * 0.78, w * 0.60, h * 1.00, w, h * 0.86);
        wave.lineTo(w, h);
        wave.lineTo(0, h);
        wave.closePath();
        g2.setColor(WAVE);
        g2.fill(wave);
        g2.dispose();
    }

    // ----- Small helper methods for building the screen -----

    // Aligns a component to the left inside the column
    private static JComponent left(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    // A transparent vertical stack
    private static JPanel plainColumn() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        return p;
    }

    // A white rounded card with a grey label and a big value
    private RoundedPanel statCard(String label, String value) {
        RoundedPanel card = new RoundedPanel(Color.WHITE, 22);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(22, 26, 22, 26));

        JLabel l = new JLabel(label);
        l.setFont(new Font("Arial", Font.BOLD, 13));
        l.setForeground(GREY);

        JLabel v = new JLabel(value);
        v.setFont(new Font("Arial", Font.BOLD, 36));
        v.setForeground(NAVY);

        card.add(left(l));
        card.add(Box.createVerticalStrut(6));
        card.add(left(v));
        return card;
    }

    // One row of "Latest activity": date on the left, score on the right
    private RoundedPanel activityRow(QuizAttempt a) {
        return listRow("Quiz on " + a.getDate(), a.getScore() + "/" + a.getTotalQuestions());
    }

    // A white rounded row with text on the left and bold text on the right
    private RoundedPanel listRow(String leftText, String rightText) {
        RoundedPanel row = new RoundedPanel(Color.WHITE, 18);
        row.setLayout(new BorderLayout());
        row.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel leftLabel = new JLabel(leftText);
        leftLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        leftLabel.setForeground(NAVY);

        JLabel rightLabel = new JLabel(rightText);
        rightLabel.setFont(new Font("Arial", Font.BOLD, 16));
        rightLabel.setForeground(PURPLE_DARK);

        row.add(leftLabel, BorderLayout.WEST);
        row.add(rightLabel, BorderLayout.EAST);
        return row;
    }

    // ================= STYLED POP-UP WINDOWS =================
    private void showDialog(String heading, Color headingColor, JComponent body) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Smart Quiz", Dialog.ModalityType.APPLICATION_MODAL);

        JLabel headingLabel = new JLabel(heading);
        headingLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headingLabel.setForeground(headingColor);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        int height = Math.min(body.getPreferredSize().height + 6, 320);
        int width = Math.max(440, body.getPreferredSize().width + 28);
        scroll.setPreferredSize(new Dimension(width, Math.max(height, 60)));

        PillButton okButton = new PillButton("OK", PillButton.Style.PRIMARY);
        okButton.setPreferredSize(new Dimension(140, 40));
        okButton.addActionListener(e -> dialog.dispose());

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonRow.setOpaque(false);
        buttonRow.add(okButton);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(BG_TOP);
        content.setBorder(new EmptyBorder(24, 30, 20, 30));
        content.add(headingLabel, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);
        content.add(buttonRow, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(okButton);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showMessage(String heading, String text) {
        JLabel label = new JLabel("<html><div style='width:340px'>"
                + escapeHtml(text).replace("\n", "<br>") + "</div></html>");
        label.setFont(new Font("Arial", Font.PLAIN, 15));
        label.setForeground(NAVY);

        RoundedPanel card = new RoundedPanel(Color.WHITE, 20);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.add(label, BorderLayout.CENTER);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(card, BorderLayout.NORTH);

        showDialog(heading, PURPLE_DARK, wrap);
    }

    private static String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // ----- Actions -----
    private void startQuiz() {
        int count = dm.getQuestionCount();

        if (count == 0) {
            showMessage("No questions", "There are no questions available yet.");
            return;
        }

        Question[] questions = new Question[count];
        for (int i = 0; i < count; i++) {
            questions[i] = dm.getQuestion(i);
        }

        JFrame quizFrame = new JFrame("Student Quiz");
        QuizPanel quizPanel = new QuizPanel(questions, student.getUserId(), dm);

        quizFrame.add(quizPanel);
        quizFrame.setSize(700, 560);
        quizFrame.setLocationRelativeTo(null);
        quizFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        quizFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                buildContent();
            }
        });

        quizFrame.setVisible(true);
    }

    private void showHistory() {
        QuizAttempt[] attempts = dm.getAttemptsForUser(student.getUserId());

        if (attempts == null || attempts.length == 0) {
            showMessage("Quiz History", "You have not completed any quizzes yet.");
            return;
        }

        JPanel list = plainColumn();
        for (int i = attempts.length - 1; i >= 0; i--) {
            QuizAttempt a = attempts[i];
            String result = a.getScore() + "/" + a.getTotalQuestions()
                    + "  \u00B7  " + String.format("%.1f%%", a.getPercentage());

            list.add(left(listRow("Quiz on " + a.getDate(), result)));
            list.add(Box.createVerticalStrut(10));
        }

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(list, BorderLayout.NORTH);

        showDialog("Quiz History", PURPLE_DARK, wrap);
    }

    private void reviewMistakes() {
        QuizAttempt[] attempts = dm.getAttemptsForUser(student.getUserId());

        JPanel list = plainColumn();
        int cards = 0;

        if (attempts != null) {
            for (int i = attempts.length - 1; i >= 0; i--) {
                String wrong = attempts[i].getWrongQuestions();

                if (wrong != null && !wrong.trim().isEmpty()) {
                    RoundedPanel card = new RoundedPanel(Color.WHITE, 18);
                    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
                    card.setBorder(new EmptyBorder(14, 18, 14, 18));

                    JLabel date = new JLabel("Quiz on " + attempts[i].getDate());
                    date.setFont(new Font("Arial", Font.BOLD, 15));
                    date.setForeground(PURPLE_DARK);
                    date.setAlignmentX(Component.LEFT_ALIGNMENT);
                    card.add(date);

                    String[] parts = wrong.split(";");
                    for (String part : parts) {
                        String q = part.trim();
                        if (!q.isEmpty()) {
                            JLabel line = new JLabel("<html><div style='width:340px'>\u2022 "
                                    + escapeHtml(q) + "</div></html>");
                            line.setFont(new Font("Arial", Font.PLAIN, 14));
                            line.setForeground(NAVY);
                            line.setAlignmentX(Component.LEFT_ALIGNMENT);
                            card.add(Box.createVerticalStrut(6));
                            card.add(line);
                        }
                    }

                    list.add(left(card));
                    list.add(Box.createVerticalStrut(10));
                    cards++;
                }
            }
        }

        if (cards == 0) {
            showMessage("Review Mistakes", "No mistakes recorded. Great work!");
            return;
        }

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(list, BorderLayout.NORTH);

        showDialog("Review Mistakes", PURPLE_DARK, wrap);
    }

    // ================= Inner classes =================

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

    private static class RoundedPanel extends JPanel {
        private final Color fill;
        private final int radius;

        RoundedPanel(Color fill, int radius) {
            this.fill = fill;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 1;
            int h = getHeight() - 1;

            for (int i = 6; i >= 1; i--) {
                g2.setColor(new Color(0x5B3FA0));
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.014f));
                g2.fill(new RoundRectangle2D.Float(-i, 4 - i + 2, w + 2 * i, h + 2 * i, radius * 2, radius * 2));
            }
            g2.setComposite(AlphaComposite.SrcOver);

            RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, w, h, radius * 2, radius * 2);
            g2.setColor(fill);
            g2.fill(shape);
            g2.setColor(CARD_BORDER);
            g2.draw(shape);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class PillButton extends JButton {
        enum Style { PRIMARY, SECONDARY, DANGER }

        private final Style style;

        PillButton(String text, Style style) {
            super(text);
            this.style = style;
            setUI(new BasicButtonUI());
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setForeground(textColour());
            setFont(new Font("Arial", Font.BOLD, 15));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(220, 48));
        }

        private Color textColour() {
            if (!isEnabled()) {
                return GREY;
            }
            switch (style) {
                case PRIMARY:   return Color.WHITE;
                case DANGER:    return RED;
                default:        return PURPLE_DARK;
            }
        }

        @Override
        public void setEnabled(boolean enabled) {
            super.setEnabled(enabled);
            setForeground(textColour());
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 1;
            int h = getHeight() - 1;
            boolean hover = isEnabled() && getModel().isRollover();

            if (style == Style.PRIMARY) {
                RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, w, h, h, h);
                Color a = hover ? PURPLE_LIGHT.brighter() : PURPLE_LIGHT;
                Color b = hover ? PURPLE.brighter() : PURPLE;
                if (getModel().isPressed()) {
                    a = PURPLE_LIGHT.darker();
                    b = PURPLE.darker();
                }
                g2.setPaint(new GradientPaint(0, 0, a, w, 0, b));
                g2.fill(shape);
            } else {
                Color edge = style == Style.DANGER ? RED : PURPLE;
                g2.setColor(hover ? LILAC : Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
                g2.setColor(edge);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new RoundRectangle2D.Float(0.75f, 0.75f, w - 1.5f, h - 1.5f, h, h));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class BookIcon extends JComponent {
        private static final Color PAGE = new Color(0xFFFFFF);
        private static final Color LINE = new Color(0xA98BDE);

        BookIcon() {
            setOpaque(false);
            setPreferredSize(new Dimension(240, 120));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            g2.setColor(LINE);
            g2.draw(new Line2D.Double(120, 4, 120, 16));
            g2.draw(new Line2D.Double(98, 12, 105, 20));
            g2.draw(new Line2D.Double(142, 12, 135, 20));

            Path2D left = new Path2D.Double();
            left.moveTo(118, 42);
            left.curveTo(88, 30, 48, 26, 14, 34);
            left.lineTo(14, 90);
            left.curveTo(48, 82, 88, 86, 118, 102);
            left.closePath();

            Path2D right = new Path2D.Double();
            right.moveTo(122, 42);
            right.curveTo(152, 30, 192, 26, 226, 34);
            right.lineTo(226, 90);
            right.curveTo(192, 82, 152, 86, 122, 102);
            right.closePath();

            g2.setColor(PAGE);
            g2.fill(left);
            g2.fill(right);
            g2.setColor(LINE);
            g2.draw(left);
            g2.draw(right);
            g2.draw(new Line2D.Double(120, 42, 120, 102));

            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 3; i++) {
                int y = 52 + i * 12;
                g2.draw(new Line2D.Double(30, y - 2, 100, y + 4));
                g2.draw(new Line2D.Double(140, y + 4, 210, y - 2));
            }
            g2.dispose();
        }
    }
}