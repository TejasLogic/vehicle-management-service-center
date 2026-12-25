package com.vehicle.servicecenter.util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.vehicle.servicecenter.entity.Invoice;
import com.vehicle.servicecenter.entity.InvoiceItem;
import com.vehicle.servicecenter.entity.Payment;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public final class InvoicePdfGenerator {

    private static final Color NAVY = new Color(15, 30, 54);
    private static final Color ORANGE = new Color(249, 115, 22);
    private static final Color LIGHT_GRAY = new Color(243, 245, 249);
    private static final Color BORDER_GRAY = new Color(220, 226, 235);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    private InvoicePdfGenerator() {}

    public static byte[] generateInvoicePdf(Invoice invoice, Map<String, String> companyInfo) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, baos);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.WHITE);
            Font subWhite = FontFactory.getFont(FontFactory.HELVETICA, 9, new Color(220, 228, 240));
            Font headingFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, NAVY);
            Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, new Color(75, 85, 99));
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 9, new Color(31, 41, 55));
            Font totalFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, NAVY);
            Font accentFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, ORANGE);

            // Header Banner
            PdfPTable header = new PdfPTable(2);
            header.setWidthPercentage(100);
            header.setWidths(new float[]{60, 40});

            PdfPCell brandCell = new PdfPCell();
            brandCell.setBackgroundColor(NAVY);
            brandCell.setPadding(16);
            brandCell.setBorder(Rectangle.NO_BORDER);
            brandCell.addElement(new Paragraph(companyInfo.getOrDefault("company.name", "AutoCare Pro Service Center"), titleFont));
            brandCell.addElement(new Paragraph(companyInfo.getOrDefault("company.address", ""), subWhite));
            brandCell.addElement(new Paragraph("Phone: " + companyInfo.getOrDefault("company.phone", "") + "  |  Email: " + companyInfo.getOrDefault("company.email", ""), subWhite));
            brandCell.addElement(new Paragraph("GSTIN: " + companyInfo.getOrDefault("company.gstin", ""), subWhite));
            header.addCell(brandCell);

            PdfPCell invCell = new PdfPCell();
            invCell.setBackgroundColor(NAVY);
            invCell.setPadding(16);
            invCell.setBorder(Rectangle.NO_BORDER);
            invCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            Paragraph pTitle = new Paragraph("TAX INVOICE", accentFont);
            pTitle.setAlignment(Element.ALIGN_RIGHT);
            invCell.addElement(pTitle);
            Paragraph pNo = new Paragraph("Invoice #: " + invoice.getInvoiceNumber(), subWhite);
            pNo.setAlignment(Element.ALIGN_RIGHT);
            invCell.addElement(pNo);
            Paragraph pDate = new Paragraph("Date: " + invoice.getInvoiceDate().format(DATE_FMT), subWhite);
            pDate.setAlignment(Element.ALIGN_RIGHT);
            invCell.addElement(pDate);
            Paragraph pStatus = new Paragraph("Status: " + invoice.getPaymentStatus().getDisplayName(), subWhite);
            pStatus.setAlignment(Element.ALIGN_RIGHT);
            invCell.addElement(pStatus);
            header.addCell(invCell);

            doc.add(header);
            doc.add(Chunk.NEWLINE);

            // Customer & Vehicle details
            PdfPTable info = new PdfPTable(2);
            info.setWidthPercentage(100);
            info.setWidths(new float[]{50, 50});
            info.setSpacingAfter(14);

            PdfPCell custBox = styledBox();
            custBox.addElement(new Paragraph("BILLED TO", headingFont));
            custBox.addElement(new Paragraph(invoice.getCustomer().getUser().getFullName(), labelFont));
            if (invoice.getCustomer().getAddress() != null) {
                custBox.addElement(new Paragraph(invoice.getCustomer().getAddress(), bodyFont));
            }
            String cityLine = (invoice.getCustomer().getCity() != null ? invoice.getCustomer().getCity() : "")
                    + (invoice.getCustomer().getState() != null ? ", " + invoice.getCustomer().getState() : "")
                    + (invoice.getCustomer().getPincode() != null ? " - " + invoice.getCustomer().getPincode() : "");
            if (!cityLine.isBlank()) {
                custBox.addElement(new Paragraph(cityLine, bodyFont));
            }
            custBox.addElement(new Paragraph("Phone: " + invoice.getCustomer().getUser().getPhone(), bodyFont));
            custBox.addElement(new Paragraph("Email: " + invoice.getCustomer().getUser().getEmail(), bodyFont));
            if (invoice.getCustomerGstin() != null && !invoice.getCustomerGstin().isBlank()) {
                custBox.addElement(new Paragraph("Customer GSTIN: " + invoice.getCustomerGstin(), bodyFont));
            }
            info.addCell(custBox);

            PdfPCell vehBox = styledBox();
            vehBox.addElement(new Paragraph("VEHICLE & SERVICE DETAILS", headingFont));
            vehBox.addElement(new Paragraph(invoice.getVehicle().getBrand() + " " + invoice.getVehicle().getModel(), labelFont));
            vehBox.addElement(new Paragraph("Reg. No: " + invoice.getVehicle().getRegistrationNumber(), bodyFont));
            vehBox.addElement(new Paragraph("Fuel / Type: " + invoice.getVehicle().getFuelType().getDisplayName() + " / " + invoice.getVehicle().getVehicleType().getDisplayName(), bodyFont));
            vehBox.addElement(new Paragraph("Service Job #: " + invoice.getServiceJob().getServiceCode(), bodyFont));
            vehBox.addElement(new Paragraph("Category: " + invoice.getServiceJob().getServiceCategory().getName(), bodyFont));
            if (invoice.getDueDate() != null) {
                vehBox.addElement(new Paragraph("Due Date: " + invoice.getDueDate().format(DATE_FMT), bodyFont));
            }
            info.addCell(vehBox);
            doc.add(info);

            // Line items table
            PdfPTable itemsTable = new PdfPTable(5);
            itemsTable.setWidthPercentage(100);
            itemsTable.setWidths(new float[]{46, 14, 10, 15, 15});
            itemsTable.setSpacingAfter(14);

            addHeaderCell(itemsTable, "Description", Element.ALIGN_LEFT);
            addHeaderCell(itemsTable, "HSN/SAC", Element.ALIGN_CENTER);
            addHeaderCell(itemsTable, "Qty", Element.ALIGN_CENTER);
            addHeaderCell(itemsTable, "Unit Price (INR)", Element.ALIGN_RIGHT);
            addHeaderCell(itemsTable, "Amount (INR)", Element.ALIGN_RIGHT);

            boolean alternate = false;
            for (InvoiceItem item : invoice.getItems()) {
                Color bg = alternate ? LIGHT_GRAY : Color.WHITE;
                addBodyCell(itemsTable, item.getDescription() + " (" + item.getItemType() + ")", Element.ALIGN_LEFT, bg, bodyFont);
                addBodyCell(itemsTable, item.getHsnSacCode() != null ? item.getHsnSacCode() : "-", Element.ALIGN_CENTER, bg, bodyFont);
                addBodyCell(itemsTable, String.valueOf(item.getQuantity()), Element.ALIGN_CENTER, bg, bodyFont);
                addBodyCell(itemsTable, money(item.getUnitPrice()), Element.ALIGN_RIGHT, bg, bodyFont);
                addBodyCell(itemsTable, money(item.getAmount()), Element.ALIGN_RIGHT, bg, bodyFont);
                alternate = !alternate;
            }
            doc.add(itemsTable);

            // Totals Table
            PdfPTable totalsWrapper = new PdfPTable(2);
            totalsWrapper.setWidthPercentage(100);
            totalsWrapper.setWidths(new float[]{52, 48});

            PdfPCell notesCell = new PdfPCell();
            notesCell.setBorder(Rectangle.NO_BORDER);
            notesCell.setPaddingRight(14);
            notesCell.addElement(new Paragraph("NOTES & TERMS", headingFont));
            String notes = (invoice.getNotes() != null && !invoice.getNotes().isBlank())
                    ? invoice.getNotes()
                    : "Thank you for choosing " + companyInfo.getOrDefault("company.name", "AutoCare Pro") + ". All repairs carry a 30-day service warranty.";
            notesCell.addElement(new Paragraph(notes, bodyFont));
            totalsWrapper.addCell(notesCell);

            PdfPTable totals = new PdfPTable(2);
            totals.setWidthPercentage(100);
            totals.setWidths(new float[]{60, 40});
            addSummaryRow(totals, "Subtotal", money(invoice.getSubtotal()), bodyFont, false);
            addSummaryRow(totals, "Discount", "- " + money(invoice.getDiscount()), bodyFont, false);
            addSummaryRow(totals, "Taxable Amount", money(invoice.getTaxableAmount()), labelFont, false);
            BigDecimal halfRate = invoice.getGstRate().divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
            addSummaryRow(totals, "CGST (" + halfRate + "%)", money(invoice.getCgstAmount()), bodyFont, false);
            addSummaryRow(totals, "SGST (" + halfRate + "%)", money(invoice.getSgstAmount()), bodyFont, false);
            addSummaryRow(totals, "Total GST (" + invoice.getGstRate() + "%)", money(invoice.getGstAmount()), labelFont, false);
            addSummaryRow(totals, "Grand Total (INR)", money(invoice.getGrandTotal()), totalFont, true);
            addSummaryRow(totals, "Amount Paid", money(invoice.getPaidAmount()), bodyFont, false);
            addSummaryRow(totals, "Balance Due", money(invoice.getBalanceDue()), labelFont, false);

            PdfPCell totalsCell = new PdfPCell(totals);
            totalsCell.setBorder(Rectangle.NO_BORDER);
            totalsWrapper.addCell(totalsCell);
            doc.add(totalsWrapper);

            // Payment History
            if (invoice.getPayments() != null && !invoice.getPayments().isEmpty()) {
                doc.add(Chunk.NEWLINE);
                doc.add(new Paragraph("PAYMENT HISTORY", headingFont));
                PdfPTable payTable = new PdfPTable(4);
                payTable.setWidthPercentage(100);
                payTable.setSpacingBefore(6);
                payTable.setWidths(new float[]{28, 22, 25, 25});
                addHeaderCell(payTable, "Reference", Element.ALIGN_LEFT);
                addHeaderCell(payTable, "Method", Element.ALIGN_CENTER);
                addHeaderCell(payTable, "Date", Element.ALIGN_CENTER);
                addHeaderCell(payTable, "Amount (INR)", Element.ALIGN_RIGHT);
                for (Payment p : invoice.getPayments()) {
                    String prefix = p.isRefund() ? "REFUND: -" : "";
                    addBodyCell(payTable, p.getPaymentReference(), Element.ALIGN_LEFT, Color.WHITE, bodyFont);
                    addBodyCell(payTable, p.getPaymentMethod().getDisplayName(), Element.ALIGN_CENTER, Color.WHITE, bodyFont);
                    addBodyCell(payTable, p.getPaymentDate().format(DT_FMT), Element.ALIGN_CENTER, Color.WHITE, bodyFont);
                    addBodyCell(payTable, prefix + money(p.getAmount()), Element.ALIGN_RIGHT, Color.WHITE, bodyFont);
                }
                doc.add(payTable);
            }

            doc.add(Chunk.NEWLINE);
            Paragraph footer = new Paragraph("This is a computer-generated GST tax invoice.", FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY));
            footer.setAlignment(Element.ALIGN_CENTER);
            doc.add(footer);

            doc.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate invoice PDF", e);
        }
    }

    private static PdfPCell styledBox() {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(LIGHT_GRAY);
        cell.setBorderColor(BORDER_GRAY);
        cell.setPadding(10);
        return cell;
    }

    private static void addHeaderCell(PdfPTable table, String text, int align) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(NAVY);
        cell.setPadding(7);
        cell.setHorizontalAlignment(align);
        cell.setBorderColor(NAVY);
        table.addCell(cell);
    }

    private static void addBodyCell(PdfPTable table, String text, int align, Color bg, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bg);
        cell.setPadding(6);
        cell.setHorizontalAlignment(align);
        cell.setBorderColor(BORDER_GRAY);
        table.addCell(cell);
    }

    private static void addSummaryRow(PdfPTable table, String label, String value, Font font, boolean highlight) {
        Color bg = highlight ? new Color(255, 247, 237) : Color.WHITE;
        PdfPCell c1 = new PdfPCell(new Phrase(label, font));
        c1.setBackgroundColor(bg);
        c1.setBorderColor(BORDER_GRAY);
        c1.setPadding(5);
        PdfPCell c2 = new PdfPCell(new Phrase(value, font));
        c2.setBackgroundColor(bg);
        c2.setBorderColor(BORDER_GRAY);
        c2.setPadding(5);
        c2.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(c1);
        table.addCell(c2);
    }

    private static String money(BigDecimal value) {
        if (value == null) return "0.00";
        return String.format("%,.2f", value.setScale(2, RoundingMode.HALF_UP));
    }
}
