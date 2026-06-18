package com.ape.ats.resume_optimizer.domain.model;

public record AtsResult(
        AtsReport report,
        // Will be null if the user didn't check the "Generate File" box
        byte[] documentBytes,
        String extension
) {}
