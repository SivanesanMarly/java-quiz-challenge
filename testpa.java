package mysqlce;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Online Java Quiz
 * ------------------------------------------------------------
 * Same functionality as the original version (10 questions,
 * Next / Bookmark navigation, score saved to SQLite, result
 * dialog) — just re-skinned with a nicer, modern-looking UI.
 * ------------------------------------------------------------
 */
class testpa extends JFrame implements ActionListener {

    // ---------- palette ----------
    static final Color HEADER_TOP    = new Color(0x1B2A4A);
    static final Color HEADER_BOTTOM = new Color(0x233A63);
    static final Color BG_TOP        = new Color(0xEFF3F9);
    static final Color BG_BOTTOM     = new Color(0xDCE6F2);
    static final Color CARD_BG       = Color.WHITE;
    static final Color ACCENT        = new Color(0x2FBF9F);   // teal - Next
    static final Color ACCENT_DARK   = new Color(0x24A187);
    static final Color BOOKMARK_CLR  = new Color(0xF5A623);   // amber - Bookmark
    static final Color BOOKMARK_DARK = new Color(0xD98E12);
    static final Color TEXT_DARK     = new Color(0x22314A);
    static final Color TEXT_MUTED    = new Color(0x6C7A94);

    // ---------- original functional fields (unchanged roles) ----------
    JLabel l;
    JRadioButton jb[] = new JRadioButton[5];
    JButton b1, b2;
    ButtonGroup bg;
    int count = 0, current = 0, x = 1, y = 1, now = 0;
    int m[] = new int[10];

    // ---------- extra UI-only fields ----------
    JLabel titleLabel, progressLabel;
    JProgressBar progressBar;
    RoundedPanel card;
    JPanel bookmarkList;

