package com.forge.builder.service;

import com.forge.builder.domain.ComponentCategory;
import com.forge.builder.domain.ComponentPart;
import com.forge.builder.repository.ComponentPartRepository;
import com.forge.builder.web.dto.BuildEvaluationResponse;
import com.forge.builder.web.dto.UpgradeRecommendationResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Locale;

@Service
public class BuildEvaluationService {
    private static final List<String> GAMES = List.of(
            "Counter-Strike 2", "Cyberpunk 2077", "Apex Legends", "Baldur's Gate 3");
    private final ComponentPartRepository componentPartRepository;
    private final BuildCompatibilityService compatibilityService = new BuildCompatibilityService();

    public BuildEvaluationService(ComponentPartRepository componentPartRepository) {
        this.componentPartRepository = componentPartRepository;
    }

    @Transactional(readOnly = true)
    public BuildEvaluationResponse evaluateIds(List<Long> componentIds) {
        if (componentIds.stream().distinct().count() != componentIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A component can only be selected once.");
        }
        List<ComponentPart> parts = componentPartRepository.findAllById(componentIds);
        if (parts.size() != componentIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more selected components do not exist.");
        }
        return evaluate(parts);
    }

    @Transactional(readOnly = true)
    public BuildEvaluationResponse evaluate(Collection<ComponentPart> parts) {
        var compatibility = compatibilityService.validate(parts);
        Map<ComponentCategory, ComponentPart> byCategory = toMap(parts);
        ComponentPart motherboard = byCategory.get(ComponentCategory.MOTHERBOARD);
        ComponentPart memory = byCategory.get(ComponentCategory.RAM);
        ComponentPart storage = byCategory.get(ComponentCategory.STORAGE);
        ComponentPart pcCase = byCategory.get(ComponentCategory.CASE);
        ComponentPart psu = byCategory.get(ComponentCategory.PSU);
        String storageInterface = storage == null ? null : storage.getStorageInterface();
        boolean usesM2 = storageInterface != null && storageInterface.startsWith("M.2");
        boolean usesSata = storageInterface != null && storageInterface.startsWith("SATA");
        boolean usesHddBay = storageInterface != null && storageInterface.contains("HDD");
        boolean usesSsdBay = storageInterface != null
                && storageInterface.startsWith("SATA")
                && storageInterface.contains("SSD");
        Integer psuCapacity = psu == null ? null : psu.getPsuCapacityWatts();
        Integer headroomWatts = psuCapacity == null ? null : psuCapacity - compatibility.tdpWatts();
        Integer headroomPercent = psuCapacity == null || psuCapacity == 0
                ? null
                : (int) Math.round(headroomWatts * 100.0 / psuCapacity);
        List<String> ioPorts = new ArrayList<>();
        if (motherboard != null) ioPorts.addAll(motherboard.getIoPorts());
        if (pcCase != null) ioPorts.addAll(pcCase.getIoPorts());
        ioPorts = ioPorts.stream().filter(Objects::nonNull).distinct().toList();
        return new BuildEvaluationResponse(
                compatibility.compatible(),
                compatibility.issues(),
                score(parts),
                bottleneck(parts, ComponentCategory.CPU),
                bottleneck(parts, ComponentCategory.GPU),
                estimateFps(parts),
                recommendations(parts, compatibility.issues().size()),
                parts.stream().map(ComponentPart::getPriceInr).reduce(BigDecimal.ZERO, BigDecimal::add),
                compatibility.tdpWatts(),
                compatibility.requiredPsuWatts(),
                buildType(parts),
                headroomWatts,
                headroomPercent,
                remaining(motherboard == null ? null : motherboard.getMemorySlots(),
                        memory == null ? 0 : orZero(memory.getMemoryModuleCount())),
                remaining(motherboard == null ? null : motherboard.getM2Slots(), usesM2 ? 1 : 0),
                remaining(motherboard == null ? null : motherboard.getSataPorts(), usesSata ? 1 : 0),
                remaining(pcCase == null ? null : pcCase.getHddBays(), usesHddBay ? 1 : 0),
                remaining(pcCase == null ? null : pcCase.getSsdBays(), usesSsdBay ? 1 : 0),
                ioPorts);
    }

    private String buildType(Collection<ComponentPart> parts) {
        Map<ComponentCategory, ComponentPart> byCategory = toMap(parts);
        if (!byCategory.containsKey(ComponentCategory.CPU) || !byCategory.containsKey(ComponentCategory.GPU)) {
            return "Select a CPU and GPU to estimate the build type.";
        }
        int buildScore = score(parts);
        if (buildScore >= 88) return "Enthusiast 4K gaming and creator build";
        if (buildScore >= 75) return "High-refresh 1440p gaming build";
        if (buildScore >= 60) return "1440p gaming and general-purpose build";
        return "1080p gaming and everyday build";
    }

    private static Integer remaining(Integer capacity, Integer occupied) {
        return capacity == null ? null : Math.max(0, capacity - (occupied == null ? 0 : occupied));
    }

    private static int orZero(Integer value) {
        return value == null ? 0 : value;
    }

