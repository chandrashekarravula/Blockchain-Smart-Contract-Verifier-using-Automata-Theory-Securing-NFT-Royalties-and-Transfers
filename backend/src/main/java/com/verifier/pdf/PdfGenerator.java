package com.verifier.pdf;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import com.verifier.dto.VerifyResponse;

import java.io.ByteArrayOutputStream;
import java.util.Base64;

public class PdfGenerator {
    public static String generatePdfBase64(VerifyResponse result) {
        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.DARK_GRAY);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12, BaseColor.BLACK);
            Font monoFont = FontFactory.getFont(FontFactory.COURIER, 10, BaseColor.BLACK);

            document.add(new Paragraph("Smart Contract Verification Report", titleFont));
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Overall Status: " + result.getOverallStatus(), headerFont));
            document.add(new Paragraph(" "));

            document.add(new Paragraph("1. Verification Summary", headerFont));
            document.add(new Paragraph("Royalty Enforcement (LTL): " + (result.isRoyaltyValid() ? "VALID" : "INVALID"), normalFont));
            document.add(new Paragraph("Transfer Authorization (LTL): " + (result.isTransferValid() ? "VALID" : "INVALID"), normalFont));
            document.add(new Paragraph("Reentrancy Safety (LTL): " + (result.isReentrancySafe() ? "SAFE" : "VULNERABLE"), normalFont));
            document.add(new Paragraph(" "));

            document.add(new Paragraph("2. Detailed Findings & FSM Log", headerFont));
            document.add(new Paragraph(result.getMessage(), monoFont));

            document.close();
        } catch (DocumentException e) {
            e.printStackTrace();
            return null;
        }

        return Base64.getEncoder().encodeToString(out.toByteArray());
    }
}
