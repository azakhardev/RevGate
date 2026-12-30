import { screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http } from "msw";
import { expect, it } from "vitest";
import { renderApp } from "@/test/renderApp";
import {
  ADMIN,
  api,
  respondWithError,
  server,
  setCurrentUser,
} from "@/test/server";

it("shows user administration to super admins", async () => {
  renderApp("/admin/users");

  expect(
    await screen.findByRole("heading", { name: "users.title" }),
  ).toBeVisible();
  expect(screen.getByRole("link", { name: "users.title" })).toBeVisible();
});

it.each(["TEAM_ADMIN", "USER"] as const)(
  "redirects a %s from user administration to the dashboard",
  async (role) => {
    setCurrentUser({ ...ADMIN, role });
    renderApp("/admin/users");

    expect(
      await screen.findByRole("heading", { name: "repositories.title" }),
    ).toBeVisible();
    expect(window.location.pathname).toBe("/dashboard");
    expect(screen.queryByRole("link", { name: "users.title" })).toBeNull();
  },
);

it.each([
  { code: "UNAUTHENTICATED", status: 401, expected: "/login" },
  {
    code: "ACCOUNT_DISABLED",
    status: 403,
    expected: "/login?error=ACCOUNT_DISABLED",
  },
] as const)(
  "redirects to $expected when core answers $code",
  async ({ code, status, expected }) => {
    server.use(http.get(api("/auth/me"), () => respondWithError(code, status)));
    renderApp("/dashboard");

    await waitFor(() =>
      expect(window.location.pathname + window.location.search).toBe(expected),
    );
    expect(await screen.findByText("auth.loginWithGitHub")).toBeVisible();
  },
);

it("redirects to the dashboard when the role was removed while using the app", async () => {
  renderApp("/admin/users");
  await screen.findByText("users.count 0");
  setCurrentUser({ ...ADMIN, role: "USER" });
  server.use(
    http.get(api("/users"), () => respondWithError("ACCESS_DENIED", 403)),
  );

  await userEvent.type(screen.getByLabelText("users.search"), "octo");

  await waitFor(() => expect(window.location.pathname).toBe("/dashboard"));
});