    public int score(Collection<ComponentPart> parts) {
        Map<ComponentCategory, ComponentPart> byCategory = toMap(parts);
        ComponentPart cpu = byCategory.get(ComponentCategory.CPU);
        ComponentPart gpu = byCategory.get(ComponentCategory.GPU);
        if (cpu == null && gpu == null) {
            return (int) Math.round(parts.stream().mapToInt(ComponentPart::getBenchmarkScore).average().orElse(0));
        }
        double coreScore = (cpu == null ? 0 : cpu.getBenchmarkScore() * 0.42)
                + (gpu == null ? 0 : gpu.getBenchmarkScore() * 0.58);
        long coreCount = (cpu == null ? 0 : 1) + (gpu == null ? 0 : 1);
        if (coreCount == 1) {
            coreScore /= cpu == null ? 0.58 : 0.42;
        }
        double secondaryAverage = parts.stream()
                .filter(part -> part.getCategory() != ComponentCategory.CPU && part.getCategory() != ComponentCategory.GPU)
                .mapToInt(ComponentPart::getBenchmarkScore).average().orElse(coreScore);
        return (int) Math.round(Math.max(0, Math.min(100, coreScore * 0.82 + secondaryAverage * 0.18)));
    }

    private int bottleneck(Collection<ComponentPart> parts, ComponentCategory lowerCategory) {
        Map<ComponentCategory, ComponentPart> byCategory = toMap(parts);
        ComponentPart cpu = byCategory.get(ComponentCategory.CPU);
        ComponentPart gpu = byCategory.get(ComponentCategory.GPU);
        if (cpu == null || gpu == null) return 0;
        int lower = Math.min(cpu.getBenchmarkScore(), gpu.getBenchmarkScore());
        int higher = Math.max(cpu.getBenchmarkScore(), gpu.getBenchmarkScore());
        if (higher == 0 || lower == higher) return 0;
        int gap = (int) Math.round((higher - lower) * 100.0 / higher);
        return (lowerCategory == ComponentCategory.CPU && cpu.getBenchmarkScore() < gpu.getBenchmarkScore())
                || (lowerCategory == ComponentCategory.GPU && gpu.getBenchmarkScore() < cpu.getBenchmarkScore()) ? gap : 0;
    }

    private Map<String, Map<String, Integer>> estimateFps(Collection<ComponentPart> parts) {
        Map<ComponentCategory, ComponentPart> byCategory = toMap(parts);
        int cpuScore = byCategory.getOrDefault(ComponentCategory.CPU, emptyPart()).getBenchmarkScore();
        int gpuScore = byCategory.getOrDefault(ComponentCategory.GPU, emptyPart()).getBenchmarkScore();
        Map<String, Map<String, Integer>> result = new LinkedHashMap<>();
        Map<String, Double> resolutionScale = Map.of("1080p", 1.0, "1440p", 0.72, "4K", 0.44);
        Map<String, double[]> gameScale = Map.of(
                GAMES.get(0), new double[]{1.18, 1.02},
                GAMES.get(1), new double[]{0.62, 0.79},
                GAMES.get(2), new double[]{0.88, 0.93},
                GAMES.get(3), new double[]{0.92, 0.74});
        for (Map.Entry<String, Double> resolution : resolutionScale.entrySet()) {
            Map<String, Integer> fpsByGame = new LinkedHashMap<>();
            for (String game : GAMES) {
                double[] multipliers = gameScale.get(game);
                int fps = cpuScore == 0 || gpuScore == 0
                        ? 0
                        : (int) Math.round((cpuScore * multipliers[0] * 0.8 + gpuScore * multipliers[1] * 1.6) * resolution.getValue());
                fpsByGame.put(game, fps);
            }
            result.put(resolution.getKey(), fpsByGame);
        }
        return result;
    }

    private List<UpgradeRecommendationResponse> recommendations(Collection<ComponentPart> parts, int existingIssueCount) {
        Map<ComponentCategory, ComponentPart> byCategory = toMap(parts);
        List<UpgradeRecommendationResponse> candidates = new ArrayList<>();
        int currentScore = score(parts);
        for (ComponentPart current : parts) {
            List<ComponentPart> alternatives = componentPartRepository.findAllByCategoryOrderByBenchmarkScoreDesc(current.getCategory());
            for (ComponentPart suggestion : alternatives) {
                if (Objects.equals(suggestion.getId(), current.getId())
                        || suggestion.getBenchmarkScore() <= current.getBenchmarkScore()) continue;
                Collection<ComponentPart> swapped = new ArrayList<>(parts);
                swapped.removeIf(part -> part.getCategory() == current.getCategory());
                swapped.add(suggestion);
                var swappedCompatibility = compatibilityService.validate(swapped);
                if (swappedCompatibility.issues().size() > existingIssueCount) continue;
                int gain = score(swapped) - currentScore;
                if (gain <= 0) continue;
                candidates.add(new UpgradeRecommendationResponse(
                        current.getCategory(),
                        current.getId(),
                        suggestion,
                        gain,
                        upgradeReason(current.getCategory(), current, suggestion)));
                break;
            }
        }
        return candidates.stream()
                .sorted(Comparator.comparingInt(UpgradeRecommendationResponse::scoreGain).reversed())
                .limit(3)
                .toList();
    }

    private static String upgradeReason(
            ComponentCategory category,
            ComponentPart current,
            ComponentPart suggestion) {
        String categoryName = category.name().charAt(0)
                + category.name().substring(1).toLowerCase(Locale.ROOT).replace('_', ' ');
        return categoryName + " upgrade from " + current.getName() + " to "
                + suggestion.getName() + " adds benchmark performance with no new compatibility issue.";
    }

    private static Map<ComponentCategory, ComponentPart> toMap(Collection<ComponentPart> parts) {
        Map<ComponentCategory, ComponentPart> byCategory = new EnumMap<>(ComponentCategory.class);
        for (ComponentPart part : parts) byCategory.put(part.getCategory(), part);
        return byCategory;
    }

    private static ComponentPart emptyPart() {
        return new ComponentPart(ComponentCategory.CPU, "", "", BigDecimal.ZERO, 0, 0, null, null, null, null, null, null, null);
    }
}
