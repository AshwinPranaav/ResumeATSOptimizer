package com.ape.ats.resume_optimizer.application.ports.inbound;

import com.ape.ats.resume_optimizer.domain.model.LlmModel;

import java.util.List;

public interface DiscoverModelsUseCase {
    List<LlmModel> getAvailableModels();
}
