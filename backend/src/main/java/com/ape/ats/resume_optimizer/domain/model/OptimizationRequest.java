package com.ape.ats.resume_optimizer.domain.model;

import java.util.Optional;

/**
 * Encapsulates everything coming from the frontend (via the controller) into our core application.
 * @param rawResumeText 
 * @param jobDescriptionText
 * @param llmModelName
 * @param generateDocument
 * @param targetFormat
 */
public record OptimizationRequest(
        String rawResumeText,
        Optional<String> jobDescriptionText,
        String llmModelName,
        boolean generateDocument,
        Optional<DocumentFormat> targetFormat
) {
    public OptimizationRequest {
        if (rawResumeText == null || rawResumeText.isEmpty()) {
            throw new IllegalArgumentException("Resume text is empty, the document might be empty");
        }
        if (generateDocument && targetFormat.isEmpty()) {
            throw new IllegalArgumentException("Target format must be provided if document generation is requested.");
        }
    }
}