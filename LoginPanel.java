package smartquiztutor;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.geom.*;

// Login screen: split layout, with the title and book drawing on the left
// and a white rounded card with the login form on the right.
public class LoginPanel extends JPanel {

    // ----- Colours -----
    private static final Color BG_TOP       = new Color(0xFAF8FD);
    private static final Color BG_BOTTOM    = new Color(0xEFE8FA);
    private static final Color WAVE         = new Color(0xE4D8F7);
    private static final Color NAVY         = new Color(0x1B1640);
    private static final Color PURPLE_DARK  = new Color(0x7C4DDB);
    private static final Color PURPLE       = new Color(0x8A4FE3);
    private static final Color PURPLE_LIGHT = new Color(0xA46CF2);
    private static final Color GREY         = new Color(0x6B6880);
    private static final Color LABEL        = new Color(0x3A3553);
    private static final Color ICON_BG      = new Color(0xEEE7FB);
    private static final Color ICON_FG      = new Color(0x8C84A6);
    private static final Color CARD_BORDER  = new Color(0xEAE4F4);
    private static final Color FIELD_BORDER = new Color(0xCFC6E2);
    private static final Color LILAC        = new Color(0xF6E3FF);
    private static final Color RED          = new Color(0xC82828);
    private static final Color GREEN        = new Color(0x008200);
    private static final Color DISABLED     = new Color(0xD9D3E6);

    private DataManager dm;
    private MainAppGUI app;

    private JTextField userIdField = new JTextField(18);
    private JPasswordField passwordField = new JPasswordField(18);
    private JLabel messageLabel = new JLabel(" ");

    public LoginPanel(DataManager dm, MainAppGUI app) {
        this.dm = dm;
        this.app = app;

        setLayout(new GridBagLayout());
        setOpaque(true);

        // ----- Left: title, subtitle and the open book -----
        JPanel hero = new JPanel();
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setOpaque(false);

        JLabel title1 = textLabel("Smart Quiz", Font.BOLD, 46, NAVY);
        JLabel title2 = textLabel("& Study Tutor", Font.BOLD, 46, PURPLE_DARK);
        JLabel subtitle = textLabel("Practise, learn and get AI explanations", Font.PLAIN, 18, GREY);

        hero.add(title1);
        hero.add(title2);
        hero.add(Box.createVerticalStrut(12));
        hero.add(subtitle);
        hero.add(Box.createVerticalStrut(48));
        hero.add(new BookIcon());

        // ----- Right: white card with the form -----
        RoundedPanel card = new RoundedPanel(Color.WHITE, 24);
        card.setFixedWidth(360);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(34, 34, 30, 34));

        JLabel welcome = textLabel("Welcome Back!", Font.BOLD, 28, NAVY);

        styleField(userIdField, "user");
        styleField(passwordField, "lock");

        PillButton loginButton = new PillButton("Login", true);
        PillButton registerButton = new PillButton("Register (new student)", false);

        messageLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        messageLabel.setForeground(RED);
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        c.gridy = 0; c.insets = new Insets(0, 0, 22, 0);
        card.add(welcome, c);
        c.gridy = 1; c.insets = new Insets(0, 0, 6, 0);
        card.add(fieldLabel("User ID"), c);
        c.gridy = 2; c.insets = new Insets(0, 0, 16, 0);
        card.add(userIdField, c);
        c.gridy = 3; c.insets = new Insets(0, 0, 6, 0);
        card.add(fieldLabel("Password"), c);
        c.gridy = 4; c.insets = new Insets(0, 0, 24, 0);
        card.add(passwordField, c);
        c.gridy = 5; c.insets = new Insets(0, 0, 12, 0);
        card.add(loginButton, c);
        c.gridy = 6; c.insets = new Insets(0, 0, 0, 0);
        card.add(registerButton, c);
        c.gridy = 7; c.insets = new Insets(14, 0, 0, 0);
        card.add(messageLabel, c);

        // ----- Lay out the two halves -----
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0;
        g.gridx = 0;
        g.weightx = 1;
        g.anchor = GridBagConstraints.CENTER;
        g.insets = new Insets(20, 60, 20, 20);
        add(hero, g);

        g.gridx = 1;
        g.weightx = 0;
        g.insets = new Insets(20, 20, 20, 70);
        add(card, g);

