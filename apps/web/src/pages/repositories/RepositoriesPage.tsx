import {
  Button,
  EmptyState,
  EmptyStateDescription,
  EmptyStateIcon,
  EmptyStateTitle,
  Icon,
  Skeleton,
  Text,
} from "@artemdev04/design-system";
import { FolderSearch } from "lucide-react";
import { useTranslation } from "react-i18next";
import { useGitHubAppStatus, useGitHubRepositories } from "@/api/generated";
import { ErrorAlert } from "@/components/ErrorAlert";
import { GitHubAppProblem } from "@/components/GitHubAppProblem";
import { GitHubLoginButton } from "@/components/GitHubLoginButton";
import { RepositoryTable } from "@/pages/repositories/RepositoryTable";
import { getErrorCode } from "@/utils/apiError";

const STALE_TIME_MS = 60_000;
const RECHECK_INTERVAL_MS = 15_000;

export function RepositoriesPage() {
  const { t } = useTranslation();

  return (
    <div className="flex flex-col gap-6">
      <div>
        <Text as="h1" size="xl" weight="bold">
          {t("repositories.title")}
        </Text>
        <Text size="sm" className="text-text-secondary">
          {t("repositories.description")}
        </Text>
      </div>
      <Repositories />
    </div>
  );
}

function Repositories() {
  const { t } = useTranslation();
  const { data: app } = useGitHubAppStatus({ query: { enabled: false } }); // Loaded by GitHubAppGate
  const { data, error, isPending, refetch } = useGitHubRepositories({
    query: {
      staleTime: ({ state }) =>
        state.data?.repositories?.length ? STALE_TIME_MS : 0,
      refetchInterval: ({ state }) =>
        state.data?.installationStatus === "GITHUB_APP_NOT_INSTALLED"
          ? RECHECK_INTERVAL_MS
          : false,
    },
  });

  if (isPending) {
    return (
      <div
        role="status"
        aria-label={t("repositories.loading")}
        className="flex flex-col gap-3"
      >
        {[1, 2, 3, 4].map((row) => (
          <Skeleton key={row} className="h-10 w-full" />
        ))}
      </div>
    );
  }

  if (error) {
    const code = getErrorCode(error);
    return (
      <div className="flex flex-col items-start gap-4">
        <ErrorAlert code={code} />
        {code === "GITHUB_AUTHORIZATION_REQUIRED" ? (
          <GitHubLoginButton />
        ) : (
          <Button variant="outline" onClick={() => refetch()}>
            {t("common.tryAgain")}
          </Button>
        )}
      </div>
    );
  }

  if (data.installationStatus === "GITHUB_APP_NOT_INSTALLED") {
    return <GitHubAppProblem problem="notInstalled" appSlug={app?.appSlug} />;
  }

  if (!data.repositories?.length) {
    return (
      <EmptyState>
        <EmptyStateIcon>
          <Icon as={FolderSearch} color="inherit" size="lg" />
        </EmptyStateIcon>
        <EmptyStateTitle>{t("repositories.empty.title")}</EmptyStateTitle>
        <EmptyStateDescription>
          {t("repositories.empty.description")}
        </EmptyStateDescription>
      </EmptyState>
    );
  }

  return <RepositoryTable repositories={data.repositories} />;
}
