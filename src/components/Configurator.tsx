import { useState } from "react";
import {
  ArrowLeft,
  ArrowRight,
  BadgeCheck,
  Box,
  Cpu,
  Fan,
  Gauge,
  HardDrive,
  Layers3,
  MemoryStick,
  Monitor,
  Power,
} from "lucide-react";
import type {
  BuildCategory,
  ComponentCategory,
  ComponentPart,
  PCBuild,
} from "../types/pc";
import { categoryByBuildKey } from "../data/catalog";
import { validateBuild } from "../utils/compatibility";
import { formatInr } from "../utils/format";

const steps: { key: BuildCategory; label: string; category: ComponentCategory; icon: typeof Cpu }[] = [
  { key: "cpu", label: "Processor", category: "CPU", icon: Cpu },
  { key: "motherboard", label: "Motherboard", category: "MOTHERBOARD", icon: Layers3 },
  { key: "ram", label: "Memory", category: "RAM", icon: MemoryStick },
  { key: "gpu", label: "Graphics card", category: "GPU", icon: Monitor },
  { key: "storage", label: "Storage", category: "STORAGE", icon: HardDrive },
  { key: "cooler", label: "CPU cooling", category: "COOLER", icon: Fan },
  { key: "psu", label: "Power supply", category: "PSU", icon: Power },
  { key: "case", label: "Case", category: "CASE", icon: Box },
];

export interface ConfiguratorProps {
  catalog: ComponentPart[];
  parts: PCBuild;
  onSelect: (key: BuildCategory, part: ComponentPart) => void;
  totalPriceInr: number;
  onEstimate: () => void;
  estimating: boolean;
}

export function Configurator({ catalog, parts, onSelect, totalPriceInr, onEstimate, estimating }: ConfiguratorProps) {
  const [activeIndex, setActiveIndex] = useState(0);
  const step = steps[activeIndex];
  const selected = parts[step.key];
  const options = catalog.filter((part) => part.category === categoryByBuildKey[step.key]);
  const issues = validateBuild(parts).issues;
  const completed = steps.filter((item) => parts[item.key]).length;

  const selectStep = (index: number) => setActiveIndex(Math.max(0, Math.min(steps.length - 1, index)));
  const candidateIssues = (candidate: ComponentPart) => {
    const report = validateBuild({ ...parts, [step.key]: candidate } as PCBuild);
    return report.issues.filter((issue) =>
      issue.category === step.key || (step.key === "psu" && issue.category === "power"),
    );
  };

  return (
    <section className="builder-column configurator-column">
      <div className="build-title-row">
        <div className="build-name-wrap"><span className="build-status" /><span className="config-title">Build your PC</span><span className="saved-draft">{completed}/8 SELECTED</span></div>
        <span className="config-total">{formatInr(totalPriceInr)}</span>
      </div>
      <div className="configurator-shell">
        <div className="configurator-step-head">
          <div>
            <span className="section-kicker">STEP {String(activeIndex + 1).padStart(2, "0")} OF 08</span>
            <h2>Choose your {step.label.toLowerCase()}.</h2>
            <p>Pick a part to see how it fits with the rest of your build.</p>
          </div>
          <span className="step-count">{completed}<small>/8</small></span>
        </div>
        <div className="step-progress" aria-label={`${completed} of 8 parts selected`}><span style={{ width: `${completed / 8 * 100}%` }} /></div>
        <div className="step-rail" aria-label="Build categories">
          {steps.map((item, index) => {
            const Icon = item.icon;
            const part = parts[item.key];
            const issue = issues.find((entry) => entry.category === item.key || (item.key === "psu" && entry.category === "power"));
            return (
              <button
                type="button"
                key={item.key}
                className={`step-rail-item ${index === activeIndex ? "active" : ""} ${part ? "complete" : ""} ${issue ? "has-issue" : ""}`}
                onClick={() => selectStep(index)}
                aria-current={index === activeIndex ? "step" : undefined}
              >
                <span className="step-rail-icon"><Icon size={15} />{part && !issue && <i><BadgeCheck size={10} /></i>}</span>
                <span>{item.label}</span>
              </button>
            );
          })}
        </div>
        <div className="part-step-heading">
          <div><h3>{step.label} <span>({options.length} options)</span></h3><span>Recommended for your current setup</span></div>
          {selected && <span className={candidateIssues(selected).length ? "compatibility-badge incompatible" : "compatibility-badge"}>{candidateIssues(selected).length ? "Check fit" : "Compatible"}</span>}
        </div>
        <div className="config-option-list">
          {options.map((option) => {
            const isSelected = selected?.id === option.id;
            const optionIssues = candidateIssues(option);
            return (
              <button
                type="button"
                className={`config-option ${isSelected ? "selected" : ""}`}
                key={option.id}
                onClick={() => onSelect(step.key, option)}
                aria-pressed={isSelected}
              >
                <span className="config-option-radio">{isSelected && <i />}</span>
                <span className="config-option-copy">
                  <strong>{option.name}</strong>
                  <span>{option.detail} · Benchmark estimate {option.benchmarkScore}/100</span>
                  {optionIssues.length > 0 && <small className="option-reason">{optionIssues[0].reason}</small>}
                </span>
                <span className="config-option-meta">
                  <strong>{formatInr(option.priceInr)}</strong>
                  {optionIssues.length > 0 ? <span className="compatibility-badge incompatible">Incompatible</span> : <span className="compatibility-badge">Compatible</span>}
                </span>
              </button>
            );
          })}
          {options.length === 0 && <div className="empty-options">No catalog parts available for this category yet.</div>}
        </div>
        <div className="configurator-actions">
          <button type="button" className="step-nav-button" onClick={() => selectStep(activeIndex - 1)} disabled={activeIndex === 0}><ArrowLeft size={15} /> Previous</button>
          <span>{selected ? `${step.label} selected` : "Choose a part to continue"}</span>
          {completed === 8 ? (
            <button type="button" className="step-nav-button next estimate-build-button" onClick={onEstimate} disabled={estimating} aria-label={estimating ? "Estimating build" : "Estimate build"}>
              <Gauge size={14} aria-hidden="true" />
              <span>{estimating ? "Estimating…" : "Estimate build"}</span>
            </button>
          ) : (
            <button type="button" className="step-nav-button next" onClick={() => selectStep(activeIndex + 1)} disabled={activeIndex === steps.length - 1}>Next category <ArrowRight size={15} /></button>
          )}
        </div>
      </div>
      <div className="compatibility-note"><BadgeCheck size={17} /><span>Each part is checked against your current selections as you build.</span></div>
    </section>
  );
}

