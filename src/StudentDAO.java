import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // --- CRUD METHODS ---
    public void addStudent(Student student) {
        // Query: student_id=1, name=2, email=3
        String sql = "INSERT INTO students (student_id, name, email) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Perbaikan: Gunakan indeks kolom yang benar (1, 2, 3)
            pstmt.setInt(1, student.getId()); // Indeks 1 untuk student_id
            pstmt.setString(2, student.getName());      // Indeks 2 untuk name
            pstmt.setString(3, student.getEmail());     // Indeks 3 untuk email

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambahkan mahasiswa. Pastikan ID unik. Detail: " + e.getMessage());
        }
    }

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

    public void updateStudent(Student student) {
        String sql = "UPDATE students SET name = ?, email = ? WHERE student_id = ?";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getEmail());
            pstmt.setInt(3, student.getId());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui data mahasiswa. Detail: " + e.getMessage(), e);
        }
    }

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

    // --- TRANSACTIONAL METHOD (Swap Emails) ---
    public boolean swapStudentEmails(int studentIdA, int studentIdB) {
        String getEmailSql = "SELECT email FROM students WHERE student_id = ?";
        String updateEmailSql = "UPDATE students SET email = ? WHERE student_id = ?";
        Connection conn = null;

        try {
            conn = DatabaseConnector.getConnection();
            conn.setAutoCommit(false);

            PreparedStatement getStmt = conn.prepareStatement(getEmailSql);
            PreparedStatement updateStmt = conn.prepareStatement(updateEmailSql);

            String emailA = getEmail(getStmt, studentIdA);
            String emailB = getEmail(getStmt, studentIdB);

            if (emailA == null || emailB == null) {
                throw new SQLException("Satu atau kedua ID mahasiswa tidak ditemukan.");
            }

            // --- Tambahan penting agar tidak kena Duplicate Entry ---
            // Gunakan email sementara untuk menghindari bentrok UNIQUE constraint
            String tempEmail = "TEMP_" + System.currentTimeMillis() + "@temp.local";

            // Langkah 1: Set email A menjadi sementara
            updateStmt.setString(1, tempEmail);
            updateStmt.setInt(2, studentIdA);
            updateStmt.executeUpdate();

            // Langkah 2: Set email B → A
            updateStmt.setString(1, emailA);
            updateStmt.setInt(2, studentIdB);
            updateStmt.executeUpdate();

            // Langkah 3: Set email sementara (A) → B
            updateStmt.setString(1, emailB);
            updateStmt.setInt(2, studentIdA);
            updateStmt.executeUpdate();

            conn.commit();
            System.out.println("Emails swapped successfully.");
            return true;

        } catch (SQLException e) {
            System.err.println("Transaksi dibatalkan (Rollback) karena error: " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return false;

        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    private String getEmail(PreparedStatement stmt, int studentId) throws SQLException {
        stmt.setInt(1, studentId);
        try (ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getString("email") : null;
        }
    }
}