    testpa(String s) {
        super(s);

        setSize(860, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        GradientPanel root = new GradientPanel(BG_TOP, BG_BOTTOM);
        root.setLayout(null);
        setContentPane(root);

        // ---------------- header ----------------
        GradientPanel header = new GradientPanel(HEADER_TOP, HEADER_BOTTOM);
        header.setLayout(null);
        header.setBounds(0, 0, 860, 90);
        root.add(header);

        titleLabel = new JLabel("\u2615  Java Quiz Challenge");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(30, 12, 500, 34);
        header.add(titleLabel);

        progressLabel = new JLabel("Question 1 of 10");
        progressLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        progressLabel.setForeground(new Color(0xC9D4E6));
        progressLabel.setBounds(30, 46, 300, 20);
        header.add(progressLabel);

        progressBar = new JProgressBar(0, 10);
        progressBar.setValue(1);
        progressBar.setStringPainted(false);
        progressBar.setForeground(ACCENT);
        progressBar.setBackground(new Color(0x0F1B32));
        progressBar.setBorderPainted(false);
        progressBar.setBounds(30, 68, 800, 8);
        header.add(progressBar);

        // ---------------- question card ----------------
        card = new RoundedPanel(CARD_BG, 22);
        card.setLayout(null);
        card.setBounds(40, 115, 500, 330);
        root.add(card);

        l = new JLabel();
        l.setFont(new Font("Segoe UI", Font.BOLD, 17));
        l.setForeground(TEXT_DARK);
        l.setVerticalAlignment(SwingConstants.TOP);
        l.setBounds(28, 24, 445, 60);
        card.add(l);

        for (int i = 0; i < 5; i++) {
            jb[i] = new JRadioButton();
            jb[i].setFont(new Font("Segoe UI", Font.PLAIN, 15));
            jb[i].setForeground(TEXT_DARK);
            jb[i].setOpaque(false);
            jb[i].setFocusPainted(false);
            jb[i].setCursor(new Cursor(Cursor.HAND_CURSOR));
            card.add(jb[i]);
        }
        // jb[4] is a hidden helper option (kept for the original
        // "reset selection" trick) — not shown to the user.
        jb[4].setBounds(-50, -50, 1, 1);

        bg = new ButtonGroup();
        for (int i = 0; i < 5; i++) bg.add(jb[i]);

        // ---------------- action buttons ----------------
        b1 = new RoundButton("Next \u2192", ACCENT, ACCENT_DARK);
        b2 = new RoundButton("\u2606 Bookmark", BOOKMARK_CLR, BOOKMARK_DARK);
        b1.addActionListener(this);
        b2.addActionListener(this);
        b1.setBounds(40, 465, 230, 46);
        b2.setBounds(300, 465, 240, 46);
        root.add(b1);
        root.add(b2);

        // ---------------- bookmarks side panel ----------------
        RoundedPanel bookmarkCard = new RoundedPanel(CARD_BG, 22);
        bookmarkCard.setLayout(new BorderLayout());
        bookmarkCard.setBounds(560, 115, 260, 396);
        root.add(bookmarkCard);

        JLabel bmTitle = new JLabel("  \uD83D\uDD16  Bookmarks");
        bmTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        bmTitle.setForeground(TEXT_DARK);
        bmTitle.setBorder(new EmptyBorder(16, 4, 8, 4));
        bookmarkCard.add(bmTitle, BorderLayout.NORTH);

        bookmarkList = new JPanel();
        bookmarkList.setOpaque(false);
        bookmarkList.setLayout(new BoxLayout(bookmarkList, BoxLayout.Y_AXIS));
        bookmarkList.setBorder(new EmptyBorder(0, 14, 14, 14));

        JScrollPane scroll = new JScrollPane(bookmarkList);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        bookmarkCard.add(scroll, BorderLayout.CENTER);

        set();
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == b1) {
            if (check())
                count = count + 1;
            current++;
            set();
            if (current == 9) {
                b1.setEnabled(false);
                b2.setText("Result");
            }
        }
        if (e.getActionCommand().equals("Bookmark")) {
            JButton bk = new RoundButton("Bookmark " + x, new Color(0xEDEFF5), new Color(0xDDE1EC));
            bk.setForeground(TEXT_DARK);
            bk.setAlignmentX(Component.LEFT_ALIGNMENT);
            bk.setMaximumSize(new Dimension(220, 38));
            bk.setPreferredSize(new Dimension(220, 38));
            bookmarkList.add(Box.createVerticalStrut(8));
            bookmarkList.add(bk);
            bookmarkList.revalidate();
            bookmarkList.repaint();
            bk.addActionListener(this);
            m[x] = current;
            x++;
            current++;
            set();
            if (current == 9)
                b2.setText("Result");
        }
        for (int i = 0, y = 1; i < x; i++, y++) {
            if (e.getActionCommand().equals("Bookmark" + y)) {
                if (check())
                    count = count + 1;
                now = current;
                current = m[y];
                set();
                ((JButton) e.getSource()).setEnabled(false);
                current = now;
            }
        }

        if (e.getActionCommand().equals("Result")) {
            if (check())
                count = count + 1;
            current++;

            try {
                Class.forName("org.sqlite.JDBC");
                Connection con = DriverManager.getConnection("jdbc:sqlite:swetha.db");

                Statement st = con.createStatement();
                st.execute("CREATE TABLE IF NOT EXISTS siva (score INTEGER)");

                String sql = "insert into siva values(?)";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setInt(1, count);
                ps.executeUpdate();

                ps.close();
                st.close();
                con.close();
            } catch (Exception a) {
                System.out.println(a);
            }
            JOptionPane.showMessageDialog(this, "correct ans=" + count);
            System.out.println("correct ans=" + count);
            System.exit(0);
        }
    }

