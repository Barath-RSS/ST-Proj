import type {
  AuthResponse,
  AccountProfile,
  BuildEvaluationRequest,
  BuildScoreReport,
  ComponentPart,
  PrebuiltTemplate,
  SavedBuild,
} from "../types/pc";

declare global {
  interface Window {
    __FORGE_CONFIG__?: {
      apiBaseUrl?: string;
    };
  }
}

const API_BASE_URL = (
  (typeof window !== "undefined" ? window.__FORGE_CONFIG__?.apiBaseUrl : undefined)
  ?? import.meta.env.VITE_API_BASE_URL
  ?? "/api"
).replace(/\/$/, "");
const TOKEN_KEY = "forge-jwt";
const EMAIL_KEY = "forge-email";
const NAME_KEY = "forge-name";

export class ApiError extends Error {
  constructor(message: string, readonly status: number) {
    super(message);
    this.name = "ApiError";
  }
}

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers);
  if (init.body && !headers.has("Content-Type")) headers.set("Content-Type", "application/json");
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) headers.set("Authorization", `Bearer ${token}`);

  let response: Response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, { ...init, headers });
  } catch {
    throw new ApiError(`Forge API is unavailable at ${API_BASE_URL}. Start the Spring Boot backend and retry.`, 0);
  }

  if (response.status === 401) {
    clearToken();
    window.dispatchEvent(new CustomEvent("forge:unauthorized"));
  }
  if (!response.ok) {
    const body = await response.json().catch(() => null) as { message?: string; error?: string } | null;
    throw new ApiError(body?.message ?? body?.error ?? `Request failed (${response.status}).`, response.status);
  }
  if (response.status === 204) return undefined as T;
  return response.json() as Promise<T>;
}

export const api = {
  parts: () => request<ComponentPart[]>("/parts"),
  prebuilts: () => request<PrebuiltTemplate[]>("/prebuilds"),
  me: () => request<AccountProfile>("/auth/me"),
  evaluate: (payload: BuildEvaluationRequest) =>
    request<BuildScoreReport>("/builds/evaluate", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  login: (email: string, password: string) =>
    request<AuthResponse>("/auth/login", {
      method: "POST",
      body: JSON.stringify({ email, password }),
    }),
  register: (name: string, email: string, password: string) =>
    request<AuthResponse>("/auth/register", {
      method: "POST",
      body: JSON.stringify({ name, email, password }),
    }),
  savedBuilds: () => request<SavedBuild[]>("/builds"),
  saveBuild: (name: string, componentIds: number[]) =>
    request<SavedBuild>("/builds", {
      method: "POST",
      body: JSON.stringify({ name, componentIds }),
    }),
  renameBuild: (id: number, name: string) =>
    request<SavedBuild>(`/builds/${id}`, {
      method: "PATCH",
      body: JSON.stringify({ name }),
    }),
  deleteBuild: (id: number) =>
    request<void>(`/builds/${id}`, { method: "DELETE" }),
};

export function storeToken(token: string): void {
  localStorage.setItem(TOKEN_KEY, token);
}

export function storeEmail(email: string): void {
  localStorage.setItem(EMAIL_KEY, email);
}

export function storeName(name: string): void {
  localStorage.setItem(NAME_KEY, name);
}

export function clearToken(): void {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(EMAIL_KEY);
  localStorage.removeItem(NAME_KEY);
}

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function getStoredEmail(): string | null {
  return localStorage.getItem(EMAIL_KEY);
}

export function getStoredName(): string | null {
  return localStorage.getItem(NAME_KEY);
}

