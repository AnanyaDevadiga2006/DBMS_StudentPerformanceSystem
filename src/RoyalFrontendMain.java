import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;

public class RoyalFrontendMain extends JFrame {
    CardLayout cardLayout = new CardLayout();
    JPanel mainPanel = new JPanel(cardLayout);

    public RoyalFrontendMain() {
        setTitle("Student Performance System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setLocationRelativeTo(null);

        // ==== NAVIGATION BAR ====
        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        navBar.setBackground(new Color(103, 58, 183));
        navBar.setPreferredSize(new Dimension(1200, 60));

        JLabel title = new JLabel("Student Performance Dashboard");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JButton homeBtn = createNavButton("Home", new Color(33, 150, 243));
        JButton studentBtn = createNavButton("Students", new Color(244, 67, 54));
        JButton teacherBtn = createNavButton("Teachers", new Color(0, 150, 136));
        JButton reportBtn = createNavButton("Reports", new Color(255, 193, 7));
        JButton suppBtn = createNavButton("Supplementary", new Color(156, 39, 176));

        navBar.add(title);
        navBar.add(homeBtn);
        navBar.add(studentBtn);
        navBar.add(teacherBtn);
        navBar.add(reportBtn);
        navBar.add(suppBtn);

        // ==== PANELS ====
        JPanel homePanel = createHomePanel();
        JPanel studentPanel = createStudentPanel();
        JPanel teacherPanel = createTeacherPanel();
        JPanel reportPanel = createReportPanel();
        JPanel suppPanel = createSupplementaryPanel();

        mainPanel.add(homePanel, "home");
        mainPanel.add(studentPanel, "students");
        mainPanel.add(teacherPanel, "teachers");
        mainPanel.add(reportPanel, "reports");
        mainPanel.add(suppPanel, "supplementary");

        // ==== BUTTON ACTIONS ====
        homeBtn.addActionListener(e -> cardLayout.show(mainPanel, "home"));
        studentBtn.addActionListener(e -> cardLayout.show(mainPanel, "students"));
        teacherBtn.addActionListener(e -> cardLayout.show(mainPanel, "teachers"));
        reportBtn.addActionListener(e -> cardLayout.show(mainPanel, "reports"));
        suppBtn.addActionListener(e -> cardLayout.show(mainPanel, "supplementary"));

        // ==== FRAME ====
        setLayout(new BorderLayout());
        add(navBar, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
    }

    private JButton createNavButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(color.darker()); }
            public void mouseExited(MouseEvent e) { btn.setBackground(color); }
        });
        return btn;
    }

    // ==== HOME PANEL ====
    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 20, 20));
        panel.setBorder(new EmptyBorder(40, 40, 40, 40));
        panel.setBackground(new Color(232, 234, 246));

        int totalStudents = getCount("SELECT COUNT(*) FROM Student");
        int totalTeachers = getCount("SELECT COUNT(*) FROM Teacher");
        double avgTotal = getAverage("SELECT AVG(total) FROM Marks");

        panel.add(createCard("👩‍🎓 Students", String.valueOf(totalStudents), new Color(33, 150, 243)));
        panel.add(createCard("👨‍🏫 Teachers", String.valueOf(totalTeachers), new Color(0, 150, 136)));
        panel.add(createCard("📊 Avg Marks", String.format("%.2f", avgTotal), new Color(255, 193, 7)));

        return panel;
    }

    private JPanel createCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(new Font("Segoe UI", Font.BOLD, 18));
        t.setForeground(Color.WHITE);
        JLabel v = new JLabel(value, SwingConstants.CENTER);
        v.setFont(new Font("Segoe UI", Font.BOLD, 28));
        v.setForeground(Color.WHITE);
        card.add(t, BorderLayout.NORTH);
        card.add(v, BorderLayout.CENTER);
        return card;
    }

    // ==== STUDENT PANEL ====
    private JPanel createStudentPanel() {
        return makeTablePanel("📋 Student Details",
                "SELECT s.usn, s.name, s.band, m.subject_code, m.total FROM Student s JOIN Marks m ON s.usn = m.usn",
                new String[]{"USN", "Name", "Band", "Subject", "Total"});
    }

    // ==== TEACHER PANEL ====
    private JPanel createTeacherPanel() {
        return makeTablePanel("👨‍🏫 Teacher Details",
                "SELECT teacher_id, name, department FROM Teacher",
                new String[]{"Teacher ID", "Name", "Department"});
    }

    // ==== REPORT PANEL ====
    private JPanel createReportPanel() {
        return makeTablePanel("📈 Performance Report",
                "SELECT s.usn, s.name, s.band, ROUND(AVG(m.total),2) as avg_total FROM Student s JOIN Marks m ON s.usn = m.usn GROUP BY s.usn",
                new String[]{"USN", "Name", "Band", "Average Total"});
    }
