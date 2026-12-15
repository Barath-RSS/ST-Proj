package com.forge.builder.web.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record BuildEvaluationResponse(
        boolean compatible,
        List<String> compatibilityIssues,
        int overallScore,
        int cpuBottleneckPercent,
        int gpuBottleneckPercent,
        Map<String, Map<String, Integer>> estimatedFps,
        List<UpgradeRecommendationResponse> recommendations,
        BigDecimal totalPriceInr,
        int estimatedTdpWatts,
        int requiredPsuWatts,
        String buildType,
        Integer powerHeadroomWatts,
        Integer powerHeadroomPercent,
        Integer ramSlotsRemaining,
        Integer m2SlotsRemaining,
        Integer sataPortsRemaining,
        Integer hddBaysRemaining,
        Integer ssdBaysRemaining,
        List<String> ioPorts) {}
