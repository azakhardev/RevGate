import "@testing-library/jest-dom/vitest";
import { cleanup } from "@testing-library/react";
import { afterAll, afterEach, beforeAll, vi } from "vitest";
import { queryClient } from "@/api/queryClient";
import { server } from "@/test/server";

// Shows translation keys instead of texts, followed by their values, e.g. "users.roleOf octocat"
vi.mock("react-i18next", async (importOriginal) => {
  const t = (key: string, values: object = {}) =>
    [key, ...Object.values(values)].join(" ");
  const translation = { t, i18n: { resolvedLanguage: "en" } };
  return {
    ...(await importOriginal<typeof import("react-i18next")>()),
    useTranslation: () => translation,
  };
});

// Not implemented by jsdom
window.matchMedia ??= (query) =>
  ({
    matches: false,
    media: query,
    addEventListener() {},
    removeEventListener() {},
  }) as unknown as MediaQueryList;
window.scrollTo = () => {};

beforeAll(() => server.listen({ onUnhandledFrame: "error" }));
afterEach(() => {
  cleanup();
  queryClient.clear();
  server.resetHandlers();
});
afterAll(() => server.close());
