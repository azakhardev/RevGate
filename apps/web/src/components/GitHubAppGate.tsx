import type { ReactNode } from "react";
import {
  Button,
  EmptyState,
  EmptyStateActions,
  EmptyStateDescription,
  EmptyStateIcon,
  EmptyStateTitle,
  Icon,
  ScreenLoader,
} from "@artemdev04/design-system";
import {
  CloudOff,
  PackagePlus,
  ServerOff,
  Settings,
  type LucideIcon,
} from "lucide-react";
import { useTranslation } from "react-i18next";
import { useGitHubAppStatus } from "@/api/generated";
import type { GitHubAppStatusResponse } from "@/api/model";

const SETUP_GUIDE_URL =
  "https://github.com/azakhardev/RevGate/blob/main/docs/github-app-setup.md";
const RECHECK_INTERVAL_MS = 15_000;

type Problem =
  | "coreUnavailable"
  | "githubUnavailable"
  | "notConfigured"
  | "notInstalled";

const PROBLEM_ICONS: Record<Problem, LucideIcon> = {
  coreUnavailable: ServerOff,
  githubUnavailable: CloudOff,
  notConfigured: Settings,
  notInstalled: PackagePlus,
};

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
    return (
      <div
        role="status"
        aria-label={t("githubApp.checking")}
        className="flex min-h-screen items-center justify-center"
      >
        <ScreenLoader barHeight={120} />
      </div>
    );
  }

  const problem = isError ? "coreUnavailable" : findProblem(data);
  if (!problem) return children;

  return (
    <div className="flex min-h-screen items-center justify-center">
      <EmptyState role="alert">
        <EmptyStateIcon className="bg-warning-surface text-warning-text ring-warning-surface/50">
          <Icon as={PROBLEM_ICONS[problem]} color="inherit" size="lg" />
        </EmptyStateIcon>
        <EmptyStateTitle>{t(`githubApp.${problem}.title`)}</EmptyStateTitle>
        <EmptyStateDescription>
          {t(`githubApp.${problem}.description`)} {t("githubApp.autoRefresh")}
        </EmptyStateDescription>
        <EmptyStateActions>
          {problem === "notInstalled" && (
            <Button asChild>
              <a
                href={`https://github.com/apps/${data?.appSlug}/installations/new`}
              >
                {t("githubApp.install")}
              </a>
            </Button>
          )}
          <Button asChild variant="outline">
            <a href={SETUP_GUIDE_URL} target="_blank" rel="noreferrer">
              {t("githubApp.setupGuide")}
            </a>
          </Button>
        </EmptyStateActions>
      </EmptyState>
    </div>
  );
}
