import type {
  BuildCategory,
  ComponentCategory,
  ComponentPart,
  PCBuild,
  PrebuiltTemplate,
} from "../types/pc";

const products: ComponentPart[] = [
  { id: 1, category: "CPU", name: "Ryzen 7 7800X3D", detail: "8-Core · 4.2 GHz · AM5", priceInr: 30999, benchmarkScore: 95, tdpWatts: 120, socket: "AM5" },
  { id: 2, category: "CPU", name: "Ryzen 5 7600", detail: "6-Core · 3.8 GHz · AM5", priceInr: 15999, benchmarkScore: 75, tdpWatts: 88, socket: "AM5" },
  { id: 3, category: "CPU", name: "Core i7-14700K", detail: "20-Core · 3.4 GHz · LGA1700", priceInr: 31999, benchmarkScore: 93, tdpWatts: 253, socket: "LGA1700" },
  { id: 4, category: "GPU", name: "GeForce RTX 4070 SUPER", detail: "12 GB GDDR6X · 2.5 GHz", priceInr: 49999, benchmarkScore: 89, tdpWatts: 220, lengthMm: 267 },
  { id: 5, category: "GPU", name: "Radeon RX 7900 GRE", detail: "16 GB GDDR6 · 2.2 GHz", priceInr: 45999, benchmarkScore: 87, tdpWatts: 260, lengthMm: 320 },
  { id: 6, category: "GPU", name: "GeForce RTX 4060 Ti", detail: "8 GB GDDR6 · 2.5 GHz", priceInr: 32499, benchmarkScore: 69, tdpWatts: 165, lengthMm: 244 },
  { id: 7, category: "MOTHERBOARD", name: "MSI MAG B650 Tomahawk", detail: "ATX · Wi-Fi 6E · AM5", priceInr: 16499, benchmarkScore: 90, tdpWatts: 55, socket: "AM5", ramType: "DDR5", formFactor: "ATX" },
  { id: 8, category: "MOTHERBOARD", name: "ASUS TUF B650-PLUS", detail: "ATX · Wi-Fi 6 · AM5", priceInr: 14999, benchmarkScore: 85, tdpWatts: 55, socket: "AM5", ramType: "DDR5", formFactor: "ATX" },
  { id: 9, category: "MOTHERBOARD", name: "Gigabyte Z790 AORUS Elite", detail: "ATX · Wi-Fi 6E · LGA1700", priceInr: 19999, benchmarkScore: 93, tdpWatts: 65, socket: "LGA1700", ramType: "DDR5", formFactor: "ATX" },
  { id: 10, category: "RAM", name: "G.Skill Flare X5", detail: "32 GB (2×16) · DDR5-6000", priceInr: 8699, benchmarkScore: 88, tdpWatts: 10, ramType: "DDR5" },
  { id: 11, category: "RAM", name: "Corsair Vengeance", detail: "32 GB (2×16) · DDR5-5600", priceInr: 7499, benchmarkScore: 82, tdpWatts: 10, ramType: "DDR5" },
  { id: 12, category: "RAM", name: "Kingston Fury Beast", detail: "64 GB (2×32) · DDR5-6000", priceInr: 15999, benchmarkScore: 94, tdpWatts: 15, ramType: "DDR5" },
  { id: 13, category: "STORAGE", name: "Samsung 990 PRO", detail: "2 TB · PCIe 4.0 NVMe · 7,450 MB/s", priceInr: 13999, benchmarkScore: 96, tdpWatts: 8 },
  { id: 14, category: "STORAGE", name: "WD Black SN770", detail: "1 TB · PCIe 4.0 NVMe · 5,150 MB/s", priceInr: 6499, benchmarkScore: 78, tdpWatts: 7 },
  { id: 15, category: "STORAGE", name: "Crucial T500", detail: "2 TB · PCIe 4.0 NVMe · 7,400 MB/s", priceInr: 12499, benchmarkScore: 92, tdpWatts: 8 },
  { id: 16, category: "PSU", name: "Corsair RM850e", detail: "850 W · 80+ Gold · Fully modular", priceInr: 9999, benchmarkScore: 92, tdpWatts: 0, psuCapacityWatts: 850 },
  { id: 17, category: "PSU", name: "be quiet! Pure Power 12 M", detail: "750 W · 80+ Gold · ATX 3.0", priceInr: 8999, benchmarkScore: 87, tdpWatts: 0, psuCapacityWatts: 750 },
  { id: 18, category: "PSU", name: "Seasonic Focus GX-1000", detail: "1000 W · 80+ Gold · Fully modular", priceInr: 13499, benchmarkScore: 95, tdpWatts: 0, psuCapacityWatts: 1000 },
  { id: 19, category: "CASE", name: "Lian Li O11 Dynamic EVO", detail: "Mid tower · Tempered glass · ATX", priceInr: 12499, benchmarkScore: 92, tdpWatts: 0, supportedFormFactors: ["E_ATX", "ATX", "MICRO_ATX", "MINI_ITX"], maxGpuLengthMm: 426 },
  { id: 20, category: "CASE", name: "Fractal North", detail: "Mid tower · Mesh · ATX", priceInr: 11499, benchmarkScore: 89, tdpWatts: 0, supportedFormFactors: ["ATX", "MICRO_ATX", "MINI_ITX"], maxGpuLengthMm: 355 },
  { id: 21, category: "CASE", name: "NZXT H6 Flow", detail: "Mid tower · Panoramic glass · ATX", priceInr: 8999, benchmarkScore: 86, tdpWatts: 0, supportedFormFactors: ["ATX", "MICRO_ATX", "MINI_ITX"], maxGpuLengthMm: 365 },
  { id: 22, category: "COOLER", name: "Arctic Liquid Freezer III 360", detail: "360 mm AIO · ARGB", priceInr: 10999, benchmarkScore: 96, tdpWatts: 10 },
  { id: 23, category: "COOLER", name: "Thermalright Peerless Assassin", detail: "Dual tower · 120 mm fans", priceInr: 3299, benchmarkScore: 82, tdpWatts: 5 },
  { id: 24, category: "COOLER", name: "NZXT Kraken 240", detail: "240 mm AIO · LCD display", priceInr: 11999, benchmarkScore: 90, tdpWatts: 12 },
];

