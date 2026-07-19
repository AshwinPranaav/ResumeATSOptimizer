import axios from 'axios';
import type { LlmModel, OptimizeRequest, OptimizeResponse, TaskSummary } from './types';

// Create an Axios instance pointing to your Spring Boot server
const apiClient = axios.create({
    baseURL: 'http://localhost:8080/api/v1/ats',
    headers: {
        'Content-Type': 'application/json',
    },
});

export const AtsClient = {
    /**
     * Hits Endpoint 1: GET /api/v1/ats/models
     * Fetches the dynamic list of local Ollama models.
     */
    getModels: async (): Promise<LlmModel[]> => {
        const response = await apiClient.get<LlmModel[]>('/models');
        return response.data;
    },

    /**
     * Hits Endpoint 2: POST /api/v1/ats/optimize
     * Submits the job and returns the trackingId from the 202 ACCEPTED response.
     */
    submitOptimizationJob: async (request: OptimizeRequest): Promise<string> => {
        const formData = new FormData();

        if (request.resumeFile) formData.append('resumeFile', request.resumeFile);
        else if (request.resumeText) formData.append('resumeText', request.resumeText);

        if (request.jobDescription) formData.append('jobDescription', request.jobDescription);
        formData.append('modelName', request.modelName);
        formData.append('generateDocument', String(request.generateDocument));
        
        if (request.targetFormat) formData.append('targetFormat', request.targetFormat);

        // Expecting { trackingId: "uuid..." }
        const response = await apiClient.post<{ trackingId: string }>('/optimize', formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
        });
        
        return response.data.trackingId;
    },

    /**
     * Hits Endpoint 3: GET /api/v1/ats/status/{trackingId}
     * Polls the database to see if the RabbitMQ worker is finished.
     */
    checkJobStatus: async (trackingId: string): Promise<{ status: 'PROCESSING' | 'COMPLETED', data?: OptimizeResponse }> => {
        const response = await apiClient.get(`/status/${trackingId}`);
        
        // Spring Boot returns 202 ACCEPTED if the job is still PENDING
        if (response.status === 202) {
            return { status: 'PROCESSING' };
        }
        
        // Spring Boot returns 200 OK if the job is COMPLETED
        return { status: 'COMPLETED', data: response.data };
    },

    /**
     * Fetches the history for registered users. 
     * Will throw a 403 if called by a guest.
     */
    getHistory: async (): Promise<TaskSummary[]> => {
        const response = await apiClient.get<TaskSummary[]>('/history');
        return response.data;
    },

    /**
     * Deletes a specific optimization record permanently.
     */
    deleteHistory: async (trackingId: string): Promise<void> => {
        await apiClient.delete(`/history/${trackingId}`);
    }
};