package com.ape.ats.resume_optimizer.infrastructure.inbound.messaging.dto;

public record OptimizationTaskMessage(
        String trackingId,
        String userId,
        String rawResumeText,
        String jobDescriptionText,
        String modelName,
        boolean generateDocument,
        String targetFormat
) {}
