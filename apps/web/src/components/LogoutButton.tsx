import { Button } from "@artemdev04/design-system";
import { useQueryClient } from "@tanstack/react-query";
import { useTranslation } from "react-i18next";
import { useNavigate } from "react-router-dom";
import { useLogout } from "@/api/generated";
import { ErrorAlert } from "@/components/ErrorAlert";
import { getErrorCode } from "@/utils/apiError";

export function LogoutButton() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const { mutate, isPending, error } = useLogout({
    mutation: {
      onSuccess: () => {
        queryClient.clear(); // Removes data that belongs to the logged-out user
        navigate("/login", { replace: true });
      },
    },
  });

  return (
    <>
      {error && <ErrorAlert code={getErrorCode(error)} />}
      <Button variant="outline" loading={isPending} onClick={() => mutate()}>
        {t("auth.logout")}
      </Button>
    </>
  );
}
