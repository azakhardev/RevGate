import { Button } from "@artemdev04/design-system";
import { useTranslation } from "react-i18next";
import { Navigate, Outlet } from "react-router-dom";
import { ErrorAlert } from "@/components/ErrorAlert";
import { PageLoader } from "@/components/PageLoader";
import { useSession } from "@/hooks/useSession";
import { getErrorCode } from "@/utils/apiError";

/** Route wrapper that only shows its pages to logged-in users. */
export function RequireAuth() {
  const { t } = useTranslation();
  const { data: user, error, isPending, refetch } = useSession();

  if (isPending) return <PageLoader label={t("auth.checking")} />;

  if (error) {
    const code = getErrorCode(error);
    if (code === "ACCOUNT_DISABLED" || (code === "UNAUTHENTICATED" && user)) {
      return <Navigate to={`/login?error=${code}`} replace />;
    }
    // Never logged in, so there is nothing to explain
    if (code === "UNAUTHENTICATED") return <Navigate to="/login" replace />;
    // A short outage should not hide the page from a logged-in user
    if (!user) {
      return (
        <div className="flex min-h-screen flex-col items-center justify-center gap-4 p-8">
          <ErrorAlert code={code} />
          <Button variant="outline" onClick={() => refetch()}>
            {t("common.tryAgain")}
          </Button>
        </div>
      );
    }
  }

  return <Outlet />;
}
