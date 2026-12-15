import type {
  BuildCategory,
  CompatibilityIssue,
  CompatibilityReport,
  PCBuild,
} from "../types/pc";

export function validateBuild(parts: PCBuild): CompatibilityReport {
  const issues: CompatibilityIssue[] = [];
  const { cpu, motherboard, ram, gpu, psu, case: pcCase } = parts;

  if (cpu && motherboard && cpu.socket !== motherboard.socket) {
    issues.push({
      category: "motherboard",
      reason: `CPU socket ${cpu.socket} does not match motherboard socket ${motherboard.socket}.`,
    });
  }

  if (ram && motherboard && ram.ramType !== motherboard.ramType) {
    issues.push({
      category: "ram",
      reason: `${ram.ramType} memory is not supported by this ${motherboard.ramType} motherboard.`,
    });
  }

  if (
    motherboard &&
    pcCase &&
    !pcCase.supportedFormFactors.includes(motherboard.formFactor)
  ) {
    issues.push({
      category: "case",
      reason: `${pcCase.name} does not support ${motherboard.formFactor} motherboards.`,
    });
  }

  if (gpu && pcCase && gpu.lengthMm > pcCase.maxGpuLengthMm) {
    issues.push({
      category: "gpu",
      reason: `${gpu.name} is ${gpu.lengthMm} mm long; this case supports GPUs up to ${pcCase.maxGpuLengthMm} mm.`,
    });
  }

  const tdpParts = Object.values(parts).filter((part) => part !== null);
  const totalTdpWatts = tdpParts.reduce((sum, part) => sum + part.tdpWatts, 0);
  const requiredPsuWatts = Math.ceil((totalTdpWatts * 1.25) / 50) * 50;

  if (psu && psu.psuCapacityWatts < requiredPsuWatts) {
    issues.push({
      category: "power",
      reason: `Estimated draw is ${totalTdpWatts} W. A ${requiredPsuWatts} W PSU is recommended for 25% headroom.`,
    });
  }

  return {
    compatible: issues.length === 0,
    issues,
    totalTdpWatts,
    requiredPsuWatts,
  };
}

export function issuesForCategory(
  parts: PCBuild,
  category: BuildCategory,
): CompatibilityIssue[] {
  return validateBuild(parts).issues.filter((issue) => issue.category === category);
}

export function partsComplete(parts: PCBuild): boolean {
  return Object.values(parts).every((part) => part !== null);
}
