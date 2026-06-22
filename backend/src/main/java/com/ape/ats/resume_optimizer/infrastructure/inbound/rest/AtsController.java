package com.ape.ats.resume_optimizer.infrastructure.inbound.rest;

import com.ape.ats.resume_optimizer.domain.model.AtsReport;
import com.ape.ats.resume_optimizer.infrastructure.inbound.messaging.config.RabbitMQConfig;
import com.ape.ats.resume_optimizer.infrastructure.inbound.messaging.dto.OptimizationTaskMessage;
import com.ape.ats.resume_optimizer.infrastructure.inbound.rest.dto.OptimizeResponseDto;
import com.ape.ats.resume_optimizer.infrastructure.inbound.rest.parser.FileTextExtractionRegistry;
import com.ape.ats.resume_optimizer.infrastructure.outbound.database.ResumeTaskRepository;
import com.ape.ats.resume_optimizer.infrastructure.outbound.database.entity.ResumeTaskEntity;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ats")
public class AtsController {
    
    // optimizeResumeUserCase is now part of the ResumeOptimizationWorker
//    private final OptimizeResumeUseCase optimizeResumeUseCase;
    private final FileTextExtractionRegistry fileExtractorRegistry;
    private final RabbitTemplate rabbitTemplate;
    private final ResumeTaskRepository resumeTaskRepository; // NEW
    private final ObjectMapper objectMapper;

    public AtsController(/*OptimizeResumeUseCase optimizeResumeUseCase,*/
                         FileTextExtractionRegistry fileExtractionRegistry,
                         RabbitTemplate rabbitTemplate,
                         ResumeTaskRepository resumeTaskRepository,
                         ObjectMapper objectMapper) {
//        this.optimizeResumeUseCase = optimizeResumeUseCase;
        this.fileExtractorRegistry = fileExtractionRegistry;
        this.rabbitTemplate = rabbitTemplate;
        this.resumeTaskRepository = resumeTaskRepository;
        this.objectMapper = objectMapper;
    }

    @PostMapping(value = "/optimize", consumes = "multipart/form-data")
    public ResponseEntity<Map<String, String>> optimizeResume(
            @RequestParam(value = "resumeFile", required = false) MultipartFile resumeFile,
            @RequestParam(value = "resumeText", required = false) String resumeText,
            @RequestParam(value = "jobDescription", required = false) String jobDescription,
            @RequestParam("modelName") String modelName,
            @RequestParam("generateDocument") boolean generateDocument,
            @RequestParam(value = "targetFormat", required = false) String targetFormat
    ) {
        String trackingId = UUID.randomUUID().toString();
        String finalResumeText = fileExtractorRegistry.extractText(resumeFile); // (simplified)

        // 1. Create the PENDING record in PostgreSQL
        resumeTaskRepository.save(new ResumeTaskEntity(trackingId, "PENDING"));

        // 2. Put message on RabbitMQ
        OptimizationTaskMessage message = new OptimizationTaskMessage(
                trackingId, finalResumeText, jobDescription, modelName, generateDocument, targetFormat
        );
        rabbitTemplate.convertAndSend(RabbitMQConfig.MAIN_EXCHANGE, RabbitMQConfig.MAIN_ROUTING_KEY, message);

        // 3. Return the ID immediately
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of("trackingId", trackingId));
    }

    // --- THE NEW POLLING ENDPOINT ---
    @GetMapping("/status/{trackingId}")
    public ResponseEntity<?> getStatus(@PathVariable String trackingId) throws Exception {

        Optional<ResumeTaskEntity> resumeTaskOpt = resumeTaskRepository.findById(trackingId);

        if (resumeTaskOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Task not found"));
        }

        ResumeTaskEntity task = resumeTaskOpt.get();

        if ("PENDING".equals(task.getStatus())) {
            // Tell React to keep waiting (Status 202)
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of("status", "PROCESSING"));
        }

        if ("FAILED".equals(task.getStatus())) {
            // Tell React it broke (Status 500)
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Optimization failed"));
        }

        // If COMPLETED, deserialize the JSON back to the Record and return the final DTO! (Status 200)
        AtsReport report = objectMapper.readValue(task.getReportJson(), AtsReport.class);
        OptimizeResponseDto responseDto = new OptimizeResponseDto(report, task.getDocumentBase64(), task.getExtension());

        return ResponseEntity.ok(responseDto);
    }

    /**
     * The Core Optimization Engine
     * React calls this when the user clicks "Optimize Resume".
     */
    /*@PostMapping(value = "/optimize", consumes = "multipart/form-data")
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
    }*/
}