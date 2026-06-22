package com.ape.ats.resume_optimizer.infrastructure.outbound.llm.model;

import com.ape.ats.resume_optimizer.application.ports.outbound.ModelDiscoveryPort;
import com.ape.ats.resume_optimizer.domain.model.LlmModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@ConditionalOnProperty(name = "llm.active-provider", havingValue = "ollama", matchIfMissing = true)
public class OllamaDiscoveryAdapter implements ModelDiscoveryPort {
    
    private final RestClient restClient;

    public OllamaDiscoveryAdapter(@Value("${ollama.base-url:http://localhost:11434}") String ollamaBaseUrl) {
        // Initialize the standard RestClient pointing directly to your local Ollama server
        this.restClient = RestClient.builder()
                .baseUrl(ollamaBaseUrl)
                .build();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<LlmModel> discoverAvailableModels() {
        Map<String, Object> response = restClient.get()
                .uri("/api/tags")
                .retrieve()
                .body(Map.class);

        if (response == null || !response.containsKey("models")) {
            return List.of();
        }

        List<Map<String, Object>> modelsList = (List<Map<String, Object>>) response.get("models");

        return modelsList.stream()
                // We map the Ollama 'name' to our generic name, and hardcode the provider 
                // because this specific adapter only talks to Ollama.
                .map(modelMap -> new LlmModel((String) modelMap.get("name"), "Local Ollama"))
                .collect(Collectors.toList());
    }
}
