package com.ape.ats.resume_optimizer.infrastructure.outbound.document;

import com.ape.ats.resume_optimizer.application.ports.outbound.DocumentGeneratorPort;
import com.ape.ats.resume_optimizer.domain.model.AtsReport;
import com.ape.ats.resume_optimizer.domain.model.DocumentFormat;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DocumentGeneratorAdapter implements DocumentGeneratorPort {

    // Spring automagically auto-wires both PdfBoxGenerator and ApachePoiDocxGenerator here
    private final List<SpecificFormatGenerator> generators;

    public DocumentGeneratorAdapter(List<SpecificFormatGenerator> generators) {
        this.generators = generators;
    }

    @Override
    public byte[] generateDocument(String optimizedContent, AtsReport report, DocumentFormat format) {
        return generators.stream()
                .filter(generator -> generator.supports(format)) // <--- REGISTRY LOOKUP LOGIC, although not exactly as a factory pattern to return new instances, it is a Factory lookup
                .findFirst()
                .map(generator -> generator.generate(optimizedContent, report)) // <--- STRATEGY EXECUTION
                .orElseThrow(() -> new IllegalArgumentException("No matching generation engine found for format: " + format));
    }
}
