package com.ape.ats.resume_optimizer.application.ports.outbound;

import com.ape.ats.resume_optimizer.domain.model.AtsReport;

import java.util.Optional;

/**
 * OUTBOUND PORT (Driven)
 * Defines the contract for the AI client. The core application uses this
 * to fetch the ATS evaluation without knowing if the Client is LangChain4J,
 * Spring AI, or a direct API call.
 */
public interface LlmClientPort {

    /**
     * Sends the text to the LLM to generate a structured evaluation.
     *
     * @param rawResumeText The extracted text from the uploaded resume.
     * @param jobDescriptionText The target job description (if provided).
     * @param modelName The specific local model to run (e.g., "llama3").
     * @return A strongly-typed Java object containing the LLM's structured JSON response.
     */
    AtsReport evaluate(String rawResumeText, Optional<String> jobDescriptionText, String modelName);
}
