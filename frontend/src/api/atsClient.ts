import axios from 'axios';
import type { LlmModel, OptimizeRequest, OptimizeResponse } from './types';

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
     * Sends the file/text and job description to the AI engine via multipart/form-data.
     */
    optimizeResume: async (request: OptimizeRequest): Promise<OptimizeResponse> => {
        const formData = new FormData();

        // Append the file if it exists, otherwise append the raw text
        if (request.resumeFile) {
            formData.append('resumeFile', request.resumeFile);
        } else if (request.resumeText) {
            formData.append('resumeText', request.resumeText);
        }

        // Append the rest of the metadata
        if (request.jobDescription) formData.append('jobDescription', request.jobDescription);
        formData.append('modelName', request.modelName);
        formData.append('generateDocument', String(request.generateDocument));
        
        if (request.targetFormat) {
            formData.append('targetFormat', request.targetFormat);
        }

        // Axios automatically sets the correct 'multipart/form-data' boundary headers 
        // when you pass a FormData object.
        const response = await apiClient.post<OptimizeResponse>('/optimize', formData, {
            headers: {
                'Content-Type': 'multipart/form-data',
            }
        });
        
        return response.data;
    }
};