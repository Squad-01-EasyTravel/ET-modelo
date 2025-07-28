package com.decolatech.easytravel.common;

import com.decolatech.easytravel.domain.booking.entity.Payment;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.CMYKColor;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.springframework.stereotype.Component;

@Component
public class PaymentReceiptPdfGenerator {
    public byte[] generate(Payment payment) throws DocumentException, IOException {
        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, baos);
        document.open();

        Font fontTitle = FontFactory.getFont(FontFactory.TIMES_ROMAN);
        fontTitle.setSize(20);
        Paragraph paragraph1 = new Paragraph("Comprovante de Pagamento", fontTitle);
        paragraph1.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(paragraph1);

        document.add(new Paragraph("\n"));

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(80f);
        table.setSpacingBefore(10);

        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(CMYKColor.BLUE);
        cell.setPadding(5);
        Font font = FontFactory.getFont(FontFactory.TIMES_ROMAN);
        font.setColor(CMYKColor.WHITE);

        // Cabeçalhos
        cell.setPhrase(new Phrase("Campo", font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Valor", font));
        table.addCell(cell);

        // Dados do pagamento
        table.addCell("ID do Pagamento");
        table.addCell(String.valueOf(payment.getId()));
        table.addCell("Nome do Pacote");
        table.addCell(payment.getReservation() != null && payment.getReservation().getBundle() != null ? payment.getReservation().getBundle().getBundleTitle() : "-");
        table.addCell("Data do Pagamento");
        table.addCell(payment.getPaymentDate() != null ? payment.getPaymentDate().toString() : "-");
        table.addCell("Método de Pagamento");
        table.addCell(payment.getPaymentMethod() != null ? payment.getPaymentMethod().name() : "-");
        table.addCell("Valor Total");
        table.addCell(payment.getTotPrice() != null ? String.format("R$ %.2f", payment.getTotPrice()) : "-");
        table.addCell("Parcelas");
        table.addCell(payment.getInstallments() != null ? payment.getInstallments().toString() : "-");
        table.addCell("Reserva");
        table.addCell(payment.getReservation() != null ? String.valueOf(payment.getReservation().getId()) : "-");

        document.add(table);
        document.close();
        return baos.toByteArray();
    }
}
