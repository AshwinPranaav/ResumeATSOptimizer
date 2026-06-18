package com.ape.ats.resume_optimizer.infrastructure.inbound.rest.parser;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

@Component
class PdfExtractor implements SpecificFileExtractor {
    @Override
    public boolean supports(String filename) {
        return filename != null && filename.toLowerCase().endsWith(".pdf");
    }

    @Override
    public String extract(MultipartFile file) {
        try (InputStream is = file.getInputStream();
             PDDocument document = Loader.loadPDF(RandomAccessReadBuffer.createBufferFromStream(is))) {
            return new PDFTextStripper().getText(document);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse PDF file", e);
        }
    }
}
