import net.sf.jasperreports.engine.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class ReportGenerator {

    // MODIFIKASI: Method menerima ID start dan end
    public void generateStudentListPdf(int startId, int endId) {
        Connection conn = null;
        try {
            conn = DatabaseConnector.getConnection();

            String reportSrcFile = "src/reports/student_report.jrxml";
            String destPdfFile = "reports/StudentList_Filtered.pdf";

            // 1. COMPILE JRXML
            JasperReport jasperReport = JasperCompileManager.compileReport(reportSrcFile);

            // 2. FILL THE REPORT - Meneruskan Parameter Filter
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("START_ID", startId); // Parameter untuk WHERE clause
            parameters.put("END_ID", endId);     // Parameter untuk WHERE clause

            JasperPrint print = JasperFillManager.fillReport(jasperReport, parameters, conn);

            // 3. EXPORT TO PDF
            new File("reports").mkdirs();
            JasperExportManager.exportReportToPdfFile(print, destPdfFile);

            System.out.println("Laporan berhasil dibuat: " + destPdfFile);

        } catch (SQLException e) {
            System.err.println("Error Koneksi Database: " + e.getMessage());
            e.printStackTrace();
        } catch (JRException e) {
            System.err.println("Error JasperReports (Pastikan semua .jar sudah dimasukkan): " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}