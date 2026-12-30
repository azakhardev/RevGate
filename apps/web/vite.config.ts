import tailwindcss from "@tailwindcss/vite";
import react from "@vitejs/plugin-react";
import { defineConfig } from "vitest/config";
import path from "node:path";
import packageJson from "./package.json" with { type: "json" };

// In tests, the page and the API share one address, so jsdom does not block requests with CORS
const TEST_URL = "http://localhost:8080";

export default defineConfig({
  plugins: [react(), tailwindcss()],
  define: {
    __APP_VERSION__: JSON.stringify(packageJson.version),
  },
  resolve: {
    alias: {
      "@": path.resolve(import.meta.dirname, "./src"),
    },
  },
  test: {
    environment: "jsdom",
    environmentOptions: { jsdom: { url: TEST_URL } },
    env: { VITE_API_URL: TEST_URL },
    setupFiles: "./src/test/setup.ts",
  },
});
