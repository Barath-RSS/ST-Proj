package com.forge.builder.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RenameBuildRequest(@NotBlank @Size(max = 120) String name) {}
