import {
  Button,
  EmptyState,
  EmptyStateActions,
  EmptyStateDescription,
  EmptyStateIcon,
  EmptyStateTitle,
  Icon,
} from "@artemdev04/design-system";
import {
  CloudOff,
  PackagePlus,
  ServerOff,
  Settings,
  type LucideIcon,
} from "lucide-react";
import { useTranslation } from "react-i18next";

const SETUP_GUIDE_URL =
  "https://github.com/azakhardev/RevGate/blob/main/docs/github-app-setup.md";

export type Problem =
  "coreUnavailable" | "githubUnavailable" | "notConfigured" | "notInstalled";

const PROBLEM_ICONS: Record<Problem, LucideIcon> = {
  coreUnavailable: ServerOff,
  githubUnavailable: CloudOff,
  notConfigured: Settings,
  notInstalled: PackagePlus,
};

/** Explains why the GitHub App cannot be used and how to fix it. */
export function GitHubAppProblem({
  problem,
  appSlug,
}: {
  problem: Problem;
  appSlug?: string;
}) {
  const { t } = useTranslation();

  return (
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
            <a href={`https://github.com/apps/${appSlug}/installations/new`}>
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
  );
}
