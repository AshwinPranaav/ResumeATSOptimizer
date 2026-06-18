package com.ape.ats.resume_optimizer.domain.exception;

public class AtsReportGenerationException extends RuntimeException {
    public AtsReportGenerationException(String message) {
        super(message);
    }

    public AtsReportGenerationException(String message, Throwable e) {
        super(message, e);
    }
}
