import { useState } from "react";
import {
  Check,
  Sparkles,
} from "lucide-react";
import type { BuildCategory, PCBuild } from "../types/pc";
import { formatInr } from "../utils/format";

type AssemblyLayer =
  | "overview"
  | "motherboard"
  | "cpu"
  | "cooler"
  | "ram"
  | "gpu"
  | "psu"
  | "fans";

const layers: { id: AssemblyLayer; label: string; category?: BuildCategory }[] = [
  { id: "overview", label: "Full build" },
  { id: "motherboard", label: "Motherboard", category: "motherboard" },
  { id: "cpu", label: "CPU", category: "cpu" },
  { id: "cooler", label: "Cooler", category: "cooler" },
  { id: "ram", label: "Memory", category: "ram" },
  { id: "gpu", label: "Graphics", category: "gpu" },
  { id: "psu", label: "Power", category: "psu" },
  { id: "fans", label: "Fans" },
];

export interface BuildVisualizerProps {
  parts: PCBuild;
  totalPriceInr: number;
}

export function BuildVisualizer({ parts, totalPriceInr }: BuildVisualizerProps) {
  const [activeLayer, setActiveLayer] = useState<AssemblyLayer>("overview");
  const lit = (id: AssemblyLayer) =>
    activeLayer === "overview" || activeLayer === id ? "component-lit" : "component-dim";
  const selectedCount = Object.values(parts).filter(Boolean).length;

  return (
    <section className="visual-card assembly-card">
      <div className="visual-head">
        <div>
          <span className="section-kicker">YOUR BUILD, VISUALIZED</span>
          <h2>{selectedCount === 8 ? "Ready to come alive." : "Piece by piece."}</h2>
        </div>
        <span className="assembly-progress">{selectedCount}/8 PARTS</span>
      </div>
      <div className="assembly-stage">
        <div className="assembly-halo" />
        <svg className="assembly-svg" viewBox="0 0 420 300" role="img" aria-labelledby="case-title case-description">
          <title id="case-title">Interactive custom PC case assembly</title>
          <desc id="case-description">A layered chassis diagram highlights components as each assembly step is selected.</desc>
          <defs>
            <linearGradient id="glass" x1="0" x2="1" y1="0" y2="1">
              <stop offset="0" stopColor="#323c31" stopOpacity=".88" />
              <stop offset="1" stopColor="#171d18" stopOpacity=".98" />
            </linearGradient>
            <linearGradient id="front" x1="0" x2="1">
              <stop stopColor="#252b24" />
              <stop offset="1" stopColor="#141713" />
            </linearGradient>
            <filter id="glow">
              <feGaussianBlur stdDeviation="3" result="blur" />
              <feMerge><feMergeNode in="blur" /><feMergeNode in="SourceGraphic" /></feMerge>
            </filter>
          </defs>
          <ellipse cx="205" cy="265" rx="150" ry="15" fill="#91b750" opacity=".12" />
          <path d="M66 242 282 255l63-22-214-15z" fill="#20261d" stroke="#64714d" strokeOpacity=".6" />
          <g className={`case-frame ${lit("overview")}`}>
            <path d="M99 35 283 47v190l-184-13z" fill="url(#glass)" stroke="#889577" strokeWidth="2" />
            <path d="m283 47 44-17v190l-44 17z" fill="url(#front)" stroke="#59624e" strokeWidth="2" />
            <path d="m104 41 174 11v178l-174-12z" fill="none" stroke="#c5d998" strokeOpacity=".16" />
            <path d="m289 57 31-12v164l-31 13z" fill="#11140f" opacity=".45" />
            <path d="m291 73 25-10M291 86l25-10M291 99l25-10M291 112l25-10M291 125l25-10M291 138l25-10M291 151l25-10M291 164l25-10M291 177l25-10" stroke="#758063" strokeOpacity=".42" />
            <circle cx="310" cy="204" r="3" fill="#c9f36a" filter="url(#glow)" />
            <path d="m112 226 3 12m156 0 2 12" stroke="#3b4136" strokeWidth="7" />
          </g>
          <g className={`board-layer ${lit("motherboard")}`}>
            <path d="m122 65 127 9v127l-127-9z" fill="#283329" stroke="#8ba15e" strokeWidth="1.5" />
            <path d="m133 82 32 2v38l-32-2zm76 18 12 1v55l-12-1zM132 147l57 4v26l-57-4z" fill="#394735" stroke="#8a986e" strokeOpacity=".65" />
            <path d="m127 126 80 6m-79 9 77 5m-75 9 39 3" stroke="#a3bf70" strokeOpacity=".26" />
          </g>
          <g className={`cpu-layer ${lit("cpu")}`}>
            <path d="m164 91 43 3v42l-43-3z" fill="#727f4d" stroke="#d4ed8c" strokeWidth="2" />
            <path d="m171 98 29 2v27l-29-2z" fill="#c4dd77" opacity=".6" />
            <text x="177" y="115" fill="#172013" fontSize="8" fontFamily="monospace">CPU</text>
          </g>
          <g className={`cooler-layer ${lit("cooler")}`}>
            <path d="m151 60 102 7v15l-102-7z" fill="#30382d" stroke="#879b5c" />
            <path d="m157 64 1 11m6-10 1 11m6-10 1 11m6-10 1 11m6-10 1 11m6-10 1 11m6-10 1 11m6-10 1 11m6-10 1 11m6-10 1 11m6-10 1 11m6-10 1 11" stroke="#a9c46c" strokeOpacity=".5" />
            <path d="m180 79 4 15m30-13 3 14" stroke="#758e50" strokeWidth="2" />
          </g>
          <g className={`ram-layer ${lit("ram")}`}>
            <path d="m217 82 5 1v37l-5-1zm10 1 5 1v37l-5-1zm10 1 5 1v37l-5-1z" fill="#9bb85e" stroke="#d3ef8a" strokeOpacity=".75" />
            <path d="m218 88 3 1m7 0 3 1m7 0 3 1" stroke="#304025" strokeWidth="2" />
          </g>
          <g className={`gpu-layer ${lit("gpu")}`}>
            <path d="m136 165 111 8v28l-111-8z" fill="#52683b" stroke="#bedc75" strokeWidth="1.5" />
            <path d="m146 172 76 5v13l-76-5z" fill="#303a2b" stroke="#899a5f" />
            <circle cx="159" cy="179" r="8" fill="#273024" stroke="#9ebc64" />
            <circle cx="181" cy="181" r="8" fill="#273024" stroke="#9ebc64" />
            <circle cx="203" cy="183" r="8" fill="#273024" stroke="#9ebc64" />
            <path d="m247 175 12 1v24l-12-1z" fill="#777d66" />
          </g>
          <g className={`psu-layer ${lit("psu")}`}>
            <path d="m119 198 59 4v27l-59-4z" fill="#232922" stroke="#9bac71" />
            <path d="m128 205 39 3v12l-39-3z" fill="#151a16" stroke="#65734e" />
            <circle cx="148" cy="211" r="7" fill="none" stroke="#899c61" />
            <path d="m176 211 22 2m-22 5 18 1" stroke="#83935d" strokeWidth="2" />
          </g>
          <g className={`fan-layer ${lit("fans")}`}>
            {[0, 1, 2].map((index) => (
              <g key={index} transform={`translate(${291 + index * 0},${75 + index * 43})`}>
                <circle r="13" fill="#20271e" stroke="#a0b96b" strokeWidth="1.5" />
                <path d="M0-10Q8-7 4 0Q2 4 0 0M10 0Q7 8 0 4Q-4 2 0 0M0 10Q-8 7-4 0Q-2-4 0 0M-10 0Q-7-8 0-4Q4-2 0 0" fill="#879b58" opacity=".7" />
                <circle r="2" fill="#d0ed7c" />
              </g>
            ))}
          </g>
          <path d="m104 51 164 11" stroke="#d2e8a9" strokeOpacity=".15" strokeWidth="2" />
          <path d="M72 250 279 263" stroke="#a6c76a" strokeOpacity=".35" />
        </svg>
        <div className="assembly-caption"><span className="caption-dot" /> CUSTOM MID-TOWER <span className="caption-separator">/</span> RGB READY</div>
      </div>
      <div className="assembly-layer-list" aria-label="Assembly visualization layers">
        {layers.map((layer) => (
          <button
            type="button"
            className={activeLayer === layer.id ? "assembly-layer active" : "assembly-layer"}
            key={layer.id}
            onClick={() => setActiveLayer(layer.id)}
            aria-pressed={activeLayer === layer.id}
          >
            {layer.category && parts[layer.category] ? <Check size={11} /> : <Sparkles size={11} />}
            {layer.label}
          </button>
        ))}
      </div>
      <div className="visual-footer">
        <span><span className="mini-swatch" /> Matte black · Tempered glass</span>
        <strong>{formatInr(totalPriceInr)}</strong>
      </div>
    </section>
  );
}

