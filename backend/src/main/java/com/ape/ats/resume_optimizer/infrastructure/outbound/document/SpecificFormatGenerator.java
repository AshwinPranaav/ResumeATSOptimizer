package com.ape.ats.resume_optimizer.infrastructure.outbound.document;

import com.ape.ats.resume_optimizer.domain.model.AtsReport;
import com.ape.ats.resume_optimizer.domain.model.DocumentFormat;

/**
 * Internal interface for specific file format engines.
 * Hidden entirely inside the infrastructure layer.
 */
public interface SpecificFormatGenerator {
    boolean supports(DocumentFormat format);
    byte[] generate(String optimizedContent, AtsReport report);
}
