package com.ape.ats.resume_optimizer.application.ports.inbound;

import com.ape.ats.resume_optimizer.domain.model.AtsResult;
import com.ape.ats.resume_optimizer.domain.model.OptimizationRequest;

/**
 * INBOUND PORT (Driving)
 * The primary use case of the application. External actors (like a REST Controller)
 * call this interface to trigger the business logic.
 */
public interface OptimizeResumeUseCase {

    /**
     * Processes a raw resume against an optional job description to generate
     * an ATS score, suggestions, and optionally a newly formatted document.
     *
     * @param request The immutable data record containing user inputs.
     * @return The final result containing the report and optional file bytes.
     */
    AtsResult optimizeResume(OptimizationRequest request);
}
