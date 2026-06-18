package com.ape.ats.resume_optimizer.infrastructure.outbound.document;

import com.ape.ats.resume_optimizer.domain.exception.AtsReportGenerationException;
import com.ape.ats.resume_optimizer.domain.model.AtsReport;
import com.ape.ats.resume_optimizer.domain.model.DocumentFormat;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;

@Component
class PdfBoxGenerator implements SpecificFormatGenerator {

    @Override
    public boolean supports(DocumentFormat format) {
        return format == DocumentFormat.PDF;
    }

    @Override
    public byte[] generate(String optimizedContent, AtsReport report) {
        try (PDDocument document = new PDDocument(); 
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                // Initialize text rendering
                contentStream.beginText();
                // PDFBox 3.x utilizes standard font collections via Standard14Fonts
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                contentStream.newLineAtOffset(50, 750);

                // For now, write a simple header. (We will handle multi-line text wrapping later)
                contentStream.showText("Optimized Resume Content");
                contentStream.endText();
            }

            document.save(out);
            return out.toByteArray();

        } catch (Exception e) {
            throw new AtsReportGenerationException("Failed to generate PDF document layout via PDFBox", e);
        }
    }
}
