package com.forge.builder.service;

import com.forge.builder.domain.ComponentCategory;
import com.forge.builder.domain.ComponentPart;
import com.forge.builder.domain.FormFactor;
import com.forge.builder.domain.PrebuiltTemplate;
import com.forge.builder.repository.ComponentPartRepository;
import com.forge.builder.repository.PrebuiltTemplateRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class CatalogSeeder implements CommandLineRunner {
    private final ComponentPartRepository componentPartRepository;
    private final PrebuiltTemplateRepository prebuiltTemplateRepository;

    public CatalogSeeder(ComponentPartRepository componentPartRepository, PrebuiltTemplateRepository prebuiltTemplateRepository) {
        this.componentPartRepository = componentPartRepository;
        this.prebuiltTemplateRepository = prebuiltTemplateRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Map<String, ComponentPart> parts = new HashMap<>();
        for (ComponentPart seed : componentSeeds()) {
            ComponentPart saved = componentPartRepository.findByCategoryAndName(seed.getCategory(), seed.getName())
                    .map(existing -> {
                        existing.updateFromCatalogSeed(seed);
                        return existing;
                    })
                    .orElseGet(() -> componentPartRepository.save(seed));
            parts.put(saved.getName(), saved);
        }
        for (PrebuiltTemplate template : templateSeeds(parts)) {
            if (prebuiltTemplateRepository.findByName(template.getName()).isEmpty()) {
                prebuiltTemplateRepository.save(template);
            }
        }
    }

    static List<ComponentPart> componentSeeds() {
        List<ComponentPart> parts = new ArrayList<>();
        parts.add(part(ComponentCategory.CPU, "Ryzen 7 7800X3D", "8-Core · 4.2 GHz · AM5", 30999, 95, 120, "AM5", null, null, null, null, null, null));
        parts.add(part(ComponentCategory.CPU, "Ryzen 5 7600", "6-Core · 3.8 GHz · AM5", 15999, 75, 88, "AM5", null, null, null, null, null, null));
        parts.add(part(ComponentCategory.CPU, "Core i7-14700K", "20-Core · 3.4 GHz · LGA1700", 31999, 93, 253, "LGA1700", null, null, null, null, null, null));

        parts.add(part(ComponentCategory.GPU, "GeForce RTX 4070 SUPER", "12 GB GDDR6X · 2.5 GHz", 49999, 89, 220, null, null, null, null, 267, null, null));
        parts.add(part(ComponentCategory.GPU, "Radeon RX 7900 GRE", "16 GB GDDR6 · 2.2 GHz", 45999, 87, 260, null, null, null, null, 320, null, null));
        parts.add(part(ComponentCategory.GPU, "GeForce RTX 4060 Ti", "8 GB GDDR6 · 2.5 GHz", 32499, 69, 165, null, null, null, null, 244, null, null));

        parts.add(motherboard("MSI MAG B650 Tomahawk", "ATX · Wi-Fi 6E · AM5", 16499, 90, 55, "AM5", "DDR5", "ATX", 4, 3, 4));
        parts.add(motherboard("ASUS TUF B650-PLUS", "ATX · Wi-Fi 6 · AM5", 14999, 85, 55, "AM5", "DDR5", "ATX", 4, 3, 4));
        parts.add(motherboard("Gigabyte Z790 AORUS Elite", "ATX · Wi-Fi 6E · LGA1700", 19999, 93, 65, "LGA1700", "DDR5", "ATX", 4, 4, 6));

        parts.add(memory("G.Skill Flare X5", "32 GB (2×16) · DDR5-6000", 8699, 88, 10, "DDR5", 32, 2));
        parts.add(memory("Corsair Vengeance", "32 GB (2×16) · DDR5-5600", 7499, 82, 10, "DDR5", 32, 2));
        parts.add(memory("Kingston Fury Beast", "64 GB (2×32) · DDR5-6000", 15999, 94, 15, "DDR5", 64, 2));

        parts.add(storage("Samsung 990 PRO", "2 TB · PCIe 4.0 NVMe · 7,450 MB/s", 13999, 96, 8, "M.2 NVMe SSD"));
        parts.add(storage("WD Black SN770", "1 TB · PCIe 4.0 NVMe · 5,150 MB/s", 6499, 78, 7, "M.2 NVMe SSD"));
        parts.add(storage("Crucial T500", "2 TB · PCIe 4.0 NVMe · 7,400 MB/s", 12499, 92, 8, "M.2 NVMe SSD"));

        parts.add(part(ComponentCategory.PSU, "Corsair RM850e", "850 W · 80+ Gold · Fully modular", 9999, 92, 0, null, null, null, null, null, null, 850));
        parts.add(part(ComponentCategory.PSU, "be quiet! Pure Power 12 M", "750 W · 80+ Gold · ATX 3.0", 8999, 87, 0, null, null, null, null, null, null, 750));
        parts.add(part(ComponentCategory.PSU, "Seasonic Focus GX-1000", "1000 W · 80+ Gold · Fully modular", 13499, 95, 0, null, null, null, null, null, null, 1000));

        parts.add(pcCase("Lian Li O11 Dynamic EVO", "Mid tower · Tempered glass · ATX", 12499, 92, EnumSet.allOf(FormFactor.class), 426, 2, 4));
        parts.add(pcCase("Fractal North", "Mid tower · Mesh · ATX", 11499, 89, EnumSet.of(FormFactor.ATX, FormFactor.MICRO_ATX, FormFactor.MINI_ITX), 355, 2, 2));
        parts.add(pcCase("NZXT H6 Flow", "Mid tower · Panoramic glass · ATX", 8999, 86, EnumSet.of(FormFactor.ATX, FormFactor.MICRO_ATX, FormFactor.MINI_ITX), 365, 2, 2));

        parts.add(part(ComponentCategory.COOLER, "Arctic Liquid Freezer III 360", "360 mm AIO · ARGB", 10999, 96, 10, null, null, null, null, null, null, null));
        parts.add(part(ComponentCategory.COOLER, "Thermalright Peerless Assassin", "Dual tower · 120 mm fans", 3299, 82, 5, null, null, null, null, null, null, null));
        parts.add(part(ComponentCategory.COOLER, "NZXT Kraken 240", "240 mm AIO · LCD display", 11999, 90, 12, null, null, null, null, null, null, null));
        parts.addAll(additionalParts());
        return parts;
    }

    private static List<ComponentPart> additionalParts() {
        List<ComponentPart> parts = new ArrayList<>();

        parts.add(cpu("Ryzen 5 7500F", "6-Core · AM5", 14999, 72, 65, "AM5"));
        parts.add(cpu("Ryzen 5 7600X", "6-Core · AM5", 18999, 78, 105, "AM5"));
        parts.add(cpu("Ryzen 7 7700", "8-Core · AM5", 22999, 83, 65, "AM5"));
        parts.add(cpu("Ryzen 7 7700X", "8-Core · AM5", 26999, 86, 105, "AM5"));
        parts.add(cpu("Ryzen 9 7900", "12-Core · AM5", 32999, 90, 65, "AM5"));
        parts.add(cpu("Ryzen 9 7900X", "12-Core · AM5", 36999, 92, 170, "AM5"));
        parts.add(cpu("Ryzen 9 7950X", "16-Core · AM5", 51999, 97, 170, "AM5"));
        parts.add(cpu("Ryzen 5 9600X", "6-Core · Zen 5 · AM5", 24999, 84, 65, "AM5"));
        parts.add(cpu("Ryzen 7 9700X", "8-Core · Zen 5 · AM5", 33999, 90, 65, "AM5"));
        parts.add(cpu("Ryzen 9 9900X", "12-Core · Zen 5 · AM5", 44999, 96, 120, "AM5"));
        parts.add(cpu("Core i5-12400F", "6-Core · LGA1700", 11999, 67, 117, "LGA1700"));
        parts.add(cpu("Core i5-13400F", "10-Core · LGA1700", 17999, 76, 148, "LGA1700"));
        parts.add(cpu("Core i5-13600K", "14-Core · LGA1700", 24999, 86, 181, "LGA1700"));
        parts.add(cpu("Core i5-14600K", "14-Core · LGA1700", 27999, 89, 181, "LGA1700"));
        parts.add(cpu("Core i7-13700K", "16-Core · LGA1700", 32999, 92, 253, "LGA1700"));
        parts.add(cpu("Core i9-13900K", "24-Core · LGA1700", 44999, 97, 253, "LGA1700"));
        parts.add(cpu("Core i9-14900K", "24-Core · LGA1700", 49999, 98, 253, "LGA1700"));

        parts.add(gpu("GeForce RTX 5090", "32 GB GDDR7 · PCIe 5.0", 229999, 100, 575, 304));
        parts.add(gpu("GeForce RTX 5080", "16 GB GDDR7 · PCIe 5.0", 119999, 96, 360, 304));
        parts.add(gpu("GeForce RTX 5070 Ti", "16 GB GDDR7 · PCIe 5.0", 89999, 93, 300, 304));
        parts.add(gpu("GeForce RTX 5070", "12 GB GDDR7 · PCIe 5.0", 69999, 89, 250, 267));
        parts.add(gpu("GeForce RTX 5060 Ti 16GB", "16 GB GDDR7 · PCIe 5.0", 54999, 80, 180, 245));
        parts.add(gpu("GeForce RTX 5060", "8 GB GDDR7 · PCIe 5.0", 36999, 72, 145, 230));
        parts.add(gpu("GeForce RTX 4090", "24 GB GDDR6X · PCIe 4.0", 189999, 99, 450, 304));
        parts.add(gpu("GeForce RTX 4080 SUPER", "16 GB GDDR6X · PCIe 4.0", 109999, 95, 320, 304));
        parts.add(gpu("GeForce RTX 4070 Ti SUPER", "16 GB GDDR6X · PCIe 4.0", 84999, 92, 285, 305));
        parts.add(gpu("GeForce RTX 4070 Ti", "12 GB GDDR6X · PCIe 4.0", 74999, 90, 285, 285));
        parts.add(gpu("GeForce RTX 4070", "12 GB GDDR6X · PCIe 4.0", 59999, 86, 200, 267));
        parts.add(gpu("GeForce RTX 4060 Ti 16GB", "16 GB GDDR6 · PCIe 4.0", 42999, 73, 165, 244));
        parts.add(gpu("Radeon RX 9070 XT", "16 GB GDDR6 · PCIe 5.0", 79999, 92, 304, 330));
        parts.add(gpu("Radeon RX 9070", "16 GB GDDR6 · PCIe 5.0", 69999, 87, 220, 304));
        parts.add(gpu("Radeon RX 7900 XTX", "24 GB GDDR6 · PCIe 4.0", 99999, 96, 355, 287));
        parts.add(gpu("Radeon RX 7900 XT", "20 GB GDDR6 · PCIe 4.0", 84999, 91, 315, 276));
        parts.add(gpu("Radeon RX 7800 XT", "16 GB GDDR6 · PCIe 4.0", 57999, 84, 263, 267));

        parts.add(motherboard("MSI MPG X870E Carbon WiFi", "E-ATX · Wi-Fi 7 · AM5", 52999, 98, 65, "AM5", "DDR5", "E-ATX", 4, 5, 4));
        parts.add(motherboard("ASUS ROG Crosshair X870E Hero", "ATX · Wi-Fi 7 · AM5", 69999, 100, 65, "AM5", "DDR5", "ATX", 4, 5, 4));
        parts.add(motherboard("Gigabyte X870 AORUS Elite", "ATX · Wi-Fi 7 · AM5", 34999, 94, 65, "AM5", "DDR5", "ATX", 4, 4, 4));
        parts.add(motherboard("ASUS TUF Gaming X870-PLUS", "ATX · Wi-Fi 7 · AM5", 32999, 93, 65, "AM5", "DDR5", "ATX", 4, 4, 4));
        parts.add(motherboard("MSI MAG X670E Tomahawk WiFi", "ATX · Wi-Fi 6E · AM5", 28999, 92, 65, "AM5", "DDR5", "ATX", 4, 4, 6));
        parts.add(motherboard("Gigabyte B650 AORUS Elite AX", "ATX · Wi-Fi 6E · AM5", 21999, 88, 55, "AM5", "DDR5", "ATX", 4, 3, 4));
        parts.add(motherboard("ASRock B650E Steel Legend WiFi", "ATX · Wi-Fi 6E · AM5", 25999, 90, 55, "AM5", "DDR5", "ATX", 4, 3, 4));
        parts.add(motherboard("ASUS ROG Strix B650E-F Gaming WiFi", "ATX · Wi-Fi 6E · AM5", 27999, 91, 55, "AM5", "DDR5", "ATX", 4, 3, 4));
        parts.add(motherboard("ASRock B650M Pro RS", "Micro-ATX · AM5", 14999, 82, 50, "AM5", "DDR5", "Micro-ATX", 4, 2, 4));
        parts.add(motherboard("ASUS Prime B650M-A WiFi II", "Micro-ATX · Wi-Fi 6 · AM5", 15999, 83, 50, "AM5", "DDR5", "Micro-ATX", 4, 2, 4));
        parts.add(motherboard("ASRock A620M-HDV/M.2+", "Micro-ATX · AM5", 8999, 72, 45, "AM5", "DDR5", "Micro-ATX", 2, 2, 4));
        parts.add(motherboard("MSI PRO A620M-E", "Micro-ATX · AM5", 7999, 70, 45, "AM5", "DDR5", "Micro-ATX", 2, 1, 4));
        parts.add(motherboard("ASUS ROG Maximus Z790 Hero", "ATX · Wi-Fi 7 · LGA1700", 64999, 99, 65, "LGA1700", "DDR5", "ATX", 4, 5, 6));
        parts.add(motherboard("MSI MAG Z790 Tomahawk WiFi", "ATX · Wi-Fi 6E · LGA1700", 31999, 92, 65, "LGA1700", "DDR5", "ATX", 4, 4, 7));
        parts.add(motherboard("ASUS TUF Z790-PLUS D4", "ATX · Wi-Fi 6 · LGA1700", 24999, 86, 60, "LGA1700", "DDR4", "ATX", 4, 4, 4));
        parts.add(motherboard("MSI PRO B760M-A WiFi DDR4", "Micro-ATX · LGA1700", 16999, 80, 50, "LGA1700", "DDR4", "Micro-ATX", 4, 2, 4));
        parts.add(motherboard("Gigabyte Z790 UD AX", "ATX · Wi-Fi 6E · LGA1700", 23999, 87, 60, "LGA1700", "DDR5", "ATX", 4, 3, 6));

        parts.add(memory("Corsair Vengeance 32GB DDR5-6000", "32 GB (2×16) · DDR5-6000", 8999, 89, 10, "DDR5", 32, 2));
        parts.add(memory("Kingston Fury Beast 32GB DDR5-6000", "32 GB (2×16) · DDR5-6000", 8299, 87, 10, "DDR5", 32, 2));
        parts.add(memory("TeamGroup T-Force Delta RGB 32GB", "32 GB (2×16) · DDR5-6000 · RGB", 9999, 90, 12, "DDR5", 32, 2));
        parts.add(memory("G.Skill Trident Z5 Neo 32GB", "32 GB (2×16) · DDR5-6000 · AMD EXPO", 10999, 91, 10, "DDR5", 32, 2));
        parts.add(memory("Crucial Pro 32GB DDR5-5600", "32 GB (2×16) · DDR5-5600", 7299, 81, 10, "DDR5", 32, 2));
        parts.add(memory("Corsair Vengeance 64GB DDR5-6000", "64 GB (2×32) · DDR5-6000", 17999, 94, 15, "DDR5", 64, 2));
        parts.add(memory("Kingston Fury Beast 64GB DDR5-5600", "64 GB (2×32) · DDR5-5600", 15999, 90, 15, "DDR5", 64, 2));
        parts.add(memory("G.Skill Trident Z5 RGB 64GB", "64 GB (2×32) · DDR5-6400 · RGB", 21999, 96, 15, "DDR5", 64, 2));
        parts.add(memory("TeamGroup T-Create Expert 64GB", "64 GB (2×32) · DDR5-6000", 16999, 92, 15, "DDR5", 64, 2));
        parts.add(memory("Corsair Vengeance 96GB DDR5", "96 GB (2×48) · DDR5-6000", 25999, 97, 18, "DDR5", 96, 2));
        parts.add(memory("G.Skill Ripjaws V 16GB", "16 GB (2×8) · DDR4-3600", 3999, 64, 8, "DDR4", 16, 2));
        parts.add(memory("Corsair Vengeance LPX 16GB", "16 GB (2×8) · DDR4-3200", 3499, 60, 8, "DDR4", 16, 2));
        parts.add(memory("Kingston Fury Beast 32GB DDR4", "32 GB (2×16) · DDR4-3600", 6499, 72, 10, "DDR4", 32, 2));
        parts.add(memory("TeamGroup T-Force Vulcan Z 32GB", "32 GB (2×16) · DDR4-3200", 5999, 68, 10, "DDR4", 32, 2));
        parts.add(memory("G.Skill Ripjaws V 64GB", "64 GB (2×32) · DDR4-3600", 10999, 78, 14, "DDR4", 64, 2));
        parts.add(memory("Corsair Vengeance LPX 64GB", "64 GB (2×32) · DDR4-3200", 9999, 75, 14, "DDR4", 64, 2));
        parts.add(memory("Kingston Fury Beast 16GB DDR5", "16 GB (2×8) · DDR5-5200", 4499, 66, 8, "DDR5", 16, 2));

        parts.add(storage("WD Black SN850X 1TB", "1 TB · PCIe 4.0 NVMe · 7,300 MB/s", 8999, 84, 7, "M.2 NVMe SSD"));
        parts.add(storage("WD Black SN850X 2TB", "2 TB · PCIe 4.0 NVMe · 7,300 MB/s", 14999, 94, 8, "M.2 NVMe SSD"));
        parts.add(storage("Kingston KC3000 1TB", "1 TB · PCIe 4.0 NVMe · 7,000 MB/s", 8499, 82, 7, "M.2 NVMe SSD"));
        parts.add(storage("Kingston KC3000 2TB", "2 TB · PCIe 4.0 NVMe · 7,000 MB/s", 13999, 91, 8, "M.2 NVMe SSD"));
        parts.add(storage("Crucial P3 Plus 1TB", "1 TB · PCIe 4.0 NVMe · 5,000 MB/s", 5999, 74, 6, "M.2 NVMe SSD"));
        parts.add(storage("Crucial P3 Plus 2TB", "2 TB · PCIe 4.0 NVMe · 5,000 MB/s", 9999, 78, 7, "M.2 NVMe SSD"));
        parts.add(storage("Samsung 990 EVO Plus 1TB", "1 TB · PCIe 4.0 NVMe · 7,150 MB/s", 9999, 85, 7, "M.2 NVMe SSD"));
        parts.add(storage("Samsung 990 EVO Plus 2TB", "2 TB · PCIe 4.0 NVMe · 7,250 MB/s", 15999, 92, 8, "M.2 NVMe SSD"));
        parts.add(storage("Lexar NM790 1TB", "1 TB · PCIe 4.0 NVMe · 7,400 MB/s", 7499, 80, 6, "M.2 NVMe SSD"));
        parts.add(storage("Lexar NM790 2TB", "2 TB · PCIe 4.0 NVMe · 7,400 MB/s", 11999, 89, 7, "M.2 NVMe SSD"));
        parts.add(storage("Samsung 870 EVO 1TB", "1 TB · SATA SSD · 560 MB/s", 9999, 70, 4, "SATA SSD"));
        parts.add(storage("Crucial MX500 1TB", "1 TB · SATA SSD · 560 MB/s", 8499, 68, 4, "SATA SSD"));
        parts.add(storage("WD Blue SA510 1TB", "1 TB · SATA SSD · 560 MB/s", 7999, 65, 4, "SATA SSD"));
        parts.add(storage("Kingston KC600 1TB", "1 TB · SATA SSD · 550 MB/s", 8999, 67, 4, "SATA SSD"));
        parts.add(storage("Seagate BarraCuda 2TB", "2 TB · 3.5-inch SATA HDD · 7,200 RPM", 5499, 42, 6, "SATA HDD"));
        parts.add(storage("WD Blue 4TB", "4 TB · 3.5-inch SATA HDD · 5,400 RPM", 8999, 46, 6, "SATA HDD"));
        parts.add(storage("Toshiba P300 2TB", "2 TB · 3.5-inch SATA HDD · 7,200 RPM", 5999, 43, 6, "SATA HDD"));

        parts.add(cooler("DeepCool AK620", "Dual-tower air cooler · 2×120 mm fans", 6499, 86, 6));
        parts.add(cooler("Noctua NH-D15 chromax.black", "Dual-tower air cooler · 2×140 mm fans", 12999, 96, 6));
        parts.add(cooler("be quiet! Dark Rock Pro 5", "Dual-tower air cooler · 2×135 mm fans", 11999, 93, 5));
        parts.add(cooler("Thermalright Phantom Spirit 120 SE", "Dual-tower air cooler · 2×120 mm fans", 4999, 89, 6));
        parts.add(cooler("Cooler Master Hyper 212 Halo", "Single-tower air cooler · 120 mm fan", 3499, 65, 4));
        parts.add(cooler("DeepCool AK400", "Single-tower air cooler · 120 mm fan", 2499, 68, 3));
        parts.add(cooler("Noctua NH-U12S redux", "Single-tower air cooler · 120 mm fan", 5999, 75, 3));
        parts.add(cooler("Cooler Master MasterLiquid 240L Core", "240 mm liquid cooler · ARGB", 6999, 78, 10));
        parts.add(cooler("DeepCool LS520 SE", "240 mm liquid cooler · ARGB", 8999, 85, 10));
        parts.add(cooler("Corsair H100i RGB Elite", "240 mm liquid cooler · ARGB", 12999, 87, 12));
        parts.add(cooler("Arctic Liquid Freezer III 240", "240 mm liquid cooler · VRM fan", 8999, 90, 10));
        parts.add(cooler("Arctic Liquid Freezer III 420", "420 mm liquid cooler · VRM fan", 15999, 99, 14));
        parts.add(cooler("Lian Li Galahad II Trinity 360", "360 mm liquid cooler · ARGB", 14999, 94, 14));
        parts.add(cooler("DeepCool LS720 SE", "360 mm liquid cooler · ARGB", 11999, 92, 14));
        parts.add(cooler("Corsair iCUE H150i Elite Capellix XT", "360 mm liquid cooler · LCD/ARGB", 24999, 95, 16));
        parts.add(cooler("Cooler Master MasterLiquid 360 Atmos", "360 mm liquid cooler · ARGB", 16999, 91, 14));
        parts.add(cooler("be quiet! Pure Loop 2 FX 360", "360 mm liquid cooler · ARGB", 17999, 93, 14));

        parts.add(psu("Corsair RM750e", "750 W · 80+ Gold · ATX 3.0", 8999, 88, 750));
        parts.add(psu("Corsair RM650e", "650 W · 80+ Gold · Fully modular", 7499, 82, 650));
        parts.add(psu("Corsair RM1000e", "1000 W · 80+ Gold · ATX 3.0", 13999, 94, 1000));
        parts.add(psu("Corsair HX1200", "1200 W · 80+ Platinum · Fully modular", 24999, 98, 1200));
        parts.add(psu("Seasonic Focus GX-750", "750 W · 80+ Gold · Fully modular", 9999, 89, 750));
        parts.add(psu("Seasonic Focus GX-850", "850 W · 80+ Gold · Fully modular", 11499, 92, 850));
        parts.add(psu("Seasonic Vertex GX-1000", "1000 W · 80+ Gold · ATX 3.0", 17999, 96, 1000));
        parts.add(psu("Seasonic Vertex PX-1200", "1200 W · 80+ Platinum · ATX 3.0", 27999, 99, 1200));
        parts.add(psu("be quiet! Pure Power 12 M 850W", "850 W · 80+ Gold · ATX 3.0", 10999, 90, 850));
        parts.add(psu("be quiet! Straight Power 12 1000W", "1000 W · 80+ Platinum · ATX 3.0", 19999, 97, 1000));
        parts.add(psu("MSI MAG A650BN", "650 W · 80+ Bronze · ATX", 4999, 68, 650));
        parts.add(psu("MSI MAG A750GL PCIE5", "750 W · 80+ Gold · PCIe 5.0", 8499, 86, 750));
        parts.add(psu("MSI MPG A850G PCIE5", "850 W · 80+ Gold · PCIe 5.0", 11999, 91, 850));
        parts.add(psu("Cooler Master MWE Gold 650 V2", "650 W · 80+ Gold · ATX", 6499, 76, 650));
        parts.add(psu("Cooler Master MWE Gold 850 V2", "850 W · 80+ Gold · ATX", 8999, 85, 850));
        parts.add(psu("Thermaltake Toughpower GF A3 1050W", "1050 W · 80+ Gold · ATX 3.0", 15999, 93, 1050));
        parts.add(psu("Antec NeoECO Gold 850W", "850 W · 80+ Gold · Fully modular", 8999, 84, 850));

        parts.add(pcCase("Fractal Design Meshify 2", "Mid tower · Mesh · ATX", 15999, 91, EnumSet.of(FormFactor.E_ATX, FormFactor.ATX, FormFactor.MICRO_ATX, FormFactor.MINI_ITX), 491, 6, 2));
        parts.add(pcCase("Fractal Design Pop Air", "Mid tower · Mesh · ATX", 8999, 82, EnumSet.of(FormFactor.ATX, FormFactor.MICRO_ATX, FormFactor.MINI_ITX), 405, 2, 2));
        parts.add(pcCase("Fractal Design Torrent", "Mid tower · High-airflow · ATX", 18999, 96, EnumSet.of(FormFactor.E_ATX, FormFactor.ATX, FormFactor.MICRO_ATX, FormFactor.MINI_ITX), 423, 2, 4));
        parts.add(pcCase("NZXT H5 Flow", "Mid tower · Mesh · ATX", 8999, 85, EnumSet.of(FormFactor.ATX, FormFactor.MICRO_ATX, FormFactor.MINI_ITX), 365, 2, 2));
        parts.add(pcCase("NZXT H7 Flow", "Mid tower · High-airflow · ATX", 12999, 90, EnumSet.of(FormFactor.E_ATX, FormFactor.ATX, FormFactor.MICRO_ATX, FormFactor.MINI_ITX), 400, 2, 4));
        parts.add(pcCase("Corsair 4000D Airflow", "Mid tower · Mesh · ATX", 9999, 87, EnumSet.of(FormFactor.ATX, FormFactor.MICRO_ATX, FormFactor.MINI_ITX), 360, 2, 2));
        parts.add(pcCase("Corsair 5000D Airflow", "Mid tower · Mesh · ATX", 15999, 92, EnumSet.of(FormFactor.E_ATX, FormFactor.ATX, FormFactor.MICRO_ATX, FormFactor.MINI_ITX), 420, 2, 4));
        parts.add(pcCase("Lian Li Lancool 216", "Mid tower · High-airflow · ATX", 10999, 91, EnumSet.of(FormFactor.E_ATX, FormFactor.ATX, FormFactor.MICRO_ATX, FormFactor.MINI_ITX), 392, 2, 2));
        parts.add(pcCase("Lian Li Lancool III", "Mid tower · Mesh · ATX", 16999, 94, EnumSet.of(FormFactor.E_ATX, FormFactor.ATX, FormFactor.MICRO_ATX, FormFactor.MINI_ITX), 435, 4, 4));
        parts.add(pcCase("Phanteks Eclipse G360A", "Mid tower · Mesh · ATX", 8999, 84, EnumSet.of(FormFactor.ATX, FormFactor.MICRO_ATX, FormFactor.MINI_ITX), 400, 2, 2));
        parts.add(pcCase("Phanteks NV5", "Mid tower · Panoramic glass · ATX", 13999, 88, EnumSet.of(FormFactor.E_ATX, FormFactor.ATX, FormFactor.MICRO_ATX, FormFactor.MINI_ITX), 440, 2, 2));
        parts.add(pcCase("Montech Air 903 Max", "Mid tower · High-airflow · ATX", 7499, 83, EnumSet.of(FormFactor.E_ATX, FormFactor.ATX, FormFactor.MICRO_ATX, FormFactor.MINI_ITX), 400, 2, 2));
        parts.add(pcCase("Montech Sky Two", "Mid tower · Panoramic glass · ATX", 9999, 84, EnumSet.of(FormFactor.ATX, FormFactor.MICRO_ATX, FormFactor.MINI_ITX), 400, 2, 2));
        parts.add(pcCase("Cooler Master TD500 Mesh V2", "Mid tower · Mesh · ATX", 10999, 86, EnumSet.of(FormFactor.ATX, FormFactor.MICRO_ATX, FormFactor.MINI_ITX), 410, 2, 2));
        parts.add(pcCase("Cooler Master HAF 500", "Mid tower · High-airflow · ATX", 12999, 89, EnumSet.of(FormFactor.E_ATX, FormFactor.ATX, FormFactor.MICRO_ATX, FormFactor.MINI_ITX), 410, 2, 4));
        parts.add(pcCase("ASUS TUF Gaming GT502", "Mid tower · Dual-chamber · ATX", 14999, 90, EnumSet.of(FormFactor.E_ATX, FormFactor.ATX, FormFactor.MICRO_ATX, FormFactor.MINI_ITX), 400, 2, 4));
        parts.add(pcCase("DeepCool CH560 Digital", "Mid tower · Mesh · ATX", 10999, 87, EnumSet.of(FormFactor.ATX, FormFactor.MICRO_ATX, FormFactor.MINI_ITX), 380, 2, 2));

        return parts;
    }

    private static ComponentPart cpu(String name, String detail, int price, int score, int tdp, String socket) {
        return part(ComponentCategory.CPU, name, detail, price, score, tdp, socket, null, null, null, null, null, null);
    }

    private static ComponentPart gpu(String name, String detail, int price, int score, int tdp, int length) {
        return part(ComponentCategory.GPU, name, detail, price, score, tdp, null, null, null, null, length, null, null);
    }

    private static ComponentPart motherboard(
            String name, String detail, int price, int score, int tdp, String socket, String ramType,
            String formFactor, int memorySlots, int m2Slots, int sataPorts) {
        ComponentPart.HardwareDetails details = new ComponentPart.HardwareDetails(
                memorySlots, m2Slots, sataPorts, null, null, null, null, null,
                List.of("4 × USB-A (rear)", "2 × USB-A 3.x (rear)", "1 × USB-C (rear)",
                        "1 × HDMI", "1 × DisplayPort", "1 × 2.5 Gb Ethernet", "5 × audio jack"));
        return part(ComponentCategory.MOTHERBOARD, name, detail, price, score, tdp, socket, ramType, formFactor,
                null, null, null, null, details);
    }

    private static ComponentPart memory(
            String name, String detail, int price, int score, int tdp, String ramType, int capacityGb, int moduleCount) {
        ComponentPart.HardwareDetails details = new ComponentPart.HardwareDetails(
                null, null, null, null, null, capacityGb, moduleCount, null, List.of());
        return part(ComponentCategory.RAM, name, detail, price, score, tdp, null, ramType, null,
                null, null, null, null, details);
    }

    private static ComponentPart storage(
            String name, String detail, int price, int score, int tdp, String storageInterface) {
        ComponentPart.HardwareDetails details = new ComponentPart.HardwareDetails(
                null, null, null, null, null, null, null, storageInterface, List.of());
        return part(ComponentCategory.STORAGE, name, detail, price, score, tdp, null, null, null,
                null, null, null, null, details);
    }

    private static ComponentPart cooler(String name, String detail, int price, int score, int tdp) {
        return part(ComponentCategory.COOLER, name, detail, price, score, tdp, null, null, null, null, null, null, null);
    }

    private static ComponentPart psu(String name, String detail, int price, int score, int capacityWatts) {
        return part(ComponentCategory.PSU, name, detail, price, score, 0, null, null, null, null, null, null, capacityWatts);
    }

    private static ComponentPart pcCase(
            String name, String detail, int price, int score, java.util.Set<FormFactor> supportedFormFactors,
            int maxGpuLengthMm, int hddBays, int ssdBays) {
        ComponentPart.HardwareDetails details = new ComponentPart.HardwareDetails(
                null, null, null, hddBays, ssdBays, null, null, null,
                List.of("2 × USB-A 3.x (front)", "1 × USB-C (front)", "1 × audio combo (front)"));
        return part(ComponentCategory.CASE, name, detail, price, score, 0, null, null, null,
                supportedFormFactors, null, maxGpuLengthMm, null, details);
    }

    private static List<PrebuiltTemplate> templateSeeds(Map<String, ComponentPart> parts) {
        return List.of(
                template(parts, "The Starter", "1080p ESPORTS", "1080p", "Fast frames, smart value, and room to grow.", 83999, 64, PrebuiltTemplate.Accent.mint,
                        "Ryzen 5 7600", "GeForce RTX 4060 Ti", "MSI MAG B650 Tomahawk", "G.Skill Flare X5", "WD Black SN770", "Thermalright Peerless Assassin", "be quiet! Pure Power 12 M", "Fractal North"),
                template(parts, "The Sweet Spot", "1440p AAA ULTRA", "1440p", "A balanced high-refresh gaming setup.", 141999, 86, PrebuiltTemplate.Accent.violet,
                        "Ryzen 7 7800X3D", "GeForce RTX 4070 SUPER", "MSI MAG B650 Tomahawk", "G.Skill Flare X5", "Samsung 990 PRO", "Arctic Liquid Freezer III 360", "Corsair RM850e", "Lian Li O11 Dynamic EVO"),
                template(parts, "AI/ML Workstation", "CREATOR · AI/ML", "Workstation", "More memory and GPU headroom for demanding work.", 179999, 89, PrebuiltTemplate.Accent.blue,
                        "Core i7-14700K", "Radeon RX 7900 GRE", "Gigabyte Z790 AORUS Elite", "Kingston Fury Beast", "Samsung 990 PRO", "Arctic Liquid Freezer III 360", "Seasonic Focus GX-1000", "Lian Li O11 Dynamic EVO"),
                template(parts, "The Overkill", "4K CREATOR RIG", "4K", "High-end gaming and creation, built to push pixels.", 172999, 91, PrebuiltTemplate.Accent.orange,
                        "Core i7-14700K", "Radeon RX 7900 GRE", "Gigabyte Z790 AORUS Elite", "Kingston Fury Beast", "Samsung 990 PRO", "Arctic Liquid Freezer III 360", "Seasonic Focus GX-1000", "Lian Li O11 Dynamic EVO"));
    }

    private static PrebuiltTemplate template(Map<String, ComponentPart> catalog, String name, String tagline, String target, String description, int price, int score, PrebuiltTemplate.Accent accent, String... names) {
        List<ComponentPart> selected = new ArrayList<>();
        for (String partName : names) {
            ComponentPart part = catalog.get(partName);
            if (part == null) throw new IllegalStateException("Unknown seeded component: " + partName);
            selected.add(part);
        }
        return new PrebuiltTemplate(name, tagline, target, description, money(price), score, accent, selected);
    }

    private static ComponentPart part(ComponentCategory category, String name, String detail, int price, int score, int tdp, String socket, String ramType, String formFactor, java.util.Set<FormFactor> supported, Integer length, Integer maxGpu, Integer psuCapacity) {
        return part(category, name, detail, price, score, tdp, socket, ramType, formFactor,
                supported, length, maxGpu, psuCapacity, ComponentPart.HardwareDetails.empty());
    }

    private static ComponentPart part(
            ComponentCategory category,
            String name,
            String detail,
            int price,
            int score,
            int tdp,
            String socket,
            String ramType,
            String formFactor,
            java.util.Set<FormFactor> supported,
            Integer length,
            Integer maxGpu,
            Integer psuCapacity,
            ComponentPart.HardwareDetails hardwareDetails) {
        FormFactor boardFormFactor = formFactor == null ? null : FormFactor.valueOf(formFactor.replace('-', '_').toUpperCase());
        return new ComponentPart(category, name, detail, money(price), score, tdp, socket, ramType, boardFormFactor,
                supported, length, maxGpu, psuCapacity, hardwareDetails);
    }

    private static BigDecimal money(int amount) {
        return BigDecimal.valueOf(amount).setScale(2);
    }
}
