package com.ape.ats.resume_optimizer.infrastructure.inbound.rest;

import com.ape.ats.resume_optimizer.application.ports.inbound.DiscoverModelsUseCase;
import com.ape.ats.resume_optimizer.domain.model.LlmModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ats")
public class ModelController {

    private final DiscoverModelsUseCase discoverModelsUseCase;

    public ModelController(DiscoverModelsUseCase discoverModelsUseCase) {
        this.discoverModelsUseCase = discoverModelsUseCase;
    }

    /**
     * ENDPOINT 1: Dynamic Model Discovery
     * React calls this on page load to populate the Model Dropdown.
     */
    @GetMapping("/models")
    public ResponseEntity<List<LlmModel>> getAvailableModels() {
        return ResponseEntity.ok(discoverModelsUseCase.getAvailableModels());
    }
}
