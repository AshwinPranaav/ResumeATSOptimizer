package com.ape.ats.resume_optimizer.infrastructure.inbound.rest.dto;

public record OptimizeRequestDto(
        String resumeText,
        /*
         * Optional<String> Jackson might serialize the Optional itself instead of the actual String value
         */
        String jobDescription, 
        String modelName,
        boolean generateDocument,
        /*
         * Optional<DocumentFormat> Jackson might serialize the Optional itself instead of the actual String value
         * And DocumentFormat is not used because, the frontend might even send docx instead of DOCX
         */
        String targetFormat
) {}