        // Click the button OR press Enter in the password box
        loginButton.addActionListener(e -> doLogin());
        passwordField.addActionListener(e -> doLogin());
        registerButton.addActionListener(e -> doRegister());
    }

    // Soft lilac background with a gentle wave along the bottom
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, BG_TOP, 0, h, BG_BOTTOM));
        g2.fillRect(0, 0, w, h);

        Path2D wave = new Path2D.Double();
        wave.moveTo(0, h * 0.78);
        wave.curveTo(w * 0.30, h * 0.70, w * 0.55, h * 0.97, w, h * 0.80);
        wave.lineTo(w, h);
        wave.lineTo(0, h);
        wave.closePath();
        g2.setColor(WAVE);
        g2.fill(wave);
        g2.dispose();
    }

    // ----- Actions (logic unchanged) -----

    // Asks DataManager to check the login. A wrong login throws InvalidInputException.
    private void doLogin() {
        try {
            String userId = userIdField.getText();
            String password = new String(passwordField.getPassword());
            User user = dm.login(userId, password);

            messageLabel.setText(" ");
            userIdField.setText("");
            passwordField.setText("");
            app.showDashboard(user);                 // open the right dashboard
        } catch (InvalidInputException ex) {
            messageLabel.setForeground(RED);
            messageLabel.setText(ex.getMessage());   // show the error, no crash
            passwordField.setText("");
        }
    }

    // Opens a small form and creates a new student account.
    // DataManager throws InvalidInputException for empty fields, "|", or a duplicate ID.
    private void doRegister() {
        JTextField idField = new JTextField(12);
        JTextField nameField = new JTextField(12);
        JPasswordField passField = new JPasswordField(12);

        JPanel form = new JPanel(new GridLayout(3, 2, 5, 5));
        form.add(new JLabel("User ID:"));
        form.add(idField);
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Password:"));
        form.add(passField);

        int result = JOptionPane.showConfirmDialog(this, form, "Register new student",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;                                  // the user pressed Cancel
        }

        try {
            dm.addUser(new Student(idField.getText().trim(), nameField.getText().trim()),
                    new String(passField.getPassword()));
            dm.saveUsers();                          // save to users.txt right away
            messageLabel.setForeground(GREEN);
            messageLabel.setText("Account created. You can log in now.");
        } catch (InvalidInputException ex) {
            messageLabel.setForeground(RED);
            messageLabel.setText(ex.getMessage());
        }
    }

    // ----- Small helpers for the look -----

    private static JLabel textLabel(String text, int style, int size, Color colour) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", style, size));
        l.setForeground(colour);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.BOLD, 13));
        l.setForeground(LABEL);
        return l;
    }

    private static void styleField(JTextField f, String icon) {
        f.setFont(new Font("Arial", Font.PLAIN, 15));
        f.setForeground(NAVY);
        f.setBackground(Color.WHITE);
        f.setCaretColor(PURPLE_DARK);
        f.setBorder(new IconFieldBorder(icon));
    }

    // ================= Inner classes for the rounded look =================

    // A rounded field outline with a small round icon on its left
    private static class IconFieldBorder implements Border {
        private final String icon;

        IconFieldBorder(String icon) {
            this.icon = icon;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(FIELD_BORDER);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1, h - 1, 12, 12));

            // Icon badge
            int cx = x + 25;
            int cy = y + h / 2;
            g2.setColor(ICON_BG);
            g2.fill(new Ellipse2D.Float(cx - 12, cy - 12, 24, 24));
            g2.setColor(ICON_FG);
            if (icon.equals("user")) {
                g2.fill(new Ellipse2D.Float(cx - 4, cy - 7, 8, 8));                  // head
                g2.fill(new Arc2D.Float(cx - 7, cy + 2, 14, 12, 0, 180, Arc2D.PIE)); // shoulders
            } else {
                g2.setStroke(new BasicStroke(1.8f));
                g2.draw(new Arc2D.Float(cx - 4, cy - 8, 8, 8, 0, 180, Arc2D.OPEN));  // shackle
                g2.fill(new RoundRectangle2D.Float(cx - 6, cy - 2, 12, 9, 2, 2));    // body
            }
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(12, 46, 12, 14);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }

    // A panel with a rounded, filled background, a soft shadow and a thin border
    private static class RoundedPanel extends JPanel {
        private Color fill;
        private int radius;
        private int fixedWidth = -1;

        RoundedPanel(Color fill, int radius) {
            this.fill = fill;
            this.radius = radius;
            setOpaque(false);              // we paint the background ourselves
        }

        void setFixedWidth(int width) {
            this.fixedWidth = width;
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            if (fixedWidth > 0) {
                return new Dimension(fixedWidth, d.height);
            }
            return d;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 1;
            int h = getHeight() - 1;

            // Soft shadow: a few faint layers, slightly lower than the card
            for (int i = 8; i >= 1; i--) {
                g2.setColor(new Color(0x5B3FA0));
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.012f));
                g2.fill(new RoundRectangle2D.Float(-i, 6 - i + 2, w + 2 * i, h + 2 * i, radius * 2, radius * 2));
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

    // A pill-shaped button: gradient filled (primary) or outlined (secondary)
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
            setPreferredSize(new Dimension(260, 48));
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
            RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, w, h, h, h);
            boolean hover = isEnabled() && getModel().isRollover();

            if (primary) {
                if (!isEnabled()) {
                    g2.setColor(DISABLED);
                } else {
                    Color a = hover ? PURPLE_LIGHT.brighter() : PURPLE_LIGHT;
                    Color b = hover ? PURPLE.brighter() : PURPLE;
                    if (getModel().isPressed()) {
                        a = PURPLE_LIGHT.darker();
                        b = PURPLE.darker();
                    }
                    g2.setPaint(new GradientPaint(0, 0, a, w, 0, b));
                }
                g2.fill(shape);
            } else {
                g2.setColor(hover ? LILAC : Color.WHITE);
                g2.fill(shape);
                g2.setColor(isEnabled() ? PURPLE : DISABLED);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new RoundRectangle2D.Float(0.75f, 0.75f, w - 1.5f, h - 1.5f, h, h));
            }
            g2.dispose();
            super.paintComponent(g);       // draws the text on top
        }
    }

    // The open book with rays above it, drawn with simple shapes
    private static class BookIcon extends JComponent {
        private static final Color PAGE = new Color(0xFFFFFF);
        private static final Color LINE = new Color(0xA98BDE);

        BookIcon() {
            setOpaque(false);
            setPreferredSize(new Dimension(240, 120));
            setMaximumSize(new Dimension(240, 120));
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Rays above the book
            g2.setColor(LINE);
            g2.draw(new Line2D.Double(120, 4, 120, 16));
            g2.draw(new Line2D.Double(98, 12, 105, 20));
            g2.draw(new Line2D.Double(142, 12, 135, 20));

            // Left page, then the right page mirrored around the spine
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

            // Text lines on each page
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