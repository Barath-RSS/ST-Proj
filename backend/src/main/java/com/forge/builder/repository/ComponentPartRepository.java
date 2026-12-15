package com.forge.builder.repository;

import com.forge.builder.domain.ComponentCategory;
import com.forge.builder.domain.ComponentPart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.List;

public interface ComponentPartRepository extends JpaRepository<ComponentPart, Long> {
    List<ComponentPart> findAllByOrderByCategoryAscNameAsc();
    List<ComponentPart> findAllByCategoryOrderByBenchmarkScoreDesc(ComponentCategory category);
    Optional<ComponentPart> findByCategoryAndName(ComponentCategory category, String name);
}
