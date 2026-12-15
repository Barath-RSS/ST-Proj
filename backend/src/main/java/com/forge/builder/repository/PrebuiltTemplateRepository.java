package com.forge.builder.repository;

import com.forge.builder.domain.PrebuiltTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PrebuiltTemplateRepository extends JpaRepository<PrebuiltTemplate, Long> {
    List<PrebuiltTemplate> findAllByOrderByIdAsc();
    Optional<PrebuiltTemplate> findByName(String name);
}
