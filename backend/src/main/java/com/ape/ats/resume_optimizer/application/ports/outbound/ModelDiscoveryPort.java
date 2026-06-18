package com.ape.ats.resume_optimizer.application.ports.outbound;

import com.ape.ats.resume_optimizer.domain.model.LlmModel;

import java.util.List;

public interface ModelDiscoveryPort {
    List<LlmModel> discoverAvailableModels();
}
