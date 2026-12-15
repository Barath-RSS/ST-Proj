package com.forge.builder.service;

import com.forge.builder.domain.ComponentCategory;
import com.forge.builder.domain.ComponentPart;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CatalogSeederTest {
    @Test
    void seedsAtLeastTwentyComponentsForEveryCategory() {
        List<ComponentPart> parts = CatalogSeeder.componentSeeds();
        Map<ComponentCategory, Long> counts = parts.stream()
                .collect(Collectors.groupingBy(
                        part -> part.getCategory(),
                        Collectors.counting()));

        for (ComponentCategory category : ComponentCategory.values()) {
            assertTrue(counts.getOrDefault(category, 0L) >= 20,
                    () -> category + " has fewer than 20 catalog entries");
        }

        assertTrue(parts.stream().filter(part -> part.getCategory() == ComponentCategory.MOTHERBOARD)
                        .allMatch(part -> part.getMemorySlots() != null && part.getM2Slots() != null
                                && part.getSataPorts() != null && !part.getIoPorts().isEmpty()),
                "Motherboards must include slot and port details");
        assertTrue(parts.stream().filter(part -> part.getCategory() == ComponentCategory.RAM)
                        .allMatch(part -> part.getMemoryCapacityGb() != null && part.getMemoryModuleCount() != null),
                "Memory kits must include capacity and module count");
        assertTrue(parts.stream().filter(part -> part.getCategory() == ComponentCategory.STORAGE)
                        .allMatch(part -> part.getStorageInterface() != null),
                "Storage components must identify their interface");
        assertTrue(parts.stream().filter(part -> part.getCategory() == ComponentCategory.CASE)
                        .allMatch(part -> part.getHddBays() != null && part.getSsdBays() != null
                                && part.getMaxGpuLengthMm() != null && !part.getIoPorts().isEmpty()),
                "Cases must include drive-bay and I/O details");
    }
}
