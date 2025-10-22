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
            // Error ditangkap jika ID sudah ada (UNIQUE constraint)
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

    // --- UPDATE OPERATION ---
    public void updateStudent(Student student) {
        // Urutan binding: 1: name, 2: email, 3: student_id (di WHERE)
        String sql = "UPDATE students SET name = ?, email = ? WHERE student_id = ?";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getEmail());
            pstmt.setInt(3, student.getStudentId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui data mahasiswa. Detail: " + e.getMessage());
        }
    }

    // --- DELETE OPERATION ---
    public void deleteStudent(int studentId) {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus data mahasiswa. Detail: " + e.getMessage());
        }
    }
}