import { Toaster } from "@artemdev04/design-system";
import { Outlet } from "react-router-dom";
import { GitHubAppGate } from "@/components/GitHubAppGate";

export function AppLayout() {
  return (
    <>
      <GitHubAppGate>
        <Outlet />
      </GitHubAppGate>
      <Toaster position="top-right" />
    </>
  );
}
