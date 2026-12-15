package com.forge.builder.web.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record BuildEvaluationRequest(@NotEmpty List<@NotNull Long> componentIds) {}
