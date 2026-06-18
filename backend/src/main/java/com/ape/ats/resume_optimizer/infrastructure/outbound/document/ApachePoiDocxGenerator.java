package com.ape.ats.resume_optimizer.infrastructure.outbound.document;

import com.ape.ats.resume_optimizer.domain.exception.AtsReportGenerationException;
import com.ape.ats.resume_optimizer.domain.model.AtsReport;
import com.ape.ats.resume_optimizer.domain.model.DocumentFormat;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;

@Component
class ApachePoiDocxGenerator implements SpecificFormatGenerator {

    @Override
    public boolean supports(DocumentFormat format) {
        return format == DocumentFormat.DOCX;
    }

    @Override
    public byte[] generate(String optimizedContent, AtsReport report) {
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            // Create a main header paragraph
            XWPFParagraph titleParagraph = document.createParagraph();
            XWPFRun titleRun = titleParagraph.createRun();
            titleRun.setText("Optimized Resume");
            titleRun.setBold(true);
            titleRun.setFontSize(16);

            // Split the raw text lines and populate the document paragraphs
            XWPFParagraph bodyParagraph = document.createParagraph();
            XWPFRun bodyRun = bodyParagraph.createRun();
            bodyRun.setText(optimizedContent);

            document.write(out);
            return out.toByteArray();

        } catch (Exception e) {
            throw new AtsReportGenerationException("Failed to generate Word document layout via Apache POI", e);
        }
    }
}
