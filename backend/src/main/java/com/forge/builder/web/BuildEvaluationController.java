package com.forge.builder.web;

import com.forge.builder.service.BuildEvaluationService;
import com.forge.builder.web.dto.BuildEvaluationRequest;
import com.forge.builder.web.dto.BuildEvaluationResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/builds")
public class BuildEvaluationController {
    private final BuildEvaluationService buildEvaluationService;

    public BuildEvaluationController(BuildEvaluationService buildEvaluationService) {
        this.buildEvaluationService = buildEvaluationService;
    }

    @PostMapping("/evaluate")
    public BuildEvaluationResponse evaluate(@Valid @RequestBody BuildEvaluationRequest request) {
        return buildEvaluationService.evaluateIds(request.componentIds());
    }
}
