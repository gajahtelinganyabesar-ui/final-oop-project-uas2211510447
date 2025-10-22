import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private StudentDAO studentDAO;
    private DefaultTableModel tableModel;

    // Komponen Input
    private final JTextField idField = new JTextField(10); // Lebarkan sedikit field ID
    private final JTextField nameField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JButton addButton = new JButton("Add Student");

    public MainFrame() {
        // --- FRAME SETUP ---
        setTitle("Student Management (CRUD)");
        setSize(800, 500); // Perbesar jendela
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15)); // Tambah padding (spacing) di frame

        studentDAO = new StudentDAO();

        // --- INPUT PANEL (NORTH) - Menggunakan GridBagLayout untuk Tampilan Rapi ---
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Tambah padding di panel
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5); // Padding di sekitar komponen
        gbc.fill = GridBagConstraints.HORIZONTAL; // Komponen mengisi ruang horizontal

        // Set up untuk baris 1 (Labels)
        gbc.gridy = 0; // Baris 0

        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(new JLabel("ID:", SwingConstants.RIGHT), gbc);

        gbc.gridx = 2;
        inputPanel.add(new JLabel("Name:", SwingConstants.RIGHT), gbc);

        gbc.gridx = 4;
        inputPanel.add(new JLabel("Email:", SwingConstants.RIGHT), gbc);

        // Set up untuk baris 2 (Text Fields)
        gbc.gridy = 1; // Baris 1
        gbc.weightx = 1.0; // Memberikan bobot agar field melebar

        gbc.gridx = 0;
        inputPanel.add(idField, gbc);

        gbc.gridx = 2;
        inputPanel.add(nameField, gbc);

        gbc.gridx = 4;
        inputPanel.add(emailField, gbc);

        // Set up Tombol (Kolom terakhir)
        gbc.gridx = 6;
        gbc.weightx = 0; // Jangan biarkan tombol terlalu lebar
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(addButton, gbc);

        add(inputPanel, BorderLayout.NORTH);

        // --- TABLE SETUP (CENTER) ---
        String[] columnNames = {"ID", "Name", "Email"};
        tableModel = new DefaultTableModel(columnNames, 0);
        JTable studentTable = new JTable(tableModel);

        // Atur agar JTable memenuhi sisa ruang
        studentTable.setFillsViewportHeight(true);

        // Menggunakan JScrollPane untuk JTable
        add(new JScrollPane(studentTable), BorderLayout.CENTER);

        // --- ACTION LISTENER ---
        addButton.addActionListener(e -> {
            handleStudentAddition();
        });

        refreshTable();
    }

    private void handleStudentAddition() {
        // [Kode logika penambahan data tetap sama di sini]
        try {
            int id = Integer.parseInt(idField.getText().trim());
            if (id <= 0) throw new NumberFormatException();

            String name = nameField.getText().trim();
            String email = emailField.getText().trim();

            if (name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama dan Email tidak boleh kosong.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Student student = new Student(id, name, email);
            studentDAO.addStudent(student);

            refreshTable();
            idField.setText("");
            nameField.setText("");
            emailField.setText("");
            JOptionPane.showMessageDialog(this, "Mahasiswa berhasil ditambahkan!");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID harus berupa angka positif.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Student> students = studentDAO.getAllStudents();
        for (Student student : students) {
            Object[] row = {
                    student.getStudentId(),
                    student.getName(),
                    student.getEmail()
            };
            tableModel.addRow(row);
        }
    }
}