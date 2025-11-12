import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class TestViewer extends JFrame {
    public TestViewer() {
        setTitle("Quick DB Viewer");
        setSize(800, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] cols = {"usn", "name", "subject_code", "cie1", "cie2", "cie3", "assignment", "total"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // print where the program really looks for the DB
        String path = new java.io.File("student_performance.db").getAbsolutePath();
        System.out.println("🔍 Opening database at:\n" + path);

        try (Connection c = DriverManager.getConnection("jdbc:sqlite:student_performance.db");
             PreparedStatement ps = c.prepareStatement(
                     "SELECT s.usn, s.name, m.subject_code, m.cie1, m.cie2, m.cie3, m.assignment, m.total " +
                     "FROM Student s JOIN Marks m ON s.usn = m.usn")) {

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Object[] row = {
                        rs.getString("usn"), rs.getString("name"),
                        rs.getString("subject_code"),
                        rs.getInt("cie1"), rs.getInt("cie2"), rs.getInt("cie3"),
                        rs.getInt("assignment"), rs.getDouble("total")
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TestViewer().setVisible(true));
    }
}
