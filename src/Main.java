import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class Main {
    public static void main(String[] args) {
        // --- Setting Modern Look and Feel ---
        try {
            // Mengatur tampilan agar sesuai dengan sistem operasi (Windows LookAndFeel)
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }
        // --- Akhir Setting Look and Feel ---

        // Meluncurkan GUI pada Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}