export const demoCatalog: ComponentPart[] = products;

export const categoryByBuildKey: Record<BuildCategory, ComponentCategory> = {
  cpu: "CPU",
  motherboard: "MOTHERBOARD",
  ram: "RAM",
  gpu: "GPU",
  storage: "STORAGE",
  cooler: "COOLER",
  psu: "PSU",
  case: "CASE",
};

export const emptyBuild = (): PCBuild => ({
  cpu: null,
  motherboard: null,
  ram: null,
  gpu: null,
  storage: null,
  cooler: null,
  psu: null,
  case: null,
});

export function buildFromComponents(components: ComponentPart[]): PCBuild {
  const build = emptyBuild();
  for (const component of components) {
    switch (component.category) {
      case "CPU":
        build.cpu = component;
        break;
      case "MOTHERBOARD":
        build.motherboard = component;
        break;
      case "RAM":
        build.ram = component;
        break;
      case "GPU":
        build.gpu = component;
        break;
      case "STORAGE":
        build.storage = component;
        break;
      case "COOLER":
        build.cooler = component;
        break;
      case "PSU":
        build.psu = component;
        break;
      case "CASE":
        build.case = component;
        break;
    }
  }
  return build;
}

export const demoPrebuilts: PrebuiltTemplate[] = [
  { id: 1, name: "The Starter", tagline: "1080p ESPORTS", target: "1080p", description: "Fast frames, smart value, and room to grow.", priceInr: 83999, overallScore: 64, componentIds: [2, 6, 7, 10, 14, 23, 17, 20], accent: "mint" },
  { id: 2, name: "The Sweet Spot", tagline: "1440p AAA ULTRA", target: "1440p", description: "A balanced high-refresh gaming setup.", priceInr: 141999, overallScore: 86, componentIds: [1, 4, 7, 10, 13, 22, 16, 19], accent: "violet" },
  { id: 3, name: "AI/ML Workstation", tagline: "CREATOR · AI/ML", target: "Workstation", description: "More memory and GPU headroom for demanding work.", priceInr: 179999, overallScore: 89, componentIds: [3, 5, 9, 12, 13, 22, 18, 19], accent: "blue" },
  { id: 4, name: "The Overkill", tagline: "4K CREATOR RIG", target: "4K", description: "High-end gaming and creation, built to push pixels.", priceInr: 172999, overallScore: 91, componentIds: [3, 5, 9, 12, 13, 22, 18, 19], accent: "orange" },
];

export const buildFromIds = (ids: number[], parts: ComponentPart[]): PCBuild =>
  buildFromComponents(ids.map((id) => parts.find((part) => part.id === id)).filter((part): part is ComponentPart => Boolean(part)));
