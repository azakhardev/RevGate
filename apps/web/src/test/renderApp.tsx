import { QueryClientProvider } from "@tanstack/react-query";
import { render } from "@testing-library/react";
import { queryClient } from "@/api/queryClient";
import { App } from "@/App";

/** Renders the whole app at the given path, with its real routes, API client and query client. */
export function renderApp(path: string) {
  window.history.replaceState(null, "", path);
  render(
    <QueryClientProvider client={queryClient}>
      <App />
    </QueryClientProvider>,
  );
}
