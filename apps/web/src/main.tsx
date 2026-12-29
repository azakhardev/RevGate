import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { QueryClientProvider } from "@tanstack/react-query";
import "@/i18n";
import { App } from "./App";
import { queryClient } from "@/api/queryClient";
import { APP_NAME } from "@/utils/config";
import { applyTheme, getTheme } from "@/utils/theme";
import { ReactQueryDevtools } from "@tanstack/react-query-devtools";

document.title = APP_NAME;
applyTheme(getTheme());

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <QueryClientProvider client={queryClient}>
      <App />
      <ReactQueryDevtools buttonPosition="bottom-right" />
    </QueryClientProvider>
  </StrictMode>,
);
