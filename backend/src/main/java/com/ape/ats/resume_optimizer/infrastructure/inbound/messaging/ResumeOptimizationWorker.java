package com.ape.ats.resume_optimizer.infrastructure.inbound.messaging;

import com.ape.ats.resume_optimizer.application.ports.inbound.OptimizeResumeUseCase;
import com.ape.ats.resume_optimizer.application.ports.outbound.TaskStoragePort;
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
    private final TaskStoragePort taskStoragePort;
    private final ObjectMapper objectMapper;

    public ResumeOptimizationWorker(OptimizeResumeUseCase optimizeResumeUseCase,
                                    TaskStoragePort taskStoragePort,
                                    ObjectMapper objectMapper) {
        this.optimizeResumeUseCase = optimizeResumeUseCase;
        this.taskStoragePort = taskStoragePort;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitMQConfig.MAIN_QUEUE)
    public void processOptimizationTask(OptimizationTaskMessage task) {
        log.info("Worker started processing Task ID: {}", task.trackingId());

        // 1. FAIL FAST: Verify the DB record exists BEFORE doing any heavy lifting.
        // If this throws, it skips the catch block below and goes straight to the DLQ.
        // The React frontend will receive a 404 from the polling endpoint and stop polling.
        boolean isGuest = task.userId() != null && task.userId().startsWith("guest_");
        ResumeTaskEntity entity = taskStoragePort.getTask(task.trackingId(), isGuest)
                .orElseThrow(() -> new RuntimeException("CRITICAL: Task ID " + task.trackingId() + " not found in DB."));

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
            entity.setStatus("COMPLETED");
            entity.setReportJson(reportJson);
            entity.setDocumentBase64(base64File);
            entity.setExtension(result.extension());

            taskStoragePort.saveTask(entity, isGuest);

            log.info("Worker successfully completed Task ID: {}", task.trackingId());

        } catch (Exception e) {
            log.error("Failed to process Task ID: {}", task.trackingId(), e);

            // Mark as FAILED in the DB so the frontend stops polling!
            entity.setStatus("FAILED");
            taskStoragePort.saveTask(entity, isGuest);

            // Throw to trigger RabbitMQ DLQ routing
            throw new RuntimeException("Task failed, triggering DLQ routing", e);
        }
    }
}