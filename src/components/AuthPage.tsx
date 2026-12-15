import { useState } from "react";
import { ArrowRight, LogIn, ShieldCheck } from "lucide-react";

type AuthMode = "login" | "register";

interface AuthPageProps {
  onAuthenticate: (mode: AuthMode, name: string, email: string, password: string) => Promise<void>;
}

export function AuthPage({ onAuthenticate }: AuthPageProps) {
  const [mode, setMode] = useState<AuthMode>("login");
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [working, setWorking] = useState(false);
  const [error, setError] = useState("");

  const passwordStrength = password.length === 0
    ? 0
    : [
        password.length >= 8,
        password.length >= 12,
        /[A-Z]/.test(password) && /[a-z]/.test(password),
        /\d/.test(password),
        /[^A-Za-z0-9]/.test(password),
      ].filter(Boolean).length;
  const passwordLabel = password.length === 0
    ? ""
    : passwordStrength <= 2
      ? "Weak"
      : passwordStrength <= 4
        ? "Good"
        : "Strong";

  const handleSubmit = async (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setWorking(true);
    setError("");
    try {
      await onAuthenticate(mode, name.trim(), email.trim(), password);
    } catch (authError) {
      setError(authError instanceof Error ? authError.message : "Could not sign in. Please try again.");
    } finally {
      setWorking(false);
    }
  };

  const switchMode = (nextMode: AuthMode) => {
    setMode(nextMode);
    setError("");
  };

  return (
    <main className="auth-page">
      <section className="login-modal auth-card" aria-labelledby="auth-title">
        <div className="login-brand"><span className="brand-mark"><span /></span><span>forge<span className="brand-dot">.</span></span></div>
        <div className="login-icon"><LogIn size={20} /></div>
        <h1 id="auth-title">{mode === "login" ? "Welcome back." : "Create your account."}</h1>
        <p>Sign in to build, compare, and save your PC configurations.</p>
        <div className="auth-tabs" role="group" aria-label="Account access">
          <button type="button" aria-pressed={mode === "login"} className={mode === "login" ? "active" : ""} onClick={() => switchMode("login")}>Sign in</button>
          <button type="button" aria-pressed={mode === "register"} className={mode === "register" ? "active" : ""} onClick={() => switchMode("register")}>Create account</button>
        </div>
        <form onSubmit={handleSubmit}>
          {mode === "register" && (
            <label>
              Name
              <input autoComplete="name" required maxLength={100} placeholder="Your name" value={name} onChange={(event) => setName(event.target.value)} />
            </label>
          )}
          <label>
            Email address
            <input type="email" autoComplete="email" required maxLength={254} placeholder="you@example.com" value={email} onChange={(event) => setEmail(event.target.value)} />
          </label>
          <label>
            Password
            <input type="password" autoComplete={mode === "login" ? "current-password" : "new-password"} required minLength={8} maxLength={72} placeholder="At least 8 characters" value={password} onChange={(event) => setPassword(event.target.value)} />
          </label>
          {mode === "register" && password.length > 0 && (
            <div className="password-strength" aria-live="polite">
              <div className={`password-meter strength-${passwordStrength}`}><span /></div>
              <span>{passwordLabel} password</span>
            </div>
          )}
          {error && <div className="vault-error" role="alert">{error}</div>}
          <button className="save-button" type="submit" disabled={working}>
            {working ? "Working…" : mode === "login" ? "Sign in" : "Create account"} <ArrowRight size={16} />
          </button>
        </form>
        <div className="demo-notice"><ShieldCheck size={15} /><span>Your account and saved builds are stored by the Forge API.</span></div>
      </section>
    </main>
  );
}
