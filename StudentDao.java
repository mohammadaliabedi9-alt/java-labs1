import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDao {
    // XAMPP defaults; change if your MySQL has another user or password.
    private static final String URL = "jdbc:mysql://localhost:3306/school";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public int add(String name, String email, String dept) throws SQLException {
        String sql = "INSERT INTO students(name, email, department) VALUES (?, ?, ?)";
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, dept);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    /** id == null returns all students. */
    public List<String> find(Integer id) throws SQLException {
        String sql = "SELECT id, name, email, department, created_at FROM students"
                + (id == null ? " ORDER BY id" : " WHERE id = ?");
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (id != null) ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                List<String> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(rs.getInt(1) + "|" + rs.getString(2) + "|" + rs.getString(3)
                            + "|" + rs.getString(4) + "|" + rs.getTimestamp(5));
                }
                return rows;
            }
        }
    }

    public boolean update(int id, String name, String email, String dept) throws SQLException {
        String sql = "UPDATE students SET name = ?, email = ?, department = ? WHERE id = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, dept);
            ps.setInt(4, id);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM students WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }
}
