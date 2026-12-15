import { useEffect, useMemo, useState } from "react";
import {
  ArrowRight,
  Bookmark,
  ChevronRight,
  CircleHelp,
  Cpu,
  LogIn,
  Settings2,
  Sparkles,
} from "lucide-react";
import { BenchmarkDashboard } from "./components/BenchmarkDashboard";
import { BuildVisualizer } from "./components/BuildVisualizer";
import { Configurator } from "./components/Configurator";
import { PrebuiltGallery } from "./components/PrebuiltGallery";
import { AuthPage } from "./components/AuthPage";
import { SavedBuildsVault } from "./components/SavedBuildsVault";
import { api, clearToken, getToken, storeEmail, storeName, storeToken } from "./services/api";
import {
  buildFromComponents,
  buildFromIds,
  emptyBuild,
} from "./data/catalog";
import { formatInr } from "./utils/format";
import type {
  BuildCategory,
  BuildScoreReport,
  ComponentPart,
  PCBuild,
  SavedBuild,
} from "./types/pc";

type ActivePage = "builder" | "prebuilt" | "saved";
type AuthMode = "login" | "register";

function App() {
  const [activePage, setActivePage] = useState<ActivePage>("builder");
  const [catalog, setCatalog] = useState<ComponentPart[]>([]);
  const [templates, setTemplates] = useState<Awaited<ReturnType<typeof api.prebuilts>>>([]);
  const [parts, setParts] = useState<PCBuild>(emptyBuild);
  const [buildName, setBuildName] = useState("My dream build");
  const [savedBuilds, setSavedBuilds] = useState<SavedBuild[]>([]);
  const [userEmail, setUserEmail] = useState<string | null>(null);
  const [userName, setUserName] = useState<string | null>(null);
  const [sessionChecking, setSessionChecking] = useState(() => Boolean(getToken()));
  const [saving, setSaving] = useState(false);
  const [toast, setToast] = useState("");
  const [authOpen, setAuthOpen] = useState(false);
  const [report, setReport] = useState<BuildScoreReport | null>(null);
  const [loading, setLoading] = useState(true);
  const [evaluating, setEvaluating] = useState(false);
  const [apiError, setApiError] = useState("");

  useEffect(() => {
    if (!getToken()) {
      setSessionChecking(false);
      return;
    }
    let active = true;
    api.me()
      .then((profile) => {
        if (!active) return;
        storeEmail(profile.email);
        storeName(profile.name);
        setUserEmail(profile.email);
        setUserName(profile.name);
      })
      .catch(() => {
        if (!active) return;
        clearToken();
        setUserEmail(null);
        setUserName(null);
        setSavedBuilds([]);
      })
      .finally(() => {
        if (active) setSessionChecking(false);
      });
    return () => {
      active = false;
    };
  }, []);

  useEffect(() => {
    if (!toast) return;
    const timeout = window.setTimeout(() => setToast(""), 3200);
    return () => window.clearTimeout(timeout);
  }, [toast]);

  useEffect(() => {
    if (!userEmail || !getToken()) {
      setLoading(false);
      return;
    }
    setLoading(true);
    let active = true;
    Promise.all([api.parts(), api.prebuilts()])
      .then(([loadedCatalog, loadedTemplates]) => {
        if (!active) return;
        setCatalog(loadedCatalog);
        setTemplates(loadedTemplates);
        const starter = loadedTemplates[0];
        const starterParts = starter?.components
          ? buildFromComponents(starter.components)
          : starter
            ? buildFromIds(starter.componentIds, loadedCatalog)
            : emptyBuild();
        setParts(starterParts);
        if (starter) setBuildName(starter.name);
        setApiError("");
      })
      .catch((error: unknown) => {
        if (active) setApiError(error instanceof Error ? error.message : "The Forge API could not be reached.");
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [userEmail]);

  useEffect(() => {
    const handleUnauthorized = () => {
      setUserEmail(null);
      setUserName(null);
      setSavedBuilds([]);
      setApiError("Your session expired. Sign in again to sync your builds.");
    };
    window.addEventListener("forge:unauthorized", handleUnauthorized);
    return () => window.removeEventListener("forge:unauthorized", handleUnauthorized);
  }, []);

  useEffect(() => {
    if (!userEmail || !getToken()) return;
    let active = true;
    api.savedBuilds()
      .then((builds) => {
        if (active) setSavedBuilds(builds);
      })
      .catch((error: unknown) => {
        if (active) setApiError(error instanceof Error ? error.message : "Could not load saved builds.");
      });
    return () => {
      active = false;
    };
  }, [userEmail]);

  const componentIds = useMemo(
    () => Object.values(parts).flatMap((part) => part ? [part.id] : []),
    [parts],
  );
  const totalPriceInr = useMemo(
    () => Object.values(parts).reduce((total, part) => total + (part?.priceInr ?? 0), 0),
    [parts],
  );

  useEffect(() => {
    if (catalog.length === 0) return;
    let active = true;
    setEvaluating(true);
    api.evaluate({ componentIds })
      .then((nextReport) => {
        if (active) {
          setReport(nextReport);
          setApiError("");
        }
      })
      .catch((error: unknown) => {
        if (active) setApiError(error instanceof Error ? error.message : "Could not evaluate this build.");
      })
      .finally(() => {
        if (active) setEvaluating(false);
      });
    return () => {
      active = false;
    };
  }, [catalog.length, componentIds]);

  const selectPart = (category: BuildCategory, part: ComponentPart) => {
    setParts((current) => ({ ...current, [category]: part }) as PCBuild);
  };

  const authenticate = async (mode: AuthMode, name: string, email: string, password: string) => {
    const response = mode === "register"
      ? await api.register(name, email, password)
      : await api.login(email, password);
    storeToken(response.token);
    storeEmail(response.email);
    storeName(response.name);
    const builds = await api.savedBuilds();
    setUserEmail(response.email);
    setUserName(response.name);
    setSavedBuilds(builds);
    setApiError("");
  };

  const logout = () => {
    clearToken();
    setUserEmail(null);
    setUserName(null);
    setSavedBuilds([]);
  };

  const saveBuild = async (name: string) => {
    if (componentIds.length === 0) throw new Error("Choose at least one component before saving.");
    setSaving(true);
    try {
      const saved = await api.saveBuild(name, componentIds);
      setSavedBuilds((current) => [saved, ...current.filter((build) => build.id !== saved.id)]);
      setToast("Build saved to your vault.");
    } catch (error) {
      setApiError(error instanceof Error ? error.message : "Could not save this build.");
      throw error;
    } finally {
      setSaving(false);
    }
  };

  const renameBuild = async (id: number, name: string) => {
    const updated = await api.renameBuild(id, name);
    setSavedBuilds((current) => current.map((build) => build.id === id ? updated : build));
  };

  const deleteBuild = async (id: number) => {
    await api.deleteBuild(id);
    setSavedBuilds((current) => current.filter((build) => build.id !== id));
  };

  const loadSavedBuild = (build: SavedBuild) => {
    setParts(buildFromComponents(build.components));
    setBuildName(build.name);
    setActivePage("builder");
  };

  const loadPrebuilt = (nextParts: PCBuild, name: string) => {
    setParts(nextParts);
    setBuildName(name);
    setActivePage("builder");
  };

  if (sessionChecking) {
    return (
      <main className="session-loading" role="status" aria-live="polite">
        <span className="brand-mark" aria-hidden="true"><span /></span>
        <div className="session-spinner" aria-hidden="true" />
        <p>Opening your workspace…</p>
      </main>
    );
  }

  if (!userEmail || !getToken()) {
    return <AuthPage onAuthenticate={authenticate} />;
  }

  return (
    <div className="app-shell">
      <a className="skip-link" href="#main-content">Skip to main content</a>
      <aside className="sidebar">
        <a className="brand" href="#" onClick={(event) => { event.preventDefault(); setActivePage("builder"); }}>
          <span className="brand-mark"><span /></span>
          <span>forge<span className="brand-dot">.</span></span>
        </a>
        <div className="workspace-label">WORKSPACE</div>
        <nav className="side-nav" aria-label="Main navigation">
          <button className={`nav-item ${activePage === "builder" ? "active" : ""}`} onClick={() => setActivePage("builder")}><Settings2 size={18} /> PC Builder</button>
          <button className={`nav-item ${activePage === "prebuilt" ? "active" : ""}`} onClick={() => setActivePage("prebuilt")}><Sparkles size={18} /> Prebuilt PCs</button>
          <button className={`nav-item ${activePage === "saved" ? "active" : ""}`} onClick={() => setActivePage("saved")}><Bookmark size={18} /> My builds <span className="nav-count">{savedBuilds.length}</span></button>
        </nav>
        <div className="sidebar-bottom">
          <div className="help-card">
            <div className="help-icon"><CircleHelp size={17} /></div>
            <strong>Build with confidence</strong>
            <p>Compatibility, power, and upgrade room checked as you go.</p>
            <span className="api-label">LIVE HARDWARE CATALOG</span>
          </div>
          <div className="sidebar-credit">MADE FOR YOUR NEXT LEVEL <span>↗</span></div>
        </div>
      </aside>

      <main className="main-area" id="main-content">
        <header className="topbar">
          <div className="crumbs"><span>Workspace</span><ChevronRight size={14} /><strong>{activePage === "builder" ? "PC Builder" : activePage === "prebuilt" ? "Prebuilt PCs" : "My builds"}</strong></div>
          <div className="top-actions">
            {userEmail ? (
              <button className="profile-button" onClick={() => setActivePage("saved")}><span className="avatar">{(userName ?? userEmail).slice(0, 1).toUpperCase()}</span><span>{userName || userEmail}</span></button>
            ) : (
              <button className="sign-in-button" onClick={() => setAuthOpen(true)}><LogIn size={16} /> Sign in</button>
            )}
          </div>
        </header>

        {apiError && <div className="api-error" role="alert">{apiError}</div>}
        {loading ? (
          <div className="page-content loading-state" role="status">Connecting to the Forge API…</div>
        ) : catalog.length === 0 ? (
          <div className="page-content empty-state api-empty-state">
            <div className="empty-icon"><Cpu size={22} /></div>
            <h2>Hardware data is unavailable.</h2>
            <p>Start PostgreSQL and the Forge API, then reload this page. The site does not use a local-only fallback.</p>
            <button type="button" className="primary-button" onClick={() => window.location.reload()}>Retry connection <ArrowRight size={15} /></button>
          </div>
        ) : (
          <>
            {activePage === "builder" && (
              <div className="page-content builder-page">
                <div className="page-heading">
                  <div>
                    <div className="eyebrow"><span className="live-dot" /> LIVE CATALOG · ACCOUNT-SYNCED BUILDS</div>
                    <h1>Build your <span>dream PC.</span></h1>
                    <p>Compare 20+ options in each category, check fit, and plan your upgrades.</p>
                  </div>
                  <label className="build-name-field">BUILD NAME<input value={buildName} maxLength={120} onChange={(event) => setBuildName(event.target.value)} /></label>
                </div>
                <div className="builder-grid">
                  <Configurator catalog={catalog} parts={parts} onSelect={selectPart} totalPriceInr={totalPriceInr} />
                  <aside className="summary-column">
                    <BuildVisualizer parts={parts} totalPriceInr={totalPriceInr} />
                    <section className="total-card">
                      <div className="total-top"><div><span className="section-kicker">ESTIMATED TOTAL</span><div className="total-price">{formatInr(totalPriceInr)}</div></div><span className="price-note">INR</span></div>
                      <div className="power-row"><span>Estimated component draw</span><strong>{report?.estimatedTdpWatts ?? 0} W</strong></div>
                      <div className="power-row"><span>Recommended PSU</span><strong>{report?.requiredPsuWatts ?? 0} W</strong></div>
                      <button
                        className="save-button"
                        disabled={saving || componentIds.length === 0}
                        onClick={() => {
                          void saveBuild(buildName.trim() || "Untitled build")
                            .then(() => setActivePage("saved"))
                            .catch(() => undefined);
                        }}
                      >
                        <Bookmark size={16} /> {saving ? "Saving build…" : "Save build to your account"} <ArrowRight size={16} />
                      </button>
                      <p className="save-disclaimer">Prices and benchmark indices are estimates, not live retailer data.</p>
                    </section>
                  </aside>
                </div>
                <BenchmarkDashboard
                  parts={parts}
                  report={report}
                  evaluating={evaluating}
                  onUpgrade={selectPart}
                  onReevaluate={() => {
                    setEvaluating(true);
                    void api.evaluate({ componentIds })
                      .then(setReport)
                      .catch((error: unknown) => setApiError(error instanceof Error ? error.message : "Could not evaluate this build."))
                      .finally(() => setEvaluating(false));
                  }}
                />
              </div>
            )}

            {activePage === "prebuilt" && (
              <PrebuiltGallery templates={templates} catalog={catalog} onLoad={loadPrebuilt} />
            )}

            {activePage === "saved" && <SavedBuildsVault
              showPage
              builds={savedBuilds}
              userEmail={userEmail}
              authOpen={authOpen}
              onAuthOpenChange={setAuthOpen}
              onAuthenticate={authenticate}
              onLogout={logout}
              onSave={saveBuild}
              onLoad={loadSavedBuild}
              onRename={renameBuild}
              onDelete={deleteBuild}
            />}
          </>
        )}

        <footer className="page-footer">
          <span>© 2025 FORGE BUILDER</span>
          <span className="footer-status"><i /> {loading ? "CONNECTING TO API" : catalog.length ? "DATABASE API CONNECTED" : "API OFFLINE"}</span>
        </footer>
      </main>

      {activePage !== "saved" && <SavedBuildsVault
        showPage={false}
        builds={savedBuilds}
        userEmail={userEmail}
        authOpen={authOpen}
        onAuthOpenChange={setAuthOpen}
        onAuthenticate={authenticate}
        onLogout={logout}
        onSave={saveBuild}
        onLoad={loadSavedBuild}
        onRename={renameBuild}
        onDelete={deleteBuild}
      />}
      {toast && (
        <div className="toast" role="status" aria-live="polite">
          <span className="toast-check" aria-hidden="true">✓</span>
          <span>{toast}</span>
          <button type="button"    onClick={() => setToast("")} aria-label="Dismiss notification">×</button>
        </div>
      )}
    </div>
  );
}

export default App;
