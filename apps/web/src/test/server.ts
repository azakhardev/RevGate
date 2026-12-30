import { http, HttpResponse } from "msw";
import { setupServer } from "msw/node";
import type { CurrentUserResponse } from "@/api/model";
import type { ErrorCode } from "@/utils/apiError";
import { API_URL } from "@/utils/config";

export const api = (path: string) => `${API_URL}/api${path}`;

export const ADMIN: CurrentUserResponse = {
  id: 1,
  login: "admin",
  role: "SUPER_ADMIN",
};

export function respondWithError(code: ErrorCode, status: number) {
  return HttpResponse.json({ code }, { status });
}

/** Replaces the response of `/api/auth/me`, which decides who is logged in. */
export function setCurrentUser(user: CurrentUserResponse) {
  server.use(http.get(api("/auth/me"), () => HttpResponse.json(user)));
}

/** Fake core with a logged-in super admin; tests override single endpoints with `server.use`. */
export const server = setupServer(
  http.get(api("/auth/me"), () => HttpResponse.json(ADMIN)),
  http.get(api("/version"), () => HttpResponse.json({ version: "0.0.0" })),
  http.get(api("/github-app/status"), () =>
    HttpResponse.json({
      configured: true,
      installed: true,
      githubAvailable: true,
    }),
  ),
  http.get(api("/github/repos"), () =>
    HttpResponse.json({ installationStatus: "INSTALLED", repositories: [] }),
  ),
  http.get(api("/users"), () =>
    HttpResponse.json({ items: [], page: 0, totalPages: 0, totalEntries: 0 }),
  ),
);
