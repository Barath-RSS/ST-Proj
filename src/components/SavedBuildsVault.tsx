import { useMemo, useState } from "react";
import {
  ArrowRight,
  Bookmark,
  Check,
  ChevronDown,
  GitCompareArrows,
  LogIn,
  Pencil,
  Plus,
  Search,
  ShieldCheck,
  Trash2,
  X,
} from "lucide-react";
import type { SavedBuild } from "../types/pc";
import { buildFromComponents } from "../data/catalog";
import { formatInr } from "../utils/format";

type AuthMode = "login" | "register";

export interface SavedBuildsVaultProps {
  showPage?: boolean;
  builds: SavedBuild[];
  userEmail: string | null;
  authOpen: boolean;
  onAuthOpenChange: (open: boolean) => void;
  onAuthenticate: (mode: AuthMode, name: string, email: string, password: string) => Promise<void>;
  onLogout: () => void;
  onSave: (name: string) => Promise<void>;
  onLoad: (build: SavedBuild) => void;
  onRename: (id: number, name: string) => Promise<void>;
  onDelete: (id: number) => Promise<void>;
}

export function SavedBuildsVault({
  showPage = true,
  builds,
  userEmail,
  authOpen,
  onAuthOpenChange,
  onAuthenticate,
  onLogout,
  onSave,
  onLoad,
  onRename,
  onDelete,
}: SavedBuildsVaultProps) {
  const [query, setQuery] = useState("");
  const [selectedForCompare, setSelectedForCompare] = useState<number[]>([]);
  const [renameId, setRenameId] = useState<number | null>(null);
  const [renameValue, setRenameValue] = useState("");
  const [authMode, setAuthMode] = useState<AuthMode>("login");
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [saveName, setSaveName] = useState("My dream build");
  const [working, setWorking] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  const filtered = useMemo(
    () => builds.filter((build) => build.name.toLowerCase().includes(query.toLowerCase())),
    [builds, query],
  );
  const compareBuilds = builds.filter((build) => selectedForCompare.includes(build.id)).slice(0, 2);

  const runAction = async (action: () => Promise<void>) => {
    setWorking(true);
    setError("");
    setNotice("");
    try {
      await action();
    } catch (actionError) {
      setError(actionError instanceof Error ? actionError.message : "The request failed. Please try again.");
    } finally {
      setWorking(false);
    }
  };

  const authenticate = (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    void runAction(async () => {
      await onAuthenticate(authMode, name.trim(), email, password);
      setPassword("");
      onAuthOpenChange(false);
      setNotice("You're signed in. Your builds are ready to sync.");
    });
  };

  const save = () => void runAction(async () => {
    await onSave(saveName.trim() || "Untitled build");
    setNotice("Build saved to your vault.");
  });

  const saveRename = (id: number) => void runAction(async () => {
    await onRename(id, renameValue.trim());
    setRenameId(null);
    setNotice("Build renamed.");
  });

  const toggleCompare = (id: number) => {
    setSelectedForCompare((current) => {
      if (current.includes(id)) return current.filter((entry) => entry !== id);
      if (current.length === 2) return [current[1], id];
      return [...current, id];
    });
  };

  return (
    <>
      {showPage && <div className="page-content subpage saved-vault-page">
        <div className="page-heading saved-heading">
          <div><div className="eyebrow"><span className="live-dot" /> YOUR COLLECTION</div><h1>My <span>builds.</span></h1><p>Your ideas, saved for whenever you're ready.</p></div>
          <div className="saved-actions">
            <label className="search-field"><Search size={16} /><input placeholder="Search builds..." value={query} onChange={(event) => setQuery(event.target.value)} /></label>
            <button type="button" className="primary-button" onClick={() => document.getElementById("build-name-save")?.focus()}><Plus size={16} /> Save build</button>
          </div>
        </div>
        {userEmail ? (
          <div className="vault-account-bar"><span className="avatar">{userEmail.slice(0, 1).toUpperCase()}</span><span>Builds synced for <strong>{userEmail}</strong></span><button type="button" onClick={onLogout}>Sign out <ChevronDown size={13} /></button></div>
        ) : (
          <div className="vault-account-bar"><ShieldCheck size={16} /><span>Sign in to sync builds across devices.</span><button type="button" onClick={() => onAuthOpenChange(true)}>Sign in <ArrowRight size={13} /></button></div>
        )}
        {userEmail && (
          <div className="vault-save-bar">
            <Bookmark size={16} />
            <label htmlFor="build-name-save">Save current build</label>
            <input id="build-name-save" value={saveName} onChange={(event) => setSaveName(event.target.value)} placeholder="Name this build" />
            <button type="button" className="primary-button" disabled={working} onClick={save}><Plus size={14} /> Save</button>
          </div>
        )}
        {notice && <div className="vault-notice" role="status"><Check size={14} />{notice}<button type="button" onClick={() => setNotice("")} aria-label="Dismiss notice"><X size={14} /></button></div>}
        {error && <div className="vault-error" role="alert">{error}<button type="button" onClick={() => setError("")} aria-label="Dismiss error"><X size={14} /></button></div>}
        {!userEmail ? (
          <div className="empty-state"><div className="empty-icon"><Bookmark size={22} /></div><h2>Sign in to open your vault.</h2><p>Your builds stay private and synced to your account.</p><button className="primary-button" onClick={() => onAuthOpenChange(true)}><LogIn size={15} /> Sign in or create account</button></div>
        ) : filtered.length === 0 ? (
          <div className="empty-state"><div className="empty-icon"><Bookmark size={22} /></div><h2>{builds.length ? "No builds found" : "Your next build starts here."}</h2><p>{builds.length ? "Try a different search, or clear the search field." : "Save the current configuration and it will appear here."}</p></div>
        ) : (
          <>
            <div className="vault-toolbar"><span>{filtered.length} {filtered.length === 1 ? "BUILD" : "BUILDS"}</span><button type="button" disabled={selectedForCompare.length !== 2} onClick={() => document.getElementById("build-comparison")?.scrollIntoView({ behavior: "smooth" })}><GitCompareArrows size={14} /> Compare ({selectedForCompare.length}/2)</button></div>
            <div className="saved-grid">{filtered.map((build, index) => {
              const parts = buildFromComponents(build.components ?? []);
              const cpu = parts.cpu?.name ?? "CPU not available";
              const gpu = parts.gpu?.name ?? "GPU not available";
              const price = build.totalPriceInr ?? Object.values(parts).reduce((sum, part) => sum + (part?.priceInr ?? 0), 0);
              const score = build.overallScore ?? Math.round(((parts.cpu?.benchmarkScore ?? 0) + (parts.gpu?.benchmarkScore ?? 0)) / 2);
              const isSelected = selectedForCompare.includes(build.id);
              return (
                <article className="saved-card" key={build.id}>
                  <div className={`saved-card-art ${index % 2 ? "saved-art-violet" : ""}`}>
                    <div className="mini-pc"><div className="mini-glass"><i /><i /><i /></div><div className="mini-front" /></div>
                    <span className="saved-card-score"><span>◉</span> {score}/100</span>
                    <button className={isSelected ? "compare-toggle selected" : "compare-toggle"} type="button" onClick={() => toggleCompare(build.id)} aria-pressed={isSelected}>{isSelected && <Check size={12} />} Compare</button>
                  </div>
                  <div className="saved-card-body">
                    <span className="section-kicker">SAVED {new Date(build.updatedAt ?? build.createdAt).toLocaleDateString()}</span>
                    {renameId === build.id ? (
                      <div className="rename-inline"><input value={renameValue} autoFocus onChange={(event) => setRenameValue(event.target.value)} onKeyDown={(event) => { if (event.key === "Enter") saveRename(build.id); }} /><button type="button" disabled={working || !renameValue.trim()} onClick={() => saveRename(build.id)} aria-label="Save name"><Check size={14} /></button><button type="button" onClick={() => setRenameId(null)} aria-label="Cancel rename"><X size={14} /></button></div>
                    ) : <h2>{build.name}</h2>}
                    <p>{cpu} · {gpu}</p>
                    <div className="saved-card-bottom"><strong>{formatInr(price)}</strong><button type="button" className="outline-button small" onClick={() => onLoad(build)}>Load build <ArrowRight size={14} /></button><button type="button" className="delete-button" aria-label={`Rename ${build.name}`} onClick={() => { setRenameValue(build.name); setRenameId(build.id); }}><Pencil size={14} /></button>                    <button type="button" className="delete-button" aria-label={`Delete ${build.name}`} onClick={() => {
                      if (window.confirm(`Delete "${build.name}"? This cannot be undone.`)) {
                        void runAction(() => onDelete(build.id));
                      }
                    }}><Trash2 size={15} /></button></div>
                  </div>
                </article>
              );
            })}</div>
            {compareBuilds.length === 2 && <BuildComparison builds={compareBuilds} onClose={() => setSelectedForCompare([])} />}
          </>
        )}
      </div>}
      {authOpen && <div className="modal-backdrop" onMouseDown={(event) => { if (event.target === event.currentTarget) onAuthOpenChange(false); }}>
        <section className="login-modal" role="dialog" aria-modal="true" aria-labelledby="auth-title">
          <button type="button" className="modal-close login-close" aria-label="Close sign in" onClick={() => onAuthOpenChange(false)}><X size={19} /></button>
          <div className="login-brand"><span className="brand-mark"><span /></span><span>forge<span className="brand-dot">.</span></span></div>
          <div className="login-icon"><LogIn size={20} /></div>
          <h2 id="auth-title">{authMode === "login" ? "Welcome back." : "Create your account."}</h2>
          <p>Save your builds and pick up where you left off.</p>
          <div className="auth-tabs"><button type="button" className={authMode === "login" ? "active" : ""} onClick={() => { setAuthMode("login"); setError(""); }}>Sign in</button><button type="button" className={authMode === "register" ? "active" : ""} onClick={() => { setAuthMode("register"); setError(""); }}>Create account</button></div>
          <form onSubmit={authenticate}>
            {authMode === "register" && <label>Name<input autoComplete="name" required maxLength={100} placeholder="Your name" value={name} onChange={(event) => setName(event.target.value)} /></label>}
            <label>Email address<input type="email" autoComplete="email" required maxLength={254} placeholder="you@example.com" value={email} onChange={(event) => setEmail(event.target.value)} /></label>
            <label>Password<input type="password" autoComplete={authMode === "login" ? "current-password" : "new-password"} required minLength={8} maxLength={72} placeholder="At least 8 characters" value={password} onChange={(event) => setPassword(event.target.value)} /></label>
            {error && <div className="vault-error" role="alert">{error}</div>}
            <button className="save-button" type="submit" disabled={working}>{working ? "Working…" : authMode === "login" ? "Sign in" : "Create account"} <ArrowRight size={16} /></button>
          </form>
          <div className="demo-notice"><ShieldCheck size={15} /><span>Credentials are sent securely to the configured Forge API.</span></div>
        </section>
      </div>}
    </>
  );
}

function BuildComparison({ builds, onClose }: { builds: SavedBuild[]; onClose: () => void }) {
  return (
    <section className="comparison-panel" id="build-comparison">
      <div className="comparison-heading"><div><span className="section-kicker">SIDE-BY-SIDE</span><h2>Build comparison</h2></div><button type="button" className="modal-close" onClick={onClose} aria-label="Close comparison"><X size={17} /></button></div>
      <div className="comparison-table">
        <div className="comparison-row comparison-head"><span>SPECIFICATION</span>{builds.map((build) => <strong key={build.id}>{build.name}</strong>)}</div>
        {(["CPU", "GPU", "MOTHERBOARD", "RAM", "STORAGE", "COOLER", "PSU", "CASE"] as const).map((category) => (
          <div className="comparison-row" key={category}><span>{category}</span>{builds.map((build) => <span key={build.id}>{build.components.find((part) => part.category === category)?.name ?? "—"}</span>)}</div>
        ))}
        <div className="comparison-row comparison-total"><span>EST. TOTAL</span>{builds.map((build) => <strong key={build.id}>{formatInr(build.totalPriceInr ?? 0)}</strong>)}</div>
      </div>
    </section>
  );
}

