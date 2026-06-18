package com.ape.ats.resume_optimizer.infrastructure.inbound.rest.parser;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class FileTextExtractionRegistry {

    private final List<SpecificFileExtractor> extractors;

    public FileTextExtractionRegistry(List<SpecificFileExtractor> extractors) {
        this.extractors = extractors;
    }

    public String extractText(MultipartFile file) {
        String filename = file.getOriginalFilename();
        return extractors.stream()
                .filter(extractor -> extractor.supports(filename)) // <--- REGISTRY LOOKUP LOGIC, although not exactly as a factory pattern to return new instances, it is a Factory lookup
                .findFirst()
                .map(extractor -> extractor.extract(file)) // <--- STRATEGY EXECUTION
                .orElseThrow(() -> new IllegalArgumentException("Unsupported file type. Please upload a PDF or DOCX."));
    }
}
