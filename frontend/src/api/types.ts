// Matches the LlmModel Java Record
export interface LlmModel {
    name: string;
    provider: string;
}

// Matches the OptimizeRequestDto Java Record
export interface OptimizeRequest {
    resumeFile?: File | null;      // The physical file
    resumeText?: string;           // The fallback text
    jobDescription: string;
    modelName: string;
    generateDocument: boolean;
    targetFormat?: "PDF" | "DOCX"; 
}

// Matches the AtsReport Java Record
export interface AtsReport {
    atsScore: number;
    missingKeywords: string[];
    formattingIssues: string[];
    actionableSuggestions: string[];
    optimizedResumeContent: string;
}

// Matches the OptimizeResponseDto Java Record
export interface OptimizeResponse {
    report: AtsReport;
    documentBase64: string | null;
    extension: string | null;
}

export interface TaskSummary {
    trackingId: string;
    status: 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED';
}