package com.forge.builder.web;

import com.forge.builder.domain.PrebuiltTemplate;
import com.forge.builder.repository.PrebuiltTemplateRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/prebuilds")
public class PrebuiltController {
    private final PrebuiltTemplateRepository prebuiltTemplateRepository;

    public PrebuiltController(PrebuiltTemplateRepository prebuiltTemplateRepository) {
        this.prebuiltTemplateRepository = prebuiltTemplateRepository;
    }

    @GetMapping
    public List<PrebuiltTemplate> listPrebuilds() {
        return prebuiltTemplateRepository.findAllByOrderByIdAsc();
    }
}
