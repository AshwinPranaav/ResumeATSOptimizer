package com.ape.ats.resume_optimizer.domain.model;

import java.util.List;

/**
 * Record used to automatically map the JSON returned by the local Ollama model into a strongly-typed Java object.
 * @param atsScore 
 * @param missingKeywords
 * @param formattingIssues
 * @param actionableSuggestions
 * @param optimizedResumeContent
 */
public record AtsReport(
        int atsScore,
        List<String> missingKeywords,
        List<String> formattingIssues,
        List<String> actionableSuggestions,
        // The fully rewritten resume text based on the job description
        String optimizedResumeContent
) {}
