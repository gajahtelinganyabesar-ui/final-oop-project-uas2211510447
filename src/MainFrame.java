import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

// Impor tambahan yang diperlukan untuk Screenshot dan Background Dinamis
import java.io.File;
import java.io.IOException;
import java.awt.Robot; // Untuk screenshot
import java.awt.Rectangle; // Untuk screenshot
import java.awt.Toolkit; // Untuk screenshot
import java.awt.image.BufferedImage; // Untuk gambar
import javax.imageio.ImageIO; // Untuk menyimpan gambar
import java.text.SimpleDateFormat; // Untuk timestamp
import java.util.Date; // Untuk timestamp

// Catatan: Asumsi Student, StudentDAO, ReportGenerator ada sebagai file terpisah.

public class MainFrame extends JFrame {
    private StudentDAO studentDAO;
    private DefaultTableModel tableModel;

    private final JTextField idField = new JTextField(20);
    private final JTextField nameField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JButton addButton = new JButton("Add Student");
    private final JButton updateButton = new JButton("Update Selected");
    private final JButton deleteButton = new JButton("Delete Selected");
    private final JTable studentTable;

    private final JTextField idFieldA = new JTextField(20);
    private final JTextField idFieldB = new JTextField(20);
    private final JButton swapButton = new JButton("Swap Emails");
    private final JButton reportButton = new JButton("Generate Filtered Report (PDF)");
    private final JTextField startIdField = new JTextField(20);
    private final JTextField endIdField = new JTextField(20);

    // WARNA BARU YANG KONTRAS & MODERN:
    private final Color ODD_ROW_COLOR = new Color(255, 255, 255); // Putih Bersih
    private final Color EVEN_ROW_COLOR = new Color(225, 235, 255); // Biru Langit Sangat Terang (lebih kontras)
    private final Color TEXT_COLOR = new Color(40, 40, 40); // Abu-abu Tua/Hitam lembut

    // --- PENAMBAHAN UNTUK BACKGROUND DINAMIS ---
    private final Color[] BG_COLORS_DYNAMIC = {
            new Color(230, 240, 255), // Biru Muda
            new Color(240, 255, 230), // Hijau Muda
            new Color(255, 230, 240), // Pink Muda
            new Color(255, 250, 200)  // Kuning Muda
    };
    private final JLabel backgroundLabel; // Deklarasi untuk menyimpan label background

    public MainFrame() {
        // === Tambahan fix warna solid Look and Feel ===
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("Panel.background", new Color(245, 247, 250));
            UIManager.put("OptionPane.background", Color.WHITE);
            UIManager.put("Button.background", new Color(240, 240, 240));
        } catch (Exception ignored) {}
        // ==============================================

        setTitle("Student Management (UAS Final Project)");
        setSize(1000, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // --- INISIALISASI BACKGROUND LABEL (Pengganti getContentPane().setBackground) ---
        // Asumsi: Anda memiliki file latar belakang default (misalnya 'reports/default_bg.jpg')
        ImageIcon defaultBg = new ImageIcon("reports/default_bg.jpg");
        // Jika file tidak ditemukan, gunakan label polos sebagai fallback
        if (defaultBg.getImageLoadStatus() != MediaTracker.COMPLETE) {
            defaultBg = null;
        }

        backgroundLabel = new JLabel(defaultBg);
        backgroundLabel.setLayout(new BorderLayout(15, 15));
        backgroundLabel.setOpaque(true); // Penting agar warna/gambar terlihat
        backgroundLabel.setBackground(new Color(245, 247, 250)); // Warna fallback
        setContentPane(backgroundLabel);
        // ---------------------------------------------------------------------------------

        studentDAO = new StudentDAO();
        // Ganti: getContentPane().setBackground(new Color(245, 247, 250));
        // Ganti: setLayout(new BorderLayout(15, 15));

        String[] columnNames = {"ID", "Name", "Email"};
        tableModel = new DefaultTableModel(columnNames, 0);
        studentTable = new JTable(tableModel);

        JPanel inputPanel = createCrudInputPanel();
        inputPanel.setBackground(new Color(228, 235, 250));
        inputPanel.setOpaque(true);
        backgroundLabel.add(inputPanel, BorderLayout.NORTH); // Tambahkan ke backgroundLabel

        JScrollPane tableScrollPane = new JScrollPane(studentTable);
        tableScrollPane.getViewport().setBackground(Color.WHITE);
        backgroundLabel.add(tableScrollPane, BorderLayout.CENTER); // Tambahkan ke backgroundLabel

        // --- Tata Letak South Panel ---
        JPanel swapPanel = createSwapPanel();
        swapPanel.setBackground(new Color(255, 245, 225));
        swapPanel.setOpaque(true);

        JPanel reportPanel = createReportFilterPanel();
        reportPanel.setBackground(new Color(225, 250, 230));
        reportPanel.setOpaque(true);

        JPanel combinedSouthPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        combinedSouthPanel.setOpaque(false);
        combinedSouthPanel.add(swapPanel);
        combinedSouthPanel.add(reportPanel);

        JPanel southPanelWrapper = new JPanel(new BorderLayout());
        southPanelWrapper.setOpaque(false);
        southPanelWrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        southPanelWrapper.add(combinedSouthPanel, BorderLayout.CENTER);

        backgroundLabel.add(southPanelWrapper, BorderLayout.SOUTH); // Tambahkan ke backgroundLabel

        setupActionListeners();
        setupMouseListener();
        applyTableStriping();
        applyModernUI(inputPanel, swapPanel, reportPanel);

        refreshTable();

        SwingUtilities.invokeLater(() -> {
            backgroundLabel.repaint();
            backgroundLabel.revalidate();
        });
    }

