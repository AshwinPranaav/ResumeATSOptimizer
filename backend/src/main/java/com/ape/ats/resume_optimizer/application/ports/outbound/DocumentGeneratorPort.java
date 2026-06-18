package com.ape.ats.resume_optimizer.application.ports.outbound;

import com.ape.ats.resume_optimizer.domain.model.AtsReport;
import com.ape.ats.resume_optimizer.domain.model.DocumentFormat;

public interface DocumentGeneratorPort {
    byte[] generateDocument(String optimizedContent, AtsReport report, DocumentFormat format);
}
