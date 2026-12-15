package com.forge.builder.service;

import com.forge.builder.domain.ComponentCategory;
import com.forge.builder.domain.ComponentPart;
import com.forge.builder.domain.FormFactor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class BuildCompatibilityService {
    public CompatibilityResult validate(Collection<ComponentPart> selected) {
        Map<ComponentCategory, ComponentPart> parts = new EnumMap<>(ComponentCategory.class);
        List<String> issues = new ArrayList<>();
        for (ComponentPart part : selected) {
            ComponentPart previous = parts.put(part.getCategory(), part);
            if (previous != null) {
                issues.add("Choose only one " + part.getCategory().name().toLowerCase() + " component.");
            }
        }

        ComponentPart cpu = parts.get(ComponentCategory.CPU);
        ComponentPart motherboard = parts.get(ComponentCategory.MOTHERBOARD);
        ComponentPart ram = parts.get(ComponentCategory.RAM);
        ComponentPart gpu = parts.get(ComponentCategory.GPU);
        ComponentPart psu = parts.get(ComponentCategory.PSU);
        ComponentPart pcCase = parts.get(ComponentCategory.CASE);

        if (cpu != null && motherboard != null && !equalsIgnoreCase(cpu.getSocket(), motherboard.getSocket())) {
            issues.add("CPU socket " + cpu.getSocket() + " does not match motherboard socket " + motherboard.getSocket() + ".");
        }
        if (ram != null && motherboard != null && !equalsIgnoreCase(ram.getRamType(), motherboard.getRamType())) {
            issues.add(ram.getRamType() + " memory is not supported by this " + motherboard.getRamType() + " motherboard.");
        }
        if (motherboard != null && pcCase != null) {
            FormFactor motherboardFormFactor = motherboard.getFormFactor();
            if (motherboardFormFactor == null || !pcCase.getSupportedFormFactors().contains(motherboardFormFactor)) {
                issues.add(pcCase.getName() + " does not support the selected motherboard form factor.");
            }
        }
        if (gpu != null && pcCase != null && gpu.getLengthMm() != null && pcCase.getMaxGpuLengthMm() != null
                && gpu.getLengthMm() > pcCase.getMaxGpuLengthMm()) {
            issues.add(gpu.getName() + " is " + gpu.getLengthMm() + " mm long; this case supports GPUs up to " + pcCase.getMaxGpuLengthMm() + " mm.");
        }

        int tdpWatts = selected.stream().mapToInt(ComponentPart::getTdpWatts).sum();
        int requiredPsuWatts = (int) (Math.ceil(tdpWatts * 1.25 / 50.0) * 50);
        if (psu != null && psu.getPsuCapacityWatts() != null && psu.getPsuCapacityWatts() < requiredPsuWatts) {
            issues.add("Estimated draw is " + tdpWatts + " W. A " + requiredPsuWatts + " W PSU is recommended for 25% headroom.");
        }
        return new CompatibilityResult(issues, tdpWatts, requiredPsuWatts);
    }

    private static boolean equalsIgnoreCase(String left, String right) {
        return left != null && right != null && left.equalsIgnoreCase(right);
    }

    public record CompatibilityResult(List<String> issues, int tdpWatts, int requiredPsuWatts) {
        public boolean compatible() {
            return issues.isEmpty();
        }
    }
}
