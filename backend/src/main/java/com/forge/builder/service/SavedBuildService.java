package com.forge.builder.service;

import com.forge.builder.domain.ComponentPart;
import com.forge.builder.domain.SavedBuild;
import com.forge.builder.domain.User;
import com.forge.builder.repository.ComponentPartRepository;
import com.forge.builder.repository.SavedBuildRepository;
import com.forge.builder.repository.UserRepository;
import com.forge.builder.web.dto.RenameBuildRequest;
import com.forge.builder.web.dto.SavedBuildRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;

@Service
public class SavedBuildService {
    private final SavedBuildRepository savedBuildRepository;
    private final UserRepository userRepository;
    private final ComponentPartRepository componentPartRepository;
    private final BuildEvaluationService buildEvaluationService;

    public SavedBuildService(
            SavedBuildRepository savedBuildRepository,
            UserRepository userRepository,
            ComponentPartRepository componentPartRepository,
            BuildEvaluationService buildEvaluationService) {
        this.savedBuildRepository = savedBuildRepository;
        this.userRepository = userRepository;
        this.componentPartRepository = componentPartRepository;
        this.buildEvaluationService = buildEvaluationService;
    }

    @Transactional(readOnly = true)
    public List<SavedBuild> list(Long userId) {
        return savedBuildRepository.findAllByUserIdOrderByUpdatedAtDesc(userId);
    }

    @Transactional
    public SavedBuild create(Long userId, SavedBuildRequest request) {
        List<ComponentPart> components = getComponents(request.componentIds());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account no longer exists."));
        var report = buildEvaluationService.evaluate(components);
        return savedBuildRepository.save(new SavedBuild(
                user, request.name().trim(), components, report.totalPriceInr(), report.overallScore()));
    }

    @Transactional
    public SavedBuild rename(Long userId, Long buildId, RenameBuildRequest request) {
        SavedBuild build = getOwnedBuild(userId, buildId);
        build.rename(request.name().trim());
        return build;
    }

    @Transactional
    public void delete(Long userId, Long buildId) {
        savedBuildRepository.delete(getOwnedBuild(userId, buildId));
    }

    private SavedBuild getOwnedBuild(Long userId, Long buildId) {
        return savedBuildRepository.findByIdAndUserId(buildId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Saved build was not found."));
    }

    private List<ComponentPart> getComponents(List<Long> ids) {
        if (ids.size() != new HashSet<>(ids).size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A component can only be selected once.");
        }
        List<ComponentPart> components = componentPartRepository.findAllById(ids);
        if (components.size() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more selected components do not exist.");
        }
        if (components.stream().map(ComponentPart::getCategory).distinct().count() != components.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose at most one component from each category.");
        }
        return components;
    }
}
