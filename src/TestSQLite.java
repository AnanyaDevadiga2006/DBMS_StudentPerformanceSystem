import java.sql.*;

public class TestSQLite {
    private static final String DB_URL = "jdbc:sqlite:student_performance.db";

    public static Connection connect() {
        try {
            return DriverManager.getConnection(DB_URL);
        } catch (SQLException e) {
            System.out.println("⚠ Connection Error: " + e.getMessage());
            return null;
        }
    }

    public static void setupDatabase() {
        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {

            // ===== Create Student Table =====
            String createStudent = """
                CREATE TABLE IF NOT EXISTS Student (
                    usn TEXT PRIMARY KEY,
                    name TEXT
                );
            """;

            // ===== Create Marks Table =====
            String createMarks = """
                CREATE TABLE IF NOT EXISTS Marks (
                    usn TEXT,
                    subject_code TEXT,
                    cie1 INTEGER,
                    cie2 INTEGER,
                    cie3 INTEGER,
                    assignment INTEGER,
                    total REAL,
                    FOREIGN KEY (usn) REFERENCES Student(usn)
                );
            """;

            stmt.execute(createStudent);
            stmt.execute(createMarks);

            // ===== Insert Sample Data =====
            String insertStudents = """
                INSERT OR IGNORE INTO Student (usn, name) VALUES
                ('4SF23CI001', 'Ananya Devadiga'),
                ('4SF23CI002', 'Rahul Shetty'),
                ('4SF23CI003', 'Sahana Rao');
            """;
            stmt.execute(insertStudents);

            String insertMarks = """
                INSERT OR IGNORE INTO Marks (usn, subject_code, cie1, cie2, cie3, assignment, total) VALUES
                ('4SF23CI001', 'AM5211A', 28, 26, 27, 18, ((28+26+27)/3.0)+18),
                ('4SF23CI002', 'AM5211A', 22, 20, 21, 15, ((22+20+21)/3.0)+15),
                ('4SF23CI003', 'AM5211A', 30, 28, 29, 19, ((30+28+29)/3.0)+19);
            """;
            stmt.execute(insertMarks);

            System.out.println("✅ Database setup completed with sample data.");

        } catch (SQLException e) {
            System.out.println("⚠ Setup Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        setupDatabase();
    }
}
