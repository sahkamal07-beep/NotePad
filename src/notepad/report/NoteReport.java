package notepad.report;

import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

import javax.swing.JOptionPane;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import notepad.dao.NoteDAO;
import notepad.model.Note;

public class NoteReport {

    public static void generateReport(int userId, String username) {
        try {
            String fileName = "Notes_Report_" + username + "_" + System.currentTimeMillis() + ".pdf";
            File pdfFile = new File(fileName);

            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, new FileOutputStream(pdfFile));
            document.open();

            // Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, BaseColor.DARK_GRAY);
            Paragraph title = new Paragraph("📝 Notepad Application - Notes Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // User info
            Font infoFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
            Paragraph userInfo = new Paragraph("User: " + username + "\nGenerated on: " + new java.util.Date(), infoFont);
            userInfo.setSpacingAfter(20);
            document.add(userInfo);

            // Table
            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1, 3, 2});

            // Header row
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.WHITE);
            PdfPCell cell1 = new PdfPCell(new Paragraph("Note ID", headerFont));
            cell1.setBackgroundColor(BaseColor.GRAY);
            cell1.setHorizontalAlignment(Element.ALIGN_CENTER);
            PdfPCell cell2 = new PdfPCell(new Paragraph("Title", headerFont));
            cell2.setBackgroundColor(BaseColor.GRAY);
            cell2.setHorizontalAlignment(Element.ALIGN_CENTER);
            PdfPCell cell3 = new PdfPCell(new Paragraph("Created Date", headerFont));
            cell3.setBackgroundColor(BaseColor.GRAY);
            cell3.setHorizontalAlignment(Element.ALIGN_CENTER);

            table.addCell(cell1);
            table.addCell(cell2);
            table.addCell(cell3);

            // Data rows
            NoteDAO dao = new NoteDAO();
            List<Note> notes = dao.getNotesByUser(userId);
            Font dataFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

            for (Note note : notes) {
                table.addCell(new PdfPCell(new Paragraph(String.valueOf(note.getId()), dataFont)));
                table.addCell(new PdfPCell(new Paragraph(note.getTitle(), dataFont)));
                String date = note.getCreatedDate() != null ? note.getCreatedDate().toString() : "";
                table.addCell(new PdfPCell(new Paragraph(date, dataFont)));
            }

            document.add(table);
            document.close();

            JOptionPane.showMessageDialog(null, "✅ PDF Report created successfully!\nLocation: " + pdfFile.getAbsolutePath());
            Desktop.getDesktop().open(pdfFile);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "❌ Error generating report: " + e.getMessage());
        }
    }
}