import { ArrowRight, Cpu, Gamepad2, Gauge, Sparkles, TrendingUp } from "lucide-react";
import type { BuildCategory, BuildScoreReport, ComponentPart, PCBuild, UpgradeRecommendation } from "../types/pc";
import { formatInr } from "../utils/format";

const gameScales = [
  { title: "Counter-Strike 2", cpuScale: 1.18, gpuScale: 1.02 },
  { title: "Cyberpunk 2077", cpuScale: 0.62, gpuScale: 0.79 },
  { title: "Apex Legends", cpuScale: 0.88, gpuScale: 0.93 },
  { title: "Baldur's Gate 3", cpuScale: 0.92, gpuScale: 0.74 },
];

export interface BenchmarkDashboardProps {
  parts: PCBuild;
  report: BuildScoreReport | null;
  evaluating: boolean;
  onUpgrade: (category: BuildCategory, part: ComponentPart) => void;
  onReevaluate: () => void;
}

function localScore(parts: PCBuild): number {
  const values = [parts.cpu, parts.gpu, parts.motherboard, parts.ram, parts.storage, parts.cooler]
    .filter((part) => part !== null);
  if (!values.length) return 0;
  const weighted = values.reduce((sum, part) => sum + part.benchmarkScore, 0) / values.length;
  return Math.max(0, Math.min(100, Math.round(weighted)));
}

