import { ArrowRight, Cpu, Gauge, Monitor, Sparkles } from "lucide-react";
import type { ComponentPart, PCBuild, PrebuiltTemplate } from "../types/pc";
import { buildFromComponents, buildFromIds } from "../data/catalog";
import { formatInr } from "../utils/format";

export interface PrebuiltGalleryProps {
  templates: PrebuiltTemplate[];
  catalog: ComponentPart[];
  onLoad: (build: PCBuild, name: string) => void;
}

export function PrebuiltGallery({ templates, catalog, onLoad }: PrebuiltGalleryProps) {
  return (
    <div className="page-content subpage">
      <div className="page-heading">
        <div>
          <div className="eyebrow"><span className="live-dot" /> READY WHEN YOU ARE</div>
          <h1>Start with a <span>prebuilt.</span></h1>
          <p>Hand-picked builds for every kind of player. Make any of them your own.</p>
        </div>
      </div>
      <div className="prebuilt-grid">
        {templates.map((template, index) => {
          const build = template.components
            ? undefined
            : buildFromIds(template.componentIds, catalog);
          const components = template.components ?? Object.values(build ?? {}).filter((part): part is ComponentPart => Boolean(part));
          const cpu = components.find((part) => part.category === "CPU");
          const gpu = components.find((part) => part.category === "GPU");
          return (
            <article className={`prebuilt-card ${template.accent}`} key={template.id}>
              <div className="prebuilt-art">
                <span className="prebuilt-tag">{template.tagline}</span>
                <div className="art-glow" />
                <div className="mini-pc"><div className="mini-glass"><i /><i /><i /></div><div className="mini-front" /></div>
                <span className="art-index">0{index + 1}</span>
              </div>
              <div className="prebuilt-body">
                <span className="section-kicker">{template.target.toUpperCase()} BUILD</span>
                <h2>{template.name}</h2>
                <p className="prebuilt-description">{template.description}</p>
                <div className="prebuilt-spec">
                  <span><Cpu size={15} />{cpu?.name ?? "Choose a processor"}</span>
                  <span><Monitor size={15} />{gpu?.name ?? "Choose a graphics card"}</span>
                </div>
                <div className="prebuilt-bottom">
                  <div><span className="section-kicker">EST. FROM</span><strong>{formatInr(template.priceInr)}</strong></div>
                  <div className="prebuilt-score"><Gauge size={15} /> {template.overallScore}<small>/100</small></div>
                </div>
                <button className="outline-button" onClick={() => onLoad(buildFromComponents(components), template.name)}>
                  <Sparkles size={14} /> Customize this build <ArrowRight size={15} />
                </button>
              </div>
            </article>
          );
        })}
      </div>
      <div className="prebuilt-note"><Sparkles size={18} /><span>Every build is upgradeable. Swap any part in the builder and make it yours.</span></div>
    </div>
  );
}

