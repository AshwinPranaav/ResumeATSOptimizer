package com.ape.ats.resume_optimizer.application.services;

import com.ape.ats.resume_optimizer.application.ports.inbound.DiscoverModelsUseCase;
import com.ape.ats.resume_optimizer.application.ports.inbound.OptimizeResumeUseCase;
import com.ape.ats.resume_optimizer.application.ports.outbound.DocumentGeneratorPort;
import com.ape.ats.resume_optimizer.application.ports.outbound.LlmClientPort;
import com.ape.ats.resume_optimizer.application.ports.outbound.ModelDiscoveryPort;
import com.ape.ats.resume_optimizer.domain.exception.AtsReportGenerationException;
import com.ape.ats.resume_optimizer.domain.model.AtsReport;
import com.ape.ats.resume_optimizer.domain.model.AtsResult;
import com.ape.ats.resume_optimizer.domain.model.LlmModel;
import com.ape.ats.resume_optimizer.domain.model.OptimizationRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AtsWorkflowService implements OptimizeResumeUseCase, DiscoverModelsUseCase {
    
    private final LlmClientPort llmClientPort;
    private final DocumentGeneratorPort documentGeneratorPort;
    private final ModelDiscoveryPort modelDiscoveryPort;

    public AtsWorkflowService(LlmClientPort llmClientPort, DocumentGeneratorPort documentGeneratorPort, ModelDiscoveryPort modelDiscoveryPort) {
        this.llmClientPort = llmClientPort;
        this.documentGeneratorPort = documentGeneratorPort;
        this.modelDiscoveryPort = modelDiscoveryPort;
    }

    @Override
    public AtsResult optimizeResume(OptimizationRequest request) {
        
        // 1. Delegate the heavy lifting of AI evaluation to the outbound port
        AtsReport report = llmClientPort.evaluate(request.rawResumeText(), request.jobDescriptionText(), request.llmModelName());

        // 2. DEFENSIVE CHECK: Ensure the AI didn't fail silently or return null
        if (report == null) {
            throw new AtsReportGenerationException(
                    "Failed to generate ATS Report. The selected model (" + request.llmModelName() + ") returned an empty response."
            );
        }
        
        // 2. Handle the optional document generation
        byte[] documentBytes = null;
        String extension = null;
        
        if (request.generateDocument() && request.targetFormat().isPresent()) {

            // Because of our check above, we know report is safe to use here
            if (report.optimizedResumeContent() == null || report.optimizedResumeContent().isBlank()) {
                throw new AtsReportGenerationException("The AI successfully scored the resume, but failed to provide the rewritten content for document generation.");
            }
            
            documentBytes = documentGeneratorPort.generateDocument(
                    report.optimizedResumeContent(), 
                    report, 
                    request.targetFormat().get());
            extension = request.targetFormat().get().name().toLowerCase();
        }
        return new AtsResult(report, documentBytes, extension);
    }

    @Override
    public List<LlmModel> getAvailableModels() {
        try {
            return modelDiscoveryPort.discoverAvailableModels();
        } catch (Exception e) {
            // If Ollama is down, return an empty list gracefully rather than crashing the app startup
            return List.of();
        }
    }
}