    // ... (createCrudInputPanel, createSwapPanel, createReportFilterPanel, applyModernUI) ...
    // (Tidak diubah, kecuali jika ada error)

    private JPanel createCrudInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(true);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0; panel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 2; panel.add(new JLabel("Email:"), gbc);

        gbc.gridy = 1; gbc.weightx = 1.0;
        gbc.gridx = 0; panel.add(idField, gbc);
        gbc.gridx = 1; panel.add(nameField, gbc);
        gbc.gridx = 2; panel.add(emailField, gbc);

        gbc.gridy = 2; gbc.weightx = 0.33;
        gbc.gridx = 0; panel.add(addButton, gbc);
        gbc.gridx = 1; panel.add(updateButton, gbc);
        gbc.gridx = 2; panel.add(deleteButton, gbc);

        return panel;
    }

    private JPanel createSwapPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(true);
        panel.setBorder(BorderFactory.createTitledBorder("Transactional Swap Emails (ID A <-> ID B)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 5, 6, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 0.1;
        panel.add(new JLabel("ID A:"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.4;
        panel.add(idFieldA, gbc);

        gbc.gridx = 2; gbc.weightx = 0.05;
        JLabel arrow = new JLabel("↔");
        arrow.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(arrow, gbc);

        gbc.gridx = 3; gbc.weightx = 0.1;
        panel.add(new JLabel("ID B:"), gbc);

        gbc.gridx = 4; gbc.weightx = 0.4;
        panel.add(idFieldB, gbc);

        gbc.gridx = 5; gbc.weightx = 0.5;
        panel.add(swapButton, gbc);

        return panel;
    }

    private JPanel createReportFilterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(true);
        panel.setBorder(BorderFactory.createTitledBorder("Generate Report (Filter Range ID)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 5, 6, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 0.15;
        panel.add(new JLabel("ID Start:"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.3;
        panel.add(startIdField, gbc);

        gbc.gridx = 2; gbc.weightx = 0.15;
        panel.add(new JLabel("ID End:"), gbc);

        gbc.gridx = 3; gbc.weightx = 0.3;
        panel.add(endIdField, gbc);

        gbc.gridx = 4; gbc.weightx = 0.5;
        panel.add(reportButton, gbc);

        return panel;
    }

    private void applyModernUI(JPanel inputPanel, JPanel swapPanel, JPanel reportPanel) {
        Color primaryColor = new Color(63, 114, 175);
        Color secondaryColor = new Color(46, 204, 113);
        Color accentColor = new Color(255, 180, 50);
        Color dangerColor = new Color(231, 76, 60);

        Font buttonFont = new Font("Segoe UI Semibold", Font.PLAIN, 13);
        Font tableFont = new Font("Segoe UI", Font.PLAIN, 13);

        JButton[] crudButtons = {addButton, updateButton, deleteButton};
        Color[] crudColors = {secondaryColor, primaryColor, dangerColor};
        for (int i = 0; i < crudButtons.length; i++) {
            crudButtons[i].setBackground(crudColors[i]);
            crudButtons[i].setForeground(Color.WHITE);
            crudButtons[i].setFont(buttonFont);
            crudButtons[i].setFocusPainted(false);
            crudButtons[i].setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        }

        swapButton.setBackground(accentColor);
        swapButton.setForeground(Color.BLACK);
        swapButton.setFont(buttonFont);
        swapButton.setFocusPainted(false);

        reportButton.setBackground(primaryColor);
        reportButton.setForeground(Color.WHITE);
        reportButton.setFont(buttonFont);
        reportButton.setFocusPainted(false);

        studentTable.setFont(tableFont);
        studentTable.setRowHeight(26);
        studentTable.setGridColor(new Color(220, 220, 220));
        studentTable.getTableHeader().setBackground(primaryColor);
        studentTable.getTableHeader().setForeground(Color.WHITE);
        studentTable.getTableHeader().setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
    }


    private void setupActionListeners() {
        addButton.addActionListener(e -> handleStudentAddition());
        updateButton.addActionListener(e -> handleStudentUpdate());
        deleteButton.addActionListener(e -> handleStudentDelete());
        swapButton.addActionListener(e -> handleEmailSwap());
        reportButton.addActionListener(e -> handleReportGeneration());
    }

    private void setupMouseListener() {
        studentTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int selectedRow = studentTable.getSelectedRow();
                if (selectedRow >= 0) {
                    idField.setText(tableModel.getValueAt(selectedRow, 0).toString());
                    nameField.setText(tableModel.getValueAt(selectedRow, 1).toString());
                    emailField.setText(tableModel.getValueAt(selectedRow, 2).toString());
                    idField.setEditable(false);

                    // --- LOGIKA BACKGROUND DINAMIS ---
                    try {
                        int id = Integer.parseInt(idField.getText());
                        Color dynamicColor = BG_COLORS_DYNAMIC[id % BG_COLORS_DYNAMIC.length];
                        backgroundLabel.setBackground(dynamicColor);
                        backgroundLabel.repaint();
                    } catch (Exception ignored) {
                        // Jika ada error parsing atau ID tidak valid, gunakan warna default
                        backgroundLabel.setBackground(new Color(245, 247, 250));
                        backgroundLabel.repaint();
                    }
                    // ---------------------------------
                }
            }
        });
    }

    private void applyTableStriping() {
        studentTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (c instanceof JComponent) {
                    ((JComponent) c).setOpaque(true);
                }

                c.setForeground(TEXT_COLOR);

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? EVEN_ROW_COLOR : ODD_ROW_COLOR);
                }

                return c;
            }
        });
    }

    // =======================================================
    // HANDLER AKSI (Integrasi Capture Screen)
    // =======================================================

    private void handleStudentAddition() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();

            studentDAO.addStudent(new Student(id, name, email));
            refreshTable();

            captureScreen("add_student_" + id); // PANGGILAN SCREENSHOT

            clearFields();
            JOptionPane.showMessageDialog(this, "Mahasiswa berhasil ditambahkan (ID: " + id + ").", "Sukses", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: ID harus berupa angka.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error tak terduga: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleStudentUpdate() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();

            studentDAO.updateStudent(new Student(id, name, email));
            refreshTable();

            captureScreen("update_student_" + id); // PANGGILAN SCREENSHOT

            clearFields();
            idField.setEditable(true);
            JOptionPane.showMessageDialog(this, "Data ID " + id + " berhasil diperbarui.", "Sukses", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: ID harus berupa angka.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error tak terduga: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleStudentDelete() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            int confirm = JOptionPane.showConfirmDialog(this, "Yakin hapus ID " + id + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {

                studentDAO.deleteStudent(id);
                refreshTable();

                captureScreen("delete_student_" + id); // PANGGILAN SCREENSHOT

                clearFields();
                idField.setEditable(true);
                JOptionPane.showMessageDialog(this, "Data ID " + id + " berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: ID harus berupa angka.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error tak terduga: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleEmailSwap() {
        try {
            int idA = Integer.parseInt(idFieldA.getText().trim());
            int idB = Integer.parseInt(idFieldB.getText().trim());

            studentDAO.swapStudentEmails(idA, idB);
            refreshTable();

            captureScreen("swap_email_" + idA + "_and_" + idB); // PANGGILAN SCREENSHOT

            clearSwapFields();
            JOptionPane.showMessageDialog(this, "Swap email ID " + idA + " dan ID " + idB + " berhasil!", "Sukses", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: Masukkan ID yang valid (angka).", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error tak terduga: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleReportGeneration() {
        try {
            int startId = Integer.parseInt(startIdField.getText().trim());
            int endId = Integer.parseInt(endIdField.getText().trim());

            if (startId > endId) {
                JOptionPane.showMessageDialog(this, "ID Awal harus <= ID Akhir.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            ReportGenerator reportGenerator = new ReportGenerator();
            reportGenerator.generateStudentListPdf(startId, endId);

            captureScreen("generate_report_" + startId + "_" + endId); // PANGGILAN SCREENSHOT

            JOptionPane.showMessageDialog(this, "Laporan berhasil dibuat (ID " + startId + " s/d " + endId + ")!", "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: Masukkan ID Awal dan Akhir dalam angka.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Laporan Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error tak terduga: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =======================================================
    // FUNGSI SCREENSHOT OTOMATIS (Wajib Proyek)
    // =======================================================
    private void captureScreen(String filename) {
        try {
            // 1. Buat folder 'captures' jika belum ada
            File folder = new File("captures");
            if (!folder.exists()) folder.mkdirs();

            // 2. Tentukan ukuran layar penuh
            Rectangle screenRect = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());

            // 3. Ambil screenshot menggunakan Robot
            BufferedImage capture = new Robot().createScreenCapture(screenRect);

            // 4. Buat nama file unik dengan timestamp
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            File file = new File(folder, filename + "_" + timestamp + ".png");

            // 5. Tulis gambar ke file PNG
            ImageIO.write(capture, "png", file);
            System.out.println("Screenshot saved: " + file.getAbsolutePath());
        } catch (Exception ex) {
            System.err.println("Gagal mengambil screenshot: " + ex.getMessage());
        }
    }
    // =======================================================


    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Student> students = studentDAO.getAllStudents();
        for (Student s : students) {
            tableModel.addRow(new Object[]{s.getId(), s.getName(), s.getEmail()});
        }
        studentTable.repaint();
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        idField.setEditable(true);
    }

    private void clearSwapFields() {
        idFieldA.setText("");
        idFieldB.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}