package com.forge.builder.web.dto;

import com.forge.builder.domain.ComponentCategory;
import com.forge.builder.domain.ComponentPart;

public record UpgradeRecommendationResponse(
        ComponentCategory category,
        Long currentPartId,
        ComponentPart suggestedPart,
        int scoreGain,
        String reason) {}
