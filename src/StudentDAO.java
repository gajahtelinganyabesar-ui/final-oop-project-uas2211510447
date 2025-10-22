import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // --- CREATE OPERATION (INSERT) ---
    public void addStudent(Student student) {
        String sql = "INSERT INTO students (student_id, name, email) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, student.getStudentId());
            pstmt.setString(2, student.getName());
            pstmt.setString(3, student.getEmail());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            // Melempar RuntimeException untuk ditangkap di GUI (MainFrame)
            throw new RuntimeException("Gagal menambahkan mahasiswa. Pastikan ID unik. Detail: " + e.getMessage());
        }
    }

    // --- READ OPERATION (SELECT) ---
    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students";

        try (Connection conn = DatabaseConnector.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("student_id");
                String name = rs.getString("name");
                String email = rs.getString("email");

                students.add(new Student(id, name, email));
            }

        } catch (SQLException e) {
            System.err.println("Gagal membaca data mahasiswa: " + e.getMessage());
        }
        return students;
    }
}