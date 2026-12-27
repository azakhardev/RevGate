import { Outlet } from "react-router-dom";
import { AppVersion } from "@/components/AppVersion";
import { GitHubAppGate } from "@/components/GitHubAppGate";

export function AppLayout() {
  return (
    <>
      <main>
        <GitHubAppGate>
          <Outlet />
        </GitHubAppGate>
      </main>
      <AppVersion />
    </>
  );
}
