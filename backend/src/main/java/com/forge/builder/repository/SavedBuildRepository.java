package com.forge.builder.repository;

import com.forge.builder.domain.SavedBuild;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SavedBuildRepository extends JpaRepository<SavedBuild, Long> {
    List<SavedBuild> findAllByUserIdOrderByUpdatedAtDesc(Long userId);
    Optional<SavedBuild> findByIdAndUserId(Long id, Long userId);
}
