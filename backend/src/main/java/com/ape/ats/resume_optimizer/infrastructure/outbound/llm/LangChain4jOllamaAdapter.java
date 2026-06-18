package com.ape.ats.resume_optimizer.infrastructure.outbound.llm;

import com.ape.ats.resume_optimizer.application.ports.outbound.LlmClientPort;
import com.ape.ats.resume_optimizer.domain.model.AtsReport;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ResponseFormat;
import dev.langchain4j.model.chat.request.ResponseFormatType;
import dev.langchain4j.model.chat.request.json.JsonArraySchema;
import dev.langchain4j.model.chat.request.json.JsonIntegerSchema;
import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
import dev.langchain4j.model.chat.request.json.JsonSchema;
import dev.langchain4j.model.chat.request.json.JsonStringSchema;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Component
public class LangChain4jOllamaAdapter implements LlmClientPort {

    @Value("${ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;

    /**
     * INTERNAL INTERFACE: LangChain4J uses this to construct the prompt and map the JSON.
     * We keep it private inside the adapter because the core application shouldn't know about it.
     */
    private interface AtsExtractor {
        @SystemMessage({
                "You are an expert Applicant Tracking System (ATS) optimization engine.",
                "Analyze the provided resume against the job description (if provided).",
                "You MUST return your analysis strictly as a JSON object matching the requested schema.",
                "Ensure the 'optimizedResumeContent' field contains the fully rewritten resume text, tailored to the job."
        })
        @UserMessage("""
            Job Description:
            {{jobDesc}}
            
            Resume:
            {{resume}}
            """)
        AtsReport extract(@V("resume") String resume, @V("jobDesc") String jobDesc);
    }
    
    @Override
    public AtsReport evaluate(String rawResumeText, Optional<String> jobDescriptionText, String modelName) {

        // 1. Manually define the strict schema that matches your AtsReport record
        JsonSchema atsReportSchema = JsonSchema.builder()
                .rootElement(JsonObjectSchema.builder()
                    .addProperty("atsScore", JsonIntegerSchema.builder().description("Score from 0 to 100").build())
                    .addProperty("missingKeywords", JsonArraySchema.builder().items(new JsonStringSchema()).build())
                    .addProperty("formattingIssues", JsonArraySchema.builder().items(new JsonStringSchema()).build())
                    .addProperty("actionableSuggestions", JsonArraySchema.builder().items(new JsonStringSchema()).build())
                    .addProperty("optimizedResumeContent", JsonStringSchema.builder().description("The fully rewritten text").build())
                    .required("atsScore", "missingKeywords", "formattingIssues", "actionableSuggestions", "optimizedResumeContent")
                    .build()
                ).build();
        
        // 2. Build the dynamic connection to Ollama based on the user's model choice
        ChatModel model = OllamaChatModel.builder()
                .baseUrl(ollamaBaseUrl)
                .modelName(modelName)
                .temperature(0.3)
                .responseFormat(ResponseFormat.builder()
                        .type(ResponseFormatType.JSON)
                        .jsonSchema(atsReportSchema)
                        .build())
                .timeout(Duration.ofMinutes(3))
                .build();

        // 3. Create the proxy service using LangChain4J magic
        AtsExtractor extractor = AiServices.create(AtsExtractor.class, model);

        // 4. Resolve the optional job description to a string to avoid template errors
        String jobDesc = jobDescriptionText.orElse("No specific job description provided. Optimize for general industry best practices.");
        
        return extractor.extract(rawResumeText, jobDesc);
    }
}