export function BenchmarkDashboard({ parts, report, evaluating, onUpgrade, onReevaluate }: BenchmarkDashboardProps) {
  const score = report?.overallScore ?? localScore(parts);
  const cpuScore = parts.cpu?.benchmarkScore ?? 0;
  const gpuScore = parts.gpu?.benchmarkScore ?? 0;
  const gap = Math.abs(cpuScore - gpuScore);
  const cpuBottleneck = report?.cpuBottleneckPercent ?? (cpuScore < gpuScore ? gap : 0);
  const gpuBottleneck = report?.gpuBottleneckPercent ?? (gpuScore < cpuScore ? gap : 0);
  const recommendations = report?.recommendations ?? [];

  const fpsAt = (resolution: "1080p" | "1440p" | "4K", gameIndex: number) => {
    const serverValue = report?.estimatedFps[resolution]?.[gameScales[gameIndex].title];
    if (serverValue !== undefined) return serverValue;
    const gpuBase = gpuScore * gameScales[gameIndex].gpuScale;
    const cpuBase = cpuScore * gameScales[gameIndex].cpuScale;
    const resolutionScale = resolution === "1080p" ? 1 : resolution === "1440p" ? 0.72 : 0.44;
    return parts.cpu && parts.gpu ? Math.round((gpuBase * 1.1 + cpuBase * 0.25) * resolutionScale) : 0;
  };

  return (
    <section className="benchmark-card">
      <div className="benchmark-heading">
        <div><span className="section-kicker">PERFORMANCE, DECODED</span><h2>Benchmark dashboard</h2></div>
        <button type="button" className="text-button" onClick={onReevaluate} disabled={evaluating}><Gauge size={15} /> {evaluating ? "Updating…" : "Refresh score"}</button>
      </div>
      <div className="benchmark-overview">
        <div className="overall-score">
          <div className="score-orbit"><div><strong>{score}</strong><span>/100</span></div></div>
          <span className="section-kicker">OVERALL BUILD SCORE</span>
        </div>
        <div className="bottleneck-panel">
          <div className="bottleneck-title"><span><Cpu size={14} /> CPU vs GPU balance</span><span>{Math.max(cpuBottleneck, gpuBottleneck)}% gap</span></div>
          <div className="bottleneck-track"><span className="cpu-fill" style={{ width: `${Math.min(100, cpuScore)}%` }} /><span className="gpu-fill" style={{ width: `${Math.min(100, gpuScore)}%` }} /></div>
          <div className="bottleneck-legend"><span><i className="legend-cpu" /> CPU limit <strong>{cpuBottleneck}%</strong></span><span><i className="legend-gpu" /> GPU limit <strong>{gpuBottleneck}%</strong></span></div>
          <p>Lower imbalance means a more balanced build for gaming.</p>
        </div>
      </div>
      {report && (
        <section className="build-insights" aria-label="Build details and upgradeability">
          <div className="build-insight profile-insight">
            <span className="section-kicker">ESTIMATED BUILD TYPE</span>
            <strong>{report.buildType}</strong>
          </div>
          <div className="build-insight">
            <span className="section-kicker">PSU POWER HEADROOM</span>
            <strong>{report.powerHeadroomWatts === null ? "Choose a PSU" : `${report.powerHeadroomWatts} W`}</strong>
            <span>{report.powerHeadroomPercent === null ? "Capacity minus estimated draw" : `${report.powerHeadroomPercent}% of PSU capacity remaining`}</span>
            {report.powerHeadroomWatts !== null && report.powerHeadroomWatts < 0 && <small className="insight-warning">Estimated draw exceeds PSU capacity.</small>}
            {report.powerHeadroomWatts !== null && report.powerHeadroomWatts >= 0 && report.estimatedTdpWatts < report.requiredPsuWatts && <small>Recommended PSU includes 25% reserve.</small>}
          </div>
          <div className="build-insight">
            <span className="section-kicker">MEMORY EXPANSION</span>
            <strong>{report.ramSlotsRemaining === null ? "Choose a motherboard" : `${report.ramSlotsRemaining} RAM slots free`}</strong>
          </div>
          <div className="build-insight">
            <span className="section-kicker">DRIVE EXPANSION</span>
            <strong>{report.m2SlotsRemaining === null ? "Choose a motherboard" : `${report.m2SlotsRemaining} M.2 · ${report.sataPortsRemaining ?? "—"} SATA ports free`}</strong>
            <span>{report.ssdBaysRemaining ?? "—"} 2.5-inch · {report.hddBaysRemaining ?? "—"} 3.5-inch bays free</span>
          </div>
          <div className="build-insight ports-insight">
            <span className="section-kicker">AVAILABLE I/O PORTS</span>
            {report.ioPorts.length ? <ul>{report.ioPorts.map((port) => <li key={port}>{port}</li>)}</ul> : <span>Choose a motherboard and case to see ports.</span>}
          </div>
        </section>
      )}
      <div className="fps-table-wrap">
        <div className="fps-table-heading"><div><Gamepad2 size={15} /><strong>Estimated average FPS</strong></div><span>High settings · no upscaling</span></div>
        <table className="fps-table">
          <thead><tr><th>GAME</th><th>1080p</th><th>1440p</th><th>4K</th></tr></thead>
          <tbody>{gameScales.map((game, index) => (
            <tr key={game.title}><td>{game.title}</td><td>{fpsAt("1080p", index) || "—"}</td><td>{fpsAt("1440p", index) || "—"}</td><td>{fpsAt("4K", index) || "—"}</td></tr>
          ))}</tbody>
        </table>
        <p className="score-footnote">Scores and FPS are indicative estimates, not live or independently verified benchmarks.</p>
      </div>
      <div className="recommendations">
        <div className="recommendations-head"><div className="recommend-icon"><Sparkles size={16} /></div><div><span className="section-kicker">SMART UPGRADE RECOMMENDER</span><p>Small swaps, meaningful gains.</p></div></div>
        {recommendations.length ? recommendations.map((recommendation) => (
          <UpgradeRow key={`${recommendation.category}-${recommendation.suggestedPart.id}`} recommendation={recommendation} onUpgrade={onUpgrade} />
        )) : (
          <div className="recommendation-empty"><TrendingUp size={15} />{parts.cpu && parts.gpu ? "Recommendations appear after the API evaluates your build." : "Select a CPU and GPU to get personalized upgrade suggestions."}</div>
        )}
        {report && !report.compatible && <div className="server-compat-warning">{report.compatibilityIssues.join(" ")}</div>}
      </div>
    </section>
  );
}

function UpgradeRow({ recommendation, onUpgrade }: { recommendation: UpgradeRecommendation; onUpgrade: BenchmarkDashboardProps["onUpgrade"] }) {
  const categoryMap: Record<UpgradeRecommendation["category"], BuildCategory> = {
    CPU: "cpu", MOTHERBOARD: "motherboard", RAM: "ram", GPU: "gpu", STORAGE: "storage", COOLER: "cooler", PSU: "psu", CASE: "case",
  };
  return (
    <div className="upgrade-row">
      <span className="upgrade-arrow"><TrendingUp size={14} /></span>
      <div className="upgrade-copy"><strong>Swap to {recommendation.suggestedPart.name}</strong><span>{recommendation.reason}</span></div>
      <span className="score-gain">+{recommendation.scoreGain} pts</span>
      <button type="button" className="upgrade-button" onClick={() => onUpgrade(categoryMap[recommendation.category], recommendation.suggestedPart)} aria-label={`Swap to ${recommendation.suggestedPart.name}`}><ArrowRight size={15} /></button>
      <span className="upgrade-price">{formatInr(recommendation.suggestedPart.priceInr)}</span>
    </div>
  );
}

