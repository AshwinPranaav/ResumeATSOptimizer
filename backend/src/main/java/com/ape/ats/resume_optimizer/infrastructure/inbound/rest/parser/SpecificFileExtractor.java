package com.ape.ats.resume_optimizer.infrastructure.inbound.rest.parser;

import org.springframework.web.multipart.MultipartFile;

/**
 * It follows the Strategy/Registry Pattern Interface, Open-Close Principle
 * It could have been a simple Utility Class Factory Pattern, but I chose this because
 * later we might add multiple types of parsers
 */
public interface SpecificFileExtractor {
    boolean supports(String filename);
    String extract(MultipartFile file);
}
