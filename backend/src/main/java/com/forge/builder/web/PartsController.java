package com.forge.builder.web;

import com.forge.builder.domain.ComponentPart;
import com.forge.builder.repository.ComponentPartRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/parts")
public class PartsController {
    private final ComponentPartRepository componentPartRepository;

    public PartsController(ComponentPartRepository componentPartRepository) {
        this.componentPartRepository = componentPartRepository;
    }

    @GetMapping
    public List<ComponentPart> listParts() {
        return componentPartRepository.findAllByOrderByCategoryAscNameAsc();
    }
}
