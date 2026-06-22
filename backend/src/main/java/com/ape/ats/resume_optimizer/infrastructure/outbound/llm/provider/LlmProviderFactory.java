package com.ape.ats.resume_optimizer.infrastructure.outbound.llm.provider;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ResponseFormat;
import dev.langchain4j.model.chat.request.ResponseFormatType;
import dev.langchain4j.model.chat.request.json.JsonSchema;
import dev.langchain4j.model.ollama.OllamaChatModel;
//import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class LlmProviderFactory {

    @Value("${llm.active-provider:ollama}")
    private String activeProvider;

    @Value("${ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;

    @Value("${openai.api-key:}")
    private String openAiApiKey;

    public ChatModel createModel(String modelName, JsonSchema schema) {
        if ("openai".equalsIgnoreCase(activeProvider)) {
            /*return OpenAiChatModel.builder()
                    .apiKey(openAiApiKey)
                    .modelName(modelName) // e.g., "gpt-4o"
                    .temperature(0.3)
                    .responseFormat(ResponseFormat.builder()
                            .type(ResponseFormatType.JSON)
                            .jsonSchema(schema)
                            .build())
                    .timeout(Duration.ofMinutes(3))
                    .build();*/
        }

        // Default to Ollama
        return OllamaChatModel.builder()
                .baseUrl(ollamaBaseUrl)
                .modelName(modelName) // e.g., "llama3, mistral" from the UI dropdown
                .temperature(0.3)
                .responseFormat(ResponseFormat.builder()
                        .type(ResponseFormatType.JSON)
                        .jsonSchema(schema)
                        .build())
                .timeout(Duration.ofMinutes(3))
                .build();
    }
}