    void set() {
        jb[4].setSelected(true);
        if (current == 0) {
            l.setText("<html>Que1: Whole values datatype?</html>");
            jb[0].setText("int"); jb[1].setText("Float"); jb[2].setText("boolean"); jb[3].setText("char");
        }
        if (current == 1) {
            l.setText("<html>Que2: what is a front end lang?</html>");
            jb[0].setText("java"); jb[1].setText(".net"); jb[2].setText("css"); jb[3].setText("c++");
        }
        if (current == 2) {
            l.setText("<html>Que3: tell me, what is the purpose of oops?</html>");
            jb[0].setText("nothing"); jb[1].setText("object processing"); jb[2].setText("object dlt"); jb[3].setText("just language");
        }
        if (current == 3) {
            l.setText("<html>Que4: String class is defined in which package?</html>");
            jb[0].setText("lang"); jb[1].setText("Swing"); jb[2].setText("Applet"); jb[3].setText("awt");
        }
        if (current == 4) {
            l.setText("<html>Que5: deefine a string?</html>");
            jb[0].setText("function"); jb[1].setText("collection of char"); jb[2].setText("input"); jb[3].setText("topic");
        }
        if (current == 5) {
            l.setText("<html>Que6: Which one among these is not a keyword?</html>");
            jb[0].setText("class"); jb[1].setText("int"); jb[2].setText("get"); jb[3].setText("if");
        }
        if (current == 6) {
            l.setText("<html>Que7: Which one among these is not java?</html>");
            jb[0].setText("Swing"); jb[1].setText("Actionperformed"); jb[2].setText("ActionEvent"); jb[3].setText("tuple");
        }
        if (current == 7) {
            l.setText("<html>Que8: which one among these is a eclipse color?</html>");
            jb[0].setText("yellow"); jb[1].setText("blue"); jb[2].setText("red"); jb[3].setText("violet");
        }
        if (current == 8) {
            l.setText("<html>Que9: what is a colour keyword of java?</html>");
            jb[0].setText("colour"); jb[1].setText("Colour"); jb[2].setText("Color"); jb[3].setText("color");
        }
        if (current == 9) {
            l.setText("<html>Que10: tell me, eazy topic of java?</html>");
            jb[0].setText("oops"); jb[1].setText("if stmt"); jb[2].setText("loopings"); jb[3].setText("events");
        }

        l.setBounds(28, 24, 445, 60);
        for (int i = 0, j = 0; i <= 90; i += 45, j++)
            jb[j].setBounds(30, 100 + i, 430, 30);

        int shown = Math.min(current + 1, 10);
        progressLabel.setText("Question " + shown + " of 10");
        progressBar.setValue(shown);
    }

    boolean check() {
        if (current == 0) return (jb[1].isSelected());
        if (current == 1) return (jb[2].isSelected());
        if (current == 2) return (jb[2].isSelected());
        if (current == 3) return (jb[0].isSelected());
        if (current == 4) return (jb[1].isSelected());
        if (current == 5) return (jb[2].isSelected());
        if (current == 6) return (jb[3].isSelected());
        if (current == 7) return (jb[3].isSelected());
        if (current == 8) return (jb[2].isSelected());
        if (current == 9) return (jb[1].isSelected());
        return false;
    }

    public static void main(String s[]) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new testpa("Online Test Of Java"));
    }
}

/** Simple top-to-bottom gradient background panel. */
class GradientPanel extends JPanel {
    private final Color top, bottom;

    GradientPanel(Color top, Color bottom) {
        this.top = top;
        this.bottom = bottom;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        GradientPaint gp = new GradientPaint(0, 0, top, 0, getHeight(), bottom);
        g2.setPaint(gp);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}

/** White rounded-corner "card" panel with a soft shadow. */
class RoundedPanel extends JPanel {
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

        // soft shadow
        g2.setColor(new Color(0, 0, 0, 30));
        g2.fill(new RoundRectangle2D.Double(4, 6, getWidth() - 8, getHeight() - 8, radius, radius));

        // card
        g2.setColor(fill);
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 8, getHeight() - 10, radius, radius));
        g2.dispose();
        super.paintComponent(g);
    }
}

/** Flat, rounded, color-filled button with a hover state. */
class RoundButton extends JButton {
    private final Color base, hover;
    private boolean isHover = false;

    RoundButton(String text, Color base, Color hover) {
        super(text);
        this.base = base;
        this.hover = hover;
        setFont(new Font("Segoe UI", Font.BOLD, 15));
        setForeground(Color.WHITE);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { isHover = true; repaint(); }
            public void mouseExited(MouseEvent e) { isHover = false; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isEnabled() ? (isHover ? hover : base) : new Color(0xB9C0CE));
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
        g2.dispose();
        super.paintComponent(g);
    }
}