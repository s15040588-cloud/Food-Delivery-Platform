package com.food.delivery.order.adapter.out.pdf;

import com.food.delivery.order.domain.model.Order;
import com.food.delivery.order.domain.model.OrderItem;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

@Component
@Slf4j
public class PdfReceiptGenerator {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public byte[] generateReceipt(Order order) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, outputStream);
            
            document.open();
            
            // Header
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.BLACK);
            Paragraph header = new Paragraph("ORDER RECEIPT", headerFont);
            header.setAlignment(Element.ALIGN_CENTER);
            header.setSpacingAfter(20);
            document.add(header);
            
            // Order info
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12, Color.BLACK);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.BLACK);
            
            document.add(new Paragraph("Order ID: " + order.getId(), boldFont));
            document.add(new Paragraph("Order Date: " + order.getCreatedAt().format(DATE_TIME_FORMATTER), normalFont));
            document.add(new Paragraph("Status: " + order.getStatus(), normalFont));
            document.add(new Paragraph("Restaurant ID: " + order.getRestaurantId(), normalFont));
            document.add(new Paragraph(" ", normalFont)); // Empty line
            
            // Items table
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10);
            table.setSpacingAfter(10);
            
            // Table headers
            addTableHeader(table, "Item");
            addTableHeader(table, "Price");
            addTableHeader(table, "Quantity");
            addTableHeader(table, "Total");
            
            // Table data
            BigDecimal grandTotal = BigDecimal.ZERO;
            for (OrderItem item : order.getItems()) {
                table.addCell(new PdfPCell(new Paragraph(item.getDishName(), normalFont)));
                table.addCell(new PdfPCell(new Paragraph("$" + item.getPrice().toString(), normalFont)));
                table.addCell(new PdfPCell(new Paragraph(String.valueOf(item.getQuantity()), normalFont)));
                
                BigDecimal itemTotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                table.addCell(new PdfPCell(new Paragraph("$" + itemTotal.toString(), normalFont)));
                grandTotal = grandTotal.add(itemTotal);
            }
            
            document.add(table);
            
            // Total
            Paragraph total = new Paragraph("TOTAL: $" + order.getTotal().toString(), boldFont);
            total.setAlignment(Element.ALIGN_RIGHT);
            total.setSpacingBefore(10);
            document.add(total);
            
            // Footer
            Paragraph footer = new Paragraph("Thank you for your order!", normalFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(20);
            document.add(footer);
            
            document.close();
            
            log.info("Generated PDF receipt for order: {}", order.getId());
            return outputStream.toByteArray();
            
        } catch (Exception e) {
            log.error("Error generating PDF receipt for order: {}", order.getId(), e);
            throw new RuntimeException("Failed to generate PDF receipt", e);
        }
    }
    
    private void addTableHeader(PdfPTable table, String headerTitle) {
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.WHITE);
        PdfPCell header = new PdfPCell();
        header.setBackgroundColor(Color.DARK_GRAY);
        header.setBorderWidth(2);
        header.setPhrase(new Phrase(headerTitle, headerFont));
        header.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(header);
    }
}