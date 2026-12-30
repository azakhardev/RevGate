import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { beforeEach, describe, expect, it } from "vitest";
import type { UserResponse } from "@/api/model";
import { renderApp } from "@/test/renderApp";
import {
  ADMIN,
  api,
  respondWithError,
  server,
  setCurrentUser,
} from "@/test/server";

const USERS: UserResponse[] = [
  { id: 1, login: "admin", role: "SUPER_ADMIN", state: "ACTIVE" },
  { id: 2, login: "octocat", role: "USER", state: "ACTIVE" },
];

const user = userEvent.setup();
let totalPages: number;
let requestedUsers: URLSearchParams[];
let changes: { path: string; body: unknown }[];

const lastRequest = () => Object.fromEntries(requestedUsers.at(-1) ?? []);

beforeEach(() => {
  totalPages = 3;
  requestedUsers = [];
  changes = [];
  server.use(
    http.get(api("/users"), ({ request }) => {
      const params = new URL(request.url).searchParams;
      requestedUsers.push(params);
      const page = Number(params.get("page"));
      return HttpResponse.json({
        items: page < totalPages ? USERS : [],
        page,
        totalPages,
        totalEntries: totalPages * USERS.length,
      });
    }),
    http.patch(api("/users/:id/:field"), async ({ request, params }) => {
      changes.push({
        path: `${params.id}/${params.field}`,
        body: await request.json(),
      });
      return HttpResponse.json({});
    }),
  );
});

async function openPage() {
  renderApp("/admin/users");
  await screen.findByRole("table");
}

async function selectOption(selectName: RegExp, option: string) {
  await user.click(screen.getByRole("button", { name: selectName }));
  await user.click(await screen.findByRole("option", { name: option }));
}

describe("list", () => {
  it.each([
    {
      action: "searching",
      act: () => user.type(screen.getByLabelText("users.search"), "octo"),
      expected: { search: "octo" },
    },
    {
      action: "filtering",
      act: () => selectOption(/^users.status/, "users.states.DISABLED"),
      expected: { state: "DISABLED" },
    },
    {
      action: "sorting",
      act: () => user.click(screen.getByRole("button", { name: "users.role" })),
      expected: { sort: "ROLE", direction: "ASC" },
    },
  ])("returns to the first page when $action", async ({ act, expected }) => {
    await openPage();
    await user.click(screen.getByRole("button", { name: "pagination.next" }));
    await screen.findByText("pagination.position 2 3");

    await act();

    await screen.findByText("pagination.position 1 3");
    await waitFor(() =>
      expect(lastRequest()).toMatchObject({ ...expected, page: "0" }),
    );
  });

  it("moves to the last page when the current one no longer exists", async () => {
    await openPage();
    await user.click(screen.getByRole("button", { name: "pagination.next" }));
    await screen.findByText("pagination.position 2 3");
    totalPages = 2;

    await user.click(screen.getByRole("button", { name: "pagination.next" }));

    expect(await screen.findByText("pagination.position 2 2")).toBeVisible();
    expect(await screen.findByText("octocat")).toBeVisible();
  });
});

describe("changing other users", () => {
  it("saves the role and the status immediately", async () => {
    await openPage();

    await selectOption(/^users.roleOf octocat/, "roles.TEAM_ADMIN");
    await waitFor(() =>
      expect(changes).toEqual([
        { path: "2/role", body: { role: "TEAM_ADMIN" } },
      ]),
    );
    const status = screen.getByLabelText("users.activeOf octocat");
    await waitFor(() => expect(status).toBeEnabled());
    await user.click(status);

    await waitFor(() =>
      expect(changes.at(-1)).toEqual({
        path: "2/status",
        body: { state: "DISABLED" },
      }),
    );
  });

  it("explains why a change was rejected", async () => {
    server.use(
      http.patch(api("/users/:id/role"), () =>
        respondWithError("USER_NOT_FOUND", 404),
      ),
    );
    await openPage();

    await selectOption(/^users.roleOf octocat/, "roles.TEAM_ADMIN");

    const title = await screen.findByText("users.changeFailed octocat");
    await waitFor(() => expect(title).toBeVisible()); // Fades in
    expect(screen.getByText("errors.USER_NOT_FOUND")).toBeVisible();
  });
});

describe("changing the own account", () => {
  async function demoteMyself() {
    await openPage();
    await selectOption(/^users.roleOf admin/, "roles.USER");
    return within(await screen.findByRole("dialog"));
  }

  it("changes nothing when cancelled", async () => {
    const dialog = await demoteMyself();

    await user.click(dialog.getByRole("button", { name: "common.cancel" }));

    await waitFor(() => expect(screen.queryByRole("dialog")).toBeNull());
    expect(changes).toEqual([]);
  });

  it("leaves administration after confirming", async () => {
    const dialog = await demoteMyself();
    expect(changes).toEqual([]);
    setCurrentUser({ ...ADMIN, role: "USER" });

    await user.click(dialog.getByRole("button", { name: "common.confirm" }));

    await waitFor(() => expect(window.location.pathname).toBe("/dashboard"));
    expect(changes).toEqual([{ path: "1/role", body: { role: "USER" } }]);
  });
});
