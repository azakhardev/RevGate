import type { ReactNode } from "react";
import { useTranslation } from "react-i18next";
import { useGitHubAppStatus } from "@/api/generated";
import type { GitHubAppStatusResponse } from "@/api/model";
import { GitHubAppProblem, type Problem } from "@/components/GitHubAppProblem";
import { PageLoader } from "@/components/PageLoader";

const RECHECK_INTERVAL_MS = 15_000;

// Order matters: `configured` is only verified when GitHub is available
function findProblem(status: GitHubAppStatusResponse): Problem | null {
  if (!status.githubAvailable) return "githubUnavailable";
  if (!status.configured) return "notConfigured";
  if (!status.installed) return "notInstalled";
  return null;
}

/** Renders its children only when the GitHub App is ready to use. */
export function GitHubAppGate({ children }: { children: ReactNode }) {
  const { t } = useTranslation();
  const { data, isPending, isError } = useGitHubAppStatus({
    query: {
      retry: 1,
      staleTime: ({ state }) =>
        state.data && !findProblem(state.data) ? Infinity : 0,
      refetchInterval: ({ state }) =>
        state.data && !findProblem(state.data) ? false : RECHECK_INTERVAL_MS,
    },
  });

  if (isPending) {
    return <PageLoader label={t("githubApp.checking")} />;
  }

  const problem = isError ? "coreUnavailable" : findProblem(data);
  if (!problem) return children;

  return (
    <div className="flex min-h-screen items-center justify-center">
      <GitHubAppProblem problem={problem} appSlug={data?.appSlug} />
    </div>
  );
}
