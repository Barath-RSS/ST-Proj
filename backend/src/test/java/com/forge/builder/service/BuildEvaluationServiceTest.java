package com.forge.builder.service;

import com.forge.builder.domain.ComponentCategory;
import com.forge.builder.domain.ComponentPart;
import com.forge.builder.domain.FormFactor;
import com.forge.builder.repository.ComponentPartRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BuildEvaluationServiceTest {
    @Test
    void differentCoreComponentsProduceDifferentScoresAndFps() {
        ComponentPartRepository repository = mock(ComponentPartRepository.class);
        when(repository.findAllByCategoryOrderByBenchmarkScoreDesc(any())).thenReturn(List.of());
        BuildEvaluationService service = new BuildEvaluationService(repository);

        List<ComponentPart> lowBuild = coreBuild(67, 69);
        List<ComponentPart> highBuild = coreBuild(98, 100);

        var lowReport = service.evaluate(lowBuild);
        var highReport = service.evaluate(highBuild);

        assertEquals(true, highReport.overallScore() > lowReport.overallScore());
        assertEquals(true, highReport.estimatedFps().get("1080p").get("Counter-Strike 2")
                > lowReport.estimatedFps().get("1080p").get("Counter-Strike 2"));
    }

    @Test
    void recommenderSuggestsAnActualHigherBenchmarkSwap() {
        ComponentPartRepository repository = mock(ComponentPartRepository.class);
        ComponentPart currentCpu = mock(ComponentPart.class);
        ComponentPart currentGpu = mock(ComponentPart.class);
        ComponentPart betterCpu = mock(ComponentPart.class);

        when(currentCpu.getId()).thenReturn(500L);
        when(currentCpu.getCategory()).thenReturn(ComponentCategory.CPU);
        when(currentCpu.getName()).thenReturn("Low CPU");
        when(currentCpu.getBenchmarkScore()).thenReturn(70);
        when(currentCpu.getSocket()).thenReturn("AM5");
        when(currentCpu.getTdpWatts()).thenReturn(100);
        when(currentCpu.getPriceInr()).thenReturn(BigDecimal.valueOf(100));

        when(currentGpu.getId()).thenReturn(600L);
        when(currentGpu.getCategory()).thenReturn(ComponentCategory.GPU);
        when(currentGpu.getName()).thenReturn("Low GPU");
        when(currentGpu.getBenchmarkScore()).thenReturn(80);
        when(currentGpu.getTdpWatts()).thenReturn(250);
        when(currentGpu.getPriceInr()).thenReturn(BigDecimal.valueOf(100));

        when(betterCpu.getId()).thenReturn(501L);
        when(betterCpu.getCategory()).thenReturn(ComponentCategory.CPU);
        when(betterCpu.getName()).thenReturn("Better CPU");
        when(betterCpu.getBenchmarkScore()).thenReturn(95);
        when(betterCpu.getSocket()).thenReturn("AM5");
        when(betterCpu.getTdpWatts()).thenReturn(170);
        when(betterCpu.getPriceInr()).thenReturn(BigDecimal.valueOf(100));

        when(repository.findAllByCategoryOrderByBenchmarkScoreDesc(ComponentCategory.CPU))
                .thenReturn(List.of(betterCpu));
        when(repository.findAllByCategoryOrderByBenchmarkScoreDesc(ComponentCategory.GPU))
                .thenReturn(List.of());
        BuildEvaluationService service = new BuildEvaluationService(repository);

        var report = service.evaluate(List.of(currentCpu, currentGpu));

        assertEquals(1, report.recommendations().size());
        assertEquals("Better CPU", report.recommendations().get(0).suggestedPart().getName());
    }

    @Test
    void reportsPowerHeadroomPortsAndRemainingUpgradeSlots() {
        ComponentPartRepository repository = mock(ComponentPartRepository.class);
        when(repository.findAllByCategoryOrderByBenchmarkScoreDesc(any())).thenReturn(List.of());
        BuildEvaluationService service = new BuildEvaluationService(repository);

        List<ComponentPart> build = List.of(
                part(ComponentCategory.CPU, "CPU", 90, 100, "AM5", null, null, null,
                        ComponentPart.HardwareDetails.empty()),
                part(ComponentCategory.GPU, "GPU", 85, 200, null, null, null, null,
                        ComponentPart.HardwareDetails.empty()),
                part(ComponentCategory.MOTHERBOARD, "Board", 80, 50, "AM5", "DDR5", FormFactor.ATX, null,
                        new ComponentPart.HardwareDetails(4, 3, 4, null, null, null, null, null,
                                List.of("4 × USB-A (rear)"))),
                part(ComponentCategory.RAM, "Memory", 85, 10, null, "DDR5", null, null,
                        new ComponentPart.HardwareDetails(null, null, null, null, null, 32, 2, null, List.of())),
                part(ComponentCategory.STORAGE, "SSD", 80, 5, null, null, null, null,
                        new ComponentPart.HardwareDetails(null, null, null, null, null, null, null, "M.2 NVMe SSD", List.of())),
                part(ComponentCategory.PSU, "Power", 75, 0, null, null, null, 850,
                        ComponentPart.HardwareDetails.empty()),
                part(ComponentCategory.CASE, "Case", 75, 0, null, null, null, null,
                        new ComponentPart.HardwareDetails(null, null, null, 2, 2, null, null, null,
                                List.of("2 × USB-A (front)"))));

        var report = service.evaluate(build);

        assertEquals(485, report.powerHeadroomWatts());
        assertEquals(57, report.powerHeadroomPercent());
        assertEquals(2, report.ramSlotsRemaining());
        assertEquals(2, report.m2SlotsRemaining());
        assertEquals(4, report.sataPortsRemaining());
        assertEquals(2, report.hddBaysRemaining());
        assertEquals(2, report.ssdBaysRemaining());
        assertEquals(List.of("4 × USB-A (rear)", "2 × USB-A (front)"), report.ioPorts());
        assertEquals("High-refresh 1440p gaming build", report.buildType());
    }

    private static List<ComponentPart> coreBuild(int cpuScore, int gpuScore) {
        return List.of(
                part(ComponentCategory.CPU, "CPU", cpuScore, 100, "AM5", null, null, null,
                        ComponentPart.HardwareDetails.empty()),
                part(ComponentCategory.GPU, "GPU", gpuScore, 250, null, null, null, null,
                        ComponentPart.HardwareDetails.empty()));
    }

    private static ComponentPart part(
            ComponentCategory category,
            String name,
            int score,
            int tdpWatts,
            String socket,
            String ramType,
            FormFactor formFactor,
            Integer psuCapacity,
            ComponentPart.HardwareDetails details) {
        return new ComponentPart(
                category, name, name, BigDecimal.valueOf(100), score, tdpWatts, socket, ramType,
                formFactor, category == ComponentCategory.CASE ? Set.of(FormFactor.ATX) : Set.of(),
                null, category == ComponentCategory.CASE ? 400 : null, psuCapacity, details);
    }
}
