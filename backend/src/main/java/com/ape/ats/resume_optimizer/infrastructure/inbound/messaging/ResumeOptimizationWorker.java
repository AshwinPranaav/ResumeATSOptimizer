package com.ape.ats.resume_optimizer.infrastructure.inbound.messaging;

import com.ape.ats.resume_optimizer.application.ports.inbound.OptimizeResumeUseCase;
import com.ape.ats.resume_optimizer.domain.model.AtsResult;
import com.ape.ats.resume_optimizer.domain.model.DocumentFormat;
import com.ape.ats.resume_optimizer.domain.model.OptimizationRequest;
import com.ape.ats.resume_optimizer.infrastructure.inbound.messaging.config.RabbitMQConfig;
import com.ape.ats.resume_optimizer.infrastructure.inbound.messaging.dto.OptimizationTaskMessage;
import com.ape.ats.resume_optimizer.infrastructure.outbound.database.ResumeTaskRepository;
import com.ape.ats.resume_optimizer.infrastructure.outbound.database.entity.ResumeTaskEntity;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Base64;
import java.util.Optional;

@Component
public class ResumeOptimizationWorker {

    private static final Logger log = LoggerFactory.getLogger(ResumeOptimizationWorker.class);
    private final OptimizeResumeUseCase optimizeResumeUseCase;
    private final ResumeTaskRepository resumeTaskRepository;
    private final ObjectMapper objectMapper;

    public ResumeOptimizationWorker(OptimizeResumeUseCase optimizeResumeUseCase,
                                    ResumeTaskRepository resumeTaskRepository,
                                    ObjectMapper objectMapper) {
        this.optimizeResumeUseCase = optimizeResumeUseCase;
        this.resumeTaskRepository = resumeTaskRepository;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitMQConfig.MAIN_QUEUE)
    public void processOptimizationTask(OptimizationTaskMessage task) {
        log.info("Worker started processing Task ID: {}", task.trackingId());

        try {
            Optional<DocumentFormat> format = Optional.empty();
            if (task.generateDocument() && task.targetFormat() != null) {
                format = Optional.of(DocumentFormat.valueOf(task.targetFormat().toUpperCase()));
            }
            // 1. Run the LLM
            OptimizationRequest request = new OptimizationRequest(
                    task.rawResumeText(),
                    Optional.ofNullable(task.jobDescriptionText()),
                    task.modelName(),
                    task.generateDocument(),
                    format
            );
            AtsResult result = optimizeResumeUseCase.optimizeResume(request);

            // 2. Serialize the report to JSON
            String reportJson = objectMapper.writeValueAsString(result.report());
            String base64File = result.documentBytes() != null ? Base64.getEncoder().encodeToString(result.documentBytes()) : null;

            // 3. Update the Database row to COMPLETED
            ResumeTaskEntity entity = resumeTaskRepository.findById(task.trackingId())
                    .orElseThrow(() -> new RuntimeException("Task not found in DB"));

            entity.setStatus("COMPLETED");
            entity.setReportJson(reportJson);
            entity.setDocumentBase64(base64File);
            entity.setExtension(result.extension());

            resumeTaskRepository.save(entity);

            log.info("Worker successfully completed Task ID: {}", task.trackingId());

        } catch (Exception e) {
            log.error("Failed to process Task ID: {}", task.trackingId(), e);

            // Mark as FAILED in the DB so the frontend stops polling!
            resumeTaskRepository.findById(task.trackingId()).ifPresent(entity -> {
                entity.setStatus("FAILED");
                resumeTaskRepository.save(entity);
            });

            throw new RuntimeException("Task failed, triggering DLQ routing", e);
        }
    }
}