// ==== SUPPLEMENTARY PANEL (
// existing tables + correct columns) ====
private JPanel createSupplementaryPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBorder(new EmptyBorder(10, 10, 10, 10));

    JLabel header = new JLabel("🧾 Supplementary Students", SwingConstants.CENTER);
    header.setFont(new Font("Segoe UI", Font.BOLD, 22));
    header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    panel.add(header, BorderLayout.NORTH);

    String[] columns = {"USN", "Name", "Subject Code", "Subject Name", "Marks", "Band", "Teacher", "Reason"};
    DefaultTableModel model = new DefaultTableModel(columns, 0);
    JTable table = new JTable(model);
    table.setRowHeight(25);
    table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    JScrollPane scrollPane = new JScrollPane(table);
    panel.add(scrollPane, BorderLayout.CENTER);

    // ✅ Corrected query for your schema
    String query = """
        SELECT s.usn, s.name, sup.subject_code, sub.name AS subject_name,
               IFNULL(m.total, 0) AS total, s.band, t.name AS teacher
        FROM Supplementary sup
        JOIN Student s ON s.usn = sup.usn
        JOIN Subject sub ON sub.subject_code = sup.subject_code
        JOIN Teacher t ON t.teacher_id = sup.teacher_id
        LEFT JOIN Marks m ON m.usn = s.usn AND m.subject_code = sup.subject_code
        ORDER BY s.usn;
        """;

    try (Connection c = DriverManager.getConnection("jdbc:sqlite:student_performance.db");
         PreparedStatement ps = c.prepareStatement(query);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            double total = rs.getDouble("total");
            String band = rs.getString("band");
            String reason;

            if (total < 25)
                reason = "Low marks (" + total + ")";
            else if ("Red".equalsIgnoreCase(band))
                reason = "Student in Red Band";
            else
                reason = "Other performance issue";

            model.addRow(new Object[]{
                    rs.getString("usn"),
                    rs.getString("name"),
                    rs.getString("subject_code"),
                    rs.getString("subject_name"),
                    total,
                    band,
                    rs.getString("teacher"),
                    reason
            });
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(panel,
                "⚠ Error loading Supplementary data:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
    }

    return panel;
}




    // ==== UTILITY METHOD FOR TABLE PANELS ====
    private JPanel makeTablePanel(String title, String query, String[] columns) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel header = new JLabel(title, SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(header, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        table.setRowHeight(25);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        try (Connection c = DriverManager.getConnection("jdbc:sqlite:student_performance.db");
             PreparedStatement ps = c.prepareStatement(query)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Object[] row = new Object[columns.length];
                for (int i = 0; i < columns.length; i++) {
                    row[i] = rs.getObject(i + 1);
                }
                model.addRow(row);
            }
        } catch (SQLException e) { e.printStackTrace(); }

        return panel;
    }

    private int getCount(String sql) {
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:student_performance.db");
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {
            return r.getInt(1);
        } catch (SQLException e) { return 0; }
    }

    private double getAverage(String sql) {
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:student_performance.db");
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {
            return r.getDouble(1);
        } catch (SQLException e) { return 0; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RoyalFrontendMain().setVisible(true));
    }
}
