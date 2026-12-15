package com.forge.builder.web;

import com.forge.builder.domain.SavedBuild;
import com.forge.builder.security.ForgeUserPrincipal;
import com.forge.builder.service.SavedBuildService;
import com.forge.builder.web.dto.RenameBuildRequest;
import com.forge.builder.web.dto.SavedBuildRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/builds")
public class SavedBuildController {
    private final SavedBuildService savedBuildService;

    public SavedBuildController(SavedBuildService savedBuildService) {
        this.savedBuildService = savedBuildService;
    }

    @GetMapping
    public List<SavedBuild> list(@AuthenticationPrincipal ForgeUserPrincipal principal) {
        return savedBuildService.list(principal.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SavedBuild create(
            @AuthenticationPrincipal ForgeUserPrincipal principal,
            @Valid @RequestBody SavedBuildRequest request) {
        return savedBuildService.create(principal.id(), request);
    }

    @PatchMapping("/{id}")
    public SavedBuild rename(
            @AuthenticationPrincipal ForgeUserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody RenameBuildRequest request) {
        return savedBuildService.rename(principal.id(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal ForgeUserPrincipal principal, @PathVariable Long id) {
        savedBuildService.delete(principal.id(), id);
    }
}
