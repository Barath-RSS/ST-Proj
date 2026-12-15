package com.forge.builder.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record SavedBuildRequest(
        @NotBlank @Size(max = 120) String name,
        @NotEmpty List<@NotNull Long> componentIds) {}
