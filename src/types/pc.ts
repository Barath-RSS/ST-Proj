export type ComponentCategory =
  | "CPU"
  | "MOTHERBOARD"
  | "RAM"
  | "GPU"
  | "STORAGE"
  | "COOLER"
  | "PSU"
  | "CASE";

export type RamType = "DDR4" | "DDR5";
export type FormFactor = "E_ATX" | "ATX" | "MICRO_ATX" | "MINI_ITX";

export interface ComponentPartBase {
  id: number;
  name: string;
  category: ComponentCategory;
  detail: string;
  priceInr: number;
  benchmarkScore: number;
  tdpWatts: number;
  socket?: string;
  ramType?: RamType;
  formFactor?: FormFactor;
  supportedFormFactors?: FormFactor[];
  lengthMm?: number;
  maxGpuLengthMm?: number;
  psuCapacityWatts?: number;
  memorySlots?: number;
  m2Slots?: number;
  sataPorts?: number;
  hddBays?: number;
  ssdBays?: number;
  memoryCapacityGb?: number;
  memoryModuleCount?: number;
  storageInterface?: string;
  ioPorts?: string[];
}

export interface CPU extends ComponentPartBase {
  category: "CPU";
  socket: string;
}

export interface Motherboard extends ComponentPartBase {
  category: "MOTHERBOARD";
  socket: string;
  ramType: RamType;
  formFactor: FormFactor;
}

export interface RAM extends ComponentPartBase {
  category: "RAM";
  ramType: RamType;
}

export interface GPU extends ComponentPartBase {
  category: "GPU";
  lengthMm: number;
}

export interface Storage extends ComponentPartBase {
  category: "STORAGE";
}

export interface Cooler extends ComponentPartBase {
  category: "COOLER";
  socket?: string;
}

export interface PSU extends ComponentPartBase {
  category: "PSU";
  psuCapacityWatts: number;
}

export interface Case extends ComponentPartBase {
  category: "CASE";
  supportedFormFactors: FormFactor[];
  maxGpuLengthMm: number;
}

export type ComponentPart = CPU | Motherboard | RAM | GPU | Storage | Cooler | PSU | Case;

export interface PCBuild {
  cpu: CPU | null;
  motherboard: Motherboard | null;
  ram: RAM | null;
  gpu: GPU | null;
  storage: Storage | null;
  cooler: Cooler | null;
  psu: PSU | null;
  case: Case | null;
}

export type BuildCategory = keyof PCBuild;
export type BuildComponent = NonNullable<PCBuild[BuildCategory]>;

export interface PrebuiltTemplate {
  id: number;
  name: string;
  tagline: string;
  target: string;
  description: string;
  priceInr: number;
  overallScore: number;
  componentIds: number[];
  components?: ComponentPart[];
  accent: "mint" | "violet" | "orange" | "blue";
}

export interface BuildScoreReport {
  compatible: boolean;
  compatibilityIssues: string[];
  overallScore: number;
  cpuBottleneckPercent: number;
  gpuBottleneckPercent: number;
  estimatedFps: Record<string, Record<string, number>>;
  recommendations: UpgradeRecommendation[];
  totalPriceInr: number;
  estimatedTdpWatts: number;
  requiredPsuWatts: number;
  buildType: string;
  powerHeadroomWatts: number | null;
  powerHeadroomPercent: number | null;
  ramSlotsRemaining: number | null;
  m2SlotsRemaining: number | null;
  sataPortsRemaining: number | null;
  hddBaysRemaining: number | null;
  ssdBaysRemaining: number | null;
  ioPorts: string[];
}

export interface UpgradeRecommendation {
  category: ComponentCategory;
  currentPartId: number;
  suggestedPart: ComponentPart;
  scoreGain: number;
  reason: string;
}

export interface SavedBuild {
  id: number;
  name: string;
  createdAt: string;
  updatedAt?: string;
  componentIds: number[];
  components: ComponentPart[];
  overallScore?: number;
  totalPriceInr?: number;
}

export interface BuildEvaluationRequest {
  componentIds: number[];
}

export interface AuthResponse {
  token: string;
  email: string;
  name: string;
}

export interface AccountProfile {
  email: string;
  name: string;
}

export interface CompatibilityIssue {
  category: BuildCategory | "power";
  reason: string;
}

export interface CompatibilityReport {
  compatible: boolean;
  issues: CompatibilityIssue[];
  totalTdpWatts: number;
  requiredPsuWatts: number;
}
