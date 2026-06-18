package com.ape.ats.resume_optimizer.infrastructure.inbound.rest;

import com.ape.ats.resume_optimizer.application.ports.inbound.OptimizeResumeUseCase;
import com.ape.ats.resume_optimizer.domain.model.AtsResult;
import com.ape.ats.resume_optimizer.domain.model.DocumentFormat;
import com.ape.ats.resume_optimizer.domain.model.OptimizationRequest;
import com.ape.ats.resume_optimizer.infrastructure.inbound.rest.dto.OptimizeRequestDto;
import com.ape.ats.resume_optimizer.infrastructure.inbound.rest.dto.OptimizeResponseDto;
import com.ape.ats.resume_optimizer.infrastructure.inbound.rest.parser.FileTextExtractionRegistry;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/ats")
public class AtsController {
    
    private final OptimizeResumeUseCase optimizeResumeUseCase;
    private final FileTextExtractionRegistry fileExtractorRegistry;

    public AtsController(OptimizeResumeUseCase optimizeResumeUseCase,
                         FileTextExtractionRegistry fileExtractionRegistry) {
        this.optimizeResumeUseCase = optimizeResumeUseCase;
        this.fileExtractorRegistry = fileExtractionRegistry;
    }

    /**
     * The Core Optimization Engine
     * React calls this when the user clicks "Optimize Resume".
     */
    @PostMapping(value = "/optimize", consumes = "multipart/form-data")
    public ResponseEntity<OptimizeResponseDto> optimizeResume(
            @RequestParam(value = "resumeFile", required = false) MultipartFile resumeFile,
            @RequestParam(value = "resumeText", required = false) String resumeText,
            @RequestParam(value = "jobDescription", required = false) String jobDescription,
            @RequestParam("modelName") String modelName,
            @RequestParam("generateDocument") boolean generateDocument,
            @RequestParam(value = "targetFormat", required = false) String targetFormat
    ) {

        // 1. Resolve the text dynamically through our Factory
        String finalResumeText;
        if (resumeFile != null && !resumeFile.isEmpty()) {
            finalResumeText = fileExtractorRegistry.extractText(resumeFile); // <-- Strategy Execution
        } else if (resumeText != null && !resumeText.isBlank()) {
            finalResumeText = resumeText;
        } else {
            throw new IllegalArgumentException("You must provide either a resume file or raw resume text.");
        }

        // 2. Translate to Domain Object
        Optional<DocumentFormat> format = Optional.empty();
        if (generateDocument && targetFormat != null && !targetFormat.isBlank()) {
            format = Optional.of(DocumentFormat.valueOf(targetFormat.toUpperCase()));
        }

        OptimizationRequest request = new OptimizationRequest(
                finalResumeText,
                Optional.ofNullable(jobDescription),
                modelName,
                generateDocument,
                format
        );

        // 3. Execute Business Logic
        AtsResult result = optimizeResumeUseCase.optimizeResume(request);

        // 4. Translate Result back to DTO
        String base64File = null;
        if (result.documentBytes() != null) {
            base64File = Base64.getEncoder().encodeToString(result.documentBytes());
        }

        OptimizeResponseDto responseDto = new OptimizeResponseDto(
                result.report(),
                base64File,
                result.extension()
        );

        return ResponseEntity.ok(responseDto);
    }
}