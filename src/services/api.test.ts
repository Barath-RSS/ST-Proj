import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import {
  ApiError,
  api,
  getStoredEmail,
  getStoredName,
  getToken,
  storeEmail,
  storeName,
  storeToken,
} from "./api";

const storage = new Map<string, string>();
const dispatchEvent = vi.fn();

function jsonResponse(value: unknown, status = 200): Response {
  return new Response(JSON.stringify(value), {
    status,
    headers: { "Content-Type": "application/json" },
  });
}

beforeEach(() => {
  storage.clear();
  dispatchEvent.mockClear();
  vi.stubGlobal("localStorage", {
    getItem: (key: string) => storage.get(key) ?? null,
    setItem: (key: string, value: string) => storage.set(key, value),
    removeItem: (key: string) => storage.delete(key),
  });
  vi.stubGlobal("window", { dispatchEvent });
  vi.stubGlobal("CustomEvent", class extends Event {});
  vi.stubGlobal("fetch", vi.fn());
});

afterEach(() => {
  vi.unstubAllGlobals();
  vi.restoreAllMocks();
});

describe("Forge API requests", () => {
  it("loads the component catalog with the signed-in session", async () => {
    const catalog = [{ id: 1, name: "CPU" }];
    storeToken("test-jwt");
    vi.mocked(fetch).mockResolvedValue(jsonResponse(catalog));

    await expect(api.parts()).resolves.toEqual(catalog);
    expect(fetch).toHaveBeenCalledWith(
      "/api/parts",
      expect.objectContaining({ headers: expect.any(Headers) }),
    );
    const [, init] = vi.mocked(fetch).mock.calls[0];
    expect(new Headers(init?.headers).get("Authorization")).toBe("Bearer test-jwt");
  });

  it("sends saved builds with the stored bearer token", async () => {
    storeToken("test-jwt");
    const savedBuild = { id: 7, name: "Quiet workstation" };
    vi.mocked(fetch).mockResolvedValue(jsonResponse(savedBuild));

    await expect(api.saveBuild("Quiet workstation", [3, 5])).resolves.toEqual(savedBuild);

    const [url, init] = vi.mocked(fetch).mock.calls[0];
    expect(url).toBe("/api/builds");
    expect(new Headers(init?.headers).get("Authorization")).toBe("Bearer test-jwt");
    expect(JSON.parse(String(init?.body))).toEqual({
      name: "Quiet workstation",
      componentIds: [3, 5],
    });
  });

  it("registers an account with the user's name", async () => {
    const account = { token: "new-jwt", email: "user@example.test", name: "Forge User" };
    vi.mocked(fetch).mockResolvedValue(jsonResponse(account, 201));

    await expect(api.register("Forge User", "user@example.test", "password123")).resolves.toEqual(account);

    const [url, init] = vi.mocked(fetch).mock.calls[0];
    expect(url).toBe("/api/auth/register");
    expect(JSON.parse(String(init?.body))).toEqual({
      name: "Forge User",
      email: "user@example.test",
      password: "password123",
    });
  });

  it("clears credentials and emits an event when the API returns 401", async () => {
    storeToken("expired-jwt");
    storeEmail("user@example.test");
    storeName("Forge User");
    vi.mocked(fetch).mockResolvedValue(jsonResponse({ message: "Unauthorized" }, 401));

    await expect(api.savedBuilds()).rejects.toMatchObject({
      name: "ApiError",
      status: 401,
    } satisfies Partial<ApiError>);

    expect(getToken()).toBeNull();
    expect(getStoredEmail()).toBeNull();
    expect(getStoredName()).toBeNull();
    expect(dispatchEvent).toHaveBeenCalledOnce();
  });

  it("reports an unavailable API as an explicit error", async () => {
    vi.mocked(fetch).mockRejectedValue(new Error("connection refused"));

    await expect(api.parts()).rejects.toMatchObject({
      name: "ApiError",
      status: 0,
    });
  });

  it("loads the authenticated account profile", async () => {
    storeToken("test-jwt");
    vi.mocked(fetch).mockResolvedValue(jsonResponse({
      email: "user@example.test",
      name: "Forge User",
    }));

    await expect(api.me()).resolves.toEqual({
      email: "user@example.test",
      name: "Forge User",
    });

    const [url, init] = vi.mocked(fetch).mock.calls[0];
    expect(url).toBe("/api/auth/me");
    expect(new Headers(init?.headers).get("Authorization")).toBe("Bearer test-jwt");
  });
});
