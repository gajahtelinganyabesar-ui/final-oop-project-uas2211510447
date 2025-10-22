import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MainFrame extends JFrame {
    private StudentDAO studentDAO;
    private DefaultTableModel tableModel;

    // Komponen Input
    private final JTextField idField = new JTextField(10);
    private final JTextField nameField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JButton addButton = new JButton("Add Student");
    private final JButton updateButton = new JButton("Update Selected");
    private final JButton deleteButton = new JButton("Delete Selected");
    private final JTable studentTable; // Deklarasi JTable di sini

    public MainFrame() {
        // --- FRAME SETUP ---
        setTitle("Student Management (CRUD)");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        studentDAO = new StudentDAO();

        // --- TABLE SETUP (Harus sebelum mouse listener) ---
        String[] columnNames = {"ID", "Name", "Email"};
        tableModel = new DefaultTableModel(columnNames, 0);
        studentTable = new JTable(tableModel);

        // --- INPUT PANEL (NORTH) - GridBagLayout ---
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Baris 0: Labels
        gbc.gridy = 0;
        gbc.gridx = 0; gbc.anchor = GridBagConstraints.WEST; inputPanel.add(new JLabel("ID:", SwingConstants.RIGHT), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST; inputPanel.add(new JLabel("Name:", SwingConstants.RIGHT), gbc);
        gbc.gridx = 2; gbc.anchor = GridBagConstraints.WEST; inputPanel.add(new JLabel("Email:", SwingConstants.RIGHT), gbc);

        // Baris 1: Text Fields
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        gbc.gridx = 0; inputPanel.add(idField, gbc);
        gbc.gridx = 1; inputPanel.add(nameField, gbc);
        gbc.gridx = 2; inputPanel.add(emailField, gbc);

        // Baris 2: Buttons
        gbc.gridy = 2;
        gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0; inputPanel.add(addButton, gbc);
        gbc.gridx = 1; inputPanel.add(updateButton, gbc);
        gbc.gridx = 2; inputPanel.add(deleteButton, gbc);

        add(inputPanel, BorderLayout.NORTH);

        // Menambahkan JTable ke CENTER
        studentTable.setFillsViewportHeight(true);
        add(new JScrollPane(studentTable), BorderLayout.CENTER);

        // --- MOUSE LISTENER (Mengisi field saat baris diklik) ---
        studentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                int selectedRow = studentTable.getSelectedRow();
                if (selectedRow != -1) {
                    // Mengambil data dari JTable
                    idField.setText(tableModel.getValueAt(selectedRow, 0).toString());
                    nameField.setText(tableModel.getValueAt(selectedRow, 1).toString());
                    emailField.setText(tableModel.getValueAt(selectedRow, 2).toString());

                    // Kunci ID untuk update/delete (Primary Key)
                    idField.setEditable(false);
                }
            }
        });

        // --- ACTION LISTENERS ---
        addButton.addActionListener(e -> handleStudentAddition());
        updateButton.addActionListener(e -> handleStudentUpdate());
        deleteButton.addActionListener(e -> handleStudentDelete());

        refreshTable();
    }

    private void handleStudentAddition() {
        // [Logika CREATE]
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

    private void handleStudentUpdate() {
        // [Logika UPDATE]
        try {
            if (idField.isEditable()) {
                JOptionPane.showMessageDialog(this, "Silakan klik baris di tabel untuk memilih data yang akan diupdate.", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = Integer.parseInt(idField.getText());
            String name = nameField.getText();
            String email = emailField.getText();

            Student student = new Student(id, name, email);
            studentDAO.updateStudent(student);

            refreshTable();
            idField.setEditable(true);
            idField.setText("");
            nameField.setText("");
            emailField.setText("");

            JOptionPane.showMessageDialog(this, "Data berhasil diperbarui!");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID harus berupa angka.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleStudentDelete() {
        // [Logika DELETE]
        int selectedRow = studentTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Silakan pilih mahasiswa yang akan dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus mahasiswa dengan ID: " + tableModel.getValueAt(selectedRow, 0) + "?",
                "Konfirmasi Penghapusan",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                int studentId = (int) tableModel.getValueAt(selectedRow, 0);

                studentDAO.deleteStudent(studentId);

                refreshTable();
                idField.setEditable(true);
                idField.setText("");
                nameField.setText("");
                emailField.setText("");

                JOptionPane.showMessageDialog(this, "Mahasiswa berhasil dihapus!");

            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // --- REFRESH TABLE METHOD ---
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