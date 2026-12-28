import { Text } from "@artemdev04/design-system";
import { useTranslation } from "react-i18next";
import { Navigate, useSearchParams } from "react-router-dom";
import { ErrorAlert } from "@/components/ErrorAlert";
import { GitHubLoginButton } from "@/components/GitHubLoginButton";
import { PageLoader } from "@/components/PageLoader";
import { useSession } from "@/hooks/useSession";
import { toErrorCode } from "@/utils/apiError";
import { APP_NAME } from "@/utils/config";

export function LoginPage() {
  const { t } = useTranslation();
  const { isPending, isSuccess } = useSession();
  // Set by core when the GitHub login fails, and by RequireAuth
  const error = useSearchParams()[0].get("error");

  if (isPending) return <PageLoader label={t("auth.checking")} />;
  if (isSuccess) return <Navigate to="/dashboard" replace />;

  return (
    <div className="flex min-h-screen flex-col items-center justify-center gap-6 p-8">
      <Text as="h1" size="4xl" weight="bold" align="center">
        {APP_NAME}
      </Text>
      <Text size="base" align="center" className="max-w-md text-text-secondary">
        {t("auth.description")}
      </Text>
      <GitHubLoginButton />
      {error && <ErrorAlert code={toErrorCode(error)} />}
    </div>
  );
}
