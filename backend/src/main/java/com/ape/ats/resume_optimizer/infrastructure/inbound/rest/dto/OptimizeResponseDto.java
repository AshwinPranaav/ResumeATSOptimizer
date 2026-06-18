package com.ape.ats.resume_optimizer.infrastructure.inbound.rest.dto;

import com.ape.ats.resume_optimizer.domain.model.AtsReport;

public record OptimizeResponseDto(
        AtsReport report,
        String documentBase64, // The generated file encoded in Base64
        String extension
) {}
