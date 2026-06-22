package com.ape.ats.resume_optimizer.infrastructure.outbound.llm.model;

import com.ape.ats.resume_optimizer.application.ports.outbound.ModelDiscoveryPort;
import com.ape.ats.resume_optimizer.domain.model.LlmModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConditionalOnProperty(name = "llm.active-provider", havingValue = "openai")
public class OpenAiDiscoveryAdapter implements ModelDiscoveryPort {

    @Override
    public List<LlmModel> discoverAvailableModels() {
        // Return the specific OpenAI models you want your users to be able to select
        return List.of(
                new LlmModel("gpt-4o", "OpenAI"),
                new LlmModel("gpt-4o-mini", "OpenAI"),
                new LlmModel("gpt-4-turbo", "OpenAI")
        );
    }
}